package dev.j_a.send_signal

import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.project.DumbAware
import com.intellij.platform.ide.progress.runWithModalProgressBlocking

class SendProcessSignalAction(val signal: ProcessSignalDefinition) : AnAction(), DumbAware {
    override fun getActionUpdateThread(): ActionUpdateThread {
        return ActionUpdateThread.BGT
    }

    override fun update(e: AnActionEvent) {
        e.presentation.text = KnownSignals.signalNumbers[signal.name]?.let { "${signal.name} ($it)" } ?: signal.name
    }

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val process = SendSignalService.getInstance().findProcess(e) ?: return

        runWithModalProgressBlocking(project, "Sending signal ${signal.name}...") {
            SendSignalService.getInstance().sendSignal(project, process, signal)
        }
    }
}