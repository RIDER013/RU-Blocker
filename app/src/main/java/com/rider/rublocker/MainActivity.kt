package com.rider.rublocker

import android.app.Activity
import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.os.Process
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var output: TextView
    private lateinit var commandInput: EditText
    private val skyBlue = Color.rgb(135, 206, 250)

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(20), dp(8), dp(20), dp(8))
            background = ColorDrawable(Color.TRANSPARENT)
        }

        val heading = TextView(this).apply {
            text = "RU BLOCKER TERMINAL"
            textSize = 18f
            typeface = android.graphics.Typeface.MONOSPACE
            setTextColor(skyBlue)
            gravity = Gravity.CENTER
        }
        root.addView(heading, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = dp(10) })

        commandInput = EditText(this).apply {
            textSize = 16f
            typeface = android.graphics.Typeface.MONOSPACE
            setTextColor(skyBlue)
            setHintTextColor(Color.rgb(100, 170, 210))
            hint = "Type your command..."
            gravity = Gravity.CENTER
            setSingleLine(true)
            background = ColorDrawable(Color.TRANSPARENT)
            setPadding(0, dp(8), 0, dp(8))
            imeOptions = EditorInfo.IME_ACTION_DONE
            inputType = android.text.InputType.TYPE_CLASS_TEXT or
                android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
            setOnEditorActionListener { _, actionId, event ->
                if (actionId == EditorInfo.IME_ACTION_DONE ||
                    (event?.let { it.keyCode == android.view.KeyEvent.KEYCODE_ENTER &&
                        it.action == android.view.KeyEvent.ACTION_DOWN } == true)) {
                    runCommand(text.toString())
                    setText("")
                    true
                } else false
            }
        }
        root.addView(commandInput, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = dp(8) })

        val scroll = ScrollView(this).apply {
            isFillViewport = false
            background = ColorDrawable(Color.TRANSPARENT)
            clipToPadding = false
        }
        output = TextView(this).apply {
            textSize = 14f
            typeface = android.graphics.Typeface.MONOSPACE
            setTextColor(skyBlue)
            setLineSpacing(dp(5).toFloat(), 1f)
            gravity = Gravity.CENTER
            text = "RU Blocker [Android]\nTerminal ready. Type help.\n\n> "
        }
        scroll.addView(output)
        root.addView(scroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(300)
        ))

        setContentView(root)
    }

    private fun print(line: String) {
        output.append(line + "\n")
    }

    private fun runCommand(raw: String) {
        val command = raw.trim()
        if (command.isEmpty()) return
        print("> $command")
        val parts = command.split(Regex("\\s+"), limit = 2)
        when (parts[0].lowercase()) {
            "help" -> {
                print("apps                 list installed launchable apps")
                print("open <app name>      launch an app")
                print("activity             show recent foreground app activity")
                print("wallpaper            open wallpaper settings")
                print("clear                clear terminal")
                print("help                 show commands")
            }
            "apps" -> {
                val apps = launchableApps()
                print("Installed launchable apps: ${apps.size}")
                apps.forEach { print("- ${it.first}") }
            }
            "open" -> {
                val name = parts.getOrNull(1)?.trim()
                if (name.isNullOrEmpty()) {
                    print("Usage: open <app name>")
                } else {
                    val match = launchableApps().firstOrNull {
                        it.first.contains(name, ignoreCase = true)
                    }
                    if (match == null) print("App not found: $name")
                    else {
                        val launch = packageManager.getLaunchIntentForPackage(match.second)
                        if (launch == null) print("Cannot launch ${match.first}")
                        else {
                            print("Launching ${match.first}...")
                            startActivity(launch)
                        }
                    }
                }
            }
            "activity" -> showActivity()
            "wallpaper" -> {
                try {
                    startActivity(Intent(Intent.ACTION_SET_WALLPAPER))
                } catch (_: Exception) {
                    print("Wallpaper settings unavailable on this device.")
                }
            }
            "clear" -> output.text = "RU Blocker [Android]\nTerminal cleared.\n\n"
            else -> print("Unknown command. Type help.")
        }
        print("")
    }

    private fun launchableApps(): List<Pair<String, String>> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return packageManager.queryIntentActivities(intent, 0)
            .mapNotNull { info ->
                val activityInfo = info.activityInfo ?: return@mapNotNull null
                if (activityInfo.packageName == packageName) return@mapNotNull null
                info.loadLabel(packageManager).toString() to activityInfo.packageName
            }
            .distinctBy { it.second }
            .sortedBy { it.first.lowercase() }
    }

    private fun showActivity() {
        val appOps = getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), packageName
        )
        if (mode != AppOpsManager.MODE_ALLOWED) {
            print("Usage access permission is required.")
            print("Opening Android Usage Access settings...")
            try {
                startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
            } catch (_: Exception) {
                print("Open Settings > Special app access > Usage access.")
            }
            return
        }

        val manager = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val end = System.currentTimeMillis()
        val events = manager.queryEvents(end - 60 * 60 * 1000L, end)
        val event = UsageEvents.Event()
        var lastForeground: String? = null
        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            if (event.eventType == UsageEvents.Event.ACTIVITY_RESUMED ||
                event.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND) {
                lastForeground = event.packageName
            }
        }
        print("Recent foreground activity (last 60 min):")
        print(lastForeground ?: "No app activity event found.")
        print("Note: Android does not expose every background process or its internal work.")
    }
}
