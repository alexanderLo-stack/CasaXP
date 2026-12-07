
package com.example.casaxp

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Comprobar si ya existe una sesión iniciada
        val auth = FirebaseAuth.getInstance()

        if (auth.currentUser != null) {
            abrirLista()
        }
    }

    // Abrir pantalla de Registro
    fun abrirRegistro(view: View) {
        val intent = Intent(
            this,
            RegistroActivity::class.java
        )
        startActivity(intent)
    }

    // Iniciar sesión con Firebase
    fun ingresar(view: View) {

        // Obtener campos del Login
        val edtCorreo = findViewById<EditText>(
            R.id.edtCorreo
        )

        val edtContrasena = findViewById<EditText>(
            R.id.edtContrasena
        )

        // Leer datos ingresados
        val correo = edtCorreo.text.toString().trim()
        val contrasena = edtContrasena.text.toString()

        // VALIDACION 1: Correo válido
        if (correo.isEmpty() ||
            !Patterns.EMAIL_ADDRESS.matcher(correo).matches()
        ) {
            edtCorreo.error = "Ingresa un correo válido"
            edtCorreo.requestFocus()
            return
        }

        // VALIDACION 2: Contraseña
        if (contrasena.length < 6) {
            edtContrasena.error =
                "La contraseña debe tener al menos 6 caracteres"

            edtContrasena.requestFocus()
            return
        }

        // Evitar múltiples intentos simultáneos
        view.isEnabled = false

        // AUTENTICACION REAL
        val auth = FirebaseAuth.getInstance()

        auth.signInWithEmailAndPassword(
            correo,
            contrasena
        ).addOnCompleteListener(this) { task ->

            view.isEnabled = true

            if (task.isSuccessful) {

                Toast.makeText(
                    this,
                    "Inicio de sesión exitoso",
                    Toast.LENGTH_SHORT
                ).show()

                abrirLista()

            } else {

                Toast.makeText(
                    this,
                    "No se pudo iniciar sesión. Revisa el correo, la contraseña y tu conexión.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // Abrir lista de tareas
    private fun abrirLista() {

        val intent = Intent(
            this,
            ListaActivity::class.java
        )

        startActivity(intent)
        finish()
    }
}
