package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class CategoryInfo(
    val name: String,
    val icon: ImageVector,
    val lightAccentColor: Color,
    val darkAccentColor: Color
)

object CategoryHelper {
    val categories = listOf(
        CategoryInfo("Personal", Icons.Default.Person, Color(0xFFE3F2FD), Color(0xFF1565C0)),
        CategoryInfo("Birthday", Icons.Default.Favorite, Color(0xFFFCE4EC), Color(0xFFC2185B)),
        CategoryInfo("Vacation", Icons.Default.Home, Color(0xFFE8F5E9), Color(0xFF2E7D32)),
        CategoryInfo("Exam", Icons.Default.Edit, Color(0xFFFFF8E1), Color(0xFFF57F17)),
        CategoryInfo("Work", Icons.Default.Build, Color(0xFFECEFF1), Color(0xFF37474F)),
        CategoryInfo("Holiday", Icons.Default.Star, Color(0xFFF3E5F5), Color(0xFF7B1FA2)),
        CategoryInfo("Anniversary", Icons.Default.Favorite, Color(0xFFFFEBEE), Color(0xFFD32F2F)),
        CategoryInfo("Custom", Icons.Default.Info, Color(0xFFFBE9E7), Color(0xFFD84315))
    )

    fun getCategoryByName(name: String?): CategoryInfo {
        return categories.find { it.name.lowercase() == name?.lowercase() } ?: categories[0]
    }
}
