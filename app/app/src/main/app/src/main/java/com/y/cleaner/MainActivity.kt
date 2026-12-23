package com.y.cleaner

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.widget.*
import kotlin.concurrent.thread

class MainActivity : Activity() {
    lateinit var list: ListView
    lateinit var info: TextView
    var files = listOf<JunkFile>()

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val root = LinearLayout(this).apply { orientation = 1; setPadding(24,24,24,24) }
        info = TextView(this).apply { text = "Y Cleaner"; textSize = 20f }
        val scan = Button(this).apply { text = "فحص" }
        val all = Button(this).apply { text = "تحديد الكل" }
        val del = Button(this).apply { text = "مسح المحدد" }
        list = ListView(this).apply { choiceMode = ListView.CHOICE_MODE_MULTIPLE }
        root.addView(info); root.addView(scan); root.addView(all); root.addView(del)
        root.addView(list, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)

        scan.setOnClickListener { doScan() }
        all.setOnClickListener {
            for (i in files.indices) list.setItemChecked(i, true)
        }
        del.setOnClickListener { confirmDelete() }
        if (!Environment.isExternalStorageManager()) {
            startActivity(Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                Uri.parse("package:$packageName")))
        }
    }

    fun doScan() {
        info.text = "جاري الفحص..."
        thread {
            files = scanJunk()
            runOnUiThread {
                val names = files.map { "[${it.category}] ${it.file.name}\n${formatSize(it.size)} - ${it.path}" }
                list.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_multiple_choice, names)
                info.text = "${files.size} ملف - ${formatSize(files.sumOf { it.size })}"
            }
        }
    }

    fun confirmDelete() {
        val selected = files.filterIndexed { i, _ -> list.isItemChecked(i) }
        if (selected.isEmpty()) { Toast.makeText(this, "حدد ملفات الأول", 0).show(); return }
        AlertDialog.Builder(this)
            .setTitle("تأكيد المسح")
            .setMessage("هتمسح ${selected.size} ملف\nالحجم: ${formatSize(selected.sumOf { it.size })}")
            .setPositiveButton("امسح") { _, _ ->
                selected.forEach { it.file.delete() }
                Toast.makeText(this, "اتمسحوا", 0).show()
                doScan()
            }
            .setNegativeButton("إلغاء", null).show()
    }
}
