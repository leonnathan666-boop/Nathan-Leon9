package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.KaraokeProjectEntity
import com.example.data.model.LayerType
import com.example.data.model.LyricLineEntity
import com.example.data.model.StageBackdropPreset
import com.example.data.model.SweepColorPreset
import com.example.data.model.TrackLayerEntity
import com.example.ui.theme.ConsoleBorder
import com.example.ui.theme.CrispLight
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.NotoSansChamFontFamily
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OutfitFontFamily
import kotlin.math.sin

@Composable
fun KaraokeStagePreview(
    project: KaraokeProjectEntity,
    lyrics: List<LyricLineEntity>,
    layers: List<TrackLayerEntity>,
    positionMs: Long,
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    val showBackground = layers.firstOrNull { it.layerType == LayerType.BACKGROUND.name }?.isVisible ?: true
    val showLyrics = layers.firstOrNull { it.layerType == LayerType.LYRICS.name }?.isVisible ?: true
    val showEffects = layers.firstOrNull { it.layerType == LayerType.EFFECT.name }?.isVisible ?: true
    val audioMuted = layers.firstOrNull { it.layerType == LayerType.AUDIO.name }?.isMuted ?: false

    val sweepPreset = SweepColorPreset.entries.firstOrNull { it.name == project.sweepPreset }
        ?: SweepColorPreset.CHAM_GOLD
    val sweepColor = Color(sweepPreset.hex)

    val backdropPreset = StageBackdropPreset.entries.firstOrNull { it.name == project.backdropPreset }
        ?: StageBackdropPreset.CHAM_GOLD_STAGE

    val sortedLyrics = lyrics.sortedBy { it.startTimeMs }
    val activeLine = sortedLyrics.firstOrNull { positionMs in it.startTimeMs..it.endTimeMs }
    val nextLine = if (activeLine != null) {
        sortedLyrics.firstOrNull { it.startTimeMs > activeLine.startTimeMs }
    } else {
        sortedLyrics.firstOrNull { it.startTimeMs > positionMs }
    }

    val sweepProgress = if (activeLine != null) {
        val span = (activeLine.endTimeMs - activeLine.startTimeMs).coerceAtLeast(1L)
        ((positionMs - activeLine.startTimeMs).toFloat() / span.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    val infiniteTransition = rememberInfiniteTransition(label = "stage_spectrum")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spectrum_phase"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(18.dp))
            .border(1.dp, ConsoleBorder, RoundedCornerShape(18.dp))
            .background(ObsidianVoid)
            .testTag("karaoke_stage_preview")
    ) {
        // Layer 1: Stage Backdrop
        if (showBackground) {
            if (backdropPreset == StageBackdropPreset.CUSTOM_PHOTO && !project.customBackdropUri.isNullOrBlank()) {
                AsyncImage(
                    model = project.customBackdropUri,
                    contentDescription = "Hình nền sân khấu tùy chọn",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                val resId = when (backdropPreset) {
                    StageBackdropPreset.CHAM_GOLD_STAGE -> R.drawable.img_stage_cham_gold
                    StageBackdropPreset.NEON_NIGHT_STAGE -> R.drawable.img_stage_neon_night
                    StageBackdropPreset.OBSIDIAN_STUDIO -> R.drawable.img_studio_hero
                    StageBackdropPreset.CUSTOM_PHOTO -> R.drawable.img_stage_cham_gold
                }
                Image(
                    painter = painterResource(id = resId),
                    contentDescription = "Hình nền sân khấu Karaoke",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // Cinematic dark gradient scrim for lyric readability
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ObsidianVoid.copy(alpha = 0.55f),
                            ObsidianVoid.copy(alpha = 0.38f),
                            ObsidianVoid.copy(alpha = 0.85f)
                        )
                    )
                )
        )

        // Top Broadcast HUD Pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = ObsidianVoid.copy(alpha = 0.72f),
                shape = RoundedCornerShape(50),
                border = androidx.compose.foundation.BorderStroke(1.dp, sweepColor.copy(alpha = 0.45f))
            ) {
                Text(
                    text = project.title,
                    style = MaterialTheme.typography.labelSmall,
                    color = CrispLight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            Surface(
                color = ObsidianVoid.copy(alpha = 0.72f),
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = if (isPlaying) "● LIVE PREVIEW" else "❚❚ TẠM DỪNG",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isPlaying) sweepColor else MutedSlate,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        // Layer 2: Audio Spectrum Visualizer (Controlled by FX & Audio layers)
        if (showEffects && project.glowEnabled) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 24.dp, vertical = 6.dp)
            ) {
                val barCount = 32
                val barSpacing = size.width / barCount
                val barWidth = (barSpacing * 0.52f).coerceAtLeast(3f)
                for (i in 0 until barCount) {
                    val activity = if (isPlaying && !audioMuted) {
                        0.32f + 0.68f * ((sin(phase + i * 0.45f) + 1f) * 0.5f)
                    } else {
                        0.12f
                    }
                    val barHeight = (size.height * activity).coerceAtLeast(4f)
                    drawRoundRect(
                        color = sweepColor.copy(alpha = if (audioMuted) 0.15f else 0.42f),
                        topLeft = Offset(i * barSpacing, size.height - barHeight),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                }
            }
        }

        // Layer 3: Karaoke Lyrics with Horizontal Sweep Wipe
        if (showLyrics) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center)
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (activeLine != null) {
                    if (activeLine.chamScriptText.isNotBlank()) {
                        Text(
                            text = activeLine.chamScriptText,
                            fontFamily = NotoSansChamFontFamily,
                            fontSize = (project.fontSizeSp * 0.78f).sp,
                            color = sweepColor.copy(alpha = 0.95f),
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    KaraokeSweepText(
                        text = activeLine.primaryText,
                        progress = sweepProgress,
                        sweepColor = sweepColor,
                        fontSizeSp = project.fontSizeSp,
                        glowEnabled = project.glowEnabled && showEffects
                    )

                    if (project.showDualSubtitle && activeLine.secondaryText.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = activeLine.secondaryText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = CrispLight.copy(alpha = 0.85f),
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    Text(
                        text = nextLine?.primaryText ?: "Sẵn sàng trình chiếu Karaoke",
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 20.sp,
                        color = CrispLight.copy(alpha = 0.65f),
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (nextLine != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Sắp tới • ${formatTimecode(nextLine.startTimeMs)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = sweepColor.copy(alpha = 0.85f)
                        )
                    }
                }

                if (activeLine != null && nextLine != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Tiếp: ${nextLine.primaryText}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSlate.copy(alpha = 0.9f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        } else {
            Surface(
                color = ObsidianVoid.copy(alpha = 0.7f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.align(Alignment.Center)
            ) {
                Text(
                    text = "Lớp Lời Karaoke đang bị ẩn",
                    style = MaterialTheme.typography.labelLarge,
                    color = MutedSlate,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun KaraokeSweepText(
    text: String,
    progress: Float,
    sweepColor: Color,
    fontSizeSp: Float,
    glowEnabled: Boolean
) {
    val shadow = if (glowEnabled) {
        Shadow(
            color = sweepColor.copy(alpha = 0.55f),
            offset = Offset(0f, 0f),
            blurRadius = 18f
        )
    } else {
        Shadow(
            color = ObsidianVoid.copy(alpha = 0.9f),
            offset = Offset(1f, 2f),
            blurRadius = 4f
        )
    }

    val clampedFont = fontSizeSp.coerceIn(18f, 34f).sp

    Box(contentAlignment = Alignment.Center) {
        // Base un-sung text
        Text(
            text = text,
            fontFamily = OutfitFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = clampedFont,
            lineHeight = (fontSizeSp * 1.2f).sp,
            color = CrispLight.copy(alpha = 0.92f),
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.headlineMedium.copy(
                shadow = Shadow(
                    color = ObsidianVoid,
                    offset = Offset(1f, 2f),
                    blurRadius = 6f
                )
            )
        )

        // Swept Karaoke highlight overlay clipped horizontally by progress
        Text(
            text = text,
            fontFamily = OutfitFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = clampedFont,
            lineHeight = (fontSizeSp * 1.2f).sp,
            color = sweepColor,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.headlineMedium.copy(shadow = shadow),
            modifier = Modifier.drawWithContent {
                val clipRight = (size.width * progress).coerceIn(0f, size.width)
                clipRect(left = 0f, top = 0f, right = clipRight, bottom = size.height) {
                    this@drawWithContent.drawContent()
                }
            }
        )
    }
}
