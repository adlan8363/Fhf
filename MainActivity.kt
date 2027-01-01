package com.fpsdoctor.app

import android.app.Activity
import android.os.Bundle
import android.os.BatteryManager
import android.os.Build
import android.os.Debug
import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.io.RandomAccessFile
import java.util.Locale

class MainActivity : Activity() {
    private lateinit var ramView: TextView
    private lateinit var tempView: TextView
    private lateinit var deviceView: TextView
    private lateinit var adviceView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        render()
        refreshStats()
    }

    private fun render() {
        val scroll = ScrollView(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 24)
            setBackgroundColor(Color.rgb(8, 13, 18))
        }
        scroll.addView(root)

        fun text(value: String, size: Float, color: Int, bold: Boolean = false): TextView =
            TextView(this).apply {
                this.text = value
                textSize = size
                setTextColor(color)
                if (bold) setTypeface(null, android.graphics.Typeface.BOLD)
                setPadding(0, 8, 0, 8)
            }

        root.addView(text("FPS DOCTOR", 27f, Color.rgb(57, 255, 136), true))
        root.addView(text("ДИАГНОСТИКА ИГРОВОГО ТЕЛЕФОНА", 12f, Color.LTGRAY))
        root.addView(text("Показатели устройства", 19f, Color.WHITE, true))

        ramView = text("Оперативная память: —", 16f, Color.WHITE)
        tempView = text("Температура батареи: —", 16f, Color.WHITE)
        deviceView = text("Устройство: ${Build.MANUFACTURER} ${Build.MODEL}", 14f, Color.LTGRAY)
        root.addView(ramView)
        root.addView(tempView)
        root.addView(deviceView)

        val refresh = Button(this).apply {
            text = "ОБНОВИТЬ ДАННЫЕ"
            setTextColor(Color.BLACK)
            setBackgroundColor(Color.rgb(57, 255, 136))
            setOnClickListener { refreshStats() }
        }
        root.addView(refresh)

        root.addView(text("Проверка и советы", 19f, Color.WHITE, true))
        adviceView = text(
            "Нажми «ПРОВЕРИТЬ» — приложение покажет доступные показатели и базовые рекомендации.",
            15f, Color.LTGRAY
        )
        root.addView(adviceView)

        val check = Button(this).apply {
            text = "ПРОВЕРИТЬ"
            setTextColor(Color.BLACK)
            setBackgroundColor(Color.rgb(57, 255, 136))
            setOnClickListener { runCheck() }
        }
        root.addView(check)
        root.addView(text(
            "Важно: Android не даёт обычному приложению достоверно измерять FPS другой игры или разгонять GPU. Здесь показываются системные показатели, а не выдуманный FPS.",
            12f, Color.GRAY
        ))
        setContentView(scroll)
    }

    private fun refreshStats() {
        val am = getSystemService(Context.ACTIVITY_SERVICE) as android.app.ActivityManager
        val info = android.app.ActivityManager.MemoryInfo()
        am.getMemoryInfo(info)
        val total = info.totalMem / 1024 / 1024
        val avail = info.availMem / 1024 / 1024
        val used = total - avail
        ramView.text = "ОЗУ: занято примерно $used МБ из $total МБ (системная оценка)"

        val battery = registerReceiver(null, android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED))
        val tenths = battery?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1) ?: -1
        tempView.text = if (tenths >= 0) {
            "Температура батареи: ${String.format(Locale.US, "%.1f", tenths / 10.0)} °C"
        } else "Температура батареи: недоступна"

        deviceView.text = "Устройство: ${Build.MANUFACTURER} ${Build.MODEL} • Android ${Build.VERSION.RELEASE}"
    }

    private fun runCheck() {
        refreshStats()
        val am = getSystemService(Context.ACTIVITY_SERVICE) as android.app.ActivityManager
        val info = android.app.ActivityManager.MemoryInfo()
        am.getMemoryInfo(info)
        val freePct = if (info.totalMem > 0) info.availMem * 100 / info.totalMem else 0
        val tips = mutableListOf<String>()
        if (freePct < 15) tips.add("• Свободной ОЗУ мало. Перед игрой закрой ненужные приложения.")
        else tips.add("• По системной оценке свободной ОЗУ достаточно.")
        val battery = registerReceiver(null, android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED))
        val t = battery?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1) ?: -1
        if (t >= 400) tips.add("• Батарея горячая. Дай телефону остыть перед игрой.")
        else if (t >= 0) tips.add("• Температура батареи не выглядит высокой по этому измерению.")
        tips.add("• Для теста отключи энергосбережение и перезапусти игру.")
        tips.add("• Проверь, не включены ли запись экрана и плавающие окна.")
        tips.add("• Сравни плавность в тренировке после перезагрузки телефона.")
        adviceView.text = tips.joinToString("\n\n")
    }
}
