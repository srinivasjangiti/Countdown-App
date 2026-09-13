package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

data class BackgroundPreset(
    val id: String,
    val name: String,
    val category: String,
    val imageUrl: String,
    val gradientColors: List<Color>
)

object BackgroundHelper {
    val presets = listOf(
        // Nature
        BackgroundPreset(
            id = "nature_mountains",
            name = "Whispering Mountains",
            category = "Nature",
            imageUrl = "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?q=80&w=600&auto=format&fit=crop",
            gradientColors = listOf(Color(0xFF1E2022), Color(0xFF42474C), Color(0xFF6D7378))
        ),
        BackgroundPreset(
            id = "nature_forests",
            name = "Emerald Canopy",
            category = "Nature",
            imageUrl = "https://images.unsplash.com/photo-1511497584788-876760111969?q=80&w=600&auto=format&fit=crop",
            gradientColors = listOf(Color(0xFF0F3024), Color(0xFF1B4D3E), Color(0xFF386B5B))
        ),
        BackgroundPreset(
            id = "nature_lakes",
            name = "Still Waters",
            category = "Nature",
            imageUrl = "https://images.unsplash.com/photo-1470071459604-3b5ec3a7fe05?q=80&w=600&auto=format&fit=crop",
            gradientColors = listOf(Color(0xFF0E2E3E), Color(0xFF19495F), Color(0xFF305B70))
        ),
        BackgroundPreset(
            id = "nature_snow",
            name = "Arctic Glow",
            category = "Nature",
            imageUrl = "https://images.unsplash.com/photo-1491002052546-bf38f186af56?q=80&w=600&auto=format&fit=crop",
            gradientColors = listOf(Color(0xFF1A263B), Color(0xFF2F405E), Color(0xFF4D6180))
        ),

        // Minimal
        BackgroundPreset(
            id = "minimal_gradient",
            name = "Peach Sunrise",
            category = "Minimal",
            imageUrl = "https://images.unsplash.com/photo-1557683316-973673baf926?q=80&w=600&auto=format&fit=crop",
            gradientColors = listOf(Color(0xFF3F1D20), Color(0xFF5A353A), Color(0xFF7B5156))
        ),
        BackgroundPreset(
            id = "minimal_abstract",
            name = "Cosmic Violet",
            category = "Minimal",
            imageUrl = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?q=80&w=600&auto=format&fit=crop",
            gradientColors = listOf(Color(0xFF1E152A), Color(0xFF3B2754), Color(0xFF5B417B))
        ),
        BackgroundPreset(
            id = "minimal_geometric",
            name = "Nordic Sand",
            category = "Minimal",
            imageUrl = "https://images.unsplash.com/photo-1600585154340-be6161a56a0c?q=80&w=600&auto=format&fit=crop",
            gradientColors = listOf(Color(0xFF2E2D2B), Color(0xFF4A4641), Color(0xFF6B665E))
        ),

        // Travel
        BackgroundPreset(
            id = "travel_beaches",
            name = "Golden Coast",
            category = "Travel",
            imageUrl = "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?q=80&w=600&auto=format&fit=crop",
            gradientColors = listOf(Color(0xFF352210), Color(0xFF543B22), Color(0xFF75593C))
        ),
        BackgroundPreset(
            id = "travel_cities",
            name = "Tokyo Nights",
            category = "Travel",
            imageUrl = "https://images.unsplash.com/photo-1503899036084-c55cdd92da26?q=80&w=600&auto=format&fit=crop",
            gradientColors = listOf(Color(0xFF19112F), Color(0xFF2E2054), Color(0xFF4D3882))
        ),
        BackgroundPreset(
            id = "travel_roads",
            name = "Open Highway",
            category = "Travel",
            imageUrl = "https://images.unsplash.com/photo-1469854523086-cc02fe5d8800?q=80&w=600&auto=format&fit=crop",
            gradientColors = listOf(Color(0xFF232223), Color(0xFF3F3B3E), Color(0xFF5C575A))
        ),

        // Night
        BackgroundPreset(
            id = "night_stars",
            name = "Stardust",
            category = "Night",
            imageUrl = "https://images.unsplash.com/photo-1506318137071-a8e063b4bec0?q=80&w=600&auto=format&fit=crop",
            gradientColors = listOf(Color(0xFF0B0D1B), Color(0xFF131731), Color(0xFF242C5D))
        ),
        BackgroundPreset(
            id = "night_moon",
            name = "Lunar Eclipse",
            category = "Night",
            imageUrl = "https://images.unsplash.com/photo-1532798369041-b33eb576ef16?q=80&w=600&auto=format&fit=crop",
            gradientColors = listOf(Color(0xFF1F1F1F), Color(0xFF333333), Color(0xFF4F4F4F))
        ),
        BackgroundPreset(
            id = "night_landscapes",
            name = "Nordic Aurora",
            category = "Night",
            imageUrl = "https://images.unsplash.com/photo-1517022812141-23620dba5c23?q=80&w=600&auto=format&fit=crop",
            gradientColors = listOf(Color(0xFF11251D), Color(0xFF203C31), Color(0xFF365D4F))
        ),

        // Architecture
        BackgroundPreset(
            id = "arch_modern",
            name = "Brutalist Lines",
            category = "Architecture",
            imageUrl = "https://images.unsplash.com/photo-1513694203232-719a280e022f?q=80&w=600&auto=format&fit=crop",
            gradientColors = listOf(Color(0xFF1D262F), Color(0xFF313F4F), Color(0xFF4A5C70))
        ),
        BackgroundPreset(
            id = "arch_interior",
            name = "Warm Atelier",
            category = "Architecture",
            imageUrl = "https://images.unsplash.com/photo-1484154218962-a197022b5858?q=80&w=600&auto=format&fit=crop",
            gradientColors = listOf(Color(0xFF2C221C), Color(0xFF45362F), Color(0xFF635147))
        )
    )

