package com.oleshchuk.teamties.core.theme.components

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.oleshchuk.teamties.core.essentials.entities.ImageSource
import com.oleshchuk.teamties.core.theme.Dimens
import kotlin.random.Random

/**
 * Display Avatar Image.
 *
 * If [imageSource] is not empty, show the image. Otherwise, show the first capitalized
 * latter of the specified [name].
 */
@Composable
fun AvatarImageView(
    name: String,
    imageSource: ImageSource,
    modifier: Modifier,
) {
    if (imageSource is ImageSource.Empty) {
        FirstLetterAvatar(
            name = name,
            modifier = modifier,
        )
    } else {
        ImageView(
            imageSource = imageSource,
            modifier = modifier.clip(CircleShape),
            contentDescription = "Avatar of $name"
        )
    }
}

@Composable
private fun FirstLetterAvatar(
    name: String,
    modifier: Modifier,
) {
    val firstLetter = name.firstOrNull()?.uppercase() ?: "?"
    val isDarkMode = isSystemInDarkTheme()
    val color = Random(name.hashCode()).run {
        val nextColor: () -> Int = if (isDarkMode) ::nextLight else ::nextDark
        Color(nextColor(), nextColor(), nextColor())
    }
    AutoScaledText(
        text = firstLetter,
        color = if (isDarkMode) Color.Black else Color.White,
        modifier = modifier
            .background(
                color = color,
                shape = CircleShape,
            ),
    )
}

private fun Random.nextDark(): Int {
    return nextInt(128)
}

private fun Random.nextLight(): Int {
    return nextInt(128, 256)
}

@Composable
@Preview(showBackground = true)
private fun FirstLetterAvatarPreview() {
    FirstLetterAvatar(
        name = "Gendalf",
        modifier = Modifier.size(Dimens.MediumAvatarSize)
    )
}
