package com.example.cs501hw4q1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.cs501hw4q1.ui.theme.Cs501hw4q1Theme
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import kotlin.math.abs
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Size


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Cs501hw4q1Theme {
                BallGame()
            }
        }
    }
}

data class Wall(
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float
)

@Composable
fun BallGame() {
    val context = LocalContext.current
    val sensorManager = remember {
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }

    val gyro = remember {
        sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
    }

    var moveX by remember { mutableFloatStateOf(0f) }
    var moveY by remember { mutableFloatStateOf(0f) }

    DisposableEffect(Unit) {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                if (event == null) return
                moveX = event.values[1]
                moveY = event.values[0]
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
            }
        }

        if (gyro != null) {
            sensorManager.registerListener(
                listener,
                gyro,
                SensorManager.SENSOR_DELAY_GAME
            )
        }

        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F4E3)),
        contentAlignment = Alignment.Center
    ) {
        if (gyro == null) {
            Text("No gyroscope found on this device.")
        } else {
            GameCanvas(moveX, moveY)
        }
    }
}

@Composable
fun GameCanvas(moveX: Float, moveY: Float) {
    var ballX by remember { mutableFloatStateOf(120f) }
    var ballY by remember { mutableFloatStateOf(120f) }

    val ballRadius = 30f
    val sensitivity = 40f
    val deadZone = 0.08f

    Canvas(modifier = Modifier.fillMaxSize()) {
        val screenWidth = size.width
        val screenHeight = size.height

        val walls = listOf(
            Wall(350f, 1500f, 700f, 40f),
            Wall(320f, 0f, 40f, 620f),
            Wall(620f, 350f, 40f, 1000f),
            Wall(30f, 850f, 900f, 40f)
        )

        var dx = moveX
        var dy = moveY

        if (abs(dx) < deadZone) dx = 0f
        if (abs(dy) < deadZone) dy = 0f

        var newX = ballX + dx * sensitivity
        var newY = ballY + dy * sensitivity

        if (newX < ballRadius) newX = ballRadius
        if (newX > screenWidth - ballRadius) newX = screenWidth - ballRadius
        if (newY < ballRadius) newY = ballRadius
        if (newY > screenHeight - ballRadius) newY = screenHeight - ballRadius

        val ballBox = Rect(
            newX - ballRadius,
            newY - ballRadius,
            newX + ballRadius,
            newY + ballRadius
        )

        var hitWall = false

        for (wall in walls) {
            val wallBox = Rect(
                wall.x,
                wall.y,
                wall.x + wall.width,
                wall.y + wall.height
            )

            if (ballBox.overlaps(wallBox)) {
                hitWall = true
                break
            }
        }

        if (!hitWall) {
            ballX = newX
            ballY = newY
        }

        drawRect(
            color = Color(0xFF1E3A5F),
            style = Stroke(width = 6f)
        )

        for (wall in walls) {
            drawRect(
                color = Color(0xFF6A4C93),
                topLeft = Offset(wall.x, wall.y),
                size = Size(wall.width, wall.height)
            )
        }

        drawRect(
            color = Color(0xFFFFD166),
            topLeft = Offset(screenWidth - 150f, screenHeight - 150f),
            size = Size(100f, 100f)
        )

        drawCircle(
            color = Color(0xFFE63946),
            radius = ballRadius,
            center = Offset(ballX, ballY)
        )
    }
}