package com.rider.rublocker

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast

data class LaunchableApp(val label: String, val packageName: String)

class MainActivity : Activity() {
    private lateinit var selectedText: TextView
    private var apps: List<LaunchableApp> = emptyList()
    private var selected: LaunchableApp? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        apps = loadLaunchableApps()
        selected = loadSelected()
        buildScreen()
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
            text = "Select and open an installed app"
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

        root.addView(TextView(this).apply {
            text = "Android Accessibility cannot change another app's own UI transparency. RU Blocker does not draw outlines or overlays."
            textSize = 13f
            setTextColor(Color.LTGRAY)
            setPadding(4, 8, 4, 16)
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
                updateSelectedLabel()
                Toast.makeText(this@MainActivity, "Selected: " + selected!!.label, Toast.LENGTH_SHORT).show()
            }
        }
        root.addView(list, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))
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

    private fun updateSelectedLabel() {
        selectedText.text = selected?.let { "Selected: " + it.label }
            ?: "Selected: none — tap an app below"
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
