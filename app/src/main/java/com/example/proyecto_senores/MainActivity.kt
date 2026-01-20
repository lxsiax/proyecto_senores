package com.example.proyecto_senores

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.MediaPlayer
import android.os.Bundle
import android.os.CountDownTimer
import android.os.VibrationEffect
import android.os.Vibrator
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.sqrt

class MainActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null

    private lateinit var tvPuntos: TextView
    private lateinit var tvTiempo: TextView
    private lateinit var btnIniciar: Button

    private var puntos = 0
    private var ultimaShakeTime = 0L
    private var juegoActivo = false

    private lateinit var vibrator: Vibrator
    private lateinit var sonido: MediaPlayer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvPuntos = findViewById(R.id.tvPuntos)
        tvTiempo = findViewById(R.id.tvTiempo)
        btnIniciar = findViewById(R.id.btnIniciar)

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        sonido = MediaPlayer.create(this, R.raw.ding)

        btnIniciar.setOnClickListener { iniciarJuego() }
    }

    private fun iniciarJuego() {
        puntos = 0
        tvPuntos.text = puntos.toString()
        juegoActivo = true

        object : CountDownTimer(10000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                tvTiempo.text = "Tiempo: ${millisUntilFinished / 1000}"
            }

            override fun onFinish() {
                juegoActivo = false
                tvTiempo.text = "¡Tiempo acabado!"
            }
        }.start()
    }

    override fun onResume() {
        super.onResume()
        accelerometer?.also {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (!juegoActivo) return

        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]

        // fuerza de la sacudida
        val fuerza = sqrt(x*x + y*y + z*z)

        val ahora = System.currentTimeMillis()
        if (fuerza > 15 && ahora - ultimaShakeTime > 300) { // cada 300ms mínimo
            puntos++
            tvPuntos.text = puntos.toString()
            ultimaShakeTime = ahora

            // vibración corta
            if (vibrator.hasVibrator()) {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    vibrator.vibrate(50) // para versiones antiguas
                }
            }


            // sonido
            sonido.start()
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}
