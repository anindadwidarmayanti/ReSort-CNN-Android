package darmayanti.aninda.uaskb

import android.content.Context
import android.graphics.Bitmap
import org.tensorflow.lite.Interpreter
import java.nio.ByteBuffer
import java.nio.ByteOrder

class WasteClassifier(context: Context) {

    private val interpreter: Interpreter
    val labels: List<String>

    init {
        val bytes = context.assets.open("resort_model.tflite").readBytes()
        val buffer = ByteBuffer.allocateDirect(bytes.size).order(ByteOrder.nativeOrder())
        buffer.put(bytes)
        buffer.rewind()
        interpreter = Interpreter(buffer, Interpreter.Options().setNumThreads(4))

        labels = context.assets.open("labels.txt").bufferedReader()
            .readLines().map { it.trim() }.filter { it.isNotEmpty() }
    }

    // Mengembalikan pasangan (label, confidence 0..1)
    fun classify(source: Bitmap): Pair<String, Float> {
        val size = 224
        val argb = source.copy(Bitmap.Config.ARGB_8888, false)
        val resized = Bitmap.createScaledBitmap(argb, size, size, true)

        // Normalisasi sudah ada di dalam model, jadi kirim piksel 0..255 apa adanya
        val input = ByteBuffer.allocateDirect(4 * size * size * 3).order(ByteOrder.nativeOrder())
        val pixels = IntArray(size * size)
        resized.getPixels(pixels, 0, size, 0, 0, size, size)
        for (p in pixels) {
            input.putFloat(((p shr 16) and 0xFF).toFloat()) // R
            input.putFloat(((p shr 8) and 0xFF).toFloat())  // G
            input.putFloat((p and 0xFF).toFloat())          // B
        }
        input.rewind()

        val output = Array(1) { FloatArray(labels.size) }
        interpreter.run(input, output)

        val scores = output[0]
        val best = scores.indices.maxByOrNull { scores[it] } ?: 0
        return labels[best] to scores[best]
    }
}