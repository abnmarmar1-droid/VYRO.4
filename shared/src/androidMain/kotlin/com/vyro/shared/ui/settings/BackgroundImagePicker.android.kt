package com.vyro.shared.ui.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
internal actual fun rememberBackgroundImagePicker(onPicked: (String) -> Unit): (() -> Unit)? {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri == null) return@rememberLauncherForActivityResult
            scope.launch {
                // Copy into app storage so the background survives if the original moves.
                val path =
                    withContext(Dispatchers.IO) {
                        runCatching {
                            val target = File(context.filesDir, "app_background_${System.currentTimeMillis()}")
                            context.contentResolver.openInputStream(uri)!!.use { input ->
                                target.outputStream().use { input.copyTo(it) }
                            }
                            context.filesDir
                                .listFiles { file -> file.name.startsWith("app_background_") && file != target }
                                ?.forEach { it.delete() }
                            target.absolutePath
                        }.getOrNull()
                    }
                if (path != null) onPicked(path)
            }
        }
    return { runCatching { launcher.launch("image/*") } }
}
