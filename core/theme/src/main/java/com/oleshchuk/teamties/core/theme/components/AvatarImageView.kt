package com.oleshchuk.teamties.core.theme.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import com.oleshchuk.teamties.core.essentials.entities.ImageSource
import com.oleshchuk.teamties.core.theme.Dimens
import com.oleshchuk.teamties.core.theme.R
import kotlin.math.abs

@Composable
fun AvatarImageView(
    name: String,
    imageSource: ImageSource,
    modifier: Modifier,
) {
    val photo = remember(name) { colleaguePhotoOf(name) }
    val description = stringResource(R.string.avatar_content_description, name)
    if (photo != null) {
        Image(
            painter = painterResource(photo),
            contentDescription = description,
            contentScale = ContentScale.Crop,
            modifier = modifier.clip(CircleShape),
        )
        return
    }
    when (imageSource) {
        is ImageSource.Empty -> GeneratedPortrait(name, modifier)
        is ImageSource.Remote -> SubcomposeAsyncImage(
            model = imageSource.url,
            modifier = modifier.clip(CircleShape),
            contentDescription = description,
            error = { GeneratedPortrait(name, Modifier.matchParentSize()) },
        )
        is ImageSource.Resource -> ImageView(
            imageSource = imageSource,
            modifier = modifier.clip(CircleShape),
            contentDescription = description,
        )
    }
}

private val ColleaguePhotos = mapOf(
    "alice" to R.drawable.avatar_alice,
    "carol" to R.drawable.avatar_carol,
    "jane" to R.drawable.avatar_jane,
    "olha" to R.drawable.avatar_olha,
    "bob" to R.drawable.avatar_bob,
    "david" to R.drawable.avatar_david,
    "john" to R.drawable.avatar_john,
    "gandalf" to R.drawable.avatar_gandalf,
    "аліса" to R.drawable.avatar_alice,
    "керол" to R.drawable.avatar_carol,
    "джейн" to R.drawable.avatar_jane,
    "ольга" to R.drawable.avatar_olha,
    "боб" to R.drawable.avatar_bob,
    "девід" to R.drawable.avatar_david,
    "джон" to R.drawable.avatar_john,
    "гендальф" to R.drawable.avatar_gandalf,
)

private fun colleaguePhotoOf(name: String): Int? {
    val key = name.trim()
        .removePrefix("@")
        .substringBefore(':')
        .substringBefore(' ')
        .lowercase()
    return ColleaguePhotos[key]
}

@Composable
private fun GeneratedPortrait(
    name: String,
    modifier: Modifier,
) {
    val look = remember(name) { portraitLookOf(name) }
    Canvas(modifier = modifier.clip(CircleShape)) {
        val side = size.minDimension
        val centerX = size.width / 2f

        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(look.backgroundTop, look.backgroundBottom),
                start = Offset.Zero,
                end = Offset(size.width, size.height),
            ),
            size = size,
        )

        drawCircle(
            color = look.clothes,
            radius = side * 0.42f,
            center = Offset(centerX, size.height * 1.02f),
        )

        val headRadius = side * 0.19f
        val headCenter = Offset(centerX, size.height * 0.45f)
        drawCircle(color = look.skin, radius = headRadius, center = headCenter)

        drawHair(look, headCenter, headRadius)
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawHair(
    look: PortraitLook,
    headCenter: Offset,
    headRadius: Float,
) {
    when (look.hairStyle) {
        HairStyle.CROPPED -> drawArc(
            color = look.hair,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(headCenter.x - headRadius, headCenter.y - headRadius),
            size = Size(headRadius * 2f, headRadius * 1.15f),
        )

        HairStyle.LONG -> {
            drawRoundRect(
                color = look.hair,
                topLeft = Offset(headCenter.x - headRadius * 1.1f, headCenter.y - headRadius),
                size = Size(headRadius * 2.2f, headRadius * 2.1f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(headRadius * 0.9f),
            )
            drawCircle(color = look.skin, radius = headRadius * 0.92f, center = headCenter)
        }

        HairStyle.BUN -> {
            drawCircle(
                color = look.hair,
                radius = headRadius * 0.42f,
                center = Offset(headCenter.x, headCenter.y - headRadius * 1.15f),
            )
            drawArc(
                color = look.hair,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(headCenter.x - headRadius, headCenter.y - headRadius),
                size = Size(headRadius * 2f, headRadius * 1.0f),
            )
        }

        HairStyle.SIDE_PART -> drawArc(
            color = look.hair,
            startAngle = 185f,
            sweepAngle = 140f,
            useCenter = true,
            topLeft = Offset(headCenter.x - headRadius, headCenter.y - headRadius),
            size = Size(headRadius * 2f, headRadius * 1.3f),
        )
    }
}

private enum class HairStyle { CROPPED, LONG, BUN, SIDE_PART }

private data class PortraitLook(
    val backgroundTop: Color,
    val backgroundBottom: Color,
    val clothes: Color,
    val skin: Color,
    val hair: Color,
    val hairStyle: HairStyle,
)

private val BackgroundPairs = listOf(
    Color(0xFF6C7BA8) to Color(0xFF3F4A70),
    Color(0xFF4FA3A1) to Color(0xFF2E6D6B),
    Color(0xFFB07AA1) to Color(0xFF7A4E6E),
    Color(0xFFD0956B) to Color(0xFF9A6540),
    Color(0xFF6FA36F) to Color(0xFF41703F),
    Color(0xFF8A7BC8) to Color(0xFF574B8C),
)

private val ClothesColors = listOf(
    Color(0xFF2E3A59), Color(0xFF37474F), Color(0xFF4E342E),
    Color(0xFF1B5E5A), Color(0xFF4A148C), Color(0xFF263238),
)

private val SkinTones = listOf(
    Color(0xFFF2D3B6), Color(0xFFE0B48F), Color(0xFFC68A62),
    Color(0xFF9C6644), Color(0xFF6F4530),
)

private val HairColors = listOf(
    Color(0xFF2B2118), Color(0xFF4E342E), Color(0xFF8D6E4F),
    Color(0xFFC9A227), Color(0xFF7A3B2E), Color(0xFF9E9E9E),
)

private fun portraitLookOf(name: String): PortraitLook {
    val seed = abs(name.trim().lowercase().hashCode())
    val (top, bottom) = BackgroundPairs[seed % BackgroundPairs.size]
    return PortraitLook(
        backgroundTop = top,
        backgroundBottom = bottom,
        clothes = ClothesColors[(seed / 7) % ClothesColors.size],
        skin = SkinTones[(seed / 13) % SkinTones.size],
        hair = HairColors[(seed / 29) % HairColors.size],
        hairStyle = HairStyle.entries[(seed / 53) % HairStyle.entries.size],
    )
}

@Composable
@Preview(showBackground = true)
private fun GeneratedPortraitPreview() {
    GeneratedPortrait(
        name = "Alice Anderson",
        modifier = Modifier.size(Dimens.MediumAvatarSize),
    )
}

@Composable
@Preview(showBackground = true)
private fun GeneratedPortraitLargePreview() {
    GeneratedPortrait(
        name = "David Davis",
        modifier = Modifier.size(96.dp),
    )
}
