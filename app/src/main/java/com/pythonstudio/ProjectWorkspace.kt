package com.pythonstudio

import android.content.Context
import java.io.File

/** App-private, offline project storage. */
class ProjectWorkspace(context: Context) {
    private val root = File(context.filesDir, "python_projects").apply { if (!exists()) mkdirs() }

    fun projects(): List<File> = root.listFiles()
        ?.filter { it.isDirectory }
        ?.sortedBy { it.name.lowercase() }
        .orEmpty()

    fun createProject(name: String): File {
        val safeName = validateName(name)
        val project = File(root, safeName)
        check(project.mkdir()) { "El proyecto ya existe o no se pudo crear." }
        File(project, "main.py").writeText(
            "# ${safeName}\n\nprint(\"¡Hola desde Python Studio!\")\n",
            Charsets.UTF_8
        )
        return project
    }

    fun files(projectName: String): List<File> {
        val project = projectDirectory(projectName)
        return project.walkTopDown().filter { it.isFile && it.extension == "py" }
            .sortedBy { it.relativeTo(project).path.lowercase() }.toList()
    }

    fun paths(projectName: String): List<String> {
        val project = projectDirectory(projectName)
        return files(projectName).map { it.relativeTo(project).invariantSeparatorsPath }
    }

    fun read(projectName: String, relativePath: String): String {
        val file = resolve(projectName, relativePath)
        require(file.isFile) { "El archivo no existe." }
        return file.readText(Charsets.UTF_8)
    }

    fun write(projectName: String, relativePath: String, content: String) {
        val file = resolve(projectName, relativePath)
        require(file.extension == "py") { "Solo se admiten archivos .py." }
        file.parentFile?.mkdirs()
        file.writeText(content, Charsets.UTF_8)
    }

    fun createPythonFile(projectName: String, relativePath: String): File {
        val file = resolve(projectName, relativePath)
        require(file.extension == "py") { "El archivo debe terminar en .py." }
        require(!file.exists()) { "El archivo ya existe." }
        file.parentFile?.mkdirs()
        file.writeText("# Nuevo archivo Python\n", Charsets.UTF_8)
        return file
    }

    fun deletePythonFile(projectName: String, relativePath: String) {
        val file = resolve(projectName, relativePath)
        require(file.isFile && file.extension == "py") { "Archivo Python no válido." }
        check(file.delete()) { "No se pudo eliminar el archivo." }
    }

    private fun projectDirectory(name: String): File {
        val project = File(root, validateName(name)).canonicalFile
        val rootPath = root.canonicalPath + File.separator
        require(project.canonicalPath.startsWith(rootPath)) { "Ruta no válida." }
        require(project.isDirectory) { "El proyecto no existe." }
        return project
    }

    private fun resolve(projectName: String, relativePath: String): File {
        require(relativePath.isNotBlank()) { "La ruta está vacía." }
        val project = projectDirectory(projectName)
        val target = File(project, relativePath).canonicalFile
        val projectPath = project.canonicalPath + File.separator
        require(target.canonicalPath.startsWith(projectPath)) { "La ruta sale del proyecto." }
        return target
    }

    private fun validateName(name: String): String {
        val safe = name.trim()
        require(safe.matches(Regex("[A-Za-z0-9 _.-]{1,48}")) && safe != "." && safe != "..") {
            "Nombre de proyecto no válido."
        }
        return safe
    }
}
