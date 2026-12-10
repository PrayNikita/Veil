package io.github.praynikita.veil.ui.manager.theme

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import io.github.praynikita.veil.common.ui.theme.LocalVeilSkin

@Composable
fun VeilGlassContainer(
    modifier: Modifier = Modifier,
    shape: Shape? = null,
    containerColor: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val skin = LocalVeilSkin.current
    val finalModifier = modifier
        .let { if (shape != null) it.clip(shape) else it }

    Box(
        modifier = finalModifier.fillMaxSize()
    ) {
        content()
    }
}
