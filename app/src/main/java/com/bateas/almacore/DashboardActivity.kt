package com.bateas.almacore

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.bateas.almacore.utils.SessionManager

class DashboardActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager

    private lateinit var txtBienvenida: TextView
    private lateinit var txtDni: TextView
    private lateinit var btnSalir: Button

    private lateinit var btnMsds: Button
    private lateinit var btnCilindros: Button
    private lateinit var btnEpps: Button
    private lateinit var btnGuias: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sessionManager = SessionManager(this)

        if (!sessionManager.haySesionActiva()) {
            volverLogin()
            return
        }

        setContentView(R.layout.activity_dashboard)

        inicializarVistas()
        cargarDatosUsuario()
        configurarEventos()
    }

    private fun inicializarVistas() {
        txtBienvenida = findViewById(R.id.txtBienvenida)
        txtDni = findViewById(R.id.txtDni)
        btnSalir = findViewById(R.id.btnSalir)

        btnMsds = findViewById(R.id.btnMsds)
        btnCilindros = findViewById(R.id.btnCilindros)
        btnEpps = findViewById(R.id.btnEpps)
        btnGuias = findViewById(R.id.btnGuias)
    }

    private fun cargarDatosUsuario() {
        txtBienvenida.text = "Bienvenido, ${sessionManager.obtenerNombre()}"
        txtDni.text = "DNI: ${sessionManager.obtenerDni()}"
    }

    private fun configurarEventos() {
        btnSalir.setOnClickListener {
            sessionManager.cerrarSesion()
            volverLogin()
        }

        btnMsds.setOnClickListener {
            startActivity(Intent(this, MsdsActivity::class.java))
        }

        btnCilindros.setOnClickListener {
            startActivity(Intent(this, CilindrosActivity::class.java))
        }

        btnEpps.setOnClickListener {
            startActivity(Intent(this, EppsActivity::class.java))
        }

        btnGuias.setOnClickListener {
            startActivity(Intent(this, GuiasActivity::class.java))
        }
    }

    private fun mostrarPendiente(modulo: String) {
        android.widget.Toast.makeText(
            this,
            "$modulo se migrará en la siguiente fase",
            android.widget.Toast.LENGTH_SHORT
        ).show()
    }

    private fun volverLogin() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }
}