    fun getPresetById(id: String?): BackgroundPreset? {
        return presets.find { it.id == id }
    }
}

@Composable
fun AestheticBackgroundContainer(
    backgroundType: String,
    backgroundValue: String?,
    modifier: Modifier = Modifier,
    shape: Shape? = null,
    blurBackground: Boolean = false,
    content: @Composable () -> Unit
) {
    Box(
        modifier = if (shape != null) modifier.clip(shape) else modifier
    ) {
        // Render background layers
        when (backgroundType) {
            "builtin" -> {
                val preset = BackgroundHelper.getPresetById(backgroundValue)
                if (preset != null) {
                    // Offline gradient fallback, beautifully blended with loaded images
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(preset.gradientColors))
                    )
                    AsyncImage(
                        model = preset.imageUrl,
                        contentDescription = preset.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .then(if (blurBackground) Modifier.blur(8.dp) else Modifier)
                    )
                    // Semi-dark aesthetic overlay to guarantee text legibility
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.3f),
                                        Color.Black.copy(alpha = 0.7f)
                                    )
                                )
                            )
                    )
                } else {
                    DefaultSolidBackground()
                }
            }
            "custom" -> {
                if (!backgroundValue.isNullOrBlank()) {
                    // Gray placeholder till URI loads
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF1C1B1F))
                    )
                    AsyncImage(
                        model = backgroundValue,
                        contentDescription = "Custom Background",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .then(if (blurBackground) Modifier.blur(8.dp) else Modifier)
                    )
                    // Semi-dark aesthetic overlay to guarantee text legibility
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.35f),
                                        Color.Black.copy(alpha = 0.75f)
                                    )
                                )
                            )
                    )
                } else {
                    DefaultSolidBackground()
                }
            }
            "solid" -> {
                DefaultSolidBackground()
            }
            else -> {
                DefaultSolidBackground()
            }
        }

        // The actual user content is stacked right on top of the rendering background layer!
        content()
    }
}

@Composable
private fun DefaultSolidBackground() {
    // Elegant uniform solid dark container background, mimicking a pixel at-a-glance design style
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    )
}
