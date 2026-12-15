package darmayanti.aninda.uaskb

import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.net.UnknownHostException

class ChatActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_LABEL = "label"
        const val EXTRA_CONF = "confidence"
    }

    private lateinit var layoutMessages: LinearLayout
    private lateinit var scrollChat: ScrollView
    private lateinit var inputMessage: EditText
    private lateinit var buttonSend: Button
    private val history = mutableListOf<Pair<String, String>>()
    private var busy = false
    private lateinit var systemPrompt: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)

        // Beri ruang untuk status bar dan keyboard
        val root = findViewById<View>(R.id.chatRoot)
        ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        layoutMessages = findViewById(R.id.layoutMessages)
        scrollChat = findViewById(R.id.scrollChat)
        inputMessage = findViewById(R.id.inputMessage)
        buttonSend = findViewById(R.id.buttonSend)

        val label = intent.getStringExtra(EXTRA_LABEL)
        val confidence = intent.getFloatExtra(EXTRA_CONF, 0f)
        val guide = label?.let { GuideData.get(it) }

        val contextText: String
        val suggestions: List<String>
        if (guide != null) {
            contextText = "Membahas: ${guide.title} (${"%.1f".format(confidence * 100)}%)"
            systemPrompt = "Kamu adalah asisten pengelolaan sampah di aplikasi ReSort. " +
                    "Pengguna baru memindai sampah dengan kamera. Hasil klasifikasi CNN: " +
                    "${guide.title} (${guide.type}), confidence ${"%.1f".format(confidence * 100)}%. " +
                    "Jawab dalam bahasa Indonesia, singkat (sekitar 100 kata), praktis, dan " +
                    "tanpa format markdown. Hanya bahas sampah, daur ulang, dan pengelolaannya; " +
                    "jika pertanyaan di luar topik, arahkan kembali dengan sopan. Hasil CNN bisa " +
                    "keliru, jadi jika pengguna menyebut benda lain, ikuti penjelasan pengguna. " +
                    "Jika tidak yakin soal aturan di daerah tertentu, sarankan menghubungi dinas " +
                    "lingkungan hidup atau bank sampah setempat."
            suggestions = listOf(
                "Bagaimana cara mendaur ulangnya?",
                "Bisa dijadikan kerajinan apa?",
                "Dibuang ke mana yang benar?",
                "Apa yang tidak boleh dilakukan?"
            )
            addBubble("Hai! Kamu baru memindai ${guide.title}. Mau tanya apa tentang sampah ini?", false)
        } else {
            contextText = "Pertanyaan umum seputar sampah"
            systemPrompt = "Kamu adalah asisten pengelolaan sampah di aplikasi ReSort. " +
                    "Jawab dalam bahasa Indonesia, singkat, praktis, tanpa format markdown. " +
                    "Hanya bahas sampah, daur ulang, dan pengelolaannya."
            suggestions = listOf(
                "Bagaimana cara memilah sampah di rumah?",
                "Apa itu sampah B3?"
            )
            addBubble("Hai! Tanyakan apa saja seputar pemilahan dan pengelolaan sampah.", false)
        }
        findViewById<TextView>(R.id.textContext).text = contextText

        val layoutSuggest = findViewById<LinearLayout>(R.id.layoutSuggest)
        suggestions.forEach { s ->
            val chip = TextView(this).apply {
                text = s
                textSize = 13f
                setTextColor(Color.parseColor("#1B5E20"))
                setBackgroundResource(R.drawable.bg_card_green)
                setPadding(dp(12), dp(8), dp(12), dp(8))
                setOnClickListener { send(s) }
            }
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { marginEnd = dp(8) }
            layoutSuggest.addView(chip, lp)
        }

        buttonSend.setOnClickListener { send(inputMessage.text.toString()) }
    }

    private fun send(text: String) {
        val question = text.trim()
        if (question.isEmpty() || busy) return
        inputMessage.setText("")

        addBubble(question, true)
        history.add("user" to question)
        val pending = addBubble("Sedang berpikir...", false)

        busy = true
        buttonSend.isEnabled = false

        Thread {
            val result = runCatching { GeminiClient.ask(history, systemPrompt) }
            runOnUiThread {
                busy = false
                buttonSend.isEnabled = true
                result.onSuccess { answer ->
                    pending.text = clean(answer)
                    history.add("model" to answer)
                }.onFailure { e ->
                    pending.text = when (e) {
                        is UnknownHostException -> "Tidak ada koneksi internet. Fitur ini butuh internet."
                        else -> "Gagal: ${e.message}"
                    }
                    history.removeAt(history.lastIndex)
                }
                scrollChat.post { scrollChat.fullScroll(View.FOCUS_DOWN) }
            }
        }.start()
    }

    // Hapus sisa format markdown supaya teks rapi di TextView
    private fun clean(s: String): String =
        s.replace("**", "").replace("__", "")
            .lines().joinToString("\n") { line ->
                if (line.trimStart().startsWith("* ")) "• " + line.trimStart().removePrefix("* ") else line
            }

    private fun addBubble(text: String, isUser: Boolean): TextView {
        val tv = TextView(this).apply {
            this.text = text
            textSize = 15f
            setPadding(dp(14), dp(10), dp(14), dp(10))
            setTextColor(if (isUser) Color.WHITE else Color.parseColor("#1B1B1B"))
            setBackgroundResource(if (isUser) R.drawable.bg_bubble_user else R.drawable.bg_bubble_ai)
            maxWidth = (resources.displayMetrics.widthPixels * 0.8f).toInt()
        }
        val lp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = dp(8)
            gravity = if (isUser) Gravity.END else Gravity.START
        }
        layoutMessages.addView(tv, lp)
        scrollChat.post { scrollChat.fullScroll(View.FOCUS_DOWN) }
        return tv
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}