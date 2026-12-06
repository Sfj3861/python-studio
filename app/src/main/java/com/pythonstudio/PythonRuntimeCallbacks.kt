package com.pythonstudio

/** JNI callbacks invoked by the embedded CPython extension module. */
object PythonRuntimeCallbacks {
    @Volatile var inputHandler: ((String) -> String)? = null
    @Volatile var debuggerHandler: ((Int, String, String) -> String)? = null

    @JvmStatic
    fun requestInput(prompt: String): String =
        inputHandler?.invoke(prompt)
            ?: throw IllegalStateException("La consola interactiva no está disponible.")

    @JvmStatic
    fun debuggerPause(line: Int, variables: String, reason: String): String =
        debuggerHandler?.invoke(line, variables, reason) ?: "stop"
}
