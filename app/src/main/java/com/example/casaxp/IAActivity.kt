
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
import kotlinx.coroutines.launch

class IAActivity : AppCompatActivity() {

    private lateinit var edtPreguntaIA: EditText
    private lateinit var txtRespuestaIA: TextView
    private lateinit var btnPreguntarIA: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_iaactivity)

        edtPreguntaIA = findViewById(R.id.edtPreguntaIA)
        txtRespuestaIA = findViewById(R.id.txtRespuestaIA)
        btnPreguntarIA = findViewById(R.id.btnPreguntarIA)

        // App Check para el emulador durante desarrollo.
        val esDebug = applicationInfo.flags and
                ApplicationInfo.FLAG_DEBUGGABLE != 0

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

        btnPreguntarIA.isEnabled = false
        txtRespuestaIA.text = "Consultando Gemini..."

        lifecycleScope.launch {

            try {
                val modelo = Firebase.ai(
                    backend = GenerativeBackend.googleAI()
                ).generativeModel(
                    modelName = "gemini-3.5-flash-lite"
                )

                val instrucciones = """
                    Eres CasaXP, un asistente virtual
                    que ayuda a los usuarios.

                    Responde en español, de forma natural,
                    clara y precisa.

                    Puedes contestar preguntas de cualquier
                    tema, incluyendo limpieza, tecnología,
                    programación, cocina y organización.

                    No utilices respuestas predeterminadas.
                    Responde según la pregunta recibida.

                    Pregunta:
                    $pregunta
                """.trimIndent()

                val resultado = modelo.generateContent(
                    instrucciones
                )

                txtRespuestaIA.text =
                    resultado.text?.takeIf {
                        it.isNotBlank()
                    } ?: "Gemini no devolvió una respuesta."

            } catch (e: Exception) {

                txtRespuestaIA.text =
                    "Error al conectar con Gemini:\n" +
                            (e.localizedMessage
                                ?: "Error desconocido")

            } finally {
                btnPreguntarIA.isEnabled = true
            }
        }
    }

    fun cerrarIA(view: View) {
        finish()
    }
}
