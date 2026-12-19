package com.rc.calculadoradeganhos

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.LinearLayout
import android.widget.TextView
import java.util.regex.Pattern

class RideAccessibilityService : AccessibilityService() {

    private var windowManager: WindowManager? = null
    private var overlayView: LinearLayout? = null
    private val handler = Handler(Looper.getMainLooper())
    private var hideRunnable: Runnable? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        val root = rootInActiveWindow ?: return
        val texts = mutableListOf<String>()
        collectTexts(root, texts)
        val fullText = texts.joinToString(" ")

        val valor = extractValor(fullText)
        val kmTotal = extractKmTotal(fullText)
        val minTotal = extractMinTotal(fullText)

        if (valor != null && kmTotal != null && kmTotal > 0f) {
            val rsKm = valor / kmTotal
            val rsHora = if (minTotal != null && minTotal > 0f) (valor / minTotal) * 60f else 0f
            showOverlay(valor, kmTotal, minTotal ?: 0f, rsKm, rsHora)
        }
    }

    private fun collectTexts(node: AccessibilityNodeInfo?, list: MutableList<String>) {
        if (node == null) return
        node.text?.toString()?.let { if (it.isNotBlank()) list.add(it) }
        for (i in 0 until node.childCount) {
            collectTexts(node.getChild(i), list)
        }
    }

    private fun extractValor(text: String): Float? {
        val m = Pattern.compile("R\\$\\s*(\\d+[.,]\\d{2})").matcher(text)
        return if (m.find()) m.group(1)?.replace(",", ".")?.toFloatOrNull() else null
    }

    private fun extractKmTotal(text: String): Float? {
        val m = Pattern.compile("(\\d+[.,]?\\d*)\\s*km", Pattern.CASE_INSENSITIVE).matcher(text)
        var total = 0f
        var found = false
        while (m.find()) {
            val v = m.group(1)?.replace(",", ".")?.toFloatOrNull()
            if (v != null) {
                total += v
                found = true
            }
        }
        return if (found) total else null
    }

    private fun extractMinTotal(text: String): Float? {
        val m = Pattern.compile("(\\d+)\\s*min", Pattern.CASE_INSENSITIVE).matcher(text)
        var total = 0f
        var found = false
        while (m.find()) {
            val v = m.group(1)?.toFloatOrNull()
            if (v != null) {
                total += v
                found = true
            }
        }
        return if (found) total else null
    }

    private fun showOverlay(valor: Float, km: Float, min: Float, rsKm: Float, rsHora: Float) {
        handler.post {
            val prefs = getSharedPreferences("rc_prefs", Context.MODE_PRIVATE)
            val kmVerde = prefs.getFloat("km_verde", 2.0f)
            val kmAmarelo = prefs.getFloat("km_amarelo", 1.5f)
            val horaVerde = prefs.getFloat("hora_verde", 45.0f)

            val bgColor = when {
                rsKm >= kmVerde && (rsHora == 0f || rsHora >= horaVerde) -> Color.parseColor("#2E7D32")
                rsKm >= kmAmarelo -> Color.parseColor("#F9A825")
                else -> Color.parseColor("#C62828")
            }

            removeOverlay()

            val layout = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setBackgroundColor(bgColor)
                setPadding(36, 24, 36, 24)
            }

            val tvMain = TextView(this).apply {
                text = String.format("R$ %.2f/km  |  R$ %.2f/h", rsKm, rsHora)
                setTextColor(Color.WHITE)
                textSize = 18f
            }

            val tvSub = TextView(this).apply {
                text = String.format("Corrida: R$ %.2f  •  %.1f km  •  %.0f min", valor, km, min)
                setTextColor(Color.WHITE)
                textSize = 13f
            }

            layout.addView(tvMain)
            layout.addView(tvSub)

            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
                y = 140
            }

            try {
                windowManager?.addView(layout, params)
                overlayView = layout
                hideRunnable?.let { handler.removeCallbacks(it) }
                hideRunnable = Runnable { removeOverlay() }
                handler.postDelayed(hideRunnable!!, 10000)
            } catch (_: Exception) {
            }
        }
    }

    private fun removeOverlay() {
        overlayView?.let {
            try {
                windowManager?.removeView(it)
            } catch (_: Exception) {
            }
            overlayView = null
        }
    }

    override fun onInterrupt() {
        removeOverlay()
    }

    override fun onDestroy() {
        super.onDestroy()
        removeOverlay()
    }
}
