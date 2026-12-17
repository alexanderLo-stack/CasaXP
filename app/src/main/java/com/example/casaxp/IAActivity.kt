
package com.example.casaxp

import android.content.pm.ApplicationInfo
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class IAActivity : AppCompatActivity() {

    private lateinit var edtPreguntaIA: EditText
    private lateinit var txtRespuestaIA: TextView
    private lateinit var btnPreguntarIA: Button

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_iaactivity)

        edtPreguntaIA = findViewById(R.id.edtPreguntaIA)
        txtRespuestaIA = findViewById(R.id.txtRespuestaIA)
        btnPreguntarIA = findViewById(R.id.btnPreguntarIA)

        // No mostrar la respuesta de ejemplo de la ES2
        txtRespuestaIA.text = ""

        // Mantener App Check para las pruebas del emulador
        val esDebug = (
                applicationInfo.flags and
                        ApplicationInfo.FLAG_DEBUGGABLE
                ) != 0

        if (esDebug) {
            FirebaseAppCheck.getInstance()
                .installAppCheckProviderFactory(
                    DebugAppCheckProviderFactory.getInstance()
                )
        }
    }

    fun preguntarIA(view: View) {

        val pregunta = edtPreguntaIA.text.toString().trim()

        if (pregunta.isEmpty()) {
            edtPreguntaIA.error = "Escribe una pregunta"
            edtPreguntaIA.requestFocus()
            return
        }

        val usuario = auth.currentUser

        if (usuario == null) {
            txtRespuestaIA.text = "Debes iniciar sesión."
            return
        }

        btnPreguntarIA.isEnabled = false
        txtRespuestaIA.text = getString(R.string.es3_leyendo)

        // Leer datos actualizados de la cuenta
        db.collection("usuarios")
            .document(usuario.uid)
            .collection("tareas")
            .get()
            .addOnCompleteListener(this) { resultado ->

                if (!resultado.isSuccessful) {
                    mostrarError(resultado.exception?.localizedMessage)
                    return@addOnCompleteListener
                }

                val documentos =
                    resultado.result?.documents.orEmpty()

                if (documentos.isEmpty()) {
                    txtRespuestaIA.text =
                        getString(R.string.es3_sin_tareas)

                    btnPreguntarIA.isEnabled = true
                    return@addOnCompleteListener
                }

                // Convertir las tareas en un texto para Gemini
                val listaTareas = documentos.joinToString("\n") {
                        documento ->

                    val nombre =
                        documento.getString("nombre") ?: ""

                    val integrante =
                        documento.getString("integrante") ?: ""

                    val veces =
                        documento.getLong("vecesHecha") ?: 0L

                    "Tarea: $nombre; " +
                            "Integrante: $integrante; " +
                            "Veces realizada: $veces"
                }

                val instruccion = getString(
                    R.string.es3_prompt_ia,
                    pregunta,
                    listaTareas
                )

                consultarGemini(instruccion)
            }
    }

    private fun consultarGemini(instruccion: String) {

        txtRespuestaIA.text =
            getString(R.string.es3_pensando)

        lifecycleScope.launch {

            try {
                val modelo = Firebase.ai(
                    backend = GenerativeBackend.googleAI()
                ).generativeModel(
                    modelName = getString(
                        R.string.es3_modelo_ia
                    )
                )

                val resultado = modelo.generateContent(
                    instruccion
                )

                txtRespuestaIA.text =
                    resultado.text?.takeIf {
                        it.isNotBlank()
                    } ?: getString(R.string.es3_error)

            } catch (e: Exception) {

                mostrarError(e.localizedMessage)

            } finally {
                btnPreguntarIA.isEnabled = true
            }
        }
    }

    private fun mostrarError(detalle: String?) {
        txtRespuestaIA.text =
            getString(R.string.es3_error) +
                    if (detalle.isNullOrBlank()) {
                        ""
                    } else {
                        "\nDetalle: $detalle"
                    }

        btnPreguntarIA.isEnabled = true
    }

    fun cerrarIA(view: View) {
        finish()
    }
}
