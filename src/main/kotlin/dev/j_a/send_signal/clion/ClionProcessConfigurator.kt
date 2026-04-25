package dev.j_a.send_signal.clion

import com.jetbrains.cidr.execution.debugger.CidrDebugProcess
import com.jetbrains.cidr.execution.debugger.CidrDebugProcessConfigurator

class ClionProcessConfigurator : CidrDebugProcessConfigurator {
    override fun configure(process: CidrDebugProcess) {
        println(process)
    }

    override fun configureAfterSessionCreated(process: CidrDebugProcess) {
        ClionDebugProcessTracker.getInstance(process.project).registerProcess(process)
    }

    override fun configureBeforeTargetLoaded(process: CidrDebugProcess) {
        println("Configuring before target loaded")
    }
}