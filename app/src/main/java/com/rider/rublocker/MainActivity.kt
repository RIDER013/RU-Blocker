package com.rider.rublocker

import android.accessibilityservice.AccessibilityServiceInfo
import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.accessibility.AccessibilityManager
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast

data class LaunchableApp(val label: String, val packageName: String)

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var selectedText: TextView
    private var apps: List<LaunchableApp> = emptyList()
    private var selected: LaunchableApp? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        apps = loadLaunchableApps()
        selected = loadSelected()
        buildScreen()
        refreshStatus()
    }

    override fun onResume() {
        super.onResume()
        if (::status.isInitialized) refreshStatus()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 24)
            setBackgroundColor(Color.rgb(12, 16, 24))
        }
        root.addView(TextView(this).apply {
            text = "RU BLOCKER"
            textSize = 26f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }, matchWrap())
        root.addView(TextView(this).apply {
            text = "X-Ray UI • Select an app to inspect its visible interface"
            textSize = 14f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 18)
        }, matchWrap())

        selectedText = TextView(this).apply {
            textSize = 15f
            setTextColor(Color.rgb(80, 220, 255))
            setPadding(4, 8, 4, 12)
        }
        root.addView(selectedText, matchWrap())

        status = TextView(this).apply {
            textSize = 14f
            setTextColor(Color.WHITE)
            setPadding(4, 8, 4, 12)
        }
        root.addView(status, matchWrap())

        root.addView(Button(this).apply {
            text = "Enable X-Ray Accessibility"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        }, matchWrap())

        root.addView(Button(this).apply {
            text = "Open Selected App"
            setOnClickListener { openSelectedApp() }
        }, matchWrap())

        root.addView(TextView(this).apply {
            text = "Installed apps"
            textSize = 18f
            setTextColor(Color.WHITE)
            setPadding(4, 18, 4, 8)
        }, matchWrap())

        val list = ListView(this).apply {
            dividerHeight = 1
            setBackgroundColor(Color.rgb(22, 28, 40))
            adapter = object : ArrayAdapter<String>(
                this@MainActivity,
                android.R.layout.simple_list_item_1,
                apps.map { it.label }
            ) {
                override fun getView(position: Int, convertView: android.view.View?, parent: android.view.ViewGroup): android.view.View {
                    return super.getView(position, convertView, parent).also {
                        (it as TextView).setTextColor(Color.WHITE)
                        it.textSize = 16f
                    }
                }
            }
            setOnItemClickListener { _, _, position, _ ->
                selected = apps[position]
                saveSelected(selected!!)
                refreshStatus()
                Toast.makeText(this@MainActivity, "Selected: " + selected!!.label, Toast.LENGTH_SHORT).show()
            }
        }
        root.addView(list, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        root.addView(TextView(this).apply {
            text = "X-Ray outlines visible, accessible UI elements. It does not reveal private source code or hidden app internals."
            textSize = 12f
            setTextColor(Color.LTGRAY)
            setPadding(4, 12, 4, 4)
        }, matchWrap())
        setContentView(root)
        updateSelectedLabel()
    }

    private fun loadLaunchableApps(): List<LaunchableApp> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return packageManager.queryIntentActivities(intent, PackageManager.MATCH_ALL)
            .mapNotNull { resolve ->
                val info = resolve.activityInfo ?: return@mapNotNull null
                if (info.packageName == packageName) return@mapNotNull null
                LaunchableApp(resolve.loadLabel(packageManager).toString(), info.packageName)
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
    }

    private fun refreshStatus() {
        updateSelectedLabel()
        status.text = if (isServiceEnabled()) {
            "Service status: ENABLED\nOpen the selected app to see its X-Ray overlay."
        } else {
            "Service status: NOT ENABLED\nTap above, then enable “RU Blocker X-Ray”."
        }
    }

    private fun updateSelectedLabel() {
        selectedText.text = selected?.let { "Selected: " + it.label }
            ?: "Selected: none — tap an app below"
    }

    private fun isServiceEnabled(): Boolean {
        val manager = getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
        return manager.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
            .any {
                val component = ComponentName(
                    it.resolveInfo.serviceInfo.packageName,
                    it.resolveInfo.serviceInfo.name
                )
                component.packageName == packageName &&
                    component.className == XRayAccessibilityService::class.java.name
            }
    }

    private fun openSelectedApp() {
        val app = selected
        if (app == null) {
            Toast.makeText(this, "Select an app first", Toast.LENGTH_SHORT).show()
            return
        }
        val launch = packageManager.getLaunchIntentForPackage(app.packageName)
        if (launch == null) {
            Toast.makeText(this, "This app cannot be launched", Toast.LENGTH_SHORT).show()
        } else startActivity(launch)
    }

    private fun saveSelected(app: LaunchableApp) {
        getSharedPreferences(XRayAccessibilityService.PREFS, MODE_PRIVATE).edit()
            .putString(XRayAccessibilityService.KEY_TARGET, app.packageName).apply()
    }

    private fun loadSelected(): LaunchableApp? {
        val pkg = getSharedPreferences(XRayAccessibilityService.PREFS, MODE_PRIVATE)
            .getString(XRayAccessibilityService.KEY_TARGET, null) ?: return null
        return apps.firstOrNull { it.packageName == pkg }
    }

    private fun matchWrap() = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        LinearLayout.LayoutParams.WRAP_CONTENT
    )
}
