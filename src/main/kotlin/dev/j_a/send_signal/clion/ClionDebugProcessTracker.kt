package dev.j_a.send_signal.clion

import com.intellij.openapi.components.Service
import com.intellij.openapi.components.service
import com.intellij.openapi.project.Project
import com.jetbrains.cidr.execution.debugger.CidrDebugProcess
import kotlinx.coroutines.Job
import java.util.concurrent.CopyOnWriteArrayList

@Service(Service.Level.PROJECT)
class ClionDebugProcessTracker(val project: Project) {
    private val processes = CopyOnWriteArrayList<CidrDebugProcess>()

    fun registerProcess(process: CidrDebugProcess) {
        processes.add(process)

        @Suppress("UnstableApiUsage")
        process.coroutineScope.coroutineContext[Job]?.invokeOnCompletion {
            processes.remove(process)
        }
    }

    fun processes(): List<CidrDebugProcess> {
        return processes.toList()
    }

    companion object {
        fun getInstance(project: Project): ClionDebugProcessTracker {
            return project.service()
        }
    }
}