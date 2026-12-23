package com.neelkanth.vfd

import android.app.Activity
import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.text.InputType
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.pow

/**
 * HARYVO field modules. Records are stored locally until a signed-in cloud
 * sync layer is configured. DBR output is an engineering estimate, not a
 * manufacturer-approved resistor selection.
 */
class VfdAdvancedModules(private val a: Activity) {
    private val prefs = a.getSharedPreferences("haryvo_advanced", Context.MODE_PRIVATE)
    private val gold = 0xFFFFC928.toInt()
    private val bg = 0xFF080D16.toInt()
    private val surface = 0xFF121C2B.toInt()
    private val white = 0xFFF4F7FB.toInt()

    private fun field(hint: String, type: Int = InputType.TYPE_CLASS_TEXT): EditText =
        EditText(a).apply {
            this.hint = hint
            inputType = type
            setTextColor(white)
            setHintTextColor(0xFF9AA9BC.toInt())
            setSingleLine(true)
        }

    private fun panel(): LinearLayout = LinearLayout(a).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(28, 12, 28, 8)
        setBackgroundColor(bg)
    }

    private fun label(text: String) = TextView(a).apply {
        this.text = text
        textSize = 13f
        setTextColor(gold)
        setTypeface(null, Typeface.BOLD)
        setPadding(0, 12, 0, 3)
    }

    private fun show(title: String, body: android.view.View) {
        AlertDialog.Builder(a).setTitle(title).setView(body)
            .setNegativeButton("CLOSE", null).show()
    }

    private fun loadDrives(): JSONArray = try {
        JSONArray(prefs.getString("drive_records", "[]"))
    } catch (_: Exception) { JSONArray() }

    private fun saveDrives(data: JSONArray) {
        prefs.edit().putString("drive_records", data.toString()).apply()
    }

    fun allDrives() {
        val records = loadDrives()
        val menu = arrayOf("＋ Add drive / serial number", "Search drive database", "View all saved drives", "Brand-wise summary", "Export drive register")
        AlertDialog.Builder(a).setTitle("HARYVO • ALL DRIVES / SR.NO DATABASE")
            .setItems(menu) { _, which ->
                when (which) {
                    0 -> addDrive()
                    1 -> searchDrive()
                    2 -> viewDrives()
                    3 -> brandSummary()
                    4 -> exportDrives()
                }
            }.setMessage("Saved drive records: ${records.length()}\nStore serial number, exact model, rating, firmware, crane/project and service history.")
            .show()
    }

    private fun addDrive() {
        val p = panel()
        val inputs = linkedMapOf(
            "brand" to field("Brand (ABB / Schneider / Delta / Yaskawa / Danfoss)"),
            "model" to field("Exact model / type code"),
            "serial" to field("Drive serial number"),
            "power" to field("Power (kW or HP)"),
            "current" to field("Rated output current (A)", InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL),
            "voltage" to field("Input / output voltage"),
            "firmware" to field("Firmware version"),
            "application" to field("Hoist / Cross Travel / Long Travel / Goods Lift"),
            "project" to field("Project / crane SR number"),
            "location" to field("Installation location")
        )
        inputs.forEach { (key, edit) -> p.addView(label(key.uppercase())); p.addView(edit) }
        val dialog = AlertDialog.Builder(a).setTitle("ADD DRIVE • DEEP DETAILS").setView(ScrollView(a).apply { addView(p) })
            .setNegativeButton("CANCEL", null).setPositiveButton("SAVE", null).create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val v = inputs.mapValues { it.value.text.toString().trim() }
                if (v["brand"].isNullOrBlank() || v["model"].isNullOrBlank() || v["serial"].isNullOrBlank()) {
                    Toast.makeText(a, "Brand, model and serial number are required", Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }
                val all = loadDrives()
                if ((0 until all.length()).any { all.getJSONObject(it).optString("serial").equals(v["serial"], true) }) {
                    Toast.makeText(a, "This serial number already exists", Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }
                val item = JSONObject()
                v.forEach { (k, value) -> item.put(k, value) }
                item.put("status", "Registered").put("history", JSONArray())
                all.put(item)
                saveDrives(all)
                dialog.dismiss()
                Toast.makeText(a, "Drive saved in local database", Toast.LENGTH_LONG).show()
            }
        }
        dialog.show()
    }

    private fun searchDrive() {
        val p = panel()
        val query = field("Enter serial number / model / project")
        p.addView(query)
        AlertDialog.Builder(a).setTitle("SEARCH DRIVE DATABASE").setView(p)
            .setNegativeButton("CANCEL", null).setPositiveButton("SEARCH") { _, _ ->
                val q = query.text.toString().trim()
                val all = loadDrives()
                val matches = (0 until all.length()).map { all.getJSONObject(it) }.filter {
                    listOf("serial","brand","model","project","application").any { k -> it.optString(k).contains(q, true) }
                }
                showDriveResults(matches)
            }.show()
    }

    private fun viewDrives() {
        val all = loadDrives()
        val rows = (0 until all.length()).map { all.getJSONObject(it) }
        showDriveResults(rows)
    }

    private fun showDriveResults(rows: List<JSONObject>) {
        if (rows.isEmpty()) {
            Toast.makeText(a, "No matching drive record. Add a drive first.", Toast.LENGTH_LONG).show()
            return
        }
        val labels = rows.map { "${it.optString("brand")} ${it.optString("model")} • ${it.optString("serial")}" }
        AlertDialog.Builder(a).setTitle("DRIVE RECORDS (${rows.size})")
            .setItems(labels.toTypedArray()) { _, i -> driveDetail(rows[i]) }.show()
    }

    private fun driveDetail(d: JSONObject) {
        val details = buildString {
            append("Brand / Model: ${d.optString("brand")} ${d.optString("model")}\n")
            append("Serial No.: ${d.optString("serial")}\nPower: ${d.optString("power")}\n")
            append("Rated current: ${d.optString("current")} A\nVoltage: ${d.optString("voltage")}\n")
            append("Firmware: ${d.optString("firmware")}\nApplication: ${d.optString("application")}\n")
            append("Project / Crane: ${d.optString("project")}\nLocation: ${d.optString("location")}\n")
            append("Status: ${d.optString("status")}")
        }
        AlertDialog.Builder(a).setTitle("DRIVE DEEP DETAILS").setMessage(details)
            .setNeutralButton("ADD SERVICE HISTORY") { _, _ -> addHistory(d) }
            .setPositiveButton("COPY DETAILS") { _, _ -> copy(details) }
            .setNegativeButton("CLOSE", null).show()
    }

    private fun addHistory(d: JSONObject) {
        val note = field("Service / repair / parameter change details")
        AlertDialog.Builder(a).setTitle("ADD DRIVE HISTORY").setView(note)
            .setNegativeButton("CANCEL", null).setPositiveButton("SAVE") { _, _ ->
                val history = d.optJSONArray("history") ?: JSONArray()
                history.put(JSONObject().put("date", java.text.SimpleDateFormat("dd-MM-yyyy HH:mm", java.util.Locale.getDefault()).format(java.util.Date())).put("note", note.text.toString()))
                d.put("history", history)
                replaceDrive(d)
                Toast.makeText(a, "Service history saved", Toast.LENGTH_SHORT).show()
            }.show()
    }

    private fun replaceDrive(updated: JSONObject) {
        val all = loadDrives()
        for (i in 0 until all.length()) if (all.getJSONObject(i).optString("serial") == updated.optString("serial")) {
            all.put(i, updated); break
        }
        saveDrives(all)
    }

    private fun brandSummary() {
        val all = loadDrives()
        val counts = linkedMapOf<String, Int>()
        for (i in 0 until all.length()) {
            val b = all.getJSONObject(i).optString("brand", "Unknown")
            counts[b] = (counts[b] ?: 0) + 1
        }
        show("BRAND-WISE DRIVE SUMMARY", TextView(a).apply {
            text = if (counts.isEmpty()) "No drive records yet." else counts.entries.joinToString("\n") { "${it.key}: ${it.value}" }
            setTextColor(white); textSize = 16f; setPadding(30, 30, 30, 30)
        })
    }

    private fun exportDrives() {
        val all = loadDrives()
        val text = buildString {
            append("HARYVO DRIVE REGISTER\n")
            for (i in 0 until all.length()) append(all.getJSONObject(i).toString(2)).append("\n\n")
        }
        share("HARYVO Drive Register", text)
    }

    fun dbrSelection() {
        val p = panel()
        val serial = field("Drive serial number")
        val kw = field("Drive power (kW)", InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL)
        val vdc = field("DC bus voltage (V) – verify exact drive", InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL)
        val duty = field("Braking duty ED (%)", InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL)
        val seconds = field("Braking / deceleration time (s)", InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL)
        p.addView(label("DRIVE SERIAL NUMBER")); p.addView(serial)
        p.addView(label("DRIVE POWER (kW)")); p.addView(kw)
        p.addView(label("DC BUS VOLTAGE (V)")); p.addView(vdc)
        p.addView(label("BRAKING DUTY (%)")); p.addView(duty)
        p.addView(label("BRAKING TIME (s)")); p.addView(seconds)
        AlertDialog.Builder(a).setTitle("DRIVE SR.NO. → DBR SELECTION")
            .setView(ScrollView(a).apply { addView(p) })
            .setNegativeButton("CANCEL", null).setPositiveButton("CALCULATE") { _, _ ->
                val drive = (0 until loadDrives().length()).map { loadDrives().getJSONObject(it) }
                    .firstOrNull { it.optString("serial").equals(serial.text.toString().trim(), true) }
                val power = kw.text.toString().toDoubleOrNull()
                val voltage = vdc.text.toString().toDoubleOrNull()
                val ed = duty.text.toString().toDoubleOrNull()
                val time = seconds.text.toString().toDoubleOrNull()
                if (power == null || voltage == null || ed == null || time == null ||
                    power <= 0 || voltage <= 0 || ed <= 0 || ed > 100 || time <= 0) {
                    Toast.makeText(a, "Enter valid positive values; ED must be 1–100%", Toast.LENGTH_LONG).show()
                } else {
                    val resistance = voltage.pow(2) / (power * 1000.0)
                    val averagePowerKw = power * (ed / 100.0)
                    val record = drive?.let { "Matched drive: ${it.optString("brand")} ${it.optString("model")} • ${it.optString("serial")}\n" }
                        ?: "No saved serial match – calculation uses manually entered values only.\n"
                    val result = record +
                        "Calculated theoretical resistance: %.2f Ω\n".format(resistance) +
                        "Duty-based average power estimate: %.2f kW\n".format(averagePowerKw) +
                        "Entered braking time: %.2f s\n\n".format(time) +
                        "IMPORTANT: This is a preliminary calculation only, NOT a DBR part-number recommendation. Verify the exact drive manual for permitted resistance range, minimum ohms, peak/continuous braking power, ED cycle, thermal protection, wiring and braking-unit compatibility. Do not install based on this estimate alone."
                    AlertDialog.Builder(a).setTitle("DBR CALCULATION • PRELIMINARY")
                        .setMessage(result).setPositiveButton("COPY") { _, _ -> copy(result) }
                        .setNegativeButton("CLOSE", null).show()
                }
            }.show()
    }

    fun inspection() {
        val sections = linkedMapOf(
            "MECHANICAL" to listOf("Wire rope condition", "Drum and sheave condition", "Hook wear / crack / deformation", "Brake mechanical holding", "Gearbox oil / leakage / noise", "Trolley and end carriage alignment"),
            "ELECTRICAL" to listOf("Power supply and phase sequence", "VFD / drive faults and parameters", "Contactor and relay operation", "Control panel wiring and tightness", "Limit switches", "Cable and festoon system"),
            "SAFETY & FUNCTION" to listOf("Emergency stop function", "Load limiter / overload system", "Hoist, cross and long travel", "No-load / rated-load test as approved", "Noise, vibration and abnormal heating")
        )
        val p = panel()
        val checks = mutableListOf<Pair<String, CheckBox>>()
        sections.forEach { (section, items) ->
            p.addView(label(section))
            items.forEach { item ->
                val cb = CheckBox(a).apply { text = item; setTextColor(white) }
                checks.add(item to cb); p.addView(cb)
            }
        }
        p.addView(label("PROJECT / CRANE SR.NO."))
        val crane = field("Project name and crane serial number"); p.addView(crane)
        p.addView(label("INSPECTOR"))
        val inspector = field("Inspector name"); p.addView(inspector)
        p.addView(label("OBSERVATIONS / DEFICIENCY"))
        val notes = EditText(a).apply { hint = "Enter observations and corrective actions"; minLines = 3; gravity = Gravity.TOP; setTextColor(white) }
        p.addView(notes)
        AlertDialog.Builder(a).setTitle("HARYVO • CRANE INSPECTION CHECKLIST")
            .setView(ScrollView(a).apply { addView(p) })
            .setNegativeButton("CANCEL", null).setPositiveButton("GENERATE / SHARE REPORT") { _, _ ->
                val report = buildString {
                    append("HARYVO CRANE INSPECTION REPORT\nDate: ")
                    append(java.text.SimpleDateFormat("dd-MM-yyyy HH:mm", java.util.Locale.getDefault()).format(java.util.Date()))
                    append("\nCrane: ").append(crane.text).append("\nInspector: ").append(inspector.text).append("\n\n")
                    checks.forEach { (name, cb) -> append(if (cb.isChecked) "[CHECKED] " else "[NOT CHECKED] ").append(name).append("\n") }
                    append("\nObservations / corrective actions:\n").append(notes.text)
                    append("\n\nNot checked items require physical verification. This checklist is not a substitute for statutory inspection, risk assessment or approved load-test procedures.")
                }
                share("HARYVO Inspection Report", report)
            }.show()
    }

    fun settings() {
        val options = arrayOf("Company / Organization", "App display name", "Default home screen", "Dark / Gold theme (default)", "Auto sync preference", "Wi-Fi only sync", "Daily backup reminder", "Language: English / Gujarati / Hindi", "Session timeout", "About HARYVO")
        AlertDialog.Builder(a).setTitle("HARYVO • SETTINGS")
            .setItems(options) { _, which ->
                when (which) {
                    0, 1 -> editPreference(if (which == 0) "company" else "app_name", if (which == 0) "Company / Organization" else "App display name")
                    2 -> choose("Default home screen", arrayOf("Dashboard", "VFD Programming", "Drive Database")) { prefs.edit().putString("home", it).apply() }
                    3 -> Toast.makeText(a, "HARYVO dark / gold appearance is active", Toast.LENGTH_SHORT).show()
                    4, 5, 6 -> togglePreference(options[which])
                    7 -> choose("Language", arrayOf("English", "ગુજરાતી", "हिन्दी")) { prefs.edit().putString("language", it).apply() }
                    8 -> choose("Session timeout", arrayOf("15 minutes", "30 minutes", "60 minutes")) { prefs.edit().putString("timeout", it).apply() }
                    9 -> AlertDialog.Builder(a).setMessage("HARYVO Universal VFD Programmer\nVersion 1.0\nNeelkanth Engineering").setPositiveButton("OK", null).show()
                }
            }.show()
    }

    private fun editPreference(key: String, title: String) {
        val input = field(title)
        input.setText(prefs.getString(key, if (key == "company") "Neelkanth Engineering" else "HARYVO VFD Programmer"))
        AlertDialog.Builder(a).setTitle(title).setView(input).setNegativeButton("CANCEL", null)
            .setPositiveButton("SAVE") { _, _ -> prefs.edit().putString(key, input.text.toString()).apply() }.show()
    }

    private fun togglePreference(key: String) {
        val old = prefs.getBoolean(key, key != "Wi-Fi only sync")
        prefs.edit().putBoolean(key, !old).apply()
        Toast.makeText(a, "$key: ${if (!old) "ON" else "OFF"} (preference saved)", Toast.LENGTH_SHORT).show()
    }

    private fun choose(title: String, choices: Array<String>, save: (String) -> Unit) {
        AlertDialog.Builder(a).setTitle(title).setItems(choices) { _, i -> save(choices[i]) }.show()
    }

    private fun copy(text: String) {
        val cm = a.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("HARYVO", text))
        Toast.makeText(a, "Copied", Toast.LENGTH_SHORT).show()
    }

    private fun share(subject: String, text: String) {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        a.startActivity(Intent.createChooser(send, subject))
    }
}
