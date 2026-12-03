package com.example.whitelistcallmanager

import android.app.Activity
import android.app.role.RoleManager
import android.content.Intent
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var content: LinearLayout
    private lateinit var statusText: TextView
    private lateinit var listContainer: LinearLayout
    private lateinit var numberInput: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
    }

    override fun onResume() {
        super.onResume()
        if (::content.isInitialized) refreshScreen()
    }

    private fun buildScreen() {
        val outer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(22), dp(20), dp(20))
        }

        val scroll = ScrollView(this)
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 0, 0, dp(12))
        }
        scroll.addView(content)
        outer.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val title = TextView(this).apply {
            text = "Whitelist Call Manager"
            textSize = 24f
            typeface = Typeface.DEFAULT_BOLD
        }
        content.addView(title)

        val subtitle = TextView(this).apply {
            text = "Faqat siz ruxsat bergan telefon raqamlari qo‘ng‘iroq qila oladi."
            textSize = 15f
            setPadding(0, dp(8), 0, dp(18))
        }
        content.addView(subtitle)

        statusText = TextView(this).apply {
            textSize = 16f
            setPadding(dp(12), dp(12), dp(12), dp(12))
        }
        content.addView(statusText)

        val roleButton = Button(this).apply {
            text = "Asosiy Call Screening ilovasi sifatida tanlash"
            setOnClickListener { requestScreeningRole() }
        }
        content.addView(roleButton, matchWrap())

        val toggleButton = Button(this).apply {
            text = "Filtrlashni yoqish / o‘chirish"
            setOnClickListener {
                PhoneRules.setEnabled(this@MainActivity, !PhoneRules.isEnabled(this@MainActivity))
                refreshScreen()
            }
        }
        content.addView(toggleButton, matchWrap())

        val section = TextView(this).apply {
            text = "Ruxsat berilgan raqamlar"
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dp(22), 0, dp(8))
        }
        content.addView(section)

        numberInput = EditText(this).apply {
            hint = "+998901234567"
            textSize = 16f
            inputType = android.text.InputType.TYPE_CLASS_PHONE
            setSingleLine(true)
        }
        content.addView(numberInput, matchWrap())

        val addButton = Button(this).apply {
            text = "Raqamni qo‘shish"
            setOnClickListener {
                val raw = numberInput.text.toString().trim()
                if (PhoneRules.addNumber(this@MainActivity, raw)) {
                    numberInput.text.clear()
                    Toast.makeText(this@MainActivity, "Raqam qo‘shildi", Toast.LENGTH_SHORT).show()
                    refreshScreen()
                } else {
                    numberInput.error = "To‘liq telefon raqamini kiriting"
                }
            }
        }
        content.addView(addButton, matchWrap())

        val hint = TextView(this).apply {
            text = "Maslahat: raqamlarni xalqaro formatda, masalan +998901234567 ko‘rinishida kiriting."
            textSize = 13f
            setPadding(0, dp(6), 0, dp(12))
        }
        content.addView(hint)

        listContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        content.addView(listContainer)

        val warning = TextView(this).apply {
            text = "Eslatma: ruxsat berilmagan qo‘ng‘iroqlar avtomatik rad etiladi. Qo‘ng‘iroq qiluvchiga aynan «telefon o‘chiq» degan xabar eshittirish Android ilovasi tomonidan boshqarilmaydi; bu mobil operatorga bog‘liq. Favqulodda va muhim raqamlarni ro‘yxatga qo‘shing."
            textSize = 13f
            setPadding(0, dp(20), 0, dp(8))
        }
        content.addView(warning)

        setContentView(outer)
        refreshScreen()
    }

    private fun refreshScreen() {
        val roleHeld = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            getSystemService(RoleManager::class.java).isRoleHeld(RoleManager.ROLE_CALL_SCREENING)
        } else false
        val enabled = PhoneRules.isEnabled(this)
        statusText.text = buildString {
            append(if (enabled) "Filtrlash: YOQILGAN" else "Filtrlash: O‘CHIRILGAN")
            append("\n")
            append(if (roleHeld) "Call Screening ruxsati: berilgan" else "Call Screening ruxsati: hali berilmagan")
            append("\n")
            append("Ruxsat etilgan raqamlar: ${PhoneRules.getNumbers(this@MainActivity).size}")
        }

        listContainer.removeAllViews()
        val numbers = PhoneRules.getNumbers(this).sorted()
        if (numbers.isEmpty()) {
            listContainer.addView(TextView(this).apply {
                text = "Hozircha raqam qo‘shilmagan. Ro‘yxat bo‘sh bo‘lsa, barcha kiruvchi qo‘ng‘iroqlar rad etiladi."
                textSize = 14f
                setPadding(0, dp(8), 0, dp(8))
            })
        }
        numbers.forEach { number ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, dp(4), 0, dp(4))
            }
            val label = TextView(this).apply {
                text = "+$number"
                textSize = 16f
            }
            row.addView(label, LinearLayout.LayoutParams(0, -2, 1f))
            val remove = Button(this).apply {
                text = "O‘chirish"
                setOnClickListener {
                    PhoneRules.removeNumber(this@MainActivity, number)
                    refreshScreen()
                }
            }
            row.addView(remove)
            listContainer.addView(row)
        }
    }

    private fun requestScreeningRole() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            Toast.makeText(this, "Android 10 yoki undan yangi versiya talab qilinadi", Toast.LENGTH_LONG).show()
            return
        }
        val roleManager = getSystemService(RoleManager::class.java)
        if (roleManager.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING)) {
            if (roleManager.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)) {
                Toast.makeText(this, "Ilova allaqachon tanlangan", Toast.LENGTH_SHORT).show()
            } else {
                startActivityForResult(
                    roleManager.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING),
                    REQUEST_SCREENING_ROLE
                )
            }
        } else {
            Toast.makeText(this, "Bu qurilmada Call Screening mavjud emas", Toast.LENGTH_LONG).show()
        }
    }

    @Deprecated("Deprecated by Android, retained for broad device compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_SCREENING_ROLE) refreshScreen()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
    private fun matchWrap() = LinearLayout.LayoutParams(-1, -2).apply {
        bottomMargin = dp(6)
    }

    companion object {
        private const val REQUEST_SCREENING_ROLE = 501
    }
}
