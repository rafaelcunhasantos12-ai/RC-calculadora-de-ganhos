package com.rc.calculadoradeganhos

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("rc_prefs", Context.MODE_PRIVATE)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 64, 48, 48)
        }

        val title = TextView(this).apply {
            text = "RC Calculadora de Ganhos"
            textSize = 22f
            setPadding(0, 0, 0, 32)
        }

        val lblKmVerde = TextView(this).apply { text = "Meta Verde - R$/km (ex: 2.00):" }
        val etKmVerde = EditText(this).apply {
            setText(prefs.getFloat("km_verde", 2.0f).toString())
        }

        val lblKmAmarelo = TextView(this).apply { text = "Meta Amarelo - R$/km (ex: 1.50):" }
        val etKmAmarelo = EditText(this).apply {
            setText(prefs.getFloat("km_amarelo", 1.5f).toString())
        }

        val lblHoraVerde = TextView(this).apply { text = "Meta Verde - R$/hora (ex: 45.00):" }
        val etHoraVerde = EditText(this).apply {
            setText(prefs.getFloat("hora_verde", 45.0f).toString())
        }

        val btnSalvar = Button(this).apply {
            text = "Salvar Metas"
            setOnClickListener {
                val kmV = etKmVerde.text.toString().replace(",", ".").toFloatOrNull() ?: 2.0f
                val kmA = etKmAmarelo.text.toString().replace(",", ".").toFloatOrNull() ?: 1.5f
                val hV = etHoraVerde.text.toString().replace(",", ".").toFloatOrNull() ?: 45.0f
                prefs.edit()
                    .putFloat("km_verde", kmV)
                    .putFloat("km_amarelo", kmA)
                    .putFloat("hora_verde", hV)
                    .apply()
                Toast.makeText(this@MainActivity, "Metas salvas!", Toast.LENGTH_SHORT).show()
            }
        }

        val btnOverlay = Button(this).apply {
            text = "1. Liberar Janela Flutuante"
            setOnClickListener {
                val intent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                )
                startActivity(intent)
            }
        }

        val btnAcessibilidade = Button(this).apply {
            text = "2. Ativar Acessibilidade"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }

        layout.addView(title)
        layout.addView(lblKmVerde)
        layout.addView(etKmVerde)
        layout.addView(lblKmAmarelo)
        layout.addView(etKmAmarelo)
        layout.addView(lblHoraVerde)
        layout.addView(etHoraVerde)
        layout.addView(btnSalvar)
        layout.addView(btnOverlay)
        layout.addView(btnAcessibilidade)

        setContentView(layout)
    }
}
