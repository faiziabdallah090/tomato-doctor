package com.tomatoai.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.media.ExifInterface
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.max
import kotlin.math.min

fun diseaseNameAr(classId: Int): String = when (classId) {
    0 -> "الأنثراكنوز"
    1 -> "عفن الطرف الزهري"
    2 -> "تشقق الثمار"
    3 -> "اللفحة المبكرة"
    4 -> "ضرر دودة الثمار"
    5 -> "ثمرة سليمة"
    6 -> "اللفحة المتأخرة"
    7 -> "العفن"
    else -> "حالة غير معروفة"
}

fun adviceAr(classId: Int): String = when (classId) {
    0 -> "اعزل الثمار المصابة."
    1 -> "حافظ على انتظام الري وافحص الكالسيوم."
    2 -> "تجنب التغير المفاجئ في الري."
    3 -> "افحص النبات وأزل الأجزاء المصابة."
    4 -> "افحص الثمرة بحثاً عن آثار الحشرات."
    5 -> "لم يرصد النموذج علامات الفئات المرضية المدرب عليها."
    6 -> "افحص النبات كاملاً واطلب تأكيداً زراعياً."
    7 -> "اعزل الثمار المتعفنة."
    else -> "أعد الفحص."
}

/** Small copy of the image with the detection boxes drawn on it (for history). */
private fun makeThumbnail(
    source: Bitmap,
    detections: List<TomatoDetection>,
    maxSide: Int = 360
): Bitmap {
    val scale = min(1f, maxSide.toFloat() / max(source.width, source.height))
    val w = max(1, (source.width * scale).toInt())
    val h = max(1, (source.height * scale).toInt())

    val result = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(result)
    canvas.drawBitmap(
        source,
        null,
        RectF(0f, 0f, w.toFloat(), h.toFloat()),
        Paint(Paint.FILTER_BITMAP_FLAG)
    )

    val boxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f
    }

    detections.forEach { d ->
        boxPaint.color = if (d.classId == 5) {
            android.graphics.Color.rgb(0, 200, 83)
        } else {
            android.graphics.Color.rgb(255, 23, 68)
        }
        canvas.drawRect(
            d.box.left * scale,
            d.box.top * scale,
            d.box.right * scale,
            d.box.bottom * scale,
            boxPaint
        )
    }

    return result
}

/** Decodes the picked image (down-sampled) and fixes its EXIF rotation. */
private fun loadBitmap(context: Context, uri: Uri, maxSide: Int = 2048): Bitmap? {
    val resolver = context.contentResolver

    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, bounds)
    }
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

    var sample = 1
    while (max(bounds.outWidth, bounds.outHeight) / sample > maxSide) {
        sample *= 2
    }

    val options = BitmapFactory.Options().apply { inSampleSize = sample }
    val decoded = resolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, options)
    } ?: return null

    val orientation = try {
        resolver.openInputStream(uri)?.use {
            ExifInterface(it).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
        } ?: ExifInterface.ORIENTATION_NORMAL
    } catch (e: Exception) {
        ExifInterface.ORIENTATION_NORMAL
    }

    val matrix = Matrix()
    when (orientation) {
        ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
        ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
        ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
        ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
        ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
    }

    if (matrix.isIdentity) return decoded

    return Bitmap.createBitmap(
        decoded, 0, 0, decoded.width, decoded.height, matrix, true
    ).also {
        if (it !== decoded) decoded.recycle()
    }
}

