package com.ceylonexplorer.tourism.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BeachAccess
import androidx.compose.material.icons.filled.Castle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.TempleBuddhist
import androidx.compose.material.icons.filled.Water
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.ceylonexplorer.tourism.core.utils.DestinationImageResolver

@Composable
fun DestinationImage(
    imageRef: String,
    category: String,
    destinationName: String,
    modifier: Modifier = Modifier,
    destinationId: String? = null,
    contentScale: ContentScale = ContentScale.Crop
) {
    // Check for bundled offline photograph first
    val localDrawableRes = DestinationImageResolver.getDrawableForDestination(imageRef)
        ?: DestinationImageResolver.getDrawableForDestination(destinationId)

    // Curated nature & heritage gradients matching category (used as placeholder/backdrop)
    val gradient = when (category) {
        "Beaches" -> Brush.verticalGradient(
            listOf(Color(0xFF0077B6), Color(0xFF0096C7), Color(0xFF48CAE4), Color(0xFFE9C46A))
        )
        "Mountains" -> Brush.verticalGradient(
            listOf(Color(0xFF1B4332), Color(0xFF2D6A4F), Color(0xFF40916C), Color(0xFF52B788))
        )
        "Historical Places" -> Brush.verticalGradient(
            listOf(Color(0xFF5E3023), Color(0xFF895737), Color(0xFFC08552), Color(0xFFDAB49D))
        )
        "Wildlife" -> Brush.verticalGradient(
            listOf(Color(0xFF8C510A), Color(0xFFBF812D), Color(0xFFDFC27D), Color(0xFFF6E8C3))
        )
        "Waterfalls" -> Brush.verticalGradient(
            listOf(Color(0xFF023E8A), Color(0xFF0077B6), Color(0xFF0096C7), Color(0xFF90E0EF))
        )
        "Religious Places" -> Brush.verticalGradient(
            listOf(Color(0xFF9E2A2B), Color(0xFFD64045), Color(0xFFF4845F), Color(0xFFF27059))
        )
        "Adventure" -> Brush.verticalGradient(
            listOf(Color(0xFFE76F51), Color(0xFFF4A261), Color(0xFFE9C46A), Color(0xFF2A9D8F))
        )
        else -> Brush.verticalGradient(
            listOf(Color(0xFF087F5B), Color(0xFF148A91), Color(0xFF20C997), Color(0xFF80ED99))
        )
    }

    val categoryIcon = when (category) {
        "Beaches" -> Icons.Default.BeachAccess
        "Mountains" -> Icons.Default.Landscape
        "Historical Places" -> Icons.Default.Castle
        "Wildlife" -> Icons.Default.Pets
        "Waterfalls" -> Icons.Default.Water
        "Religious Places" -> Icons.Default.TempleBuddhist
        "Adventure" -> Icons.Default.Explore
        else -> Icons.Default.Park
    }

    Box(
        modifier = modifier.background(gradient),
        contentAlignment = Alignment.Center
    ) {
        when {
            // Priority 1: High-resolution bundled authentic local photo (100% offline, zero latency)
            localDrawableRes != null -> {
                Image(
                    painter = painterResource(id = localDrawableRes),
                    contentDescription = destinationName,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = contentScale
                )
            }
            // Priority 2: Remote URL via Coil
            imageRef.startsWith("http://") || imageRef.startsWith("https://") ||
            imageRef.startsWith("file://") || imageRef.startsWith("content://") -> {
                AsyncImage(
                    model = imageRef,
                    contentDescription = destinationName,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = contentScale
                )
            }
            // Priority 3: Elegant illustrated aesthetic backdrop
            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = categoryIcon,
                        contentDescription = category,
                        modifier = Modifier.size(64.dp),
                        tint = Color.White.copy(alpha = 0.85f)
                    )

                    Text(
                        text = category.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.9f),
                        letterSpacing = 2.sp,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 8.dp)
                    )
                }
            }
        }
    }
}
