package com.example.toplandhelper

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.content.pm.PackageManager
import java.security.MessageDigest
import android.provider.Settings
import android.net.Uri
import android.webkit.WebView
import java.util.TimeZone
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
            text = "این آزمایش DNS و اتصال امن HTTPS را بررسی می‌کند. هیچ رمز یا اطلاعات حسابی دریافت یا ذخیره نمی‌شود و اعتبارسنجی گواهی امنیتی خاموش نمی‌شود."
            textSize = 14f
            setTextColor(0xFFE0EED3.toInt())
            gravity = Gravity.RIGHT
            setPadding(0, 4, 0, 16)
        })
        root.addView(Button(this).apply {
            text = "باز کردن تنظیمات VPN گوشی"
            setOnClickListener {
                try {
                    startActivity(Intent(Settings.ACTION_VPN_SETTINGS))
                } catch (_: Exception) {
                    startActivity(Intent(Settings.ACTION_SETTINGS))
                }
            }
        })
        root.addView(Button(this).apply {
            text = "اجرای مستقیم Minecraft"
            setOnClickListener { launchMinecraft() }
        })
        root.addView(Button(this).apply {
            text = "بررسی نسخه و امضای Minecraft"
            setOnClickListener { inspectMinecraftInstall() }
        })
        root.addView(Button(this).apply {
            text = "بررسی مسیر اتصال"
            setOnClickListener { runChecks() }
        })
        root.addView(Button(this).apply {
            text = "بررسی مرورگر و محیط ورود"
            setOnClickListener { inspectAuthEnvironment() }
        })
        root.addView(Button(this).apply {
            text = "تنظیمات برنامه Minecraft"
            setOnClickListener { openMinecraftSettings() }
        })
        root.addView(Button(this).apply {
            text = "باز کردن صفحه ورود Microsoft در مرورگر"
            setOnClickListener {
                try {
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://login.live.com/")))
                } catch (e: Exception) {
                    output.text = "باز کردن مرورگر ناموفق بود: ${exceptionDetails(e)}"
                }
            }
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

    private fun packageVersion(packageName: String): String {
        return try {
            val info = packageManager.getPackageInfo(packageName, 0)
            (info.versionName ?: "نسخه نامشخص") + " (کد " + info.versionCode + ")"
        } catch (_: Exception) {
            "نصب نیست یا قابل شناسایی نیست"
        }
    }

    private fun inspectAuthEnvironment() {
        val webViewInfo = try {
            if (android.os.Build.VERSION.SDK_INT >= 26) {
                val current = WebView.getCurrentWebViewPackage()
                if (current == null) "WebView فعال شناسایی نشد"
                else current.packageName + " — " + (current.versionName ?: "نسخه نامشخص")
            } else {
                "نسخه اندروید برای تشخیص دقیق WebView قدیمی است"
            }
        } catch (e: Exception) {
            "خواندن WebView ناموفق: " + exceptionDetails(e)
        }
        val autoTime = try {
            Settings.Global.getInt(contentResolver, Settings.Global.AUTO_TIME, 0) == 1
        } catch (_: Exception) { false }
        val autoZone = try {
            Settings.Global.getInt(contentResolver, Settings.Global.AUTO_TIME_ZONE, 0) == 1
        } catch (_: Exception) { false }
        output.text = buildString {
            append("گزارش محیط ورود — بدون اطلاعات حساب یا رمز\n\n")
            append("نسخه Android: ").append(android.os.Build.VERSION.RELEASE).append("\n")
            append("مدل دستگاه: ").append(android.os.Build.MANUFACTURER).append(" ").append(android.os.Build.MODEL).append("\n")
            append("WebView فعال: ").append(webViewInfo).append("\n")
            append("Chrome: ").append(packageVersion("com.android.chrome")).append("\n")
            append("Android System WebView: ").append(packageVersion("com.google.android.webview")).append("\n")
            append("Samsung Internet: ").append(packageVersion("com.sec.android.app.sbrowser")).append("\n")
            append("تاریخ و ساعت خودکار: ").append(if (autoTime) "روشن" else "خاموش").append("\n")
            append("منطقه زمانی خودکار: ").append(if (autoZone) "روشن" else "خاموش").append("\n")
            append("منطقه زمانی فعلی: ").append(TimeZone.getDefault().id).append("\n")
            append("زمان دستگاه: ").append(java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.US).format(java.util.Date())).append("\n\n")
            append("این گزارش فقط محیط نمایش/ورود را بررسی می‌کند؛ نتیجهٔ آن به‌تنهایی علت خطای منطقه‌ای را ثابت نمی‌کند.")
        }
    }

    private fun openMinecraftSettings() {
        try {
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:com.mojang.minecraftpe")))
        } catch (e: Exception) {
            output.text = "باز کردن تنظیمات Minecraft ناموفق بود: " + exceptionDetails(e)
        }
    }

    private fun launchMinecraft() {
        val intent = packageManager.getLaunchIntentForPackage("com.mojang.minecraftpe")
        if (intent == null) {
            output.text = "Minecraft با شناسهٔ معمول روی گوشی پیدا نشد؛ برنامه را از تنظیمات گوشی بررسی کن."
            return
        }
        try {
            startActivity(intent)
            output.text = "Minecraft اجرا شد. ورود حساب فقط از صفحهٔ رسمی خود بازی انجام می‌شود؛ این برنامه هیچ رمز یا توکنی وارد نمی‌کند."
        } catch (e: Exception) {
            output.text = "اجرای Minecraft ناموفق بود: ${exceptionDetails(e)}"
        }
    }

    @Suppress("DEPRECATION")
    private fun inspectMinecraftInstall() {
        val packageName = "com.mojang.minecraftpe"
        try {
            val info = packageManager.getPackageInfo(packageName, PackageManager.GET_SIGNATURES)
            val signatures = info.signatures.orEmpty()
            val fingerprints = signatures.map { signature ->
                val digest = MessageDigest.getInstance("SHA-256").digest(signature.toByteArray())
                digest.joinToString(":") { byte -> "%02X".format(byte) }
            }
            output.text = buildString {
                append("برنامهٔ Minecraft روی گوشی پیدا شد.\n")
                append("شناسهٔ بسته: ").append(packageName).append("\n")
                append("نسخه: ").append(info.versionName ?: "نامشخص").append("\n")
                append("کد نسخه: ").append(info.versionCode).append("\n")
                append("نصب‌کنندهٔ ثبت‌شده: ")
                append(packageManager.getInstallerPackageName(packageName) ?: "نامشخص / ثبت نشده").append("\n")
                append("اثر انگشت SHA-256 امضا: ")
                append(if (fingerprints.isEmpty()) "در دسترس نیست" else fingerprints.joinToString(" | "))
                append("\n\nاین اثر انگشت برای مقایسهٔ اصالت فایل است؛ به‌تنهایی رسمی‌بودن برنامه را اثبات نمی‌کند.")
            }
        } catch (_: PackageManager.NameNotFoundException) {
            output.text = "بستهٔ معمول Minecraft با شناسهٔ com.mojang.minecraftpe پیدا نشد. ممکن است شناسهٔ نسخهٔ نصب‌شده متفاوت باشد."
        } catch (e: Exception) {
            output.text = "خواندن اطلاعات نصب ناموفق بود: ${exceptionDetails(e)}"
        }
    }

    private fun vpnStatus(): String {
        return try {
            val manager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val network = manager.activeNetwork
            val capabilities = network?.let { manager.getNetworkCapabilities(it) }
            val vpnActive = capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true
            if (vpnActive) {
                "وضعیت مسیر: VPN روی گوشی فعال است. کشور خروجی (آلمان بودن) از این بررسی قابل تأیید نیست."
            } else {
                "وضعیت مسیر: VPN فعال روی اتصال فعلی شناسایی نشد. برای استفاده از مسیر آلمان، ابتدا VPN معتبر با سرور آلمان را در تنظیمات گوشی وصل کن."
            }
        } catch (e: Exception) {
            "وضعیت VPN قابل خواندن نیست: ${exceptionDetails(e)}"
        }
    }

    private fun exceptionDetails(error: Throwable): String {
        val parts = mutableListOf<String>()
        var current: Throwable? = error
        var depth = 0
        while (current != null && depth < 4) {
            val message = current.message?.take(180)
            parts.add(current.javaClass.simpleName + if (message.isNullOrBlank()) "" else ": " + message)
            current = current.cause
            depth++
        }
        return parts.joinToString(" <- ")
    }

    private fun runChecks() {
        output.text = "در حال بررسی DNS و HTTPS…"
        thread {
            val report = StringBuilder()
            report.append(vpnStatus()).append("\n\n")
            for (host in hosts) {
                report.append("\n").append(host).append("\n")
                try {
                    val addresses = InetAddress.getAllByName(host)
                    report.append("DNS: موفق — ")
                        .append(addresses.joinToString { it.hostAddress ?: "IP نامشخص" })
                        .append("\n")
                } catch (e: Exception) {
                    report.append("DNS: ناموفق — ").append(exceptionDetails(e)).append("\n")
                    continue
                }
                var connection: HttpsURLConnection? = null
                val startedAt = System.currentTimeMillis()
                try {
                    connection = (URL("https://$host/").openConnection() as HttpsURLConnection).apply {
                        requestMethod = "GET"
                        connectTimeout = 12000
                        readTimeout = 12000
                        instanceFollowRedirects = false
                        setRequestProperty("User-Agent", "TopLandHelper-NetworkCheck/1.1")
                    }
                    val status = connection.responseCode
                    report.append("HTTPS/TLS: برقرار — پاسخ HTTP ")
                        .append(status)
                        .append(" — زمان ")
                        .append(System.currentTimeMillis() - startedAt)
                        .append(" ms\n")
                } catch (e: Exception) {
                    report.append("HTTPS/TLS: ناموفق — ")
                        .append(exceptionDetails(e))
                        .append(" — زمان ")
                        .append(System.currentTimeMillis() - startedAt)
                        .append(" ms\n")
                } finally {
                    connection?.disconnect()
                }
            }
            report.append("\nتفسیر: دریافت هر پاسخ HTTP یعنی اتصال TLS برقرار شده؛ کدهای 401، 403 یا 404 به‌تنهایی وضعیت حساب را مشخص نمی‌کنند. این برنامه خودش VPN یا پراکسی آلمان ایجاد نمی‌کند؛ فقط فعال‌بودن VPN گوشی را تشخیص می‌دهد. کشور خروجی باید از داخل برنامهٔ VPN بررسی شود. خطاهای گواهی عمداً دور زده نمی‌شوند و این آزمایش محدودیت حساب را برطرف نمی‌کند.")
            runOnUiThread { output.text = report.toString() }
        }
    }
}