@Composable
fun ImageScanScreen(
    uri: Uri,
    onBack: () -> Unit,
    onDiseaseClick: (Int) -> Unit
) {

    val context = LocalContext.current
    val green = Color(0xFF174D35)

    val historyStorage = remember(context) {
        ScanHistoryStorage(context)
    }

    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var detections by remember {
        mutableStateOf<List<TomatoDetection>>(emptyList())
    }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var saved by remember { mutableStateOf(false) }

    LaunchedEffect(uri) {
        loading = true
        error = null
        saved = false
        bitmap = null
        detections = emptyList()

        try {
            val result = withContext(Dispatchers.Default) {
                val bmp = loadBitmap(context, uri)
                    ?: return@withContext null

                val detector = TomatoYoloDetector(context)
                try {
                    Pair(bmp, detector.detect(bmp))
                } finally {
                    detector.close()
                }
            }

            if (result == null) {
                error = "تعذر فتح الصورة"
            } else {
                bitmap = result.first
                detections = result.second
            }
        } catch (e: Exception) {
            error = "خطأ أثناء التحليل: ${e.message}"
        }

        loading = false
    }

    val healthyCount = detections.count { it.classId == 5 }
    val sickCount = detections.count { it.classId != 5 }
    val totalCount = detections.size

    Column(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {

        Text(
            "🍅 طبيب الطماطم - فحص صورة",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .fillMaxWidth()
                .background(green)
                .padding(16.dp)
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            val bmp = bitmap

            if (bmp != null) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )

                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Same math as ContentScale.Fit (centered, no crop).
                    val scale = min(
                        size.width / bmp.width,
                        size.height / bmp.height
                    )
                    val offsetX = (size.width - bmp.width * scale) / 2f
                    val offsetY = (size.height - bmp.height * scale) / 2f

                    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = android.graphics.Color.GREEN
                        textSize = 38f
                        style = Paint.Style.FILL
                        typeface = android.graphics.Typeface.DEFAULT_BOLD
                    }

                    detections.forEach { detection ->
                        val left = offsetX + detection.box.left * scale
                        val top = offsetY + detection.box.top * scale
                        val right = offsetX + detection.box.right * scale
                        val bottom = offsetY + detection.box.bottom * scale

                        drawRect(
                            color = if (detection.classId == 5) {
                                Color(0xFF00C853)
                            } else {
                                Color(0xFFFF1744)
                            },
                            topLeft = Offset(left, top),
                            size = Size(right - left, bottom - top),
                            style = Stroke(width = 4f)
                        )

                        drawContext.canvas.nativeCanvas.drawText(
                            "${detection.className} " +
                                    "${(detection.confidence * 100).toInt()}%",
                            left.coerceAtLeast(4f),
                            (top - 10f).coerceAtLeast(38f),
                            textPaint
                        )
                    }
                }
            }

            if (loading) {
                CircularProgressIndicator(color = Color(0xFF00C853))
            }

            error?.let {
                Text(
                    it,
                    color = Color(0xFFFF5252),
                    fontSize = 17.sp,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        if (!loading && error == null) {

            Text(
                "📊 نتيجة الفحص",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(12.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Text(
                    "🟢 سليمة\n$healthyCount",
                    color = Color(0xFF00C853),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "🔴 مصابة\n$sickCount",
                    color = Color(0xFFFF5252),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "🍅 المجموع\n$totalCount",
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (totalCount == 0) {
                Text(
                    "لم يتم اكتشاف أي ثمرة طماطم في الصورة.",
                    color = Color.White,
                    modifier = Modifier.padding(12.dp)
                )
            } else {
                // One entry per detected class, using its best confidence.
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 150.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    detections
                        .groupBy { it.classId }
                        .entries
                        .sortedByDescending { entry ->
                            entry.value.maxOf { it.confidence }
                        }
                        .forEach { (classId, items) ->
                            val best = items.maxOf { it.confidence }

                            Text(
                                "${diseaseNameAr(classId)} " +
                                        "(${items.size}) - " +
                                        "${(best * 100).toInt()}%  ⓘ",
                                color = if (classId == 5)
                                    Color(0xFF00C853)
                                else
                                    Color(0xFFFF5252),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable {
                                    onDiseaseClick(classId)
                                }
                            )
                            Text(
                                "الإرشادات: ${adviceAr(classId)}",
                                color = Color.White,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }
                }
            }

            Button(
                onClick = {
                    val now = java.util.Date()

                    val date = java.text.SimpleDateFormat(
                        "yyyy-MM-dd",
                        java.util.Locale.getDefault()
                    ).format(now)

                    val time = java.text.SimpleDateFormat(
                        "HH:mm",
                        java.util.Locale.getDefault()
                    ).format(now)

                    val thumbnail = bitmap?.let {
                        makeThumbnail(it, detections)
                    }

                    historyStorage.saveScan(
                        ScanHistory(
                            date = date,
                            time = time,
                            healthyCount = healthyCount,
                            sickCount = sickCount,
                            totalCount = totalCount,
                            diseases = diseaseCounts(detections),
                            source = ScanHistory.SOURCE_IMAGE
                        ),
                        thumbnail
                    )
                    thumbnail?.recycle()
                    saved = true

                    Toast.makeText(
                        context,
                        "تم حفظ الفحص بنجاح 🍅",
                        Toast.LENGTH_SHORT
                    ).show()
                },
                enabled = totalCount > 0 && !saved,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = green)
            ) {
                Text(if (saved) "✅ تم الحفظ" else "💾 حفظ الفحص")
            }
        }

        Button(
            onClick = onBack,
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = green)
        ) {
            Text("رجوع")
        }
    }
}
