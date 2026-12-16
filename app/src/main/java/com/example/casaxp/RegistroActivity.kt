
package com.example.casaxp

import android.os.Bundle
import android.view.View
import android.util.Patterns
import android.widget.EditText
import android.widget.Toast
import android.widget.CheckBox
import android.widget.RadioGroup
import android.widget.RadioButton
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException

class RegistroActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_registro)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.main)
        ) { v, insets ->

            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }
    }

    fun volverLogin(view: View) {
        finish()
    }

    fun validarRegistro(view: View) {

        val edtUsuario = findViewById<EditText>(
            R.id.edtRegistroUsuario
        )

        val edtCorreo = findViewById<EditText>(
            R.id.edtRegistroCorreo
        )

        val edtContrasena = findViewById<EditText>(
            R.id.edtRegistroContrasena
        )

        val edtConfirmar = findViewById<EditText>(
            R.id.edtRegistroConfirmar
        )

        val chkTerminos = findViewById<CheckBox>(
            R.id.chkTerminos
        )

        val rgObjetivo = findViewById<RadioGroup>(
            R.id.rgObjetivo
        )

        val nombre = edtUsuario.text.toString().trim()
        val correo = edtCorreo.text.toString().trim()
        val contrasena = edtContrasena.text.toString()
        val confirmar = edtConfirmar.text.toString()

        // Validar nombre
        if (nombre.isEmpty()) {
            edtUsuario.error = getString(
                R.string.error_nombre_vacio
            )
            edtUsuario.requestFocus()
            return
        }

        // Validar correo
        if (correo.isEmpty()) {
            edtCorreo.error = getString(
                R.string.error_correo_vacio
            )
            edtCorreo.requestFocus()
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            edtCorreo.error = getString(
                R.string.error_correo_invalido
            )
            edtCorreo.requestFocus()
            return
        }

        // Validar contraseña
        if (contrasena.length < 6) {
            edtContrasena.error = getString(
                R.string.error_clave_corta
            )
            edtContrasena.requestFocus()
            return
        }

        if (contrasena != confirmar) {
            edtConfirmar.error = getString(
                R.string.error_claves_distintas
            )
            edtConfirmar.requestFocus()
            return
        }

        // Validar términos
        if (!chkTerminos.isChecked) {
            Toast.makeText(
                this,
                "Debes aceptar los términos y condiciones",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        // Validar RadioGroup
        val objetivoId = rgObjetivo.checkedRadioButtonId

        if (objetivoId == -1) {
            Toast.makeText(
                this,
                "Selecciona un objetivo",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        // Obtener el texto de la opción seleccionada
        val objetivo = findViewById<RadioButton>(
            objetivoId
        ).text.toString()

        // Registrar cuenta en Firebase
        val auth = FirebaseAuth.getInstance()

        view.isEnabled = false

        auth.createUserWithEmailAndPassword(
            correo,
            contrasena
        ).addOnCompleteListener(this) { task ->

            view.isEnabled = true

            if (task.isSuccessful) {

                // Mostrar nombre y opción del RadioGroup
                Toast.makeText(
                    this,
                    "Registro: $nombre | Objetivo: $objetivo",
                    Toast.LENGTH_LONG
                ).show()

                // Volver al Login sin sesión activa
                auth.signOut()
                finish()

            } else {

                val error = task.exception

                if (error is FirebaseAuthUserCollisionException) {

                    edtCorreo.error =
                        "Este correo ya está registrado"

                    edtCorreo.requestFocus()

                } else {

                    Toast.makeText(
                        this,
                        "Error al registrar: " +
                                (error?.localizedMessage
                                    ?: "Error desconocido"),
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
}
