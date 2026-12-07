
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

    // Volver a la pantalla de Login
    fun volverLogin(view: View) {
        finish()
    }

    // Validar el formulario y registrar en Firebase
    fun validarRegistro(view: View) {

        // Obtener los campos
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

        // Leer los datos
        val nombre = edtUsuario.text.toString().trim()
        val correo = edtCorreo.text.toString().trim()
        val contrasena = edtContrasena.text.toString()
        val confirmar = edtConfirmar.text.toString()

        // VALIDACION 1: Nombre
        if (nombre.isEmpty()) {
            edtUsuario.error = getString(
                R.string.error_nombre_vacio
            )
            edtUsuario.requestFocus()
            return
        }

        // VALIDACION 2: Correo vacío
        if (correo.isEmpty()) {
            edtCorreo.error = getString(
                R.string.error_correo_vacio
            )
            edtCorreo.requestFocus()
            return
        }

        // VALIDACION 3: Correo inválido
        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            edtCorreo.error = getString(
                R.string.error_correo_invalido
            )
            edtCorreo.requestFocus()
            return
        }

        // VALIDACION 4: Contraseña corta
        if (contrasena.length < 6) {
            edtContrasena.error = getString(
                R.string.error_clave_corta
            )
            edtContrasena.requestFocus()
            return
        }

        // VALIDACION 5: Contraseñas diferentes
        if (contrasena != confirmar) {
            edtConfirmar.error = getString(
                R.string.error_claves_distintas
            )
            edtConfirmar.requestFocus()
            return
        }

        // VALIDACION 6: Términos y condiciones
        if (!chkTerminos.isChecked) {
            Toast.makeText(
                this,
                "Debes aceptar los términos y condiciones",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        // Leer el objetivo seleccionado
        val objetivoId = rgObjetivo.checkedRadioButtonId

        val objetivo = if (objetivoId != -1) {
            findViewById<RadioButton>(objetivoId)
                .text.toString()
        } else {
            "Sin objetivo seleccionado"
        }

        // REGISTRO REAL CON FIREBASE
        val auth = FirebaseAuth.getInstance()

        // Evitar que se presione dos veces
        view.isEnabled = false

        Toast.makeText(
            this,
            "Registrando cuenta...",
            Toast.LENGTH_SHORT
        ).show()

        auth.createUserWithEmailAndPassword(
            correo,
            contrasena
        ).addOnCompleteListener(this) { task ->

            view.isEnabled = true

            if (task.isSuccessful) {

                // Firebase creó la cuenta
                Toast.makeText(
                    this,
                    "Cuenta creada correctamente. Ya puedes iniciar sesión.",
                    Toast.LENGTH_LONG
                ).show()

                // La evaluación exige regresar sin sesión activa
                auth.signOut()

                // Regresar al Login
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
                        "Error al registrar: ${error?.localizedMessage ?: "Error desconocido"}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
}
