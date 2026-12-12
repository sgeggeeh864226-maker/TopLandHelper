package com.example.toplandhelper

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.io.File
import java.util.zip.ZipFile

class ApkInspectorActivity : Activity() {
    private lateinit var result: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(24, 28, 24, 28)
            setBackgroundColor(0xFF1B261D.toInt())
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }
        fun text(value: String, size: Float = 16f) {
            root.addView(TextView(this).apply {
                this.text = value
                textSize = size
                setTextColor(0xFFE0EED3.toInt())
                gravity = Gravity.RIGHT
                setPadding(0, 10, 0, 10)
            })
        }
        text("بازرس فایل Minecraft", 24f)
        text("این ابزار فقط فایل APK انتخاب‌شده را می‌خواند و نشانه‌های مربوط به منوی سرورها را جست‌وجو می‌کند. فایل بازی را تغییر نمی‌دهد و قفل حساب را دور نمی‌زند.")
        root.addView(Button(this).apply {
            text = "انتخاب فایل نصب Minecraft (APK)"
            setOnClickListener {
                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "application/vnd.android.package-archive"
                }
                startActivityForResult(intent, 701)
            }
        })
        result = TextView(this).apply {
            text = "هنوز فایلی انتخاب نشده است."
            textSize = 14f
            setTextColor(0xFFD2E0C5.toInt())
            gravity = Gravity.RIGHT
            setPadding(0, 18, 0, 10)
        }
        root.addView(result)
        setContentView(ScrollView(this).apply { addView(root) })
    }

    @Deprecated("Deprecated by Android; retained for compatibility with Android 9")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != 701 || resultCode != RESULT_OK) return
        val uri: Uri = data?.data ?: return
        result.text = "در حال خواندن فایل…"
        Thread {
            val report = inspect(uri)
            runOnUiThread { result.text = report }
        }.start()
    }

    private fun inspect(uri: Uri): String {
        val temp = File(cacheDir, "selected-minecraft.apk")
        return try {
            contentResolver.openInputStream(uri).use { input ->
                requireNotNull(input) { "امکان خواندن فایل انتخاب‌شده وجود ندارد." }
                temp.outputStream().use { output -> input.copyTo(output) }
            }
            var dexCount = 0
            var nativeCount = 0
            var assetCount = 0
            val hits = linkedSetOf<String>()
            val terms = listOf("multiplayer", "server", "xbox", "nethernet", "externalserver", "addexternalserver")
            ZipFile(temp).use { zip ->
                val entries = zip.entries()
                while (entries.hasMoreElements()) {
                    val entry = entries.nextElement()
                    if (entry.isDirectory) continue
                    val name = entry.name
                    if (name.matches(Regex("classes(\\d*)\\.dex"))) dexCount++
                    if (name.startsWith("lib/") && name.endsWith(".so")) nativeCount++
                    if (name.startsWith("assets/")) assetCount++
                    if ((name.endsWith(".dex") || name.endsWith(".so")) && entry.size in 1..(80L * 1024L * 1024L)) {
                        val bytes = zip.getInputStream(entry).use { it.readBytes() }
                        val searchable = String(bytes, Charsets.ISO_8859_1).lowercase()
                        terms.filterTo(hits) { searchable.contains(it) }
                    }
                }
            }
            buildString {
                appendLine("بررسی فایل تمام شد.")
                appendLine("تعداد فایل‌های DEX: $dexCount")
                appendLine("کتابخانه‌های بومی (.so): $nativeCount")
                appendLine("فایل‌های assets: $assetCount")
                appendLine("عبارت‌های پیدا‌شده: ${if (hits.isEmpty()) "هیچ‌کدام" else hits.joinToString("، ")}")
                appendLine()
                appendLine("تفسیر: این فقط جست‌وجوی اولیه در فایل‌هاست؛ پیدا شدن یک عبارت ثابت نمی‌کند دکمه از همین بخش کنترل می‌شود.")
                appendLine("اگر منوی چندنفره در کد بومی بازی ساخته شده باشد، برای تحلیل دقیق‌تر به فایل کامل و نسخهٔ دقیق همان APK نیاز است.")
            }
        } catch (e: Exception) {
            "خواندن فایل ناموفق بود: ${e.javaClass.simpleName}\nممکن است فایل انتخاب‌شده APK معتبر یا کامل نباشد."
        } finally {
            temp.delete()
        }
    }
}
