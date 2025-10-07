@file:Suppress("DEPRECATION")

package com.bellysyrup.prs105.presentation

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.MediaPlayer
import android.media.SoundPool
import android.os.*
import android.util.Log
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import com.bellysyrup.prs105.R
import kotlin.math.sqrt


class MainActivity : ComponentActivity(), SensorEventListener {

    private var countDownTimer: CountDownTimer? = null
    private lateinit var soundPool: SoundPool
    private var beepId: Int = 0

    private lateinit var sensorManager: SensorManager
    private var accelCurrent = 0f
    private var accelLast = 0f
    private var shake = 0f
    private var lastShakeTime: Long = 0
    private val shakeCooldown = 1000L // ms

    private var isTimerRunning = false  // prevents reacting to shakes while timer runs

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        // --- init sounds ---
        soundPool = SoundPool.Builder().setMaxStreams(1).build()
        beepId = soundPool.load(this, R.raw.beep1, 1)

        // --- init sensor ---
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        sensorManager.registerListener(
            this,
            sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER),
            SensorManager.SENSOR_DELAY_UI
        )

        setContent {
            val context = LocalContext.current

            var selectedTime by remember { mutableLongStateOf(120L) } // default timer
            var secondsLeft by remember { mutableLongStateOf(selectedTime) }
            var showingTimeSelection by remember { mutableStateOf(false) }

            // --- timer functions ---
            fun resetTimer() {
                countDownTimer?.cancel()
                secondsLeft = selectedTime
                isTimerRunning = false
                vibrate(context, 1)
                playMp3(context, R.raw.alert)
            }

            fun startTimer() {
                isTimerRunning = true
                vibrate(context, 1)
                playBeep()
                countDownTimer = object : CountDownTimer(selectedTime * 1000, 1000) {
                    override fun onTick(millisUntilFinished: Long) {
                        secondsLeft = millisUntilFinished / 1000
                        when (secondsLeft) { 60L -> { vibrate(context, 1); playMp3(context, R.raw.beep1) } 30L -> { vibrate(context, 2); playMp3(context, R.raw.beep2) } 10L -> { vibrate(context, 3); playMp3(context, R.raw.beep3) } 5L -> { vibrate(context, 1); playMp3(context, R.raw.jim5) } 4L -> { vibrate(context, 1); playMp3(context, R.raw.jim4) } 3L -> { vibrate(context, 1); playMp3(context, R.raw.jim3) } 2L -> { vibrate(context, 1); playMp3(context, R.raw.jim2) } 1L -> { vibrate(context, 1); playMp3(context, R.raw.jim1) } 0L -> { vibrate(context, 1); playMp3(context, R.raw.beep3) } }
                    }

                    override fun onFinish() {
                        secondsLeft = selectedTime
                        isTimerRunning = false
                    }
                }.start()
            }

            // expose startTimer to sensor callback
            startTimerRef = { startTimer() }

            // --- Compose UI ---
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colors.background)
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onLongPress = { if(!isTimerRunning){showingTimeSelection = true }},
                            onDoubleTap = { resetTimer() }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                if (showingTimeSelection) {
                    // Three buttons: 90, 105, 120
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf(90L, 105L, 120L).forEach { time ->
                            androidx.wear.compose.material.Button(
                                onClick = {
                                    selectedTime = time
                                    secondsLeft = time
                                    showingTimeSelection = false
                                },
                                modifier = Modifier.fillMaxWidth(0.5f)
                            ) {
                                Text(text = "$time")
                            }
                        }
                    }
                } else {
                    // Main timer
                    TimeText()
                    Text(
                        text = secondsLeft.toString(),
                        fontSize = 90.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    // --- Sensor callbacks ---
    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_ACCELEROMETER) {
            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]

            accelLast = accelCurrent
            accelCurrent = sqrt((x * x + y * y + z * z).toDouble()).toFloat()
            val delta = accelCurrent - accelLast
            shake = shake * 0.9f + delta

            val now = SystemClock.elapsedRealtime()
            if (!isTimerRunning && shake > 20 && now - lastShakeTime > shakeCooldown) {
                lastShakeTime = now
                onShake()
            }
        }
    }

    private fun onShake() {
        Log.d("MainActivity", "Wrist shake detected! Starting timer...")
        startTimerRef?.invoke()
    }

    private fun playBeep() {
        soundPool.play(beepId, 1f, 1f, 1, 0, 1f)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onResume() {
        super.onResume()
        sensorManager.registerListener(
            this,
            sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER),
            SensorManager.SENSOR_DELAY_UI
        )
    }

    companion object {
        var startTimerRef: (() -> Unit)? = null
    }
}

// --- helpers ---

private val vibrationPatterns = mapOf(
    1 to longArrayOf(0, 500),
    2 to longArrayOf(0, 500, 50, 500),
    3 to longArrayOf(0, 500, 50, 500, 50, 500)
)

fun vibrate(context: Context, patternId: Int) {
    val vibrator: Vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
        vm.defaultVibrator
    } else {
        context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }

    vibrationPatterns[patternId]?.let {
        vibrator.vibrate(VibrationEffect.createWaveform(it, -1))
    }
}

fun playMp3(context: Context, resId: Int) {
    MediaPlayer.create(context, resId)?.apply {
        setOnCompletionListener { release() }
        start()
    }
}