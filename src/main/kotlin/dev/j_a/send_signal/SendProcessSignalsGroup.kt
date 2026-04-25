package dev.j_a.send_signal

import com.intellij.openapi.actionSystem.ActionGroup
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.project.DumbAware

class SendProcessSignalsGroup : ActionGroup(), DumbAware {
    override fun getActionUpdateThread(): ActionUpdateThread {
        return ActionUpdateThread.BGT
    }

    override fun update(e: AnActionEvent) {
        val service = SendSignalService.getInstance()
        if (!service.isAvailable) {
            e.presentation.isEnabledAndVisible = false
        } else {
            e.presentation.isEnabled = service.findProcess(e) != null
        }
    }

    override fun getChildren(e: AnActionEvent?): Array<out AnAction> {
        return SendSignalService.getInstance().availableSignals.map { SendProcessSignalAction(it) }.toTypedArray()
    }
}