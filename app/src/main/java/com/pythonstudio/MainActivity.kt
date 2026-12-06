package com.pythonstudio

import android.os.Bundle
import android.os.Handler
import android.os.Looper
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.concurrent.CountDownLatch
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
    val context = LocalContext.current.applicationContext
    val workspace = remember { ProjectWorkspace(context) }
    var projectName by remember {
        mutableStateOf(workspace.projects().firstOrNull()?.name ?: workspace.createProject("MiProyecto").name)
    }
    var currentFile by remember { mutableStateOf("main.py") }
    var files by remember { mutableStateOf(workspace.paths(projectName)) }
    var source by remember { mutableStateOf(workspace.read(projectName, currentFile)) }
    var isDirty by remember { mutableStateOf(false) }
    var console by remember { mutableStateOf("Python Studio · CPython 3.14.10") }
    var isRunning by remember { mutableStateOf(false) }
    var showFiles by remember { mutableStateOf(false) }
    var showProjects by remember { mutableStateOf(false) }
    var showNewFile by remember { mutableStateOf(false) }
    var showNewProject by remember { mutableStateOf(false) }
    var newFilePath by remember { mutableStateOf("") }
    var newProjectName by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Listo") }
    var breakpoints by remember { mutableStateOf(setOf<Int>()) }
    var showInputDialog by remember { mutableStateOf(false) }
    var inputPrompt by remember { mutableStateOf("Introduce un valor") }
    var inputValue by remember { mutableStateOf("") }
    var showDebuggerDialog by remember { mutableStateOf(false) }
    var pausedLine by remember { mutableStateOf(0) }
    var debugVariables by remember { mutableStateOf("") }
    var debugReason by remember { mutableStateOf("") }
    var pendingInput by remember { mutableStateOf<((String) -> Unit)?>(null) }
    var pendingDebugCommand by remember { mutableStateOf<((String) -> Unit)?>(null) }
    var showPipManager by remember { mutableStateOf(false) }
    var pipPackage by remember { mutableStateOf("") }
    var pipOutput by remember { mutableStateOf("Gestor pip · runtime CPython 3.14.10") }
    var pipBusy by remember { mutableStateOf(false) }
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    val scope = rememberCoroutineScope()

    PythonRuntimeCallbacks.inputHandler = { prompt ->
        val latch = CountDownLatch(1)
        var answer = ""
        mainHandler.post {
            inputPrompt = prompt.ifBlank { "Introduce un valor" }
            inputValue = ""
            pendingInput = { value ->
                answer = value
                pendingInput = null
                showInputDialog = false
                latch.countDown()
            }
            showInputDialog = true
        }
        latch.await()
        answer
    }
    PythonRuntimeCallbacks.debuggerHandler = { line, variables, reason ->
        val latch = CountDownLatch(1)
        var command = "continue"
        mainHandler.post {
            pausedLine = line
            debugVariables = variables
            debugReason = reason
            pendingDebugCommand = { value ->
                command = value
                pendingDebugCommand = null
                showDebuggerDialog = false
                latch.countDown()
            }
            showDebuggerDialog = true
        }
        latch.await()
        command
    }

    fun runPip(action: String, argument: String = "") {
        scope.launch {
            pipBusy = true
            pipOutput = try {
                withContext(Dispatchers.IO) {
                    PythonRuntime.ensureInitialized(context, workspace.projectDirectory(projectName))
                    PythonRuntime.pip(action, argument)
                }
            } catch (error: Exception) {
                "Error de pip: ${error.message}"
            }
            pipBusy = false
        }
    }

    fun refreshFiles() {
        files = workspace.paths(projectName)
    }

    fun saveFile() {
        workspace.write(projectName, currentFile, source)
        isDirty = false
        status = "Guardado: $currentFile"
        refreshFiles()
    }

    fun openFile(path: String) {
        if (isDirty) saveFile()
        source = workspace.read(projectName, path)
        currentFile = path
        isDirty = false
        showFiles = false
        status = "Abierto: $path"
    }

    MaterialTheme(colorScheme = darkColorScheme()) {
        Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF080D17)) {
            Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Python Studio", color = EditorForeground, fontSize = 23.sp)
                        Text("$projectName  ·  $currentFile" + if (isDirty) "  •" else "",
                            color = Muted, fontSize = 12.sp)
                    }
                    Button(onClick = { showProjects = true }) { Text("Proyecto") }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Button(onClick = { showFiles = true }) { Text("Archivos") }
                    Button(onClick = { showNewFile = true }) { Text("+ Archivo") }
                    Button(onClick = { saveFile() }, enabled = isDirty) { Text("Guardar") }
                    Button(
                        enabled = !isRunning && !pipBusy,
                        onClick = {
                            saveFile()
                            scope.launch {
                                isRunning = true
                                status = "Ejecutando $currentFile…"
                                console = try {
                                    withContext(Dispatchers.IO) {
                                        PythonRuntime.ensureInitialized(context, workspace.projectDirectory(projectName))
                                        PythonRuntime.execute(source)
                                    }.ifBlank { "Programa finalizado sin salida." }
                                } catch (error: Exception) {
                                    "No se pudo ejecutar Python:\n${error.message}"
                                }
                                isRunning = false
                                status = "Ejecución finalizada"
                            }
                        }
                    ) { Text(if (isRunning) "Ejecutando…" else "▶ Ejecutar") }
                    Button(
                        enabled = !isRunning,
                        onClick = {
                            saveFile()
                            scope.launch {
                                isRunning = true
                                status = "Depurando $currentFile…"
                                console = try {
                                    withContext(Dispatchers.IO) {
                                        PythonRuntime.ensureInitialized(context, workspace.projectDirectory(projectName))
                                        PythonRuntime.debug(source, breakpoints)
                                    }.ifBlank { "Depuración finalizada." }
                                } catch (error: Exception) {
                                    "Error del depurador:\n${error.message}"
                                }
                                isRunning = false
                                status = "Depuración finalizada"
                            }
                        }
                    ) { Text("🐞 Depurar") }
                    Button(onClick = { showPipManager = true }, enabled = !isRunning) { Text("Paquetes") }
                }

                Text("EDITOR  /  $currentFile", color = Muted, fontSize = 11.sp,
                    modifier = Modifier.padding(top = 12.dp, bottom = 6.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    color = EditorBackground,
                    shape = MaterialTheme.shapes.medium
                ) {
                    Row(modifier = Modifier.fillMaxSize().padding(vertical = 12.dp)) {
                        val lineCount = source.count { it == '\n' } + 1
                        Column(
                            modifier = Modifier.width(42.dp).verticalScroll(rememberScrollState())
                                .padding(end = 8.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            repeat(lineCount) { index ->
                                val lineNumber = index + 1
                                TextButton(
                                    onClick = {
                                        breakpoints = if (lineNumber in breakpoints) {
                                            breakpoints - lineNumber
                                        } else {
                                            breakpoints + lineNumber
                                        }
                                    },
                                    modifier = Modifier.height(22.dp)
                                ) {
                                    Text(
                                        (if (lineNumber in breakpoints) "●" else " ") + lineNumber,
                                        color = if (lineNumber in breakpoints) Color(0xFFFF7777) else Color(0xFF586579),
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 12.sp,
                                        lineHeight = 22.sp
                                    )
                                }
                            }
                        }
                        BasicTextField(
                            value = source,
                            onValueChange = { source = it; isDirty = true; status = "Modificado" },
                            modifier = Modifier.weight(1f).fillMaxSize()
                                .horizontalScroll(rememberScrollState())
                                .verticalScroll(rememberScrollState()).padding(end = 12.dp),
                            textStyle = TextStyle(color = EditorForeground,
                                fontFamily = FontFamily.Monospace, fontSize = 14.sp, lineHeight = 22.sp),
                            visualTransformation = PythonSyntaxHighlight
                        )
                    }
                }

                Text("CONSOLA", color = Muted, fontSize = 11.sp,
                    modifier = Modifier.padding(top = 12.dp, bottom = 6.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth().height(170.dp),
                    color = PanelBackground, shape = MaterialTheme.shapes.medium
                ) {
                    Text(console, modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                        .padding(12.dp), color = Color(0xFF9FE6B8),
                        fontFamily = FontFamily.Monospace, fontSize = 12.sp, lineHeight = 19.sp)
                }
                Text(status, color = Muted, fontSize = 11.sp,
                    modifier = Modifier.padding(top = 6.dp))
            }
        }
    }

    if (showInputDialog) {
        AlertDialog(
            onDismissRequest = { },
            title = { Text("Entrada de Python") },
            text = {
                Column {
                    Text(inputPrompt)
                    OutlinedTextField(
                        value = inputValue,
                        onValueChange = { inputValue = it },
                        label = { Text("Tu respuesta") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    pendingInput?.invoke(inputValue)
                    showInputDialog = false
                    inputValue = ""
                }) { Text("Enviar") }
            }
        )
    }

    if (showDebuggerDialog) {
        AlertDialog(
            onDismissRequest = { },
            title = { Text("Depurador · línea $pausedLine") },
            text = {
                Column {
                    Text(debugReason, color = Color(0xFFFFC56E))
                    Text("Variables locales", modifier = Modifier.padding(top = 8.dp))
                    Text(
                        debugVariables,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        modifier = Modifier.height(180.dp).verticalScroll(rememberScrollState())
                    )
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = {
                        pendingDebugCommand?.invoke("continue")
                        showDebuggerDialog = false
                    }) { Text("Continuar") }
                    TextButton(onClick = {
                        pendingDebugCommand?.invoke("step")
                        showDebuggerDialog = false
                    }) { Text("Paso") }
                    TextButton(onClick = {
                        pendingDebugCommand?.invoke("stop")
                        showDebuggerDialog = false
                    }) { Text("Detener") }
                }
            }
        )
    }


    if (showPipManager) {
        AlertDialog(
            onDismissRequest = { showPipManager = false },
            title = { Text("Gestor de paquetes · pip") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = pipPackage,
                        onValueChange = { pipPackage = it },
                        label = { Text("Paquete, versión o ruta requirements.txt") },
                        singleLine = true,
                        enabled = !pipBusy
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(enabled = !pipBusy && pipPackage.isNotBlank(), onClick = { runPip("install", pipPackage) }) { Text("Instalar") }
                        TextButton(enabled = !pipBusy && pipPackage.isNotBlank(), onClick = { runPip("upgrade", pipPackage) }) { Text("Actualizar") }
                        TextButton(enabled = !pipBusy && pipPackage.isNotBlank(), onClick = { runPip("uninstall", pipPackage) }) { Text("Desinstalar") }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(enabled = !pipBusy, onClick = { runPip("list") }) { Text("Instalados") }
                        TextButton(enabled = !pipBusy, onClick = { runPip("check") }) { Text("Comprobar") }
                        TextButton(enabled = !pipBusy, onClick = { runPip("freeze") }) { Text("Exportar") }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(enabled = !pipBusy && pipPackage.isNotBlank(), onClick = { runPip("versions", pipPackage) }) { Text("Versiones") }
                        TextButton(enabled = !pipBusy && pipPackage.isNotBlank(), onClick = { runPip("details", pipPackage) }) { Text("Detalles") }
                        TextButton(enabled = !pipBusy && pipPackage.isNotBlank(), onClick = { runPip("download", pipPackage) }) { Text("Descargar") }
                    }
                    TextButton(enabled = !pipBusy && pipPackage.isNotBlank(), onClick = { runPip("requirements", pipPackage) }) {
                        Text("Instalar requirements")
                    }
                    Text(
                        if (pipBusy) "Procesando pip…" else pipOutput,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        modifier = Modifier.height(190.dp).verticalScroll(rememberScrollState())
                    )
                }
            },
            confirmButton = { TextButton(onClick = { showPipManager = false }) { Text("Cerrar") } }
        )
    }

    if (showFiles) {
        AlertDialog(
            onDismissRequest = { showFiles = false },
            title = { Text("Archivos de $projectName") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    files.forEach { path ->
                        TextButton(onClick = { openFile(path) }) {
                            Text(if (path == currentFile) "●  $path" else "   $path")
                        }
                    }
                    if (files.isEmpty()) Text("Este proyecto todavía no tiene archivos Python.")
                }
            },
            confirmButton = { TextButton(onClick = { showFiles = false }) { Text("Cerrar") } }
        )
    }

    if (showNewFile) {
        AlertDialog(
            onDismissRequest = { showNewFile = false },
            title = { Text("Crear archivo Python") },
            text = {
                OutlinedTextField(value = newFilePath, onValueChange = { newFilePath = it },
                    label = { Text("Ruta, por ejemplo utils.py") }, singleLine = true)
            },
            confirmButton = {
                TextButton(onClick = {
                    try {
                        val path = if (newFilePath.endsWith(".py")) newFilePath else "$newFilePath.py"
                        workspace.createPythonFile(projectName, path)
                        refreshFiles()
                        openFile(path)
                        newFilePath = ""
                        showNewFile = false
                    } catch (error: Exception) {
                        status = error.message ?: "No se pudo crear el archivo."
                    }
                }) { Text("Crear") }
            },
            dismissButton = { TextButton(onClick = { showNewFile = false }) { Text("Cancelar") } }
        )
    }

    if (showProjects) {
        AlertDialog(
            onDismissRequest = { showProjects = false },
            title = { Text("Proyectos") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    workspace.projects().forEach { project ->
                        TextButton(onClick = {
                            if (isDirty) saveFile()
                            projectName = project.name
                            val projectFiles = workspace.paths(project.name)
                            if ("main.py" !in projectFiles) workspace.createPythonFile(project.name, "main.py")
                            files = workspace.paths(project.name)
                            currentFile = "main.py"
                            source = workspace.read(project.name, currentFile)
                            isDirty = false
                            showProjects = false
                            status = "Proyecto: ${project.name}"
                        }) { Text(project.name) }
                    }
                    TextButton(onClick = { showProjects = false; showNewProject = true }) {
                        Text("+ Nuevo proyecto")
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showProjects = false }) { Text("Cerrar") } }
        )
    }

    if (showNewProject) {
        AlertDialog(
            onDismissRequest = { showNewProject = false },
            title = { Text("Nuevo proyecto") },
            text = {
                OutlinedTextField(value = newProjectName, onValueChange = { newProjectName = it },
                    label = { Text("Nombre del proyecto") }, singleLine = true)
            },
            confirmButton = {
                TextButton(onClick = {
                    try {
                        val project = workspace.createProject(newProjectName)
                        projectName = project.name
                        currentFile = "main.py"
                        source = workspace.read(projectName, currentFile)
                        files = workspace.paths(projectName)
                        isDirty = false
                        newProjectName = ""
                        showNewProject = false
                        status = "Proyecto creado"
                    } catch (error: Exception) {
                        status = error.message ?: "No se pudo crear el proyecto."
                    }
                }) { Text("Crear") }
            },
            dismissButton = { TextButton(onClick = { showNewProject = false }) { Text("Cancelar") } }
        )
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
