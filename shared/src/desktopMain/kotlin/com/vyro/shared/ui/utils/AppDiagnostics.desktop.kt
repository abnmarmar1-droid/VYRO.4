package com.vyro.shared.ui.utils

import com.vyro.shared.crash.FileCrashStore
import com.vyro.shared.utils.XdgUtils
import java.io.File

internal actual suspend fun diagnosticDeviceInfo(): DiagnosticDeviceInfo =
    DiagnosticDeviceInfo(
        platform = System.getProperty("os.name"),
        version = System.getProperty("os.version"),
        device = System.getProperty("os.arch"),
        crashes = runCatching { FileCrashStore(File(XdgUtils.getXdgDataHome(), "vyro/crashes")).count() }.getOrNull(),
    )
