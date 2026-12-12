package com.example.toplandhelper

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.net.InetAddress
import java.net.URL
import javax.net.ssl.HttpsURLConnection
import kotlin.concurrent.thread

class MicrosoftRouteCheckActivity : Activity() {
    private lateinit var output: TextView
    private val hosts = listOf(
        "login.live.com",
        "xboxlive.com",
        "xsts.auth.xboxlive.com",
        "api.minecraftservices.com",
        "account.xbox.com"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(22, 24, 22, 24)
            setBackgroundColor(0xFF1B261D.toInt())
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }
        root.addView(TextView(this).apply {
            text = "آزمایش مسیر Microsoft و Xbox"
            textSize = 22f
            setTextColor(0xFF8EC263.toInt())
            gravity = Gravity.RIGHT
            setPadding(0, 8, 0, 16)
        })
        root.addView(TextView(this).apply {
            text = "این آزمایش بررسی می‌کند دامنه‌های رسمی پیدا می‌شوند و اتصال امن HTTPS برقرار می‌شود یا نه. هیچ رمز، کد ورود یا اطلاعات حسابی دریافت یا ذخیره نمی‌شود. این صفحه IP را تغییر نمی‌دهد."
            textSize = 14f
            setTextColor(0xFFE0EED3.toInt())
            gravity = Gravity.RIGHT
            setPadding(0, 4, 0, 16)
        })
        root.addView(Button(this).apply {
            text = "شروع بررسی اتصال"
            setOnClickListener { runChecks() }
        })
        output = TextView(this).apply {
            text = "برای شروع، دکمهٔ بالا را بزن."
            textSize = 14f
            setTextColor(0xFFD2E0C5.toInt())
            gravity = Gravity.RIGHT
            setPadding(0, 18, 0, 12)
        }
        root.addView(output)
        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun runChecks() {
        output.text = "در حال بررسی DNS و HTTPS…"
        thread {
            val report = StringBuilder()
            for (host in hosts) {
                report.append("\n").append(host).append("\n")
                try {
                    val addresses = InetAddress.getAllByName(host)
                    report.append("DNS: موفق — ")
                        .append(addresses.joinToString { it.hostAddress ?: "IP نامشخص" })
                        .append("\n")
                } catch (e: Exception) {
                    report.append("DNS: ناموفق — ").append(e.javaClass.simpleName).append("\n")
                    continue
                }
                var connection: HttpsURLConnection? = null
                try {
                    connection = (URL("https://$host/").openConnection() as HttpsURLConnection).apply {
                        requestMethod = "GET"
                        connectTimeout = 5000
                        readTimeout = 5000
                        instanceFollowRedirects = false
                        setRequestProperty("User-Agent", "TopLandHelper-NetworkCheck/1.0")
                    }
                    val status = connection.responseCode
                    report.append("HTTPS/TLS: برقرار — پاسخ HTTP ").append(status).append("\n")
                } catch (e: Exception) {
                    report.append("HTTPS/TLS: ناموفق — ").append(e.javaClass.simpleName).append("\n")
                } finally {
                    connection?.disconnect()
                }
            }
            report.append("\nتفسیر: پاسخ HTTP حتی اگر 401 یا 404 باشد، نشان می‌دهد اتصال امن به آن دامنه برقرار شده است. این آزمایش وضعیت مالکیت یا بازیابی حساب را مشخص نمی‌کند.")
            runOnUiThread { output.text = report.toString() }
        }
    }
}