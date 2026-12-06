package com.pythonstudio

import android.os.Handler
import android.os.Looper
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit

/**
 * Bridges Python input() requests to a Compose UI.
 * Python execution runs on a worker thread; the UI callback is posted to main.
 */
class PythonInputBridge(
    private val onPrompt: (String) -> Unit
) {
    private val answers = LinkedBlockingQueue<String>()

    fun readLine(prompt: String): String {
        Handler(Looper.getMainLooper()).post { onPrompt(prompt) }
        return answers.take()
    }

    fun submit(value: String) {
        answers.put(value)
    }
}

/**
 * Minimal line debugger bridge. Python pauses at breakpoints or step events,
 * reports a snapshot, then blocks until the user selects a command.
 */
class PythonDebuggerBridge(
    private val onPause: (Int, String, String) -> Unit
) {
    private val commands = LinkedBlockingQueue<String>()

    fun pause(line: Int, variables: String, reason: String): String {
        Handler(Looper.getMainLooper()).post {
            onPause(line, variables, reason)
        }
        return commands.take()
    }

    fun sendCommand(command: String) {
        commands.put(command)
    }
}
