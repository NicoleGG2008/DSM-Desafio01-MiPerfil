package com.example.miperfil

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.text.TextUtils
import android.util.Log
import android.util.Patterns
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.material.textfield.TextInputEditText
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Locale

class Registro : AppCompatActivity() {

    private val TAG = "MiPerfil-Permisos"

    private lateinit var etNombres: TextInputEditText
    private lateinit var etCorreo: TextInputEditText
    private lateinit var etTelefono: TextInputEditText
    private lateinit var etFechaNacimiento: TextInputEditText
    private lateinit var etDireccion: TextInputEditText
    private lateinit var tvPermisoCamara: TextView
    private lateinit var btnTomarFoto: Button
    private lateinit var btnGuardar: Button

    private var fotoTomada = false

    private val solicitarPermisoCamara = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        tvPermisoCamara.visibility = TextView.VISIBLE
        if (concedido) {
            fotoTomada = true
            Log.i(TAG, getString(R.string.permiso_camara_concedido))
            tvPermisoCamara.text = getString(R.string.permiso_camara_concedido)
            tvPermisoCamara.setTextColor(Color.parseColor("#5EA2A3"))

            btnTomarFoto.setBackgroundColor(Color.parseColor("#F3BAC6"))
            btnTomarFoto.setTextColor(Color.parseColor("#2B2B2B"))
            btnTomarFoto.text = "Foto Capturada"
        } else {
            fotoTomada = false
            Log.i(TAG, getString(R.string.permiso_camara_denegado))
            tvPermisoCamara.text = "Permiso denegado. No se podrá incluir la foto en el perfil."
            tvPermisoCamara.setTextColor(Color.parseColor("#C62828"))

            btnTomarFoto.isEnabled = false
            btnTomarFoto.setBackgroundColor(Color.parseColor("#E2D6C7"))
            btnTomarFoto.setTextColor(Color.parseColor("#666666"))
            btnTomarFoto.text = "Permiso Denegado"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registro)

        etNombres = findViewById(R.id.etNombres)
        etCorreo = findViewById(R.id.etCorreo)
        etTelefono = findViewById(R.id.etTelefono)
        etFechaNacimiento = findViewById(R.id.etFechaNacimiento)
        etDireccion = findViewById(R.id.etDireccion)
        tvPermisoCamara = findViewById(R.id.tvPermisoCamara)
        btnTomarFoto = findViewById(R.id.btnTomarFoto)
        btnGuardar = findViewById(R.id.btnGuardar)

        btnTomarFoto.setOnClickListener { comprobarPermisoCamara() }
        btnGuardar.setOnClickListener { validarYGuardar() }
    }

    private fun comprobarPermisoCamara() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                fotoTomada = true
                tvPermisoCamara.visibility = TextView.VISIBLE
                tvPermisoCamara.text = getString(R.string.permiso_camara_concedido)
                tvPermisoCamara.setTextColor(Color.parseColor("#5EA2A3"))
                btnTomarFoto.setBackgroundColor(Color.parseColor("#F3BAC6"))
                btnTomarFoto.text = "Foto Capturada"
            }
            ActivityCompat.shouldShowRequestPermissionRationale(
                this,
                Manifest.permission.CAMERA
            ) -> {
                mostrarDialogoJustificacion()
            }
            else -> {
                solicitarPermisoCamara.launch(Manifest.permission.CAMERA)
            }
        }
    }

    private fun mostrarDialogoJustificacion() {
        val builder = AlertDialog.Builder(this)
        builder.setMessage(getString(R.string.permiso_camara_requerido))
            .setTitle("Permiso requerido")
        builder.setPositiveButton("Reintentar") { _, _ ->
            solicitarPermisoCamara.launch(Manifest.permission.CAMERA)
        }
        builder.setNegativeButton("Continuar sin foto") { dialog, _ ->
            dialog.dismiss()
            tvPermisoCamara.visibility = TextView.VISIBLE
            tvPermisoCamara.text = "Has elegido continuar sin foto de perfil."
            tvPermisoCamara.setTextColor(Color.parseColor("#2B2B2B"))
        }
        builder.create().show()
    }

    private fun validarYGuardar() {
        val nombres = etNombres.text?.toString()?.trim() ?: ""
        val correo = etCorreo.text?.toString()?.trim() ?: ""
        val telefono = etTelefono.text?.toString()?.trim() ?: ""
        val fecha = etFechaNacimiento.text?.toString()?.trim() ?: ""
        val direccion = etDireccion.text?.toString()?.trim() ?: ""

        if (TextUtils.isEmpty(nombres) || TextUtils.isEmpty(correo) || TextUtils.isEmpty(telefono) ||
            TextUtils.isEmpty(fecha) || TextUtils.isEmpty(direccion)
        ) {
            Toast.makeText(this, "Por favor completa todos los campos.", Toast.LENGTH_SHORT).show()
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            etCorreo.error = "Correo electrónico inválido"
            etCorreo.requestFocus()
            return
        }

        if (!telefono.matches(Regex("^[0-9]{4}[ -]?[0-9]{4}$"))) {
            etTelefono.error = "Teléfono inválido (ejemplo: 12341234, 1234 1234 o 1234-1234)"
            etTelefono.requestFocus()
            return
        }

        if (!esFechaValida(fecha)) {
            etFechaNacimiento.error = "Formato de fecha inválido (dd/mm/aaaa)"
            etFechaNacimiento.requestFocus()
            return
        }

        val intent = Intent(this, Guardado::class.java)
        intent.putExtra("nombre", nombres)
        intent.putExtra("correo", correo)
        intent.putExtra("telefono", telefono)
        intent.putExtra("fecha_nacimiento", fecha)
        intent.putExtra("direccion", direccion)
        intent.putExtra("foto_tomada", fotoTomada)
        startActivity(intent)
        finish()
    }

    private fun esFechaValida(fecha: String): Boolean {
        if (!fecha.matches(Regex("\\d{2}/\\d{2}/\\d{4}"))) {
            return false
        }
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        sdf.isLenient = false
        return try {
            sdf.parse(fecha)
            true
        } catch (e: ParseException) {
            false
        }
    }
}