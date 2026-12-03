package com.example.whitelistcallmanager

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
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
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.HorizontalScrollView
import android.widget.TextView
import android.widget.Toast
import java.util.concurrent.Executors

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
    private val selectedForRemoval = mutableSetOf<String>()
    private lateinit var bulkRemoveButton: Button
    private lateinit var numberInput: EditText
    private lateinit var filterButton: Button
    private lateinit var roleButton: Button
    private lateinit var contactsButton: Button
    private lateinit var scheduleCheck: CheckBox
    private lateinit var scheduleText: TextView
    private lateinit var startTimeButton: Button
    private lateinit var endTimeButton: Button
    private lateinit var searchInput: EditText
    private lateinit var letterContainer: LinearLayout
    private var selectedLetter: String? = null
    private val contactExecutor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())
    private var contactSearchTask: Runnable? = null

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
            setPadding(dp(10), dp(5), dp(10), dp(10))
        }
        scroll.addView(root)
        setContentView(scroll)


        val statusCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(navy2, 18)
            setPadding(dp(11), dp(6), dp(11), dp(6))
        }
        root.addView(statusCard, fullWidth().apply { topMargin = dp(2) })
        statusTitle = label("●  HIMOYA HOLATI", 11f, Color.rgb(117, 226, 190), true)
        statusCard.addView(statusTitle)
        statusDetails = label("", 11f, Color.WHITE, false).apply { setPadding(0, dp(3), 0, 0) }
        statusCard.addView(statusDetails)
        countText = label("", 11f, Color.rgb(170, 220, 205), true).apply { setPadding(0, dp(4), 0, 0) }
        statusCard.addView(countText)

        filterButton = actionButton("HIMOYANI YOQISH", teal)
        root.addView(filterButton, fullWidth().apply { topMargin = dp(7) })
        filterButton.layoutParams = fullWidth().apply { height = dp(38); topMargin = dp(5) }
        filterButton.setOnClickListener {
            val next = !PhoneRules.isEnabled(this)
            PhoneRules.setEnabled(this, next)
            refreshScreen()
        }

        val scheduleCard = card()
        scheduleCard.background = rounded(Color.rgb(235, 249, 246), 16, Color.rgb(205, 235, 225))
        root.addView(scheduleCard, fullWidth().apply { topMargin = dp(5) })
        val scheduleHeader = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        scheduleHeader.addView(label("AVTOMATIK JADVAL", 13f, Color.rgb(20, 111, 126), true), LinearLayout.LayoutParams(0, -2, 1f))
        scheduleCheck = CheckBox(this).apply { text = "Faol"; textSize = 11f; setTextColor(ink); setPadding(0, 0, 0, 0) }
        scheduleHeader.addView(scheduleCheck)
        scheduleCard.addView(scheduleHeader)
        scheduleCheck.setOnCheckedChangeListener { _, checked ->
            PhoneRules.setScheduleEnabled(this, checked)
            if (checked) applyScheduleNow()
            refreshScreen()
        }
        scheduleText = label("", 1f, muted, false).apply { visibility = android.view.View.GONE }
        scheduleCard.addView(scheduleText)
        val timeRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        startTimeButton = secondaryButton("YOQISH: 22:00").apply { background = rounded(Color.rgb(224, 245, 237), 11); setTextColor(Color.rgb(20, 119, 86)); textSize = 11f }
        endTimeButton = secondaryButton("O‘CHIRISH: 07:00").apply { background = rounded(Color.rgb(255, 237, 229), 11); setTextColor(Color.rgb(166, 82, 37)); textSize = 11f }
        timeRow.addView(startTimeButton, LinearLayout.LayoutParams(0, dp(32), 1f).apply { marginEnd = dp(4) })
        timeRow.addView(endTimeButton, LinearLayout.LayoutParams(0, dp(32), 1f).apply { marginStart = dp(4) })
        scheduleCard.addView(timeRow, fullWidth())
        startTimeButton.setOnClickListener { showTimePicker(true) }
        endTimeButton.setOnClickListener { showTimePicker(false) }

        val accessCard = card()
        root.addView(accessCard, fullWidth().apply { topMargin = dp(5) })
        accessCard.background = rounded(Color.rgb(247, 244, 255), 16, Color.rgb(229, 219, 245))
        accessCard.addView(label("KERAKLI RUXSATLAR", 12f, Color.rgb(130, 83, 20), true))
        val permissionRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        roleButton = secondaryButton("Qo‘ng‘iroq filtri").apply { background = rounded(Color.rgb(225, 238, 255), 10); setTextColor(Color.rgb(42, 86, 151)); textSize = 10f }
        permissionRow.addView(roleButton, LinearLayout.LayoutParams(0, dp(32), 1f).apply { marginEnd = dp(4); topMargin = dp(3) })
        roleButton.setOnClickListener { requestScreeningRole() }
        contactsButton = secondaryButton("Kontaktlar ruxsati").apply { background = rounded(Color.rgb(239, 228, 255), 10); setTextColor(Color.rgb(108, 72, 151)); textSize = 10f }
        permissionRow.addView(contactsButton, LinearLayout.LayoutParams(0, dp(32), 1f).apply { marginStart = dp(4); topMargin = dp(3) })
        contactsButton.setOnClickListener { requestContactsPermissionIfNeeded(force = true) }
        accessCard.addView(permissionRow, fullWidth())

        val listCard = card()
        root.addView(listCard, fullWidth().apply { topMargin = dp(5) })
        listCard.addView(label("WHITELIST", 17f, ink, true))
        listCard.addView(label("Faqat quyidagi raqamlar qo‘ng‘iroq qila oladi.", 12f, muted, false).apply {
            setPadding(0, dp(2), 0, dp(5))
        })

        numberInput = EditText(this).apply {
            hint = "+998 90 123 45 67"
            textSize = 16f
            setSingleLine(true)
            inputType = android.text.InputType.TYPE_CLASS_PHONE
            setPadding(dp(12), dp(11), dp(12), dp(11))
            background = rounded(Color.WHITE, 12, Color.rgb(218, 226, 234))
        }
        val manualRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        manualRow.addView(numberInput, LinearLayout.LayoutParams(0, dp(43), 1f).apply { marginEnd = dp(6) })
        val addButton = actionButton("＋  QO‘SHISH", navy).apply { textSize = 11f }
        manualRow.addView(addButton, LinearLayout.LayoutParams(dp(116), dp(43)))
        listCard.addView(manualRow)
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
        listCard.addView(chooseContactButton, fullWidth().apply { height = dp(39); topMargin = dp(5) })
        chooseContactButton.setOnClickListener {
            if (checkSelfPermission(Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED) {
                showMultiContactPicker()
            } else requestContactsPermissionIfNeeded(force = true)
        }

        searchInput = EditText(this).apply {
            hint = "Kontakt yoki raqamni qidirish..."
            textSize = 14f
            setSingleLine(true)
            inputType = android.text.InputType.TYPE_CLASS_TEXT
            setPadding(dp(10), dp(7), dp(10), dp(7))
            background = rounded(Color.rgb(235, 241, 247), 12)
            addTextChangedListener(object : android.text.TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { refreshListOnly() }
                override fun afterTextChanged(s: android.text.Editable?) {}
            })
        }
        listCard.addView(searchInput, fullWidth().apply { height = dp(40); topMargin = dp(5) })

        val lettersScroll = HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false }
        letterContainer = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        lettersScroll.addView(letterContainer)
        listCard.addView(lettersScroll, fullWidth().apply { height = dp(34); topMargin = dp(4) })
        buildLetterFilters()

        bulkRemoveButton = secondaryButton("BELGILANGANLARNI O‘CHIRISH")
        listCard.addView(bulkRemoveButton, fullWidth().apply { height = dp(36); topMargin = dp(4) })
        bulkRemoveButton.setOnClickListener {
            if (selectedForRemoval.isEmpty()) toast("Avval o‘chiriladigan raqamlarni belgilang")
            else {
                val count = selectedForRemoval.size
                PhoneRules.removeNumbers(this, selectedForRemoval.toSet())
                selectedForRemoval.clear()
                toast("$count ta raqam o‘chirildi")
                refreshScreen()
            }
        }

        val listScroll = ScrollView(this).apply {
            isFillViewport = true
            isNestedScrollingEnabled = true
            isSmoothScrollingEnabled = true
            overScrollMode = ScrollView.OVER_SCROLL_IF_CONTENT_SCROLLS
            // The whitelist is inside the main page ScrollView. Keep touch gestures
            // inside this list so the inner list can scroll independently.
            setOnTouchListener { view, event ->
                when (event.actionMasked) {
                    android.view.MotionEvent.ACTION_DOWN,
                    android.view.MotionEvent.ACTION_MOVE -> view.parent?.requestDisallowInterceptTouchEvent(true)
                    android.view.MotionEvent.ACTION_UP,
                    android.view.MotionEvent.ACTION_CANCEL -> view.parent?.requestDisallowInterceptTouchEvent(false)
                }
                false
            }
        }
        listContainer = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        listScroll.addView(listContainer)
        listCard.addView(listScroll, LinearLayout.LayoutParams(-1, dp(260)).apply { topMargin = dp(6) })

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
        roleButton.text = if (roleHeld) "Qo‘ng‘iroq filtri ✓" else "Qo‘ng‘iroq filtrini tanlash"
        contactsButton.text = if (contactsGranted) "Kontaktlar ✓" else "Kontaktlarga ruxsat"
        val scheduleOn = PhoneRules.isScheduleEnabled(this)
        scheduleCheck.isChecked = scheduleOn
        val st = PhoneRules.getScheduleStart(this)
        val en = PhoneRules.getScheduleEnd(this)
        startTimeButton.text = "YOQISH: %02d:%02d".format(st.first, st.second)
        endTimeButton.text = "O‘CHIRISH: %02d:%02d".format(en.first, en.second)
        scheduleText.text = if (scheduleOn) "Jadval faol" else "Jadval o‘chiq"
        startTimeButton.isEnabled = !scheduleOn
        endTimeButton.isEnabled = !scheduleOn

        refreshListOnly()

    }

    private fun buildLetterFilters() {
        val letters = listOf("Barchasi") + ('A'..'Z').map { it.toString() }
        letterContainer.removeAllViews()
        letters.forEach { letter ->
            val button = secondaryButton(letter).apply {
                textSize = 11f
                minWidth = dp(42)
                setPadding(dp(9), dp(3), dp(9), dp(3))
                background = rounded(if ((letter == "Barchasi" && selectedLetter == null) || letter == selectedLetter) teal else Color.rgb(235, 241, 247), 18)
                setTextColor(if ((letter == "Barchasi" && selectedLetter == null) || letter == selectedLetter) Color.WHITE else navy)
                setOnClickListener {
                    selectedLetter = if (letter == "Barchasi") null else letter
                    buildLetterFilters()
                    refreshListOnly()
                }
            }
            letterContainer.addView(button, LinearLayout.LayoutParams(-2, dp(38)).apply { marginEnd = dp(5) })
        }
    }

    private fun refreshListOnly() {
        if (!::listContainer.isInitialized) return
        listContainer.removeAllViews()
        val query = if (::searchInput.isInitialized) searchInput.text.toString().trim().lowercase() else ""
        val all = PhoneRules.getNumbers(this).sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { PhoneRules.getDisplayName(this, it) ?: it })
        val numbers = all.filter { number ->
            val name = PhoneRules.getDisplayName(this, number).orEmpty()
            val matchesQuery = query.isBlank() || name.lowercase().contains(query) || (query.filter(Char::isDigit).isNotBlank() && number.contains(query.filter(Char::isDigit)))
            val first = name.firstOrNull()?.uppercaseChar()?.toString()
            val matchesLetter = selectedLetter == null || first == selectedLetter
            matchesQuery && matchesLetter
        }
        bulkRemoveButton.isEnabled = selectedForRemoval.isNotEmpty()
        bulkRemoveButton.text = if (selectedForRemoval.isEmpty()) "BELGILANGANLARNI O‘CHIRISH" else "${selectedForRemoval.size} TA TANLANGANINI O‘CHIRISH"
        if (numbers.isEmpty()) {
            listContainer.addView(label(if (all.isEmpty()) "Ro‘yxat hozircha bo‘sh." else "Qidiruv bo‘yicha kontakt topilmadi.", 13f, muted, false))
        }
        numbers.forEach { number ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                background = rounded(Color.WHITE, 12, Color.rgb(229, 235, 241))
                setPadding(dp(7), dp(6), dp(8), dp(6))
            }
            val check = CheckBox(this).apply {
                isChecked = selectedForRemoval.contains(number)
                setOnCheckedChangeListener { _, checked ->
                    if (checked) selectedForRemoval.add(number) else selectedForRemoval.remove(number)
                    bulkRemoveButton.text = if (selectedForRemoval.isEmpty()) "BELGILANGANLARNI O‘CHIRISH" else "${selectedForRemoval.size} TA TANLANGANINI O‘CHIRISH"
                    bulkRemoveButton.isEnabled = selectedForRemoval.isNotEmpty()
                }
            }
            row.addView(check)
            val displayName = PhoneRules.getDisplayName(this, number)
            val title = if (displayName.isNullOrBlank()) "+$number" else displayName
            val detail = if (displayName.isNullOrBlank()) "" else "+$number"
            val textColumn = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            textColumn.addView(label(title, 14f, ink, true))
            if (detail.isNotBlank()) textColumn.addView(label(detail, 12f, muted, false))
            row.addView(textColumn, LinearLayout.LayoutParams(0, -2, 1f))
            val remove = Button(this).apply {
                text = "O‘CHIRISH"
                textSize = 10f
                setTextColor(red)
                isAllCaps = false
                background = rounded(Color.rgb(255, 239, 239), 9)
                setPadding(dp(6), 0, dp(6), 0)
                setOnClickListener {
                    selectedForRemoval.remove(number)
                    PhoneRules.removeNumber(this@MainActivity, number)
                    refreshListOnly()
                    countText.text = "WHITELIST RAQAMLARI: ${PhoneRules.getNumbers(this@MainActivity).size}"
                }
            }
            row.addView(remove, LinearLayout.LayoutParams(-2, dp(38)))
            listContainer.addView(row, fullWidth().apply { bottomMargin = dp(6) })
        }
    }

    private data class ContactPhone(val name: String, val number: String)

    private fun showMultiContactPicker() {
        val chosen = mutableSetOf<String>()
        val contacts = mutableListOf<ContactPhone>()
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(6), dp(14), dp(4))
        }
        val search = EditText(this).apply {
            hint = "Ism yoki telefon raqamini qidiring"
            textSize = 14f
            setSingleLine(true)
            setPadding(dp(12), dp(8), dp(12), dp(8))
            background = rounded(Color.rgb(235, 243, 248), 12)
        }
        panel.addView(search, fullWidth())
        val summary = label("Kontaktlar yuklanmoqda…", 11f, muted, false)
        panel.addView(summary.apply { setPadding(0, dp(6), 0, dp(6)) })
        val resultsScroll = ScrollView(this).apply { isFillViewport = true }
        val rows = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        resultsScroll.addView(rows)
        panel.addView(resultsScroll, LinearLayout.LayoutParams(-1, dp(390)))

        // Compact, clearly separated action buttons on one horizontal row.
        val actionRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, dp(2))
        }
        val addSelectedButton = Button(this).apply {
            text = "＋  Tanlanganlarni qo‘shish"
            textSize = 11f
            isAllCaps = false
            setTextColor(Color.WHITE)
            background = rounded(teal, 10)
            minHeight = dp(42)
            setPadding(dp(8), 0, dp(8), 0)
        }
        val cancelButton = Button(this).apply {
            text = "✕  Bekor qilish"
            textSize = 11f
            isAllCaps = false
            setTextColor(navy)
            background = rounded(Color.rgb(235, 241, 247), 10)
            minHeight = dp(42)
            setPadding(dp(8), 0, dp(8), 0)
        }
        actionRow.addView(addSelectedButton, LinearLayout.LayoutParams(0, dp(44), 1.35f).apply { marginEnd = dp(5) })
        actionRow.addView(cancelButton, LinearLayout.LayoutParams(0, dp(44), 0.85f).apply { marginStart = dp(5) })
        panel.addView(actionRow, fullWidth())

        val dialog = AlertDialog.Builder(this)
            .setTitle("Kontaktlardan tanlash")
            .setView(panel)
            .create()

        fun renderRows(queryText: String = "") {
            rows.removeAllViews()
            val query = queryText.trim().lowercase()
            val digitQuery = query.filter(Char::isDigit)
            val filtered = contacts.asSequence().filter {
                query.isBlank() || it.name.lowercase().contains(query) ||
                    (digitQuery.isNotBlank() && it.number.filter(Char::isDigit).contains(digitQuery))
            }.take(250).toList()
            if (filtered.isEmpty()) {
                rows.addView(label(if (contacts.isEmpty()) "Kontaktlar topilmadi" else "Qidiruv bo‘yicha kontakt topilmadi", 13f, muted, false)
                    .apply { setPadding(dp(8), dp(16), dp(8), dp(16)) })
                return
            }
            filtered.forEach { contact ->
                val normalized = PhoneRules.normalize(contact.number)
                val alreadyAdded = PhoneRules.isAllowed(this, contact.number)
                val isChosen = chosen.contains(normalized)
                val row = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(dp(8), dp(8), dp(8), dp(8))
                    background = rounded(if (alreadyAdded) Color.rgb(235, 247, 243) else if (isChosen) Color.rgb(232, 243, 255) else Color.WHITE,
                        10, Color.rgb(225, 232, 239))
                    isEnabled = !alreadyAdded
                }
                val avatar = TextView(this).apply {
                    text = contact.name.firstOrNull()?.uppercaseChar()?.toString() ?: "?"
                    textSize = 16f
                    typeface = Typeface.DEFAULT_BOLD
                    gravity = Gravity.CENTER
                    setTextColor(Color.rgb(20, 112, 132))
                    background = rounded(Color.rgb(218, 239, 244), 24)
                }
                row.addView(avatar, LinearLayout.LayoutParams(dp(38), dp(38)).apply { marginEnd = dp(9) })
                val textCol = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
                textCol.addView(label(contact.name, 13f, ink, true))
                textCol.addView(label(contact.number, 11f, muted, false).apply { setPadding(0, dp(2), 0, 0) })
                row.addView(textCol, LinearLayout.LayoutParams(0, -2, 1f))
                row.addView(label(if (alreadyAdded) "WHITELISTDA" else if (isChosen) "TANLANDI ✓" else "TANLASH", 10f,
                    if (alreadyAdded) Color.rgb(31, 137, 103) else if (isChosen) Color.rgb(35, 111, 190) else muted, true))
                if (!alreadyAdded) {
                    row.setOnClickListener {
                        if (!chosen.add(normalized)) chosen.remove(normalized)
                        val picked = chosen.contains(normalized)
                        row.background = rounded(if (picked) Color.rgb(232, 243, 255) else Color.WHITE, 10, Color.rgb(225, 232, 239))
                        (row.getChildAt(2) as TextView).apply {
                            text = if (picked) "TANLANDI ✓" else "TANLASH"
                            setTextColor(if (picked) Color.rgb(35, 111, 190) else muted)
                        }
                        summary.text = "Tanlangan: ${chosen.size} ta • Qidiruv tezkor ishlaydi"
                    }
                }
                rows.addView(row, fullWidth().apply { bottomMargin = dp(3) })
                rows.addView(android.view.View(this).apply { setBackgroundColor(Color.rgb(232, 237, 242)) },
                    LinearLayout.LayoutParams(-1, dp(1)).apply { bottomMargin = dp(3) })
            }
        }

        var loaded = false
        var pendingQuery = ""
        val debounce = Runnable { if (loaded) renderRows(search.text.toString()) }
        search.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                pendingQuery = s?.toString().orEmpty()
                mainHandler.removeCallbacks(debounce)
                mainHandler.postDelayed(debounce, 180)
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })

        addSelectedButton.setOnClickListener {
            if (chosen.isEmpty()) {
                toast("Avval kontaktlarni tanlang")
                return@setOnClickListener
            }
            var added = 0
            contacts.filter { chosen.contains(PhoneRules.normalize(it.number)) }.forEach { contact ->
                if (PhoneRules.addNumber(this, contact.number, contact.name)) added++
            }
            toast("$added ta kontakt whitelist’ga qo‘shildi")
            dialog.dismiss()
            refreshScreen()
        }
        cancelButton.setOnClickListener { dialog.dismiss() }
        dialog.show()

        // Contacts provider can be slow on Samsung devices; never query it on the UI thread.
        contactExecutor.execute {
            val loadedContacts = mutableListOf<ContactPhone>()
            val seen = mutableSetOf<String>()
            val projection = arrayOf(
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER
            )
            contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                projection, null, null,
                "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} COLLATE NOCASE ASC"
            )?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                val numberIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                while (cursor.moveToNext()) {
                    val name = cursor.getString(nameIndex)?.trim().orEmpty()
                    val number = cursor.getString(numberIndex)?.trim().orEmpty()
                    val normalized = PhoneRules.normalize(number)
                    if (name.isNotBlank() && normalized.length in 9..15 && seen.add(normalized)) {
                        loadedContacts.add(ContactPhone(name, number))
                    }
                }
            }
            mainHandler.post {
                if (!dialog.isShowing) return@post
                contacts.clear()
                contacts.addAll(loadedContacts)
                loaded = true
                summary.text = "${contacts.size} ta kontakt • Oldin qo‘shilganlar WHITELISTDA deb belgilanadi"
                renderRows(pendingQuery)
            }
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
        setPadding(dp(10), dp(7), dp(10), dp(7))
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
