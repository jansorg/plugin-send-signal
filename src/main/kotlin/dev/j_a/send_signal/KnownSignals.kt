package dev.j_a.send_signal

import com.intellij.util.containers.reverse

object KnownSignals {
    val signalNames = mapOf(
        1 to "SIGHUP",
        2 to "SIGINT",
        3 to "SIGQUIT",
        4 to "SIGILL",
        5 to "SIGTRAP",
        6 to "SIGABRT",
        7 to "SIGBUS",
        8 to "SIGFPE",
        9 to "SIGKILL",
        10 to "SIGUSR1",
        11 to "SIGSEGV",
        12 to "SIGUSR2",
        13 to "SIGPIPE",
        14 to "SIGALRM",
        15 to "SIGTERM",
        16 to "SIGSTKFLT",
        17 to "SIGCHLD",
        18 to "SIGCONT",
        19 to "SIGSTOP",
        20 to "SIGTSTP",
        21 to "SIGTTIN",
        22 to "SIGTTOU",
        23 to "SIGURG",
        24 to "SIGXCPU",
        25 to "SIGXFSZ",
        26 to "SIGVTALRM",
        27 to "SIGPROF",
        28 to "SIGWINCH",
        29 to "SIGIO",
        30 to "SIGPWR",
        31 to "SIGSYS",
    )

    val signalNumbers = signalNames.reverse()
}