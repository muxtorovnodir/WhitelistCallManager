package com.example.whitelistcallmanager

import android.Manifest
import android.app.Activity
import android.app.TimePickerDialog
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.provider.ContactsContract
import android.database.Cursor
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val navy = Color.rgb(16, 28, 49)
    private val navy2 = Color.rgb(28, 47, 74)
    private val teal = Color.rgb(31, 178, 132)
    private val pale = Color.rgb(239, 245, 249)
    private val ink = Color.rgb(28, 40, 56)
    private val muted = Color.rgb(105, 120, 138)
    private val red = Color.rgb(210, 76, 76)

    private lateinit var statusTitle: TextView
    private lateinit var statusDetails: TextView
    private lateinit var countText: TextView
    private lateinit var listContainer: LinearLayout
    private lateinit var numberInput: EditText
    private lateinit var filterButton: Button
    private lateinit var roleButton: Button
    private lateinit var contactsButton: Button
    private lateinit var scheduleCheck: CheckBox
    private lateinit var scheduleText: TextView
    private lateinit var startTimeButton: Button
    private lateinit var endTimeButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
        requestContactsPermissionIfNeeded()
    }

    override fun onResume() {
        super.onResume()
        if (::listContainer.isInitialized) refreshScreen()
    }

    private fun buildScreen() {
        val scroll = ScrollView(this).apply { setBackgroundColor(pale) }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(22), dp(18), dp(28))
        }
        scroll.addView(root)
        setContentView(scroll)


        val statusCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(navy2, 18)
            setPadding(dp(18), dp(16), dp(18), dp(16))
        }
        root.addView(statusCard, fullWidth().apply { topMargin = dp(14) })
        statusTitle = label("HIMOYA HOLATI", 13f, Color.rgb(170, 191, 214), true)
        statusCard.addView(statusTitle)
        statusDetails = label("", 15f, Color.WHITE, false).apply { setPadding(0, dp(8), 0, 0) }
        statusCard.addView(statusDetails)
        countText = label("", 13f, Color.rgb(170, 220, 205), true).apply { setPadding(0, dp(10), 0, 0) }
        statusCard.addView(countText)

        filterButton = actionButton("HIMOYANI YOQISH", teal)
        root.addView(filterButton, fullWidth().apply { topMargin = dp(12) })
        filterButton.setOnClickListener {
            val next = !PhoneRules.isEnabled(this)
            PhoneRules.setEnabled(this, next)
            refreshScreen()
        }

        val scheduleCard = card()
        root.addView(scheduleCard, fullWidth().apply { topMargin = dp(14) })
        scheduleCard.addView(label("AVTOMATIK JADVAL", 16f, ink, true))
        scheduleCard.addView(label("Himoya belgilangan vaqtda avtomatik yoqiladi va o‘chadi.", 13f, muted, false).apply { setPadding(0, dp(5), 0, dp(8)) })
        scheduleCheck = CheckBox(this).apply { text = "Jadvalni faollashtirish"; textSize = 14f; setTextColor(ink) }
        scheduleCard.addView(scheduleCheck)
        scheduleCheck.setOnCheckedChangeListener { _, checked ->
            PhoneRules.setScheduleEnabled(this, checked)
            if (checked) applyScheduleNow()
            refreshScreen()
        }
        scheduleText = label("", 13f, muted, false).apply { setPadding(0, dp(4), 0, dp(8)) }
        scheduleCard.addView(scheduleText)
        val timeRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        startTimeButton = secondaryButton("YOQISH: 22:00")
        endTimeButton = secondaryButton("O‘CHIRISH: 07:00")
        timeRow.addView(startTimeButton, LinearLayout.LayoutParams(0, dp(48), 1f).apply { marginEnd = dp(6) })
        timeRow.addView(endTimeButton, LinearLayout.LayoutParams(0, dp(48), 1f).apply { marginStart = dp(6) })
        scheduleCard.addView(timeRow, fullWidth())
        startTimeButton.setOnClickListener { showTimePicker(true) }
        endTimeButton.setOnClickListener { showTimePicker(false) }

        val accessCard = card()
        root.addView(accessCard, fullWidth().apply { topMargin = dp(14) })
        accessCard.addView(label("KERAKLI RUXSATLAR", 15f, ink, true))
        roleButton = secondaryButton("Asosiy qo‘ng‘iroq filtri sifatida tanlash")
        accessCard.addView(roleButton, fullWidth().apply { topMargin = dp(10) })
        roleButton.setOnClickListener { requestScreeningRole() }

        contactsButton = secondaryButton("Kontaktlarga ruxsat berish")
        accessCard.addView(contactsButton, fullWidth().apply { topMargin = dp(8) })
        contactsButton.setOnClickListener { requestContactsPermissionIfNeeded(force = true) }

        val listCard = card()
        root.addView(listCard, fullWidth().apply { topMargin = dp(14) })
        listCard.addView(label("WHITELIST", 17f, ink, true))
        listCard.addView(label("Faqat quyidagi raqamlar qo‘ng‘iroq qila oladi.", 13f, muted, false).apply {
            setPadding(0, dp(4), 0, dp(12))
        })

        numberInput = EditText(this).apply {
            hint = "+998 90 123 45 67"
            textSize = 16f
            setSingleLine(true)
            inputType = android.text.InputType.TYPE_CLASS_PHONE
            setPadding(dp(12), dp(11), dp(12), dp(11))
            background = rounded(Color.WHITE, 12, Color.rgb(218, 226, 234))
        }
        listCard.addView(numberInput, fullWidth())

        val addButton = actionButton("＋  RAQAM QO‘SHISH", navy)
        listCard.addView(addButton, fullWidth().apply { topMargin = dp(9) })
        addButton.setOnClickListener {
            if (PhoneRules.addNumber(this, numberInput.text.toString().trim())) {
                numberInput.text.clear()
                (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager)
                    .hideSoftInputFromWindow(numberInput.windowToken, 0)
                toast("Raqam whitelist'ga qo‘shildi")
                refreshScreen()
            } else {
                numberInput.error = "Raqamni to‘liq kiriting"
            }
        }

        val chooseContactButton = secondaryButton("KONTAKTLARDAN TANLASH")
        listCard.addView(chooseContactButton, fullWidth().apply { topMargin = dp(8) })
        chooseContactButton.setOnClickListener {
            if (checkSelfPermission(Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED) {
                val pick = Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI)
                startActivityForResult(pick, REQUEST_PICK_CONTACT)
            } else requestContactsPermissionIfNeeded(force = true)
        }

        listContainer = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        listCard.addView(listContainer, fullWidth().apply { topMargin = dp(12) })

        refreshScreen()
    }

    private fun refreshScreen() {
        val roleHeld = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            getSystemService(RoleManager::class.java).isRoleHeld(RoleManager.ROLE_CALL_SCREENING)
        } else false
        val contactsGranted = checkSelfPermission(Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED
        val enabled = PhoneRules.isEnabled(this)

        statusTitle.text = if (enabled) "●  HIMOYA YOQILGAN" else "○  HIMOYA O‘CHIRILGAN"
        statusTitle.setTextColor(if (enabled) Color.rgb(117, 226, 190) else Color.rgb(255, 196, 120))
        statusDetails.text = "Call Screening: ${if (roleHeld) "ruxsat berilgan" else "tanlanmagan"}\nKontaktlar: ${if (contactsGranted) "ruxsat berilgan" else "ruxsat berilmagan"}"
        countText.text = "WHITELIST RAQAMLARI: ${PhoneRules.getNumbers(this).size}"
        filterButton.text = if (enabled) "HIMOYANI O‘CHIRISH" else "HIMOYANI YOQISH"
        filterButton.background = rounded(if (enabled) red else teal, 14)
        roleButton.text = if (roleHeld) "Call Screening roli tanlangan ✓" else "Asosiy qo‘ng‘iroq filtri sifatida tanlash"
        contactsButton.text = if (contactsGranted) "Kontaktlarga ruxsat berilgan ✓" else "Kontaktlarga ruxsat berish"
        val scheduleOn = PhoneRules.isScheduleEnabled(this)
        scheduleCheck.isChecked = scheduleOn
        val st = PhoneRules.getScheduleStart(this)
        val en = PhoneRules.getScheduleEnd(this)
        startTimeButton.text = "YOQISH: %02d:%02d".format(st.first, st.second)
        endTimeButton.text = "O‘CHIRISH: %02d:%02d".format(en.first, en.second)
        scheduleText.text = if (scheduleOn) "Jadval faol. Belgilangan vaqtlarda himoya avtomatik boshqariladi." else "Jadval o‘chiq. Himoyani qo‘lda boshqarishingiz mumkin."
        startTimeButton.isEnabled = !scheduleOn
        endTimeButton.isEnabled = !scheduleOn

        listContainer.removeAllViews()
        val numbers = PhoneRules.getNumbers(this).sorted()
        if (numbers.isEmpty()) {
            listContainer.addView(label("Ro‘yxat hozircha bo‘sh. Himoya yoqilganida barcha raqamlar rad etiladi.", 13f, muted, false))
        }
        numbers.forEach { number ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                background = rounded(Color.WHITE, 12, Color.rgb(229, 235, 241))
                setPadding(dp(12), dp(8), dp(8), dp(8))
            }
            row.addView(label("+$number", 15f, ink, true), LinearLayout.LayoutParams(0, -2, 1f))
            val remove = Button(this).apply {
                text = "O‘CHIRISH"
                textSize = 11f
                setTextColor(red)
                isAllCaps = false
                background = rounded(Color.rgb(255, 239, 239), 9)
                setPadding(dp(8), 0, dp(8), 0)
                setOnClickListener {
                    PhoneRules.removeNumber(this@MainActivity, number)
                    refreshScreen()
                }
            }
            row.addView(remove, LinearLayout.LayoutParams(-2, dp(40)))
            listContainer.addView(row, fullWidth().apply { bottomMargin = dp(7) })
        }

        if (enabled && (!roleHeld || !contactsGranted)) {
            statusDetails.append("\n\nDIQQAT: To‘liq himoya uchun ikkala ruxsat ham kerak.")
        }
    }

    private fun showTimePicker(isStart: Boolean) {
        val value = if (isStart) PhoneRules.getScheduleStart(this) else PhoneRules.getScheduleEnd(this)
        TimePickerDialog(this, { _, hour, minute ->
            if (isStart) PhoneRules.setScheduleStart(this, hour, minute)
            else PhoneRules.setScheduleEnd(this, hour, minute)
            refreshScreen()
        }, value.first, value.second, true).show()
    }

    private fun applyScheduleNow() {
        val now = java.util.Calendar.getInstance()
        val current = now.get(java.util.Calendar.HOUR_OF_DAY) * 60 + now.get(java.util.Calendar.MINUTE)
        val st = PhoneRules.getScheduleStart(this).let { it.first * 60 + it.second }
        val en = PhoneRules.getScheduleEnd(this).let { it.first * 60 + it.second }
        val active = if (st == en) true else if (st < en) current >= st && current < en else current >= st || current < en
        PhoneRules.setEnabled(this, active)
    }

    @Deprecated("Deprecated API retained for Android compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_PICK_CONTACT && resultCode == RESULT_OK && data?.data != null) {
            var cursor: Cursor? = null
            try {
                cursor = contentResolver.query(data.data!!, arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER), null, null, null)
                if (cursor != null && cursor.moveToFirst()) {
                    val number = cursor.getString(0)
                    if (PhoneRules.addNumber(this, number)) toast("Kontakt whitelist'ga qo‘shildi") else toast("Kontakt raqami yaroqsiz")
                    refreshScreen()
                }
            } finally { cursor?.close() }
        }
        if (requestCode == REQUEST_SCREENING_ROLE) refreshScreen()
    }

    private fun requestContactsPermissionIfNeeded(force: Boolean = false) {
        if (checkSelfPermission(Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.READ_CONTACTS), REQUEST_CONTACTS_PERMISSION)
        } else if (force) {
            toast("Kontaktlarga ruxsat allaqachon berilgan")
        }
    }

    private fun requestScreeningRole() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            toast("Android 10 yoki undan yangi versiya kerak")
            return
        }
        val manager = getSystemService(RoleManager::class.java)
        if (!manager.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING)) {
            toast("Bu qurilmada Call Screening mavjud emas")
            return
        }
        if (manager.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)) {
            toast("Call Screening roli allaqachon tanlangan")
        } else {
            startActivityForResult(manager.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING), REQUEST_SCREENING_ROLE)
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_CONTACTS_PERMISSION) {
            refreshScreen()
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                toast("Kontaktlarga ruxsat berildi")
            } else {
                toast("Ruxsat berilmadi: saqlangan kontaktlar filtrdan chetda qolishi mumkin")
            }
        }
    }

    private fun card() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = rounded(Color.WHITE, 18, Color.rgb(229, 235, 241))
        setPadding(dp(16), dp(16), dp(16), dp(16))
    }

    private fun label(value: String, size: Float, color: Int, bold: Boolean) =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
        }

    private fun actionButton(value: String, color: Int) = Button(this).apply {
        text = value
        textSize = 14f
        isAllCaps = false
        setTextColor(Color.WHITE)
        typeface = Typeface.DEFAULT_BOLD
        background = rounded(color, 14)
        setPadding(dp(12), dp(7), dp(12), dp(7))
    }

    private fun secondaryButton(value: String) = Button(this).apply {
        text = value
        textSize = 13f
        isAllCaps = false
        setTextColor(navy)
        background = rounded(Color.rgb(235, 241, 247), 12)
        setPadding(dp(10), dp(5), dp(10), dp(5))
    }

    private fun rounded(color: Int, radius: Int, stroke: Int? = null) =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
            if (stroke != null) setStroke(dp(1), stroke)
        }

    private fun fullWidth() = LinearLayout.LayoutParams(-1, -2)
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_LONG).show()

    companion object {
        private const val REQUEST_SCREENING_ROLE = 501
        private const val REQUEST_CONTACTS_PERMISSION = 502
        private const val REQUEST_PICK_CONTACT = 503
    }
}
