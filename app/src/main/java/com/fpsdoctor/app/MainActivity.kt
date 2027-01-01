package com.fpsdoctor.app

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.graphics.Color
import android.os.Bundle
import android.widget.*

class MainActivity : Activity() {

    private lateinit var ram: TextView
    private lateinit var temp: TextView
    private lateinit var result: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(30, 35, 30, 30)
            setBackgroundColor(Color.rgb(8, 13, 18))
        }

        fun label(text: String, size: Float, color: Int): TextView {
            return TextView(this).apply {
                this.text = text
                textSize = size
                setTextColor(color)
                setPadding(0, 15, 0, 15)
            }
        }

        layout.addView(label("FPS DOCTOR", 30f, Color.rgb(57,255,136)))
        layout.addView(label("ТВОЙ ИГРОВОЙ ПОМОЩНИК", 14f, Color.WHITE))

        ram = label("Оперативная память: —", 17f, Color.WHITE)
        temp = label("Температура: —", 17f, Color.WHITE)
        result = label("Ожидание диагностики...", 15f, Color.LTGRAY)

        layout.addView(ram)
        layout.addView(temp)

        val refresh = Button(this).apply {
            text = "ОБНОВИТЬ ДАННЫЕ"
            setOnClickListener { updateData() }
        }

        val check = Button(this).apply {
            text = "ДИАГНОСТИКА"
            setOnClickListener { diagnose() }
        }

        layout.addView(refresh)
        layout.addView(check)
        layout.addView(label("РЕЗУЛЬТАТ", 20f, Color.rgb(57,255,136)))
        layout.addView(result)

        layout.addView(label(
            "FPS другой игры напрямую не измеряется. Приложение анализирует доступные системные показатели.",
            12f, Color.GRAY
        ))

        setContentView(layout)
        updateData()
    }

    private fun updateData() {
        val manager = getSystemService(Context.ACTIVITY_SERVICE)
                as ActivityManager

        val memory = ActivityManager.MemoryInfo()
        manager.getMemoryInfo(memory)

        val total = memory.totalMem / 1024 / 1024
        val free = memory.availMem / 1024 / 1024
        val used = total - free

        ram.text = "ОЗУ: $used МБ занято из $total МБ"

        val battery = registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )

        val temperature =
            battery?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1) ?: -1

        temp.text = if (temperature >= 0)
            "Температура батареи: ${temperature / 10.0} °C"
        else "Температура: недоступна"
    }

    private fun diagnose() {
        updateData()

        val manager = getSystemService(Context.ACTIVITY_SERVICE)
                as ActivityManager

        val memory = ActivityManager.MemoryInfo()
        manager.getMemoryInfo(memory)

        val freePercent =
            memory.availMem * 100 / memory.totalMem

        result.text = if (freePercent < 15) {
            "Мало свободной ОЗУ. Закрой ненужные приложения перед игрой."
        } else {
            "Свободной ОЗУ достаточно по системной оценке. Проверь энергосбережение и фоновые приложения."
        }
    }
}
