package com.school.studentportal.shared.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import java.awt.Desktop
import java.net.URI

@Composable
actual fun rememberBrowserLauncher(): BrowserLauncher {
    return remember {
        object : BrowserLauncher {
            override fun openUrl(url: String) {
                if (Desktop.isDesktopSupported()) {
                    val desktop = Desktop.getDesktop()
                    if (desktop.isSupported(Desktop.Action.BROWSE)) {
                        desktop.browse(URI(url))
                    }
                }
            }
        }
    }
}
