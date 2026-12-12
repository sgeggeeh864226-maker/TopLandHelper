package com.example.toplandhelper

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var hostInput: EditText
    private lateinit var portInput: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(28, 36, 28, 24)
        }

        fun addText(value: String, size: Float = 16f) {
            page.addView(TextView(this).apply {
                text = value
                textSize = size
                setPadding(0, 8, 0, 8)
            }, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        }

        fun addButton(label: String, action: () -> Unit) {
            page.addView(Button(this).apply {
                text = label
                setOnClickListener { action() }
            }, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        }

        addText("TopLand Helper", 25f)
        addText("Minecraft Bedrock • Android")
        addText("Server name")
        val nameInput = EditText(this).apply {
            setText("TopLand")
            setSingleLine(true)
        }
        page.addView(nameInput)

        addText("Server address")
        hostInput = EditText(this).apply {
            setText("play.toplandmc.ir")
            setSingleLine(true)
        }
        page.addView(hostInput)

        addText("Port")
        portInput = EditText(this).apply {
            setText("19132")
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
            setSingleLine(true)
        }
        page.addView(portInput)

        addButton("Open Minecraft") { launchMinecraft() }
        addButton("Open Servers tab") { sendMinecraftLink("minecraft://openServersTab") }
        addButton("Add TopLand server") {
            val name = nameInput.text.toString().trim()
            val host = hostInput.text.toString().trim().lowercase()
            val port = portInput.text.toString().trim()
            if (name.isBlank() || host.isBlank() || port.toIntOrNull() !in 1..65535) {
                showStatus("Please enter a server name, host, and valid port.")
            } else {
                val link = "minecraft://?addExternalServer=${Uri.encode(name)}|${Uri.encode(host)}:$port"
                sendMinecraftLink(link)
            }
        }
        addButton("Connect to server") {
            val host = hostInput.text.toString().trim().lowercase()
            val port = portInput.text.toString().trim()
            if (host.isBlank() || port.toIntOrNull() !in 1..65535) {
                showStatus("Please enter a valid host and port.")
            } else {
                val link = "minecraft://connect/?serverUrl=${Uri.encode(host)}&serverPort=$port"
                sendMinecraftLink(link)
            }
        }

        status = TextView(this).apply {
            textSize = 14f
            setPadding(0, 18, 0, 0)
            text = "Ready. Choose an action."
        }
        page.addView(status, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        addText("Note: this helper cannot bypass Microsoft/Xbox sign-in requirements.", 13f)

        setContentView(page)
    }

    private fun launchMinecraft() {
        val launch = packageManager.getLaunchIntentForPackage("com.mojang.minecraftpe")
        if (launch == null) {
            showStatus("Minecraft package was not found. Check that Minecraft is installed.")
            return
        }
        try {
            startActivity(launch)
            showStatus("Minecraft launch request sent.")
        } catch (e: Exception) {
            showStatus("Could not launch Minecraft: ${e.javaClass.simpleName}")
        }
    }

    private fun sendMinecraftLink(link: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(link)).apply {
                setPackage("com.mojang.minecraftpe")
            }
            startActivity(intent)
            showStatus("Request handed to Minecraft. Check the game screen.")
        } catch (e: ActivityNotFoundException) {
            showStatus("Minecraft did not accept this link on this installation.")
        } catch (e: Exception) {
            showStatus("Request failed: ${e.javaClass.simpleName}")
        }
    }

    private fun showStatus(message: String) {
        if (::status.isInitialized) status.text = message
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}