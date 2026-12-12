package com.example.toplandhelper

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import kotlin.concurrent.thread

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var hostInput: EditText
    private lateinit var portInput: EditText
    private var lastTestLabel: String = "هنوز آزمایشی اجرا نشده"
    private var lastTestOutcome: String = "ثبت نشده"

    private val bg = Color.rgb(27, 38, 29)
    private val panel = Color.rgb(48, 65, 48)
    private val green = Color.rgb(83, 133, 55)
    private val light = Color.rgb(224, 238, 211)
    private val muted = Color.rgb(184, 203, 174)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(22, 24, 22, 24)
            background = solid(bg)
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }

        fun addText(value: String, size: Float = 16f, color: Int = light, bold: Boolean = false) {
            page.addView(TextView(this).apply {
                text = value
                textSize = size
                setTextColor(color)
                gravity = Gravity.RIGHT
                textDirection = View.TEXT_DIRECTION_RTL
                if (bold) setTypeface(typeface, Typeface.BOLD)
                setPadding(0, 9, 0, 9)
            }, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        }

        fun addField(label: String, initial: String, numeric: Boolean = false): EditText {
            addText(label, 14f, muted, true)
            val field = EditText(this).apply {
                setText(initial)
                textSize = 16f
                setTextColor(Color.WHITE)
                setHintTextColor(muted)
                setSingleLine(true)
                gravity = Gravity.RIGHT or Gravity.CENTER_VERTICAL
                textDirection = View.TEXT_DIRECTION_LTR
                layoutDirection = View.LAYOUT_DIRECTION_LTR
                setPadding(14, 10, 14, 10)
                background = solid(Color.rgb(34, 47, 35), Color.rgb(103, 133, 91), 2)
                if (numeric) inputType = android.text.InputType.TYPE_CLASS_NUMBER
            }
            page.addView(field, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            return field
        }

        fun addButton(label: String, action: () -> Unit) {
            page.addView(Button(this).apply {
                text = label
                textSize = 15f
                setTextColor(Color.WHITE)
                typeface = Typeface.DEFAULT_BOLD
                isAllCaps = false
                gravity = Gravity.CENTER
                setPadding(10, 12, 10, 12)
                background = solid(green, Color.rgb(37, 61, 34), 3)
                setOnClickListener { action() }
            }, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        }

        addText("ماینکرفت", 27f, Color.rgb(142, 194, 99), true)
        addText("دستیار اتصال به سرور", 18f, light, true)
        addText("سبک بلوکی • نسخهٔ اندروید", 12f, muted)
        
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 12, 16, 16)
            background = solid(panel, Color.rgb(79, 105, 73), 3)
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }
        page.addView(card, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

        fun cardText(value: String, size: Float = 14f, color: Int = light, bold: Boolean = false) {
            card.addView(TextView(this).apply {
                text = value
                textSize = size
                setTextColor(color)
                gravity = Gravity.RIGHT
                textDirection = View.TEXT_DIRECTION_RTL
                if (bold) setTypeface(typeface, Typeface.BOLD)
                setPadding(0, 7, 0, 7)
            })
        }

        cardText("تنظیمات سرور", 17f, Color.rgb(177, 218, 139), true)
        cardText("نام سرور")
        val nameInput = EditText(this).apply {
            setText("TopLand")
            setSingleLine(true)
            textDirection = View.TEXT_DIRECTION_RTL
            gravity = Gravity.RIGHT
            setTextColor(Color.WHITE)
            background = solid(Color.rgb(34, 47, 35), Color.rgb(103, 133, 91), 2)
            setPadding(12, 8, 12, 8)
        }
        card.addView(nameInput, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

        cardText("نشانی سرور")
        hostInput = EditText(this).apply {
            setText("play.toplandmc.ir")
            setSingleLine(true)
            textDirection = View.TEXT_DIRECTION_LTR
            layoutDirection = View.LAYOUT_DIRECTION_LTR
            gravity = Gravity.LEFT or Gravity.CENTER_VERTICAL
            setTextColor(Color.WHITE)
            background = solid(Color.rgb(34, 47, 35), Color.rgb(103, 133, 91), 2)
            setPadding(12, 8, 12, 8)
        }
        card.addView(hostInput, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

        cardText("درگاه (پورت)")
        portInput = EditText(this).apply {
            setText("19132")
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
            setSingleLine(true)
            textDirection = View.TEXT_DIRECTION_LTR
            layoutDirection = View.LAYOUT_DIRECTION_LTR
            gravity = Gravity.LEFT or Gravity.CENTER_VERTICAL
            setTextColor(Color.WHITE)
            background = solid(Color.rgb(34, 47, 35), Color.rgb(103, 133, 91), 2)
            setPadding(12, 8, 12, 8)
        }
        card.addView(portInput, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

        addText("عملیات", 17f, Color.rgb(177, 218, 139), true)
        addButton("آزمایش اتصال Microsoft و Xbox") {\n            startActivity(Intent(this, MicrosoftRouteCheckActivity::class.java))\n        }\n        addButton("بررسی فایل‌های داخلی Minecraft") {
            startActivity(Intent(this, ApkInspectorActivity::class.java))
        }
        addButton("باز کردن منوی سرور مستقل") {
            startActivity(Intent(this, ServerMenuActivity::class.java))
        }
        addButton("باز کردن ماینکرافت") { launchMinecraft() }
        addButton("رفتن به فهرست سرورها") { sendMinecraftLink("minecraft://openServersTab", "باز کردن فهرست سرورها") }
        addButton("افزودن سرور با روش رسمی Minecraft") {
            val name = nameInput.text.toString().trim()
            val host = hostInput.text.toString().trim().lowercase()
            val port = portInput.text.toString().trim().toIntOrNull()
            if (name.isBlank() || host.isBlank() || port == null || port !in 1..65535 ||
                host.contains("|") || host.contains("/") || host.contains(" ")) {
                showStatus("لطفاً نام، نشانی و پورت معتبر وارد کن.")
            } else {
                // Official Bedrock deep link; the pipe separates name from address.
                val link = "minecraft://?addExternalServer=${Uri.encode(name)}|$host:$port"
                sendMinecraftLink(link, "افزودن سرور با روش رسمی Minecraft")
            }
        }
        addButton("اتصال به سرور") {
            val host = hostInput.text.toString().trim().lowercase()
            val port = portInput.text.toString().trim()
            if (host.isBlank() || port.toIntOrNull() !in 1..65535) {
                showStatus("نشانی یا پورت معتبر نیست.")
            } else {
                val link = "minecraft://connect/?serverUrl=${Uri.encode(host)}&serverPort=$port"
                sendMinecraftLink(link, "اتصال مستقیم با اسلش")
            }
        }

        addButton("اتصال آزمایشی (روش جایگزین)") {
            val host = hostInput.text.toString().trim().lowercase()
            val port = portInput.text.toString().trim()
            if (host.isBlank() || port.toIntOrNull() !in 1..65535) {
                showStatus("نشانی یا پورت معتبر نیست.")
            } else {
                val link = "minecraft://connect?serverUrl=${Uri.encode(host)}&serverPort=$port"
                sendMinecraftLink(link, "اتصال مستقیم بدون اسلش")
            }
        }

        addButton("بررسی اینترنت و نشانی سرور") {
            diagnoseNetwork(hostInput.text.toString().trim())
        }

        addButton("آزمایش ارتباط UDP ماینکرافت") {
            val host = hostInput.text.toString().trim()
            val port = portInput.text.toString().trim().toIntOrNull()
            if (host.isBlank() || port == null || port !in 1..65535) {
                showStatus("نشانی یا پورت معتبر نیست.")
            } else {
                diagnoseBedrockUdp(host, port)
            }
        }

        addText("ثبت نتیجهٔ آزمایش", 17f, Color.rgb(177, 218, 139), true)
        addText("بعد از برگشت از ماینکرافت، نتیجهٔ همان روش را ثبت کن تا بفهمیم کدام فرمان پذیرفته می‌شود.", 13f, muted)
        addButton("نتیجه: منوی سرورها باز شد") { recordTestOutcome("موفق: منوی سرورها باز شد") }
        addButton("نتیجه: هیچ اتفاقی نیفتاد") { recordTestOutcome("ناموفق: هیچ اتفاقی نیفتاد") }
        addButton("نتیجه: ماینکرافت خطا داد") { recordTestOutcome("ناموفق: بازی خطا نشان داد") }
        addButton("نمایش گزارش آزمایش‌ها") {
            showStatus("گزارش آخرین آزمایش:\nروش: $lastTestLabel\nنتیجهٔ ثبت‌شده: $lastTestOutcome\nتوجه: این گزارش فقط رفتار فرمان را ثبت می‌کند و قفل حساب یا محدودیت شبکه را باز نمی‌کند.")
        }

        status = TextView(this).apply {
            textSize = 14f
            setTextColor(Color.rgb(210, 224, 197))
            gravity = Gravity.RIGHT
            textDirection = View.TEXT_DIRECTION_RTL
            setPadding(0, 16, 0, 8)
            text = "آماده‌ام؛ یک عملیات را انتخاب کن."
        }
        page.addView(status, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        addText("این برنامه نیاز به ورود حساب مایکروسافت/ایکس‌باکس را دور نمی‌زند.", 12f, muted)

        val scroll = ScrollView(this).apply {
            setFillViewport(true)
            addView(page)
            setBackgroundColor(bg)
        }
        setContentView(scroll)
    }

    private fun solid(color: Int, stroke: Int? = null, radius: Int = 0): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius.toFloat()
            if (stroke != null) setStroke(2, stroke)
        }

    private fun diagnoseNetwork(host: String) {
        if (host.isBlank()) {
            showStatus("اول نشانی سرور را وارد کن.")
            return
        }
        showStatus("در حال بررسی اینترنت و پیدا کردن نشانی سرور…")
        thread {
            val networkState = try {
                val cm = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
                val network = cm.activeNetwork
                val caps = if (network != null) cm.getNetworkCapabilities(network) else null
                when {
                    caps == null -> "اتصال فعال به اینترنت پیدا نشد."
                    !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) -> "شبکهٔ فعلی قابلیت اینترنت را اعلام نمی‌کند."
                    Build.VERSION.SDK_INT >= 23 && !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) -> "شبکه وجود دارد، اما دسترسی کامل اینترنت تأیید نشده است."
                    else -> "اتصال اینترنت در گوشی برقرار است."
                }
            } catch (e: Exception) {
                "وضعیت اینترنت قابل بررسی نبود."
            }
            val dnsState = try {
                val addresses = java.net.InetAddress.getAllByName(host)
                if (addresses.isNotEmpty()) "نشانی سرور پیدا شد: " + addresses.joinToString { it.hostAddress }
                else "برای این نشانی، پاسخ DNS پیدا نشد."
            } catch (e: Exception) {
                "نام سرور پیدا نشد؛ DNS یا دسترسی شبکه ممکن است مشکل داشته باشد."
            }
            runOnUiThread {
                showStatus("نتیجهٔ بررسی:\n" + networkState + "\n" + dnsState + "\nاین آزمایش فقط اینترنت و DNS را بررسی می‌کند؛ اتصال UDP بازی را تضمین نمی‌کند.")
            }
        }
    }
    private fun diagnoseBedrockUdp(host: String, port: Int) {
        showStatus("در حال آزمایش ارتباط UDP با سرور…")
        thread {
            val result = try {
                val address = java.net.InetAddress.getAllByName(host).firstOrNull()
                    ?: throw java.net.UnknownHostException(host)
                val magic = byteArrayOf(
                    0x00, 0xff.toByte(), 0xff.toByte(), 0x00,
                    0xfe.toByte(), 0xfe.toByte(), 0xfe.toByte(), 0xfe.toByte(),
                    0xfd.toByte(), 0xfd.toByte(), 0xfd.toByte(), 0xfd.toByte(),
                    0x12, 0x34, 0x56, 0x78
                )
                val timestamp = System.currentTimeMillis()
                val packetData = java.nio.ByteBuffer.allocate(33)
                    .order(java.nio.ByteOrder.BIG_ENDIAN)
                    .put(0x01.toByte())
                    .putLong(timestamp)
                    .put(magic)
                    .putLong(timestamp xor 0x5A5A5A5A5A5A5A5AL)
                    .array()

                java.net.DatagramSocket().use { socket ->
                    socket.soTimeout = 2500
                    val packet = java.net.DatagramPacket(packetData, packetData.size, address, port)
                    socket.send(packet)
                    val responseData = ByteArray(2048)
                    val response = java.net.DatagramPacket(responseData, responseData.size)
                    socket.receive(response)
                    if (response.length > 0 && responseData[0] == 0x1c.toByte()) {
                        "پاسخ معتبر RakNet از سرور دریافت شد؛ ارتباط UDP تا سرور برقرار است."
                    } else {
                        "از سرور پاسخ UDP دریافت شد، اما پاسخ استاندارد شناسایی ماینکرافت نبود."
                    }
                }
            } catch (e: java.net.SocketTimeoutException) {
                "در زمان آزمایش پاسخی از UDP سرور دریافت نشد. ممکن است UDP مسدود باشد، سرور پاسخ ندهد یا نشانی/پورت اشتباه باشد."
            } catch (e: Exception) {
                "آزمایش UDP انجام نشد: ${e.javaClass.simpleName}"
            }
            runOnUiThread {
                showStatus(result + "\\nاین آزمایش ورود حساب مایکروسافت را بررسی نمی‌کند.")
            }
        }
    }

    private fun launchMinecraft() {
        val launch = packageManager.getLaunchIntentForPackage("com.mojang.minecraftpe")
        if (launch == null) {
            showStatus("برنامهٔ ماینکرافت پیدا نشد؛ نصب بودن آن را بررسی کن.")
            return
        }
        try {
            startActivity(launch)
            showStatus("درخواست باز کردن ماینکرافت فرستاده شد.")
        } catch (e: Exception) {
            showStatus("باز کردن ماینکرافت ناموفق بود: ${e.javaClass.simpleName}")
        }
    }

    private fun recordTestOutcome(outcome: String) {
        lastTestOutcome = outcome
        showStatus("نتیجه ثبت شد.\nروش: $lastTestLabel\n$outcome")
    }

    private fun sendMinecraftLink(link: String, testLabel: String = "فرمان ناشناخته") {
        lastTestLabel = testLabel
        lastTestOutcome = "هنوز نتیجه ثبت نشده"
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(link)).apply {
                setPackage("com.mojang.minecraftpe")
            }
            startActivity(intent)
            showStatus("فرمان به ماینکرافت فرستاده شد؛ نتیجه را در بازی بررسی کن.")
        } catch (e: ActivityNotFoundException) {
            showStatus("ماینکرافت این فرمان را در این نسخه نپذیرفت.")
        } catch (e: Exception) {
            showStatus("ارسال فرمان ناموفق بود: ${e.javaClass.simpleName}")
        }
    }

    private fun showStatus(message: String) {
        if (::status.isInitialized) status.text = message
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}
