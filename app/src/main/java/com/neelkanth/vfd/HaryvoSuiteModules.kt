package com.neelkanth.vfd

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.text.InputType
import android.view.ViewGroup
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject

/**
 * HARYVO suite navigation and local project register.
 * Cloud user provisioning and QR camera scanning are deliberately not faked:
 * they require Firebase Admin/server authorization and a scanner dependency.
 */
class HaryvoSuiteModules(private val a: Activity) {
    private val prefs = a.getSharedPreferences("haryvo_projects", Context.MODE_PRIVATE)
    private fun projects(): JSONArray = try { JSONArray(prefs.getString("records", "[]")) } catch (_: Exception) { JSONArray() }
    private fun save(data: JSONArray) { prefs.edit().putString("records", data.toString()).apply() }

    fun openSuite() {
        val items = arrayOf(
            "Project / Crane Records",
            "Drive Manuals",
            "Parameters Library",
            "QR / Barcode Asset Workflow",
            "Backup & Sync",
            "User Management (Admin)",
            "Tools & Calculators",
            "Inspection",
            "All Drives • Serial Number Database",
            "Drive SR.No → DBR Calculator",
            "Settings"
        )
        AlertDialog.Builder(a).setTitle("HARYVO • INDUSTRIAL AUTOMATION SUITE")
            .setItems(items) { _, index ->
                when (index) {
                    0 -> projectRecords()
                    1 -> manuals()
                    2 -> parameterLibrary()
                    3 -> qrWorkflow()
                    4 -> CraneBackupFolders(a).show()
                    5 -> userManagement()
                    6 -> tools()
                    7 -> VfdAdvancedModules(a).inspection()
                    8 -> VfdAdvancedModules(a).allDrives()
                    9 -> VfdAdvancedModules(a).dbrSelection()
                    10 -> VfdAdvancedModules(a).settings()
                }
            }.show()
    }

    private fun projectRecords() {
        val all = projects()
        val labels = (0 until all.length()).map { i ->
            val p = all.getJSONObject(i)
            "${p.optString("customer")} • ${p.optString("craneType")} • ${p.optString("sr")}"
        }.toMutableList()
        labels.add("＋ Add New Project / Crane")
        AlertDialog.Builder(a).setTitle("PROJECT / CRANE RECORDS")
            .setMessage("Saved locally on this device: ${all.length()} project(s)")
            .setItems(labels.toTypedArray()) { _, index ->
                if (index == all.length()) addProject()
                else projectDetail(all.getJSONObject(index))
            }.setNegativeButton("CLOSE", null).show()
    }

