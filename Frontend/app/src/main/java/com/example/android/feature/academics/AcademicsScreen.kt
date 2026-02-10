package com.example.android.feature.academics

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AcademicsScreen(onNavigate: (String) -> Unit) {
    val items = listOf(
        "Course Registration" to "academics_course_registration",
        "Course Work" to "academics_course_work",
        "Exam Card" to "academics_exam_card",
        "Exam Audit" to "academics_exam_audit"
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        items.forEach { (label, route) ->
            NavigationDrawerItem(
                label = { Text(label) },
                selected = false,
                onClick = { onNavigate(route) },
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
            )
        }
    }
}
