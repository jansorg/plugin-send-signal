package dev.j_a.send_signal

import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.execution.process.ProcessHandler
import com.intellij.execution.util.ExecUtil
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.LangDataKeys
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.service
import com.intellij.openapi.diagnostic.thisLogger
import com.intellij.openapi.project.Project
import com.intellij.util.concurrency.ThreadingAssertions
import com.intellij.util.io.awaitExit
import com.intellij.util.system.OS
import dev.j_a.send_signal.clion.ClionDebugProcessTracker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.future.await
import kotlinx.coroutines.withContext

@Service(Service.Level.APP)
class SendSignalService {
    companion object {
        fun getInstance(): SendSignalService {
            return service()
        }
    }

    val isAvailable: Boolean
        get() {
            return OS.CURRENT != OS.Windows
        }

    @Volatile
    var availableSignals: List<ProcessSignalDefinition> = emptyList()
        private set

    fun findProcess(e: AnActionEvent): ProcessHandler? {
        return LangDataKeys.RUN_CONTENT_DESCRIPTOR.getData(e.dataContext)?.processHandler
    }

    fun loadAvailableSignals() {
        ThreadingAssertions.assertBackgroundThread()

        val output = ExecUtil.execAndGetOutput(GeneralCommandLine("kill", "-l"))
        if (output.checkSuccess(thisLogger())) {
            this.availableSignals = output.stdoutLines.flatMap { it.split(" ") }.map {
                ProcessSignalDefinition(if (it.startsWith("SIG")) it else "SIG$it")
            }
        }
    }

    suspend fun sendSignal(project: Project, process: ProcessHandler, signal: ProcessSignalDefinition): Boolean {
        ThreadingAssertions.assertBackgroundThread()

        if (sendWithCustomHandler(project, process, signal)) {
            return true
        }

        val pid = process.nativePid?.await() ?: return false
        return sendSignalToPid(pid, signal)
    }

    private suspend fun sendWithCustomHandler(project: Project, process: ProcessHandler, signal: ProcessSignalDefinition): Boolean {
        val debugProcess = ClionDebugProcessTracker.getInstance(project).processes().find { it.processHandler == process } ?: return false
        val pid = debugProcess.localDebuggerPid ?: return false

        val children = findChildProcesses(pid)
        if (children.isEmpty()) {
            return false
        }

        for (childProcess in children) {
            sendSignalToPid(childProcess.pid(), signal)
        }
        return true
    }

    private suspend fun sendSignalToPid(pid: Long, signal: ProcessSignalDefinition): Boolean {
        return withContext(Dispatchers.IO) {
            val exitCode = GeneralCommandLine("kill", "-s", signal.name, "$pid")
                .createProcess()
                .awaitExit()
            exitCode == 0
        }
    }

    @Suppress("TYPE_MISMATCH_BASED_ON_JAVA_ANNOTATIONS")
    private fun findChildProcesses(pid: Long): List<ProcessHandle> {
        return ProcessHandle.of(pid)
            .map { it.children().toList() }
            .orElse(emptyList())
    }
}