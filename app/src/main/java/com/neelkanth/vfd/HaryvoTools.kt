package com.neelkanth.vfd

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Typeface
import android.view.ViewGroup
import android.widget.*

/** First offline HARYVO tool set. All calculated values are estimates, not drive settings. */
object HaryvoTools {
    private fun dp(a: Activity, v: Int) = (v * a.resources.displayMetrics.density).toInt()
    private fun field(a: Activity, hint: String, value: String = "") = EditText(a).apply {
        this.hint = hint
        setSingleLine(true)
        setText(value)
        inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
    }
    private fun panel(a: Activity): LinearLayout = LinearLayout(a).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(a, 20), dp(a, 8), dp(a, 20), dp(a, 8))
    }
    private fun heading(a: Activity, text: String) = TextView(a).apply {
        this.text = text
        textSize = 12f
        setTypeface(null, Typeface.BOLD)
        setPadding(0, dp(a, 8), 0, dp(a, 4))
    }
    private fun result(a: Activity, text: String) = AlertDialog.Builder(a)
        .setTitle("HARYVO • Result").setMessage(text).setPositiveButton("OK", null).show()

    fun motorCalculator(a: Activity) {
        val p = panel(a)
        p.addView(heading(a, "Motor power (HP)"))
        val hp = field(a, "Example: 10")
        p.addView(hp)
        p.addView(heading(a, "Number of poles (2 / 4 / 6 / 8)"))
        val poles = field(a, "4", "4")
        p.addView(poles)
        p.addView(heading(a, "Supply frequency (Hz)"))
        val hz = field(a, "50", "50")
        p.addView(hz)
        p.addView(heading(a, "Actual motor RPM (optional)"))
        val rpm = field(a, "Nameplate RPM, if known")
        p.addView(rpm)
        AlertDialog.Builder(a).setTitle("Motor Calculator").setView(p)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("CALCULATE") { _, _ ->
                val power = hp.text.toString().toDoubleOrNull()
                val poleCount = poles.text.toString().toIntOrNull()
                val freq = hz.text.toString().toDoubleOrNull()
                if (power == null || power <= 0 || poleCount == null || poleCount !in listOf(2,4,6,8) || freq == null || freq <= 0) {
                    result(a, "Enter valid HP, poles (2/4/6/8) and frequency.")
                } else {
                    val kw = power * 0.746
                    val sync = 120.0 * freq / poleCount!!
                    val actual = rpm.text.toString().toDoubleOrNull()
                    result(a, "Power: %.2f kW\nSynchronous speed: %.0f RPM%s\n\nActual induction-motor RPM is normally lower because of slip. Use the motor nameplate RPM for drive setup.\nCurrent is not calculated here; use the nameplate current.".format(
                        kw, sync, if (actual != null && actual > 0) "\nEntered nameplate RPM: %.0f".format(actual) else ""
                    ))
                }
            }.show()
    }

    fun electricalCalculator(a: Activity) {
        val p = panel(a)
        p.addView(heading(a, "Motor output power (kW)"))
        val kw = field(a, "Example: 7.5")
        p.addView(kw)
        p.addView(heading(a, "Line voltage (V)"))
        val volts = field(a, "415", "415")
        p.addView(volts)
        p.addView(heading(a, "Power factor (0–1)"))
        val pf = field(a, "0.85", "0.85")
        p.addView(pf)
        p.addView(heading(a, "Efficiency (0–1)"))
        val eff = field(a, "0.90", "0.90")
        p.addView(eff)
        AlertDialog.Builder(a).setTitle("3-Phase Motor Current Estimate").setView(p)
            .setNegativeButton("Cancel", null).setPositiveButton("CALCULATE") { _, _ ->
                val power = kw.text.toString().toDoubleOrNull()
                val v = volts.text.toString().toDoubleOrNull()
                val factor = pf.text.toString().toDoubleOrNull()
                val efficiency = eff.text.toString().toDoubleOrNull()
                if (power == null || v == null || factor == null || efficiency == null ||
                    power <= 0 || v <= 0 || factor <= 0.0 || factor > 1.0 || efficiency <= 0.0 || efficiency > 1.0) {
                    result(a, "Enter valid values. PF and efficiency must be between 0 and 1.")
                } else {
                    val amps = power * 1000.0 / (kotlin.math.sqrt(3.0) * v * factor * efficiency)
                    result(a, "Estimated full-load line current: %.1f A\n\nFormula: I = P / (√3 × V × PF × η)\n\nThis is an engineering estimate only. Set OLR/drive motor current from the motor nameplate and manufacturer instructions. Cable, MCB/MCCB and braking resistor selection require installation conditions and applicable standards.".format(amps))
                }
            }.show()
    }

    fun faultLibrary(a: Activity) {
        val entries = listOf(
            "Overcurrent (OC)" to "Possible causes: short circuit, motor/cable insulation fault, excessive load, acceleration too short or incorrect motor data. Isolate power and inspect motor/cable; check drive manual for exact fault definition.",
            "Overvoltage (OV)" to "Possible causes: regenerative load, deceleration too short, supply voltage high or braking circuit issue. Check supply and load mechanics; use only the braking solution specified by the exact drive manual.",
            "Overload (OL)" to "Possible causes: mechanical overload, jammed mechanism, incorrect motor current setting or prolonged high load. Check load/mechanics and compare settings with motor nameplate.",
            "Overtemperature (OH)" to "Possible causes: blocked cooling, high ambient temperature, fan failure or excessive current. Isolate safely, clean airflow path and check the manufacturer temperature limits.",
            "Phase loss / imbalance" to "Possible causes: loose terminal, blown fuse, supply imbalance or motor cable issue. Qualified personnel should verify all phases and connections with suitable instruments."
        )
        val p = panel(a)
        val search = EditText(a).apply { hint = "Search fault / symptom"; setSingleLine(true) }
        p.addView(search)
        val list = LinearLayout(a).apply { orientation = LinearLayout.VERTICAL }
        p.addView(list)
        fun render(q: String) {
            list.removeAllViews()
            entries.filter { (it.first + " " + it.second).contains(q, true) }.forEach { item ->
                val b = Button(a).apply { text = item.first; isAllCaps = false; setOnClickListener { result(a, item.second + "\n\nNote: fault labels and trip logic vary by manufacturer/model. Confirm the exact code in the drive manual.") } }
                list.addView(b, LinearLayout.LayoutParams(-1, ViewGroup.LayoutParams.WRAP_CONTENT))
            }
            if (list.childCount == 0) list.addView(TextView(a).apply { text = "No matching starter entry." })
        }
        search.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { render(s?.toString().orEmpty()) }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
        render("")
        AlertDialog.Builder(a).setTitle("Drive Fault Library • Starter").setView(ScrollView(a).apply { addView(p) })
            .setPositiveButton("Close", null).show()
    }

    fun inspection(a: Activity) {
        val checks = listOf(
            "Main isolator and panel condition checked",
            "Earthing / PE connection checked",
            "Motor and drive nameplate details recorded",
            "Power and control terminals checked (isolated)",
            "Brake and mechanical system inspected",
            "Limit switches and emergency stop tested",
            "Cooling fan and ventilation checked",
            "No abnormal noise, smell or overheating"
        )
        val p = panel(a)
        p.addView(TextView(a).apply { text = "Tick each item after physical verification. This checklist does not replace site risk assessment or load-test procedure." })
        val states = mutableListOf<Pair<String, CheckBox>>()
        checks.forEach { label ->
            val cb = CheckBox(a).apply { text = label }
            states.add(label to cb)
            p.addView(cb)
        }
        p.addView(heading(a, "Observations / corrective actions"))
        val notes = EditText(a).apply { hint = "Enter site observations"; minLines = 3; gravity = android.view.Gravity.TOP; inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE }
        p.addView(notes)
        AlertDialog.Builder(a).setTitle("Inspection Checklist").setView(ScrollView(a).apply { addView(p) })
            .setNegativeButton("Close", null).setPositiveButton("SHARE REPORT") { _, _ ->
                val report = buildString {
                    append("HARYVO INSPECTION CHECKLIST\nDate: ").append(java.text.SimpleDateFormat("dd-MM-yyyy HH:mm", java.util.Locale.getDefault()).format(java.util.Date())).append("\n\n")
                    states.forEach { (label, cb) -> append(if (cb.isChecked) "[PASS] " else "[NOT CHECKED] ").append(label).append("\n") }
                    append("\nObservations:\n").append(notes.text)
                    append("\n\nNote: Not checked items are not proof of failure; verify at site.")
                }
                a.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_SUBJECT, "HARYVO Inspection Report"); putExtra(Intent.EXTRA_TEXT, report) }, "Share inspection report"))
            }.show()
    }
}
