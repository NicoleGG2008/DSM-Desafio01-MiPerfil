package com.example.miperfil

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class Guardado : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_guardado)

        val tvNombres = findViewById<TextView>(R.id.tvNombres)
        val tvCorreo = findViewById<TextView>(R.id.tvCorreo)
        val tvTelefono = findViewById<TextView>(R.id.tvTelefono)
        val tvFecha = findViewById<TextView>(R.id.tvFecha)
        val tvDireccion = findViewById<TextView>(R.id.tvDireccion)
        val tvEstadoFoto = findViewById<TextView>(R.id.tvEstadoFoto)
        val btnRegresarInicio = findViewById<Button>(R.id.btnRegresarInicio)
        val btnNuevoPerfil = findViewById<Button>(R.id.btnNuevoPerfil)

        val nombre = intent.getStringExtra("nombre")
        val correo = intent.getStringExtra("correo")
        val telefono = intent.getStringExtra("telefono")
        val fechaNacimiento = intent.getStringExtra("fecha_nacimiento")
        val direccion = intent.getStringExtra("direccion")
        val fotoTomada = intent.getBooleanExtra("foto_tomada", false)

        tvNombres.text = nombre
        tvCorreo.text = correo
        tvTelefono.text = telefono
        tvFecha.text = fechaNacimiento
        tvDireccion.text = direccion

        if (fotoTomada) {
            tvEstadoFoto.text = "Foto capturada (permiso de cámara concedido)"
            tvEstadoFoto.setTextColor(Color.parseColor("#5EA2A3"))
        } else {
            tvEstadoFoto.text = "Sin foto (permiso de cámara no concedido)"
            tvEstadoFoto.setTextColor(Color.parseColor("#C62828"))
        }

        btnRegresarInicio.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        btnNuevoPerfil.setOnClickListener {
            val intent = Intent(this, Registro::class.java)
            startActivity(intent)
            finish()
        }
    }
}