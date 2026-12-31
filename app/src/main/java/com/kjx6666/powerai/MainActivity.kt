package com.kjx6666.powerai

import android.app.Activity
import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val apps = listOf(
        AiApp("ChatGPT", "com.openai.chatgpt"),
        AiApp("Gemini", "com.google.android.apps.bard"),
        AiApp("豆包", "com.larus.nova")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("powerai", MODE_PRIVATE)
        val savedPackage = prefs.getString("default_ai", apps.first().packageName)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 36, 28, 28)
            gravity = Gravity.TOP
        }

        val title = TextView(this).apply {
            text = "PowerAI"
            textSize = 28f
            setTypeface(null, Typeface.BOLD)
        }
        root.addView(title)

        val subtitle = TextView(this).apply {
            text = "选择长按电源键后希望启动的 AI（接管功能仍需设备验证）"
            textSize = 14f
            setPadding(0, 12, 0, 24)
        }
        root.addView(subtitle)

        val group = RadioGroup(this).apply { orientation = RadioGroup.VERTICAL }
        apps.forEach { app ->
            val radio = RadioButton(this).apply {
                text = app.name
                textSize = 18f
                tag = app.packageName
                isChecked = app.packageName == savedPackage
                setPadding(0, 12, 0, 12)
            }
            group.addView(radio)
        }
        root.addView(group)

        val saveButton = Button(this).apply {
            text = "保存默认 AI"
            setOnClickListener {
                val selected = group.findViewById<RadioButton>(group.checkedRadioButtonId)
                val pkg = selected?.tag as? String
                if (pkg != null) {
                    prefs.edit().putString("default_ai", pkg).apply()
                    Toast.makeText(this@MainActivity, "已保存默认 AI", Toast.LENGTH_SHORT).show()
                }
            }
        }
        root.addView(saveButton)

        val launchButton = Button(this).apply {
            text = "立即启动默认 AI"
            setOnClickListener {
                val pkg = prefs.getString("default_ai", apps.first().packageName)
                    ?: apps.first().packageName
                launchAi(pkg)
            }
        }
        root.addView(launchButton)

        val note = TextView(this).apply {
            text = "说明：当前版本先完成默认 AI 设置和应用启动。Android/OriginOS 是否允许第三方应用接管长按电源键，需要后续实机测试；本版本尚未接管电源键。"
            textSize = 13f
            setPadding(0, 24, 0, 0)
        }
        root.addView(note)

        setContentView(root)
    }

    private fun launchAi(packageName: String) {
        val intent = packageManager.getLaunchIntentForPackage(packageName)
        if (intent == null) {
            Toast.makeText(this, "未检测到该 AI 应用，请先安装或检查应用包名", Toast.LENGTH_LONG).show()
            return
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)
    }

    private data class AiApp(val name: String, val packageName: String)
}
