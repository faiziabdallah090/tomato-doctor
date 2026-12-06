package com.tomatoai.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import java.nio.FloatBuffer
import kotlin.math.max
import kotlin.math.min

data class TomatoDetection(
    val classId: Int,
    val className: String,
    val confidence: Float,
    val box: RectF
)

class TomatoYoloDetector(context: Context) {

    companion object {
        private const val INPUT_SIZE = 640
        private const val CONFIDENCE_THRESHOLD = 0.25f
        private const val IOU_THRESHOLD = 0.45f

        val CLASS_NAMES = listOf(
            "Anthracnose",
            "Blossom End Rot",
            "Cracking",
            "Early Blight",
            "Fruitworm",
            "Healthy",
            "Late Blight",
            "Mold"
        )
    }

    private val environment = OrtEnvironment.getEnvironment()
    private val session: OrtSession
    private val inputName: String

    init {
        val modelBytes = context.assets.open("best.onnx").use {
            it.readBytes()
        }

        session = environment.createSession(
            modelBytes,
            OrtSession.SessionOptions()
        )

        inputName = session.inputNames.iterator().next()
    }

    fun detect(bitmap: Bitmap): List<TomatoDetection> {
        val originalWidth = bitmap.width.toFloat()
        val originalHeight = bitmap.height.toFloat()

        val scale = min(
            INPUT_SIZE / originalWidth,
            INPUT_SIZE / originalHeight
        )

        val resizedWidth = (originalWidth * scale).toInt()
        val resizedHeight = (originalHeight * scale).toInt()

        val padX = (INPUT_SIZE - resizedWidth) / 2
        val padY = (INPUT_SIZE - resizedHeight) / 2

        val resizedBitmap = Bitmap.createBitmap(
            INPUT_SIZE,
            INPUT_SIZE,
            Bitmap.Config.ARGB_8888
        )

        val canvas = Canvas(resizedBitmap)
        canvas.drawColor(Color.rgb(114, 114, 114))

        val paint = Paint(Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(
            bitmap,
            null,
            RectF(
                padX.toFloat(),
                padY.toFloat(),
                (padX + resizedWidth).toFloat(),
                (padY + resizedHeight).toFloat()
            ),
            paint
        )

        val input = FloatArray(3 * INPUT_SIZE * INPUT_SIZE)
        val pixels = IntArray(INPUT_SIZE * INPUT_SIZE)

        resizedBitmap.getPixels(
            pixels, 0, INPUT_SIZE,
            0, 0, INPUT_SIZE, INPUT_SIZE
        )

        val planeSize = INPUT_SIZE * INPUT_SIZE

        for (i in pixels.indices) {
            val pixel = pixels[i]
            input[i] = Color.red(pixel) / 255f
            input[planeSize + i] = Color.green(pixel) / 255f
            input[2 * planeSize + i] = Color.blue(pixel) / 255f
        }

        resizedBitmap.recycle()

        val inputTensor = OnnxTensor.createTensor(
            environment,
            FloatBuffer.wrap(input),
            longArrayOf(1, 3, 640, 640)
        )

        val results = try {
            session.run(mapOf(inputName to inputTensor))
        } finally {
            inputTensor.close()
        }

        try {
            @Suppress("UNCHECKED_CAST")
            val output = results[0].value as Array<Array<FloatArray>>
            val predictions = output[0]
            val detections = mutableListOf<TomatoDetection>()

            for (i in predictions[0].indices) {
                var bestClass = -1
                var bestScore = 0f

                for (c in CLASS_NAMES.indices) {
                    val score = predictions[4 + c][i]
                    if (score > bestScore) {
                        bestScore = score
                        bestClass = c
                    }
                }

                if (bestScore < CONFIDENCE_THRESHOLD) continue

                val centerX = predictions[0][i]
                val centerY = predictions[1][i]
                val width = predictions[2][i]
                val height = predictions[3][i]

                val left = (
                        (centerX - width / 2f - padX) / scale
                        ).coerceIn(0f, originalWidth)

                val top = (
                        (centerY - height / 2f - padY) / scale
                        ).coerceIn(0f, originalHeight)

                val right = (
                        (centerX + width / 2f - padX) / scale
                        ).coerceIn(0f, originalWidth)

                val bottom = (
                        (centerY + height / 2f - padY) / scale
                        ).coerceIn(0f, originalHeight)

                if (right <= left || bottom <= top) continue

                detections.add(
                    TomatoDetection(
                        bestClass,
                        CLASS_NAMES[bestClass],
                        bestScore,
                        RectF(left, top, right, bottom)
                    )
                )
            }

            return applyNms(detections)
        } finally {
            results.close()
        }
    }

    private fun applyNms(
        detections: List<TomatoDetection>
    ): List<TomatoDetection> {
        val sorted = detections.sortedByDescending { it.confidence }
        val selected = mutableListOf<TomatoDetection>()

        for (candidate in sorted) {
            val overlaps = selected.any { existing ->
                existing.classId == candidate.classId &&
                        calculateIou(existing.box, candidate.box) > IOU_THRESHOLD
            }

            if (!overlaps) selected.add(candidate)
        }

        return selected
    }

    private fun calculateIou(a: RectF, b: RectF): Float {
        val left = max(a.left, b.left)
        val top = max(a.top, b.top)
        val right = min(a.right, b.right)
        val bottom = min(a.bottom, b.bottom)

        val intersection =
            max(0f, right - left) * max(0f, bottom - top)

        val areaA = a.width() * a.height()
        val areaB = b.width() * b.height()
        val union = areaA + areaB - intersection

        return if (union > 0f) intersection / union else 0f
    }

    fun close() {
        session.close()
    }
}
