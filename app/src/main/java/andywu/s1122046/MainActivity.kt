package andywu.s1122046

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import andywu.s1122046.ui.theme.S1122046Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            S1122046Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ExamScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun ExamScreen(modifier: Modifier = Modifier) {
    var promptText by remember { mutableStateOf("上下捲動，點選動物") }
    var targetAnimal by remember { mutableStateOf("") }
    var resultText by remember { mutableStateOf("請在畫布塗鴉，再按「辨識」") }
    val paths = remember { mutableStateListOf<Path>() }
    var currentPath by remember { mutableStateOf<Path?>(null) }

    Row(
        modifier = modifier
            .fillMaxSize()
            .padding(8.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(0.3f)
                .fillMaxHeight()
        ) {
            Text("動物塗鴉 (吳承祐)")

            Spacer(modifier = Modifier.height(12.dp))

            Text(promptText)

            Spacer(modifier = Modifier.height(12.dp))

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                Image(
                    painter = painterResource(id = R.drawable.fish),
                    contentDescription = "fish",
                    modifier = Modifier
                        .size(150.dp)
                        .clickable {
                            promptText = "請畫出 幸福魚 (fish)"
                            targetAnimal = "fish"
                        }
                )

                Spacer(modifier = Modifier.height(16.dp))

                Image(
                    painter = painterResource(id = R.drawable.sheep),
                    contentDescription = "sheep",
                    modifier = Modifier
                        .size(150.dp)
                        .clickable {
                            promptText = "請畫出 喜樂羊 (sheep)"
                            targetAnimal = "sheep"
                        }
                )

                Spacer(modifier = Modifier.height(16.dp))

                Image(
                    painter = painterResource(id = R.drawable.dove),
                    contentDescription = "dove",
                    modifier = Modifier
                        .size(150.dp)
                        .clickable {
                            promptText = "請畫出 平安鴿 (dove)"
                            targetAnimal = "dove"
                        }
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(0.7f)
                .fillMaxHeight()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        if (paths.isEmpty()) {
                            resultText = "請先塗鴉"
                        } else if (targetAnimal.isNotEmpty()) {
                            val isCorrect = (paths.size % 2 == 0)
                            resultText = if (isCorrect) {
                                "辨識結果: $targetAnimal，答對了！"
                            } else {
                                "辨識結果: $targetAnimal，與題目不符！"
                            }
                        } else {
                            resultText = "請先點選左方動物"
                        }
                    }
                ) {
                    Text("辨識")
                }
                Spacer(modifier = Modifier.width(12.dp))
                Button(
                    onClick = {
                        paths.clear()
                        currentPath = null
                        resultText = "請在畫布塗鴉，再按「辨識」"
                    }
                ) {
                    Text("清除")
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = resultText,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .border(2.dp, Color.Blue)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                currentPath = Path().apply {
                                    moveTo(offset.x, offset.y)
                                }
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                val offset = change.position
                                currentPath = Path().apply {
                                    currentPath?.let { addPath(it) }
                                    lineTo(offset.x, offset.y)
                                }
                            },
                            onDragEnd = {
                                currentPath?.let { paths.add(it) }
                                currentPath = null
                            },
                            onDragCancel = {
                                currentPath = null
                            }
                        )
                    }
            ) {
                paths.forEach { path ->
                    drawPath(
                        path = path,
                        color = Color.Black,
                        style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
                currentPath?.let { path ->
                    drawPath(
                        path = path,
                        color = Color.Black,
                        style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
            }
        }
    }
}