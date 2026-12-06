package com.tomatoai.app

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Matrix
import android.graphics.Paint
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Size
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size as ComposeSize
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.math.max

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { TomatoDoctorApp() } }
    }
}

@Composable
fun TomatoDoctorApp() {

    val context = LocalContext.current

    var showCamera by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }
    var selectedDiseaseId by rememberSaveable { mutableStateOf<Int?>(null) }
    var selectedImageUri by rememberSaveable { mutableStateOf<Uri?>(null) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) selectedImageUri = uri
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            showCamera = true
        } else {
            Toast.makeText(
                context,
                "Camera permission is required",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    val green = Color(0xFF174D35)
    val background = Color(0xFFF5F7F2)

    when {
        showCamera -> {
            CameraScreen(
                onBack = {
                    showCamera = false
                },
                onDiseaseClick = { selectedDiseaseId = it }
            )
        }

        selectedImageUri != null -> {
            ImageScanScreen(
                uri = selectedImageUri!!,
                onBack = {
                    selectedImageUri = null
                },
                onDiseaseClick = { selectedDiseaseId = it }
            )
        }

        showHistory -> {
            ScanHistoryScreen(
                onBack = {
                    showHistory = false
                },
                onDiseaseClick = { selectedDiseaseId = it }
            )
        }

        else -> {
            CompositionLocalProvider(
                LocalLayoutDirection provides LayoutDirection.Rtl
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = background
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Text(
                            "🍅 TOMATO DOCTOR",
                            fontSize = 27.sp,
                            fontWeight = FontWeight.Bold,
                            color = green
                        )

                        Text(
                            "نظام الكشف عن أمراض الطماطم",
                            fontSize = 14.sp,
                            color = Color.DarkGray
                        )

                        Spacer(Modifier.height(25.dp))

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            ),
                            elevation = CardDefaults.cardElevation(5.dp)
                        ) {
                            Column(
                                Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {

                                Text(
                                    "كشف الأمراض",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = green
                                )

                                Spacer(Modifier.height(15.dp))

                                Text("📷", fontSize = 65.sp)

                                Text(
                                    "حلّل ثمار الطماطم",
                                    fontSize = 16.sp
                                )

                                Spacer(Modifier.height(20.dp))

                                Button(
                                    onClick = {
                                        val granted =
                                            ContextCompat.checkSelfPermission(
                                                context,
                                                Manifest.permission.CAMERA
                                            ) == PackageManager.PERMISSION_GRANTED

                                        if (granted) {
                                            showCamera = true
                                        } else {
                                            permissionLauncher.launch(
                                                Manifest.permission.CAMERA
                                            )
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = green
                                    )
                                ) {
                                    Text("تشغيل الكاميرا")
                                }

                                Spacer(Modifier.height(10.dp))

                                OutlinedButton(
                                    onClick = {
                                        imagePickerLauncher.launch(
                                            PickVisualMediaRequest(
                                                ActivityResultContracts.PickVisualMedia.ImageOnly
                                            )
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("اختيار صورة من المعرض")
                                }

                                Spacer(Modifier.height(10.dp))

                                Button(
                                    onClick = {
                                        showHistory = true
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = green
                                    )
                                ) {
                                    Text("📋 الفحوصات المحفوظة")
                                }
                            }
                        }

                        Spacer(Modifier.height(25.dp))

                        Text(
                            "الأمراض المدعومة (اضغط للتفاصيل)",
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold,
                            color = green
                        )

                        Spacer(Modifier.height(12.dp))

                        diseaseInfoList.forEachIndexed { index, info ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clickable {
                                        selectedDiseaseId = info.classId
                                    },
                                colors = CardDefaults.cardColors(
                                    containerColor = Color.White
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(15.dp),
                                    horizontalArrangement =
                                        Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        "${index + 1}. ${info.nameAr}",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        info.nameEn,
                                        fontSize = 13.sp,
                                        color = Color.Gray
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(20.dp))

                        Text(
                            "مدعوم بنموذج YOLO للكشف عن أمراض الطماطم",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }
            }
        }
    }

    selectedDiseaseId?.let { id ->
        Dialog(
            onDismissRequest = { selectedDiseaseId = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(modifier = Modifier.fillMaxSize()) {
                DiseaseDetailScreen(
                    classId = id,
                    onBack = { selectedDiseaseId = null }
                )
            }
        }
    }
}


@Composable
fun CameraScreen(onBack: () -> Unit, onDiseaseClick: (Int) -> Unit) { val green =
    Color(0xFF174D35)
    val context = LocalContext.current

    val historyStorage = remember(context) {
        ScanHistoryStorage(context)
    }

    var detections by remember {
        mutableStateOf<List<TomatoDetection>>(emptyList())
    }

    val healthyCount = detections.count { it.classId == 5 }
    val sickCount = detections.count { it.classId != 5 }
    val totalCount = detections.size

    var saved by remember { mutableStateOf(false) }

    LaunchedEffect(totalCount) {
        if (totalCount == 0) saved = false
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        Text(
            "🍅 طبيب الطماطم - الفحص المباشر",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .fillMaxWidth()
                .background(green)
                .padding(16.dp)
        )

        CameraPreviewWithDetection(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            onDetections = { detections = it }
        )

        Text(
            "📊 إحصائيات الفحص المباشر",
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

        detections.take(2).forEach { detection ->
            val name = when (detection.classId) {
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

            val advice = when (detection.classId) {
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

            Text(
                "الحالة: $name  ⓘ التفاصيل",
                color = if (detection.classId == 5)
                    Color(0xFF00C853)
                else
                    Color(0xFFFF5252),
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clickable { onDiseaseClick(detection.classId) }
                    .padding(horizontal = 12.dp)
            )

            Text(
                "نسبة الثقة: ${(detection.confidence * 100).toInt()}%",
                color = Color.White,
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            Text(
                "الإرشادات: $advice",
                color = Color.White,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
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

                val scan = ScanHistory(
                    date = date,
                    time = time,
                    healthyCount = healthyCount,
                    sickCount = sickCount,
                    totalCount = totalCount,
                    diseases = diseaseCounts(detections)
                )

                historyStorage.saveScan(scan)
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
            colors = ButtonDefaults.buttonColors(
                containerColor = green
            )
        ) {
            Text(if (saved) "✅ تم الحفظ" else "💾 حفظ الفحص")
        }

        Button(
            onClick = onBack,
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = green
            )
        ) {
            Text("رجوع")
        }
    }

}


@Composable
fun CameraPreviewWithDetection(
    modifier: Modifier = Modifier,
    onDetections: (List<TomatoDetection>) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = context as LifecycleOwner
    val mainHandler = remember { Handler(Looper.getMainLooper()) }

    var detections by remember { mutableStateOf<List<TomatoDetection>>(emptyList()) }
    var frameWidth by remember { mutableIntStateOf(0) }
    var frameHeight by remember { mutableIntStateOf(0) }

    val detector = remember {
        try {
            TomatoYoloDetector(context)
        } catch (e: Exception) {
            Toast.makeText(
                context,
                "Model loading error: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
            null
        }
    }

    val analysisExecutor: ExecutorService = remember {
        Executors.newSingleThreadExecutor()
    }

    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    var cameraProvider by remember {
        mutableStateOf<ProcessCameraProvider?>(null)
    }

    var imageAnalysis by remember {
        mutableStateOf<ImageAnalysis?>(null)
    }

    LaunchedEffect(previewView, detector) {
        if (detector == null) return@LaunchedEffect

        val future = ProcessCameraProvider.getInstance(context)

        future.addListener({
            try {
                val provider = future.get()
                cameraProvider = provider

                val preview = Preview.Builder()
                    .build()
                    .also {
                        it.surfaceProvider = previewView.surfaceProvider
                    }

                val analysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(
                        ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST
                    )
                    .setOutputImageFormat(
                        ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888
                    )
                    .build()

                imageAnalysis = analysis

                analysis.setAnalyzer(
                    analysisExecutor,
                    TomatoImageAnalyzer(detector) { results, width, height ->
                        mainHandler.post {
                            detections = results
                            frameWidth = width
                            frameHeight = height
                            onDetections(results)
                        }
                    }
                )

                provider.unbindAll()
                provider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    analysis
                )
            } catch (e: Exception) {
                Toast.makeText(
                    context,
                    "Camera/AI error: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }, ContextCompat.getMainExecutor(context))
    }

    DisposableEffect(Unit) {
        onDispose {
            imageAnalysis?.clearAnalyzer()
            cameraProvider?.unbindAll()
            analysisExecutor.shutdown()
            analysisExecutor.awaitTermination(500, TimeUnit.MILLISECONDS)
            detector?.close()
        }
    }

    Box(modifier = modifier) {
        AndroidView(
            factory = { previewView },
            modifier = Modifier.fillMaxSize()
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            if (frameWidth > 0 && frameHeight > 0) {
                // Match PreviewView's FILL_CENTER center-crop behavior.
                val scale = max(
                    size.width / frameWidth.toFloat(),
                    size.height / frameHeight.toFloat()
                )
                val offsetX =
                    (size.width - frameWidth * scale) / 2f
                val offsetY =
                    (size.height - frameHeight * scale) / 2f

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
                        topLeft = Offset(x = left, y = top),
                        size = ComposeSize(
                            width = right - left,
                            height = bottom - top
                        ),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f)
                    )

                    drawContext.canvas.nativeCanvas.drawText(
                        "${detection.className} ${(detection.confidence * 100).toInt()}%",
                        left.coerceAtLeast(4f),
                        (top - 10f).coerceAtLeast(38f),
                        textPaint
                    )
                }
            }
        }
    }
}

private class TomatoImageAnalyzer(
    private val detector: TomatoYoloDetector,
    private val onResults: (List<TomatoDetection>, Int, Int) -> Unit
) : ImageAnalysis.Analyzer {

    override fun analyze(image: ImageProxy) {
        try {
            val bitmap = image.toBitmap()
            val rotation = image.imageInfo.rotationDegrees

            val uprightBitmap = if (rotation != 0) {
                val matrix = Matrix().apply {
                    postRotate(rotation.toFloat())
                }
                Bitmap.createBitmap(
                    bitmap,
                    0,
                    0,
                    bitmap.width,
                    bitmap.height,
                    matrix,
                    true
                ).also {
                    if (it !== bitmap) bitmap.recycle()
                }
            } else {
                bitmap
            }

            try {
                val results = detector.detect(uprightBitmap)
                onResults(
                    results,
                    uprightBitmap.width,
                    uprightBitmap.height
                )
            } finally {
                uprightBitmap.recycle()
            }
        } catch (e: Exception) {
            // Keep the camera stream alive if one frame cannot be processed.
        } finally {
            image.close()
        }
    }
}
