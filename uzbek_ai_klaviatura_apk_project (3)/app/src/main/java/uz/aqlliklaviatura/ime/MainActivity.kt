package uz.aqlliklaviatura.ime

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var statusView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setBackgroundColor(Color.BLACK)
            setPadding(56, 96, 56, 56)
        }

        val title = TextView(this).apply {
            text = "Aqlli O‘zbekcha Klaviatura"
            textSize = 23f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        statusView = TextView(this).apply {
            textSize = 14f
            setTextColor(Color.parseColor("#93C5FD"))
            gravity = Gravity.CENTER
            setPadding(0, 20, 0, 40)
        }

        val enableBtn = Button(this).apply {
            text = "1. Klaviaturani yoqish"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
            }
        }

        val pickBtn = Button(this).apply {
            text = "2. Asosiy klaviatura qilib tanlash"
            setOnClickListener {
                val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
                imm.showInputMethodPicker()
            }
        }

        val testLabel = TextView(this).apply {
            text = "Sinov maydoni:"
            textSize = 13f
            setTextColor(Color.parseColor("#9CA3AF"))
            setPadding(0, 56, 0, 12)
        }

        val testField = EditText(this).apply {
            hint = "Shu yerda yozib sinab ko‘ring..."
            setHintTextColor(Color.parseColor("#6B7280"))
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#111318"))
            setPadding(32, 28, 32, 28)
            gravity = Gravity.TOP or Gravity.START
            minLines = 3
        }

        root.addView(title)
        root.addView(statusView)
        root.addView(enableBtn)
        root.addView(pickBtn)
        root.addView(testLabel)
        root.addView(testField)
        setContentView(root)
    }

    override fun onResume() {
        super.onResume()
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        val enabled = imm.enabledInputMethodList.any { it.packageName == packageName }
        val defaultIme = Settings.Secure.getString(contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD) ?: ""
        val selected = defaultIme.startsWith(packageName)

        statusView.text = when {
            selected -> "Holati: Faol va asosiy klaviatura sifatida tanlangan ✓"
            enabled -> "Holati: Yoqilgan — endi 2-tugma orqali asosiy qilib tanlang"
            else -> "Holati: Hali yoqilmagan — 1-tugmani bosing"
        }
    }
}
