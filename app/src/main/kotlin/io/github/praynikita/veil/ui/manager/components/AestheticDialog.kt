package io.github.praynikita.veil.ui.manager.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import io.github.praynikita.veil.common.ui.theme.LocalVeilSkin
import io.github.praynikita.veil.ui.util.Motion

@Composable
fun AestheticDialog(
    onDismissRequest: () -> Unit,
    title: String,
    text: String,
    icon: ImageVector,
    confirmButtonText: String,
    onConfirm: () -> Unit,
    dismissButtonText: String? = null,
    onDismiss: (() -> Unit)? = null,
    customContent: (@Composable ColumnScope.() -> Unit)? = null,
    loading: Boolean = false,
    opaque: Boolean = false,
    showCloseButton: Boolean = true,
    confirmEnabled: Boolean = true,
    showIcon: Boolean = true,
    showTitle: Boolean = true
) {
    val skin = LocalVeilSkin.current
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val surfaceColor = if (opaque) {
        skin.cardOverlayColor.copy(alpha = 1f)
    } else {
        skin.cardOverlayColor
    }

    Dialog(onDismissRequest = onDismissRequest) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(animationSpec = Motion.tweenFloatSpec(180)) + scaleIn(animationSpec = Motion.tweenFloatSpec(220)),
            exit = fadeOut(animationSpec = Motion.tweenFloatSpec(150)) + scaleOut(animationSpec = Motion.tweenFloatSpec(180))
        ) {
            val shape = RoundedCornerShape(20.dp)
            Card(
                shape = shape,
                border = BorderStroke(1.dp, skin.glassBorder),
                colors = CardDefaults.cardColors(containerColor = surfaceColor)
            ) {
                Box(
                    modifier = Modifier
                        .background(skin.cardOverlay, shape)
                        .padding(22.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .heightIn(max = 560.dp)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        if (showIcon) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                skin.glowPrimary.copy(alpha = 0.26f),
                                                skin.glowSecondary.copy(alpha = 0.18f)
                                            )
                                        ),
                                        RoundedCornerShape(16.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, contentDescription = null, tint = skin.textPrimary, modifier = Modifier.size(26.dp))
                            }
                        }
                        if (showTitle && title.isNotBlank()) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleLarge,
                                color = skin.textPrimary,
                                textAlign = TextAlign.Center
                            )
                        }
                        if (text.isNotBlank()) {
                            val scrollState = rememberScrollState()
                            Box(
                                modifier = Modifier
                                    .heightIn(max = 600.dp)
                                    .verticalScroll(scrollState)
                            ) {
                                Text(
                                    text = text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = skin.textSecondary,
                                    textAlign = TextAlign.Start,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                        customContent?.invoke(this)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
                        ) {
                            if (dismissButtonText != null && onDismiss != null) {
                            Button(
                                onClick = onDismiss,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = skin.glassSurface,
                                    contentColor = skin.textPrimary
                                )
                            ) { Text(dismissButtonText, style = MaterialTheme.typography.labelLarge) }
                        }
                        Button(
                            onClick = onConfirm,
                            enabled = confirmEnabled && !loading,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = skin.glowPrimary,
                                contentColor = skin.primaryButtonText,
                                disabledContainerColor = skin.glowPrimary.copy(alpha = 0.30f),
                                disabledContentColor = skin.primaryButtonText.copy(alpha = 0.6f)
                            )
                        ) {
                            if (loading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = skin.primaryButtonText
                                    )
                                } else {
                                    Text(confirmButtonText, style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                    if (showCloseButton) {
                        IconButton(
                            onClick = { onDismissRequest() },
                            modifier = Modifier.align(Alignment.TopEnd)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = null, tint = skin.textPrimary)
                        }
                    }
                }
            }
        }
    }
}

