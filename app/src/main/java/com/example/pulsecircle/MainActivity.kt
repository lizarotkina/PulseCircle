package com.example.pulsecircle

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pulsecircle.ui.theme.PulseCircleTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PulseCircleTheme {
                PulseScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PulseScreen(viewModel: PulseViewModel = viewModel()) {
    val state by viewModel.state.collectAsState()

    val targetRadius = when (state.phase) {
        Phase.INHALE -> 1f
        Phase.HOLD -> 1f
        Phase.EXHALE -> 0.4f
    }
    val animatedScale by animateFloatAsState(
        targetValue = if (state.isRunning) targetRadius else 0.7f,
        animationSpec = tween(durationMillis = 4000),
        label = "scale"
    )

    Scaffold(
        topBar = { TopAppBar(title = { Text("Pulse Circle") }) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = state.phase.label,
                fontSize = 28.sp,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(24.dp))

            Canvas(modifier = Modifier.size(260.dp)) {
                val center = Offset(size.width / 2, size.height / 2)
                val maxRadius = size.minDimension / 2 - 8.dp.toPx()
                val radius = maxRadius * animatedScale

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF4CAF50).copy(alpha = 0.35f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = radius * 1.2f
                    ),
                    radius = radius * 1.2f,
                    center = center
                )

                drawCircle(
                    color = Color(0xFF4CAF50),
                    radius = radius,
                    center = center,
                    style = Stroke(width = 8.dp.toPx())
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Циклов: ${state.cycles}", fontSize = 18.sp)

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { viewModel.toggle() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (state.isRunning) "Стоп" else "Старт")
            }
        }
    }
}