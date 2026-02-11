import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.school.studentportal.shared.App

fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "Student Portal") {
        App()
    }
}
