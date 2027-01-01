package com.example.nutridial.presentation.common

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.nutridial.R
import com.example.nutridial.ui.theme.LocalHeroColors

/** The colored header at the top of a screen. [content] goes below the title. */
@Composable
fun HeroHeader(
    title: String,
    modifier: Modifier = Modifier,
    onBackClick: (() -> Unit)? = null,
    overline: String? = null,
    showLogo: Boolean = false,
    content: @Composable ColumnScope.() -> Unit = {}
) {
    val colors = LocalHeroColors.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
            .background(Brush.verticalGradient(listOf(colors.top, colors.bottom)))
            .drawBehind {
                val bubble = Color.White.copy(alpha = 0.05f)
                drawCircle(bubble, 110.dp.toPx(), Offset(size.width - 20.dp.toPx(), 10.dp.toPx()))
                drawCircle(bubble, 70.dp.toPx(), Offset(size.width - 90.dp.toPx(), size.height))
            }
            .padding(start = 20.dp, top = 16.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CompositionLocalProvider(LocalContentColor provides Color.White) {
            if (onBackClick != null) {
                // Lines the arrow up with the title despite the button's own padding.
                IconButton(onBackClick, Modifier.offset(x = (-12).dp)) {
                    Icon(
                        painterResource(R.drawable.ic_back),
                        contentDescription = stringResource(R.string.back)
                    )
                }
            }
            if (showLogo) {
                // The app name is part of the title.
                Image(
                    painterResource(R.drawable.ic_logo),
                    contentDescription = null,
                    modifier = Modifier.size(64.dp)
                )
            }
            if (overline != null) Text(overline, style = MaterialTheme.typography.bodyMedium)
            ScreenTitle(title)
            content()
        }
    }
}

/** Fills the area behind the status bar, whose icons are always light. */
@Composable
fun BoxScope.StatusBarBackground() {
    Box(
        Modifier
            .align(Alignment.TopCenter)
            .fillMaxWidth()
            .windowInsetsTopHeight(WindowInsets.statusBars)
            .background(LocalHeroColors.current.top)
    )
}

@Composable
fun IconBadge(
    @DrawableRes iconRes: Int,
    modifier: Modifier = Modifier,
    container: Color = MaterialTheme.colorScheme.primaryContainer,
    content: Color = MaterialTheme.colorScheme.onPrimaryContainer
) {
    Box(
        modifier = modifier.size(48.dp).background(container, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(painterResource(iconRes), contentDescription = null, tint = content)
    }
}

/** Dark in both themes, because the button it is on is always white. */
private val HeroButtonText = Color(0xFF00504A)

/** The main action of a screen, for use inside [HeroHeader]. */
@Composable
fun HeroButton(@DrawableRes iconRes: Int, @StringRes textRes: Int, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.White,
            contentColor = HeroButtonText
        ),
        modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp)
    ) {
        Icon(painterResource(iconRes), contentDescription = null)
        Text(stringResource(textRes), Modifier.padding(start = 8.dp))
    }
}
