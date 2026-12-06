package com.pythonstudio

import android.content.Context
import android.os.Build
import java.io.File

/** Official CPython Android runtime loader. */
object PythonRuntime {
    const val VERSION = "3.14.10"
    private const val ABI_ARM64 = "arm64-v8a"
    private const val ABI_X86_64 = "x86_64"

    @Volatile private var initialized = false

    @Synchronized
    fun ensureInitialized(context: Context, workingDirectory: File) {
        val app = context.applicationContext
        val abi = Build.SUPPORTED_ABIS.firstOrNull {
            it == ABI_ARM64 || it == ABI_X86_64
        } ?: error("Este dispositivo no tiene una ABI compatible con Python Studio.")

        val home = File(app.filesDir, "python-runtime")
        val stdlib = File(home, "lib/python3.14/os.py")
        val marker = File(home, ".runtime-version")
        if (!stdlib.isFile || !marker.isFile || marker.readText().trim() != VERSION) {
            if (home.exists()) home.deleteRecursively()
            copyAssetTree(app, "python-runtime/$abi", home)
            marker.writeText(VERSION)
        }

        val sitePackages = File(home, "lib/python3.14/site-packages")
        check(sitePackages.exists() || sitePackages.mkdirs()) {
            "No se pudo preparar site-packages."
        }

        if (!initialized) {
            System.loadLibrary("pythonstudio")
            check(nativeInitialize(home.absolutePath, workingDirectory.absolutePath)) {
                "No se pudo iniciar CPython."
            }
            initialized = true
        } else {
            check(nativeSetWorkingDirectory(workingDirectory.absolutePath)) {
                "No se pudo cambiar el directorio del proyecto."
            }
        }
    }

    fun execute(source: String): String = nativeExecute(source, intArrayOf(), false)
    fun debug(source: String, breakpoints: Set<Int>): String =
        nativeExecute(source, breakpoints.sorted().toIntArray(), true)
    fun pip(action: String, argument: String = ""): String = nativePip(action, argument)

    private fun copyAssetTree(context: Context, assetPath: String, destination: File) {
        val children = context.assets.list(assetPath)
            ?: throw IllegalStateException("No se pudo leer el runtime: $assetPath")
        if (children.isEmpty()) {
            val parentDir = destination.parentFile
            check(parentDir == null || parentDir.exists() || parentDir.mkdirs()) {
                "No se pudo crear el directorio del runtime."
            }
            context.assets.open(assetPath).use { input ->
                destination.outputStream().use { output -> input.copyTo(output) }
            }
            return
        }
        check(destination.exists() || destination.mkdirs()) {
            "No se pudo crear el directorio del runtime."
        }
        for (child in children) {
            copyAssetTree(context, "$assetPath/$child", File(destination, child))
        }
    }

    private external fun nativeInitialize(home: String, workingDirectory: String): Boolean
    private external fun nativeSetWorkingDirectory(path: String): Boolean
    private external fun nativeExecute(source: String, breakpoints: IntArray, debug: Boolean): String
    private external fun nativePip(action: String, argument: String): String
}
