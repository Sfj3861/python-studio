package com.pythonstudio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chaquo.python.Python
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val EditorBackground = Color(0xFF111827)
private val PanelBackground = Color(0xFF0B1220)
private val EditorForeground = Color(0xFFE5E7EB)
private val Muted = Color(0xFF7C8798)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { PythonStudioApp() }
    }
}

@Composable
private fun PythonStudioApp() {
    var source by remember {
        mutableStateOf(
            """nombre = "Marc"
print("Hola", nombre)

for numero in range(1, 6):
    print(numero)
"""
        )
    }
    var console by remember { mutableStateOf("Python Studio · Runtime preparado") }
    var isRunning by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    MaterialTheme(colorScheme = darkColorScheme()) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFF080D17)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            "Python Studio",
                            color = EditorForeground,
                            fontSize = 23.sp
                        )
                        Text(
                            "Python 3.13  ·  main.py",
                            color = Muted,
                            fontSize = 12.sp
                        )
                    }
                    Button(
                        enabled = !isRunning,
                        onClick = {
                            scope.launch {
                                isRunning = true
                                console = try {
                                    withContext(Dispatchers.IO) {
                                        Python.getInstance()
                                            .getModule("runner")
                                            .callAttr("run_code", source)
                                            .toString()
                                    }.ifBlank { "Programa finalizado sin salida." }
                                } catch (error: Exception) {
                                    "No se pudo ejecutar Python:\n${error.message}"
                                }
                                isRunning = false
                            }
                        }
                    ) {
                        Text(if (isRunning) "Ejecutando…" else "▶ Ejecutar")
                    }
                }

                Spacer(Modifier.height(12.dp))

                Text(
                    "EDITOR  /  main.py",
                    color = Muted,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    color = EditorBackground,
                    shape = MaterialTheme.shapes.medium
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(vertical = 12.dp)
                    ) {
                        val lineCount = source.count { it == '\n' } + 1
                        Column(
                            modifier = Modifier
                                .width(42.dp)
                                .verticalScroll(rememberScrollState())
                                .padding(end = 8.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            repeat(lineCount) { index ->
                                Text(
                                    text = (index + 1).toString(),
                                    color = Color(0xFF586579),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 14.sp,
                                    lineHeight = 22.sp
                                )
                            }
                        }

                        BasicTextField(
                            value = source,
                            onValueChange = { source = it },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .horizontalScroll(rememberScrollState())
                                .verticalScroll(rememberScrollState())
                                .padding(end = 12.dp),
                            textStyle = TextStyle(
                                color = EditorForeground,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 14.sp,
                                lineHeight = 22.sp
                            ),
                            visualTransformation = PythonSyntaxHighlight
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                Text(
                    "CONSOLA",
                    color = Muted,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    color = PanelBackground,
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(
                        text = console,
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(12.dp),
                        color = Color(0xFF9FE6B8),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        lineHeight = 19.sp
                    )
                }
            }
        }
    }
}

private object PythonSyntaxHighlight : VisualTransformation {
    private val keywords = setOf(
        "False", "None", "True", "and", "as", "assert", "async", "await",
        "break", "class", "continue", "def", "del", "elif", "else", "except",
        "finally", "for", "from", "global", "if", "import", "in", "is",
        "lambda", "nonlocal", "not", "or", "pass", "raise", "return",
        "try", "while", "with", "yield"
    )
    private val builtins = setOf(
        "abs", "all", "any", "bool", "dict", "enumerate", "float", "input",
        "int", "len", "list", "map", "max", "min", "open", "print",
        "range", "set", "str", "sum", "tuple", "type", "zip"
    )

    override fun filter(text: AnnotatedString): TransformedText {
        val highlighted = buildAnnotatedString {
            append(text.text)
            val source = text.text

            // Comments.
            Regex("#[^\\n]*").findAll(source).forEach {
                addStyle(SpanStyle(color = Color(0xFF82909F)), it.range.first, it.range.last + 1)
            }

            // String literals (single, double and triple quoted).
            Regex("(?s)(\"\"\".*?\"\"\"|'''.*?'''|\"(?:\\\\.|[^\"\\\\])*\"|'(?:\\\\.|[^'\\\\])*')").findAll(source).forEach {
                addStyle(SpanStyle(color = Color(0xFF9FE6B8)), it.range.first, it.range.last + 1)
            }

            // Numbers.
            Regex("\\b\\d+(?:\\.\\d+)?\\b").findAll(source).forEach {
                addStyle(SpanStyle(color = Color(0xFFF6C978)), it.range.first, it.range.last + 1)
            }

            // Keywords and built-in functions.
            Regex("\\b[A-Za-z_][A-Za-z0-9_]*\\b").findAll(source).forEach { match ->
                val token = match.value
                val color = when {
                    token in keywords -> Color(0xFFE58BC7)
                    token in builtins -> Color(0xFF83B7F5)
                    else -> null
                }
                if (color != null) {
                    addStyle(SpanStyle(color = color), match.range.first, match.range.last + 1)
                }
            }
        }
        return TransformedText(highlighted, OffsetMapping.Identity)
    }
}
