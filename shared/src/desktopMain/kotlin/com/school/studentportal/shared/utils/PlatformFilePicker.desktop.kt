package com.school.studentportal.shared.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import javax.swing.SwingUtilities

actual class PlatformFile(val file: File) {
    actual val name: String get() = file.name

    actual suspend fun readBytes(): ByteArray = withContext(Dispatchers.IO) {
        file.readBytes()
    }
}

@Composable
actual fun rememberFilePicker(onResult: (PlatformFile?) -> Unit): FilePickerLauncher {
    return remember {
        object : FilePickerLauncher {
            override fun launch() {
                // AWT needs to run on EDT/UI thread? invokeLater? 
                // Actually FileDialog blocks. We should probably run it carefully.
                // But we are in Compose Desktop.
                
                SwingUtilities.invokeLater {
                    // Create a hidden frame as parent
                    val frame = Frame()
                    val fileDialog = FileDialog(frame, "Select File", FileDialog.LOAD)
                    fileDialog.isVisible = true
                    
                    val directory = fileDialog.directory
                    val file = fileDialog.file
                    
                    if (directory != null && file != null) {
                        onResult(PlatformFile(File(directory, file)))
                    } else {
                        onResult(null)
                    }
                    frame.dispose()
                }
            }
        }
    }
}
