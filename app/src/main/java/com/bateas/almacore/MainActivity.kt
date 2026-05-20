package com.bateas.almacore

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bateas.almacore.data.model.auth.LoginRequest
import com.bateas.almacore.data.remote.RetrofitClient
import com.bateas.almacore.utils.SessionManager
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager

    private lateinit var edtDni: EditText
    private lateinit var btnIngresar: Button
    private lateinit var progressLogin: ProgressBar
    private lateinit var txtMensaje: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sessionManager = SessionManager(this)

        if (sessionManager.haySesionActiva()) {
            abrirDashboard()
            return
        }

        setContentView(R.layout.activity_main)

        inicializarVistas()
        configurarEventos()
    }

    private fun inicializarVistas() {
        edtDni = findViewById(R.id.edtDni)
        btnIngresar = findViewById(R.id.btnIngresar)
        progressLogin = findViewById(R.id.progressLogin)
        txtMensaje = findViewById(R.id.txtMensaje)
    }

    private fun configurarEventos() {
        btnIngresar.setOnClickListener {
            ingresar()
        }

        edtDni.setOnEditorActionListener { _, _, _ ->
            ingresar()
            true
        }
    }

    private fun ingresar() {
        val dni = edtDni.text.toString().trim()

        if (dni.length != 8) {
            mostrarMensaje("El DNI debe tener 8 dígitos")
            return
        }

        setCargando(true)

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.login(
                    LoginRequest(dni = dni)
                )

                if (response.isSuccessful) {
                    val body = response.body()

                    if (body?.success == true && body.user != null) {
                        val user = body.user
                        val puedeDatos = body.permisos?.puede_datos == true

                        sessionManager.guardarSesion(
                            dni = user.dni ?: dni,
                            codigo = user.codigo ?: "",
                            nombre = user.nombre ?: "Usuario",
                            cargo = user.cargo ?: "",
                            puedeDatos = puedeDatos
                        )

                        abrirDashboard()
                    } else {
                        mostrarMensaje(body?.message ?: "DNI no autorizado")
                    }
                } else {
                    mostrarMensaje("Error del servidor: ${response.code()}")
                }

            } catch (e: Exception) {
                e.printStackTrace()
                mostrarMensaje("No se pudo conectar con el servidor")
            } finally {
                setCargando(false)
            }
        }
    }

    private fun setCargando(cargando: Boolean) {
        btnIngresar.isEnabled = !cargando
        edtDni.isEnabled = !cargando
        progressLogin.visibility = if (cargando) View.VISIBLE else View.GONE
        txtMensaje.visibility = View.GONE
    }

    private fun mostrarMensaje(mensaje: String) {
        txtMensaje.text = mensaje
        txtMensaje.visibility = View.VISIBLE
    }

    private fun abrirDashboard() {
        val intent = Intent(this, DashboardActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }
}