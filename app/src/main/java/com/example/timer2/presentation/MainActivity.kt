@file:Suppress("KotlinConstantConditions", "SpellCheckingInspection", "DEPRECATION")

package com.example.timer2.presentation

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
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Stepper
import androidx.wear.compose.material.StepperDefaults
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import android.content.Context
import android.media.MediaPlayer
import android.media.TimedText
import androidx.compose.foundation.background
import com.example.timer2.R

import androidx.compose.runtime.LaunchedEffect
import android.os.BatteryManager
import androidx.wear.compose.material.curvedText


class MainActivity : ComponentActivity() {
    private var countDownTimer: CountDownTimer? = null

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setTheme(android.R.style.Theme_DeviceDefault)
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        val testing = true
        val enableTime = true
        val vibrator = getSystemService(VIBRATOR_SERVICE) as Vibrator
        val buzz = longArrayOf(0, 500)
        val buzzbuzz = longArrayOf(0, 500, 50, 500)
        val buzzbuzzbuzz = longArrayOf(0, 500, 50, 500, 50, 500)
        val longbuzz = longArrayOf(0, 2000)

        fun getBatteryPercentage(context: Context): Int {
            val bm = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
            return bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        }

        setContent {

            MaterialTheme {
                println("After MaterialTheme")
                val context = LocalContext.current
                val batteryPct = getBatteryPercentage(LocalContext.current)

                var maxtime by remember { mutableIntStateOf(120) }
                if(testing){
                    maxtime = 20
                }
                var text by remember { mutableStateOf(maxtime.toString()) }

                CenteredText(secondsLeft = text.toInt())
                if(enableTime){MyTime(batteryPct)}

                    println("Before Box Declaration")
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    println("Inside Box, Before Button Declaration")

                    Button(
                        onClick = {
                            println("Button Clicked")

                            playMp3(context, R.raw.beep1)
                            vibrator.vibrate(buzz, -1)

                            println("Before countDownTimer")
                            countDownTimer?.cancel()
                            countDownTimer = object: CountDownTimer(maxtime.toLong()*1000,1000){

                                override fun onTick(millisUntilFinished: Long){
                                    val secondsLeft = millisUntilFinished / 1000
                                    println("Inside onTick")
                                    text=secondsLeft.toString()
                                    println("After text=secondsLeft.toString()")
                                    when (secondsLeft) {
                                        60L -> {
                                            vibrator.vibrate(buzz, -1)
                                            playMp3(context, R.raw.beep1)
                                        }
                                        30L -> {
                                            vibrator.vibrate(buzzbuzz, -1)
                                            playMp3(context, R.raw.beep2)
                                        }
                                        10L -> {
                                            vibrator.vibrate(buzzbuzzbuzz, -1)
                                            playMp3(context, R.raw.beep3)
                                        }
                                        5L -> {
                                            playMp3(context, R.raw.beep1)
                                            vibrator.vibrate(buzz, -1)
                                        }
                                        4L -> {
                                            playMp3(context, R.raw.beep1)
                                            vibrator.vibrate(buzz, -1)
                                        }
                                        3L -> {
                                            playMp3(context, R.raw.beep1)
                                            vibrator.vibrate(buzz, -1)
                                        }
                                        2L -> {
                                            playMp3(context, R.raw.beep1)
                                            vibrator.vibrate(buzz, -1)
                                        }
                                        1L -> {
                                            playMp3(context, R.raw.beep1)
                                            vibrator.vibrate(buzz, -1)
                                        }
                                        0L -> {
                                            playMp3(context, R.raw.beep3)
                                            vibrator.vibrate(longbuzz, -1)
                                        }
                                        else -> {}
                                    }

                                }
                                override fun onFinish() {
                                    text=maxtime.toString()
                                }
                            }.start()
                        }
                        ,modifier = Modifier.alpha(0f)
                    ) {

                    }

                }
            }
        }
    }

}
@Composable
fun MyTime(bat: Int){
    TimeText(
        startCurvedContent = {
            curvedText(
                text=bat.toString()+"%",
                fontSize = 14.sp,
                color = if(bat < 25){
                    Color.Red
                } else if(bat < 50){
                    Color.Yellow
                } else{
                    Color.White
                }
            )
        }
    )
}
@Composable
fun CenteredText(secondsLeft: Int) {

    val isAlt = remember {mutableStateOf(false)}

    LaunchedEffect(secondsLeft){
        isAlt.value = !isAlt.value
    }

    val primaryColor = Color(0xFF43A047)

    val secondaryColor = Color(0xFF000000)
    if(secondsLeft > 5){
        isAlt.value = true
    }
    Box(
        modifier = Modifier.fillMaxSize()
            .background(if( isAlt.value ) {
                Color.Black
            } else {
                Color.White
            }),
        contentAlignment = Alignment.Center // centers content in the Box
    ) {
        Text(
            text = secondsLeft.toString(),
            fontSize = 90.sp,
            fontWeight = FontWeight.Bold,
            color = if( isAlt.value ) {
                primaryColor
            } else {
                secondaryColor
            }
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