    private fun addProject() {
        val box = LinearLayout(a).apply { orientation = LinearLayout.VERTICAL; setPadding(28, 8, 28, 8) }
        val fields = linkedMapOf(
            "customer" to edit("Customer / project name"),
            "sr" to edit("Project / crane SR number"),
            "location" to edit("Site location"),
            "craneType" to edit("Crane type (SGEOT / DGEOT / Goods Lift)"),
            "capacity" to edit("Capacity (Ton)"),
            "drive" to edit("Drive brand / model"),
            "status" to edit("Status (Planned / In Progress / Completed)")
        )
        fields.forEach { (key, view) -> view.hint = key.replaceFirstChar { it.uppercase() }; box.addView(view) }
        val dialog = AlertDialog.Builder(a).setTitle("ADD PROJECT / CRANE").setView(ScrollView(a).apply { addView(box) })
            .setNegativeButton("CANCEL", null).setPositiveButton("SAVE", null).create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val values = fields.mapValues { it.value.text.toString().trim() }
                if (values["customer"].isNullOrBlank() || values["sr"].isNullOrBlank()) {
                    Toast.makeText(a, "Customer and SR number are required", Toast.LENGTH_LONG).show(); return@setOnClickListener
                }
                val records = projects()
                if ((0 until records.length()).any { records.getJSONObject(it).optString("sr").equals(values["sr"], true) }) {
                    Toast.makeText(a, "That SR number already exists", Toast.LENGTH_LONG).show(); return@setOnClickListener
                }
                val obj = JSONObject()
                values.forEach { (k, v) -> obj.put(k, v) }
                obj.put("createdAt", System.currentTimeMillis())
                records.put(obj); save(records); dialog.dismiss()
                Toast.makeText(a, "Project saved on this device", Toast.LENGTH_SHORT).show()
            }
        }
        dialog.show()
    }

    private fun projectDetail(p: JSONObject) {
        val text = listOf("Customer" to "customer", "SR No." to "sr", "Location" to "location",
            "Crane type" to "craneType", "Capacity" to "capacity", "Drive" to "drive", "Status" to "status")
            .joinToString("\n") { "${it.first}: ${p.optString(it.second)}" }
        AlertDialog.Builder(a).setTitle("PROJECT DETAILS").setMessage(text)
            .setPositiveButton("OPEN DRIVE MANUAL") { _, _ -> searchWeb("${p.optString("drive")} official manual PDF") }
            .setNeutralButton("SHARE") { _, _ -> share("HARYVO Project Record", text) }
            .setNegativeButton("CLOSE", null).show()
    }

    private fun manuals() {
        val brands = arrayOf("ABB ACS380 / ACS580", "Schneider ATV310 / ATV320 / ATV340 / ATV630",
            "Danfoss FC series", "Yaskawa GA700 / CR700 / V1000", "Delta ME300")
        AlertDialog.Builder(a).setTitle("DRIVE MANUALS • SEARCH OFFICIAL DOCUMENTATION")
            .setItems(brands) { _, i -> searchWeb("${brands[i]} official user programming installation manual PDF") }
            .setNegativeButton("CLOSE", null).show()
    }

    private fun parameterLibrary() {
        val models = arrayOf("ABB ACS380", "ABB ACS580", "Schneider ATV320", "Schneider ATV310",
            "Schneider ATV340", "Danfoss FC series", "Yaskawa GA700", "Yaskawa CR700", "Delta ME300")
        AlertDialog.Builder(a).setTitle("PARAMETERS LIBRARY • SELECT DRIVE")
            .setItems(models) { _, i ->
                val contexts = arrayOf("EOT Crane", "Hoist", "Cross Travel", "Long Travel", "Goods Lift", "General")
                AlertDialog.Builder(a).setTitle(models[i] + " • APPLICATION")
                    .setItems(contexts) { _, j -> searchWeb("${models[i]} ${contexts[j]} parameter setup official manual") }
                    .setNegativeButton("CLOSE", null).show()
            }.setNegativeButton("CLOSE", null).show()
    }

    private fun qrWorkflow() {
        AlertDialog.Builder(a).setTitle("QR / BARCODE ASSET WORKFLOW")
            .setMessage("Asset register fields: drive brand, exact model, serial number, rating, project / crane SR number, installation date and service history.\n\nCamera-based QR scanning and QR label generation are not enabled in this build yet. They need an approved scanner/encoder library and camera permission.")
            .setPositiveButton("SEARCH DRIVE BY SERIAL") { _, _ -> VfdAdvancedModules(a).allDrives() }
            .setNegativeButton("CLOSE", null).show()
    }

    private fun userManagement() {
        AlertDialog.Builder(a).setTitle("USER MANAGEMENT • ADMIN ONLY")
            .setMessage("Required production access model:\n• Admin creates and disables accounts.\n• Engineer / Technician / Supervisor roles use server-enforced permissions.\n• No public self-registration.\n\nThis repository currently has a local app-password gate, not verified Firebase role-based authentication. Account creation is intentionally not exposed until Firebase Authentication plus trusted server-side Admin claims / rules are configured.")
            .setPositiveButton("OK", null).show()
    }

    private fun tools() {
        val choices = arrayOf("Motor calculator", "3-phase current calculator", "Drive fault library")
        AlertDialog.Builder(a).setTitle("TOOLS & CALCULATORS").setItems(choices) { _, i ->
            when (i) {
                0 -> HaryvoTools.motorCalculator(a)
                1 -> HaryvoTools.electricalCalculator(a)
                2 -> HaryvoTools.faultLibrary(a)
            }
        }.show()
    }

    private fun edit(hintText: String) = EditText(a).apply {
        hint = hintText; setSingleLine(true)
        inputType = InputType.TYPE_CLASS_TEXT
    }

    private fun searchWeb(query: String) {
        val url = Uri.parse("https://www.google.com/search?q=" + Uri.encode(query))
        a.startActivity(Intent(Intent.ACTION_VIEW, url))
    }

    private fun share(subject: String, text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"; putExtra(Intent.EXTRA_SUBJECT, subject); putExtra(Intent.EXTRA_TEXT, text)
        }
        a.startActivity(Intent.createChooser(intent, subject))
    }
}
