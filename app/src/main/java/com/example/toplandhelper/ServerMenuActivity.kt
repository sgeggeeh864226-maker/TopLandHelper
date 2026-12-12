package com.example.toplandhelper

import android.app.Activity
import android.app.AlertDialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import org.json.JSONArray
import org.json.JSONObject

class ServerMenuActivity : Activity() {
    private val servers = mutableListOf<Server>()
    private lateinit var list: LinearLayout
    private lateinit var status: TextView
    private val bg = Color.rgb(27, 38, 29)
    private val panel = Color.rgb(48, 65, 48)
    private val green = Color.rgb(83, 133, 55)
    private val light = Color.rgb(224, 238, 211)
    private val muted = Color.rgb(184, 203, 174)

    data class Server(val name: String, val host: String, val port: Int)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        loadServers()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 22, 20, 20)
            setBackgroundColor(bg)
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }
        root.addView(makeText("فهرست سرورها", 26f, Color.rgb(142, 194, 99), true))
        root.addView(makeText("منوی مستقل سرورهای ماینکرافت", 14f, muted))
        root.addView(Button(this).apply {
            text = "＋ افزودن سرور"
            isAllCaps = false
            setTextColor(Color.WHITE)
            setTypeface(typeface, Typeface.BOLD)
            background = solid(green, Color.rgb(37, 61, 34), 3)
            setOnClickListener { showServerDialog(null) }
        }, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

        list = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }
        val serverScroll = ScrollView(this).apply { addView(list) }
        root.addView(serverScroll, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        status = makeText("سرورها در همین گوشی ذخیره می‌شوند.", 13f, muted)
        root.addView(status)
        root.addView(Button(this).apply {
            text = "بازگشت"
            isAllCaps = false
            setOnClickListener { finish() }
        }, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        setContentView(root)
        renderServers()
    }

    private fun makeText(value: String, size: Float, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            gravity = Gravity.RIGHT
            textDirection = View.TEXT_DIRECTION_RTL
            if (bold) setTypeface(typeface, Typeface.BOLD)
            setPadding(0, 7, 0, 7)
        }

    private fun solid(color: Int, stroke: Int? = null, radius: Int = 0) =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius.toFloat()
            if (stroke != null) setStroke(2, stroke)
        }

    private fun loadServers() {
        val raw = getSharedPreferences("server_menu", MODE_PRIVATE).getString("servers", null)
        if (raw != null) try {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)
                servers.add(Server(item.getString("name"), item.getString("host"), item.getInt("port")))
            }
        } catch (_: Exception) { servers.clear() }
        if (servers.isEmpty()) {
            servers.add(Server("TopLand", "play.toplandmc.ir", 19132))
            saveServers()
        }
    }

    private fun saveServers() {
        val array = JSONArray()
        servers.forEach { array.put(JSONObject().put("name", it.name).put("host", it.host).put("port", it.port)) }
        getSharedPreferences("server_menu", MODE_PRIVATE).edit().putString("servers", array.toString()).apply()
    }

    private fun renderServers() {
        list.removeAllViews()
        if (servers.isEmpty()) list.addView(makeText("هنوز سروری اضافه نشده است.", 15f, light))
        servers.forEachIndexed { index, server ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(14, 10, 14, 12)
                background = solid(panel, Color.rgb(79, 105, 73), 3)
                layoutDirection = View.LAYOUT_DIRECTION_RTL
            }
            card.addView(makeText(server.name, 18f, Color.rgb(177, 218, 139), true))
            card.addView(TextView(this).apply {
                text = "${server.host}:${server.port}"
                textSize = 14f
                setTextColor(light)
                gravity = Gravity.LEFT
                textDirection = View.TEXT_DIRECTION_LTR
            })
            val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            fun action(label: String, callback: () -> Unit) {
                actions.addView(Button(this).apply {
                    text = label
                    textSize = 12f
                    isAllCaps = false
                    setOnClickListener { callback() }
                }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            }
            action("اتصال") { connect(server) }
            action("ویرایش") { showServerDialog(index) }
            action("حذف") {
                AlertDialog.Builder(this).setMessage("سرور «${server.name}» حذف شود؟")
                    .setNegativeButton("انصراف", null)
                    .setPositiveButton("حذف") { _, _ ->
                        servers.removeAt(index)
                        saveServers()
                        renderServers()
                        status.text = "سرور حذف شد."
                    }.show()
            }
            card.addView(actions)
            val params = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            params.setMargins(0, 10, 0, 4)
            list.addView(card, params)
        }
    }

    private fun showServerDialog(index: Int?) {
        val existing = index?.let { servers[it] }
        val fields = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(22, 8, 22, 0) }
        fun field(hintText: String, value: String, numeric: Boolean = false): EditText {
            val input = EditText(this).apply {
                hint = hintText
                setText(value)
                setSingleLine(true)
                textDirection = View.TEXT_DIRECTION_LTR
                if (numeric) inputType = android.text.InputType.TYPE_CLASS_NUMBER
            }
            fields.addView(input)
            return input
        }
        val name = field("نام سرور", existing?.name ?: "")
        val host = field("نشانی سرور", existing?.host ?: "")
        val port = field("پورت", (existing?.port ?: 19132).toString(), true)
        val dialog = AlertDialog.Builder(this)
            .setTitle(if (existing == null) "افزودن سرور" else "ویرایش سرور")
            .setView(fields).setNegativeButton("انصراف", null).setPositiveButton("ذخیره", null).create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val n = name.text.toString().trim()
                val h = host.text.toString().trim()
                val p = port.text.toString().toIntOrNull()
                if (n.isBlank() || h.isBlank() || p == null || p !in 1..65535) {
                    status.text = "نام، نشانی یا پورت معتبر نیست."
                    return@setOnClickListener
                }
                val item = Server(n, h, p)
                if (index == null) servers.add(item) else servers[index] = item
                saveServers()
                renderServers()
                status.text = "سرور روی گوشی ذخیره شد."
                dialog.dismiss()
            }
        }
        dialog.show()
    }

    private fun addToMinecraft(server: Server) {
        val link = "minecraft://?addExternalServer=" + Uri.encode(server.name) + "|" + server.host + ":" + server.port
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(link)).apply { setPackage("com.mojang.minecraftpe") }
            startActivity(intent)
            status.text = "درخواست افزودن " + server.name + " به فهرست Minecraft فرستاده شد. سپس فهرست سرورها را در بازی بررسی کن."
        } catch (_: ActivityNotFoundException) {
            status.text = "Minecraft نصب نیست یا پیوند افزودن سرور را نمی‌پذیرد."
        } catch (e: Exception) {
            status.text = "افزودن سرور ناموفق بود: " + e.javaClass.simpleName
        }
    }

    private fun openMinecraftServers() {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("minecraft://openServersTab")).apply { setPackage("com.mojang.minecraftpe") }
            startActivity(intent)
            status.text = "درخواست بازکردن فهرست سرورهای Minecraft فرستاده شد."
        } catch (e: Exception) {
            status.text = "بازکردن فهرست سرورها ممکن نشد: " + e.javaClass.simpleName
        }
    }

    private fun connect(server: Server) {
        val link = "minecraft://connect/?serverUrl=" + Uri.encode(server.host) + "&serverPort=" + server.port
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(link)).apply { setPackage("com.mojang.minecraftpe") }
            startActivity(intent)
            status.text = "درخواست اتصال آزمایشی برای " + server.name + " فرستاده شد."
        } catch (_: ActivityNotFoundException) {
            status.text = "Minecraft نصب نیست یا این فرمان را نمی‌پذیرد."
        } catch (e: Exception) {
            status.text = "ارسال درخواست ناموفق بود: " + e.javaClass.simpleName
        }
    }
}
