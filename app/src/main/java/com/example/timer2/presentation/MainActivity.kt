package com.example.timer2.presentation

import android.annotation.SuppressLint
import android.app.admin.DevicePolicyManager
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Vibrator
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import androidx.compose.foundation.background
import com.example.timer2.R

import androidx.compose.runtime.LaunchedEffect
import android.os.BatteryManager
import android.os.Build
import android.os.VibrationEffect
import android.os.VibratorManager
import androidx.compose.foundation.layout.size
//import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.curvedText
import android.view.KeyEvent


class MainActivity : ComponentActivity() {

    private var countDownTimer: CountDownTimer? = null

    private var countdownRunning = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val testing = false
        val enableTime = true

        val vibrator: Vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vm.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        fun vibe(pat: Int){
            var pattern = longArrayOf(0, 500)
            when(pat){
                1 -> { pattern = longArrayOf(0, 500) }
                2 -> { pattern = longArrayOf(0, 500, 50, 500) }
                3 -> { pattern = longArrayOf(0, 500, 50, 500, 50, 500) }
            }
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
        }

        fun getBatteryPercentage(context: Context): Int {
            val bm = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
            return bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        }

        setContent {

            MaterialTheme {
                val context = LocalContext.current
                var maxtime by remember { mutableIntStateOf(120) }
                if(testing){ maxtime = 10 }

                var text by remember { mutableStateOf(maxtime.toString()) }
                CenteredText(secondsLeft = text.toInt())
                if(enableTime){MyTime(getBatteryPercentage(LocalContext.current))}

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {

                    Button(
                        onClick = {
//                            startActivity(startMain)
                            countdownRunning = true
                            vibe(1)
                            playMp3(context, R.raw.beep1)
//                            println('a')
//                            startLockTask()
//                            println('b')


                            countDownTimer?.cancel()
                            countDownTimer = object: CountDownTimer(maxtime.toLong()*1000,1000){

                                override fun onTick(millisUntilFinished: Long){
                                    val secondsLeft = millisUntilFinished / 1000
                                    text=secondsLeft.toString()

                                    when (secondsLeft) {
                                        60L -> {
                                            vibe(1)
                                            playMp3(context, R.raw.beep1)
                                        }
                                        30L -> {
                                            vibe(2)
                                            playMp3(context, R.raw.beep2)
                                        }
                                        10L -> {
                                            vibe(3)
                                            playMp3(context, R.raw.beep3)
                                        }
                                        5L -> {
                                            vibe(1)
                                            playMp3(context, R.raw.dbm5)
                                        }
                                        4L -> {
                                            vibe(1)
                                            playMp3(context, R.raw.dbm4)
                                        }
                                        3L -> {
                                            vibe(1)
                                            playMp3(context, R.raw.dbm3)
                                        }
                                        2L -> {
                                            vibe(1)
                                            playMp3(context, R.raw.dbm2)
                                        }
                                        1L -> {
                                            vibe(1)
                                            playMp3(context, R.raw.dbm1)
                                        }
                                        0L -> {
                                            vibe(1)
                                            playMp3(context, R.raw.beep3)
                                        }
                                        else -> {}
                                    }

                                }

                                override fun onFinish() {
                                    text=maxtime.toString()
                                    countdownRunning = false
                                }

                            }.start()
                        }
                        ,modifier = Modifier.alpha(0f).fillMaxSize()
                    ) {

                    }

                }
            }
        }
    }
//    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
//        println("onKeyDown")
//        println(countdownRunning)
//        if (countdownRunning) {
//            // Ignore back / other key presses
//            return true
//        }
//        return super.onKeyDown(keyCode, event)
//    }
}
@Composable
fun MyTime(bat: Int){
    TimeText(
        startCurvedContent = {
            curvedText(
                text=bat.toString()+"%",
                fontSize = 14.sp
            )
        }
    )
}
@Composable
fun CenteredText(secondsLeft: Int) {

    val isAlt = remember {mutableStateOf(false)}

    LaunchedEffect(secondsLeft){ if(secondsLeft<=5){ isAlt.value = !isAlt.value } else { isAlt.value = true } }

    Box(
        modifier = Modifier.fillMaxSize()
            .background(if( isAlt.value ) { Color.Black } else { Color.White }),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = secondsLeft.toString(),
            fontSize = 90.sp,
            fontWeight = FontWeight.Bold,
            color = if( isAlt.value ) { Color(0xFF43A047) } else { Color.Black }
        )
    }
}

fun playMp3(context: Context, resId: Int) {
    val mediaPlayer = MediaPlayer.create(context, resId)
    mediaPlayer.setOnCompletionListener {
        it.release() // free resources when done
    }
    mediaPlayer.start()
}


