package br.com.calisteniaqueimacalorias.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import br.com.calisteniaqueimacalorias.domain.model.Exercise
import br.com.calisteniaqueimacalorias.domain.model.ExerciseAnimationType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val LOOP_DURATION_MS = 3000f

private enum class SceneProp {
    FLOOR,
    MAT,
    BENCH_RIGHT,
    BENCH_LEFT,
    PULLUP_BAR,
    LOW_BAR,
    DOOR_TOWEL
}

private data class Vec2(val x: Float, val y: Float)

private data class HumanoidPose(
    val head: Vec2,
    val neck: Vec2,
    val hip: Vec2,
    val shoulderL: Vec2,
    val shoulderR: Vec2,
    val elbowL: Vec2,
    val elbowR: Vec2,
    val handL: Vec2,
    val handR: Vec2,
    val kneeL: Vec2,
    val kneeR: Vec2,
    val footL: Vec2,
    val footR: Vec2
)

private data class AnimationSpec(
    val keyframes: List<HumanoidPose>,
    val prop: SceneProp = SceneProp.FLOOR,
    val customArmCircle: Boolean = false
)

private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t

private fun lerpVec(a: Vec2, b: Vec2, t: Float): Vec2 = Vec2(lerp(a.x, b.x, t), lerp(a.y, b.y, t))

private fun easeInOut(t: Float): Float = (0.5f - 0.5f * cos(t * PI)).toFloat()

private fun lerpPose(a: HumanoidPose, b: HumanoidPose, t: Float): HumanoidPose {
    val e = easeInOut(t.coerceIn(0f, 1f))
    return HumanoidPose(
        head = lerpVec(a.head, b.head, e),
        neck = lerpVec(a.neck, b.neck, e),
        hip = lerpVec(a.hip, b.hip, e),
        shoulderL = lerpVec(a.shoulderL, b.shoulderL, e),
        shoulderR = lerpVec(a.shoulderR, b.shoulderR, e),
        elbowL = lerpVec(a.elbowL, b.elbowL, e),
        elbowR = lerpVec(a.elbowR, b.elbowR, e),
        handL = lerpVec(a.handL, b.handL, e),
        handR = lerpVec(a.handR, b.handR, e),
        kneeL = lerpVec(a.kneeL, b.kneeL, e),
        kneeR = lerpVec(a.kneeR, b.kneeR, e),
        footL = lerpVec(a.footL, b.footL, e),
        footR = lerpVec(a.footR, b.footR, e)
    )
}

/**
 * Demonstração vetorial animada em loop contínuo de 3 segundos (3000 ms),
 * mostrando postura inicial e final do movimento sem depender de vídeos externos.
 */
@Composable
fun ExerciseAnimationCard(
    exercise: Exercise,
    modifier: Modifier = Modifier,
    height: Dp = 230.dp,
    externalPaused: Boolean = false
) {
    var userPaused by remember(exercise.id) { mutableStateOf(false) }
    var progress by remember(exercise.id) { mutableFloatStateOf(0f) }

    val isPlaying = !userPaused && !externalPaused

    LaunchedEffect(exercise.id, isPlaying) {
        if (!isPlaying) return@LaunchedEffect
        var lastFrameNanos = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val deltaMs = (now - lastFrameNanos) / 1_000_000f
            lastFrameNanos = now
            progress = (progress + deltaMs / LOOP_DURATION_MS) % 1f
        }
    }

    val spec = remember(exercise.animationType) { getAnimationSpec(exercise.animationType) }
    val currentPose = remember(spec, progress) { evaluatePose(spec, progress) }
    val isInPeakHalf = progress in 0.28f..0.72f
    val phaseCaption = if (isInPeakHalf) exercise.endPoseLabel else exercise.startPoseLabel

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val onSurface = MaterialTheme.colorScheme.onSurface
    val outlineColor = MaterialTheme.colorScheme.outline
    val containerBg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                contentDescription =
                    "Demonstração animada ilustrativa do exercício ${exercise.name} em loop de 3 segundos"
            },
        shape = RoundedCornerShape(20.dp),
        color = containerBg,
        tonalElevation = 2.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    drawSceneProp(spec.prop, outlineColor, secondaryColor)

                    // Silhueta fantasma discreta da posição inicial para deixar clara a amplitude
                    if (spec.keyframes.size >= 2) {
                        drawHumanoid(
                            pose = spec.keyframes.first(),
                            primary = outlineColor.copy(alpha = 0.22f),
                            backLimb = outlineColor.copy(alpha = 0.16f),
                            headFill = outlineColor.copy(alpha = 0.18f),
                            isGhost = true
                        )
                    }

                    // Boneco articulado principal
                    drawHumanoid(
                        pose = currentPose,
                        primary = primaryColor,
                        backLimb = primaryColor.copy(alpha = 0.58f),
                        headFill = onSurface,
                        isGhost = false
                    )
                }

                // Indicador da postura atual (inicial / final)
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
                ) {
                    Text(
                        text = if (isInPeakHalf) "Posição final: $phaseCaption" else "Posição inicial: $phaseCaption",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                // Botão Pausar / Reproduzir animação
                FilledTonalIconButton(
                    onClick = { userPaused = !userPaused },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(38.dp)
                        .clip(CircleShape)
                ) {
                    Icon(
                        imageVector = if (userPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                        contentDescription = if (userPaused) {
                            "Retomar demonstração animada"
                        } else {
                            "Pausar demonstração animada"
                        }
                    )
                }
            }

            // Barra sutil do loop de 3s
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp),
                color = primaryColor,
                trackColor = outlineColor.copy(alpha = 0.25f)
            )

            // Aviso explícito de animação ilustrativa
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.7f))
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Demonstração animada ilustrativa do movimento (loop 3s)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(
                    text = if (userPaused) "Pausada" else "Em loop",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (userPaused) MaterialTheme.colorScheme.onSurfaceVariant else primaryColor
                )
            }
        }
    }
}

private fun evaluatePose(spec: AnimationSpec, progress: Float): HumanoidPose {
    if (spec.customArmCircle) {
        val base = spec.keyframes.first()
        val angle = progress * 2f * PI.toFloat()
        val radiusX = 0.055f
        val radiusY = 0.095f
        val dy = sin(angle) * radiusY
        val dx = cos(angle) * radiusX
        return base.copy(
            elbowL = Vec2(base.elbowL.x - dx * 0.45f, base.elbowL.y + dy * 0.55f),
            handL = Vec2(base.handL.x - dx, base.handL.y + dy),
            elbowR = Vec2(base.elbowR.x + dx * 0.45f, base.elbowR.y + dy * 0.55f),
            handR = Vec2(base.handR.x + dx, base.handR.y + dy)
        )
    }

    val frames = spec.keyframes
    if (frames.size == 1) return frames.first()

    // Ciclo ping-pong suave ou multi-keyframe fechado dentro de 3s:
    // Para 2 frames [A, B]: 0..0.5 vai A->B, 0.5..1.0 volta B->A.
    // Para N>=3 frames [A, B, C, ...]: percorre A->B->C->...->A igualmente.
    return if (frames.size == 2) {
        if (progress <= 0.5f) {
            lerpPose(frames[0], frames[1], progress * 2f)
        } else {
            lerpPose(frames[1], frames[0], (progress - 0.5f) * 2f)
        }
    } else {
        val cycle = frames + frames.first()
        val segments = cycle.size - 1
        val scaled = progress * segments
        val idx = scaled.toInt().coerceIn(0, segments - 1)
        val localT = scaled - idx
        lerpPose(cycle[idx], cycle[idx + 1], localT)
    }
}

private fun DrawScope.toPx(v: Vec2): Offset = Offset(v.x * size.width, v.y * size.height)

private fun DrawScope.drawSceneProp(
    prop: SceneProp,
    outlineColor: Color,
    accentColor: Color
) {
    val floorY = size.height * 0.88f
    drawLine(
        color = outlineColor.copy(alpha = 0.45f),
        start = Offset(size.width * 0.06f, floorY),
        end = Offset(size.width * 0.94f, floorY),
        strokeWidth = 4f,
        cap = StrokeCap.Round
    )

    when (prop) {
        SceneProp.FLOOR -> Unit
        SceneProp.MAT -> {
            drawRoundRect(
                color = accentColor.copy(alpha = 0.25f),
                topLeft = Offset(size.width * 0.14f, floorY - 8f),
                size = Size(size.width * 0.72f, 10f),
                cornerRadius = CornerRadius(6f, 6f)
            )
        }
        SceneProp.BENCH_RIGHT -> {
            // Banco / cadeira à direita
            val topY = size.height * 0.64f
            drawRoundRect(
                color = outlineColor.copy(alpha = 0.4f),
                topLeft = Offset(size.width * 0.68f, topY),
                size = Size(size.width * 0.22f, size.height * 0.055f),
                cornerRadius = CornerRadius(8f, 8f)
            )
            drawLine(
                color = outlineColor.copy(alpha = 0.45f),
                start = Offset(size.width * 0.72f, topY + 6f),
                end = Offset(size.width * 0.72f, floorY),
                strokeWidth = 6f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = outlineColor.copy(alpha = 0.45f),
                start = Offset(size.width * 0.86f, topY + 6f),
                end = Offset(size.width * 0.86f, floorY),
                strokeWidth = 6f,
                cap = StrokeCap.Round
            )
        }
        SceneProp.BENCH_LEFT -> {
            val topY = size.height * 0.66f
            drawRoundRect(
                color = outlineColor.copy(alpha = 0.4f),
                topLeft = Offset(size.width * 0.12f, topY),
                size = Size(size.width * 0.22f, size.height * 0.055f),
                cornerRadius = CornerRadius(8f, 8f)
            )
            drawLine(
                color = outlineColor.copy(alpha = 0.45f),
                start = Offset(size.width * 0.16f, topY + 6f),
                end = Offset(size.width * 0.16f, floorY),
                strokeWidth = 6f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = outlineColor.copy(alpha = 0.45f),
                start = Offset(size.width * 0.30f, topY + 6f),
                end = Offset(size.width * 0.30f, floorY),
                strokeWidth = 6f,
                cap = StrokeCap.Round
            )
        }
        SceneProp.PULLUP_BAR -> {
            val barY = size.height * 0.18f
            drawLine(
                color = outlineColor.copy(alpha = 0.65f),
                start = Offset(size.width * 0.20f, barY),
                end = Offset(size.width * 0.80f, barY),
                strokeWidth = 9f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = outlineColor.copy(alpha = 0.35f),
                start = Offset(size.width * 0.23f, barY),
                end = Offset(size.width * 0.23f, floorY),
                strokeWidth = 5f
            )
            drawLine(
                color = outlineColor.copy(alpha = 0.35f),
                start = Offset(size.width * 0.77f, barY),
                end = Offset(size.width * 0.77f, floorY),
                strokeWidth = 5f
            )
        }
        SceneProp.LOW_BAR -> {
            val barY = size.height * 0.48f
            drawLine(
                color = outlineColor.copy(alpha = 0.65f),
                start = Offset(size.width * 0.24f, barY),
                end = Offset(size.width * 0.56f, barY),
                strokeWidth = 8f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = outlineColor.copy(alpha = 0.4f),
                start = Offset(size.width * 0.26f, barY),
                end = Offset(size.width * 0.26f, floorY),
                strokeWidth = 6f
            )
        }
        SceneProp.DOOR_TOWEL -> {
            // Porta / pilar à direita e toalha
            val doorX = size.width * 0.78f
            drawLine(
                color = outlineColor.copy(alpha = 0.6f),
                start = Offset(doorX, size.height * 0.18f),
                end = Offset(doorX, floorY),
                strokeWidth = 10f,
                cap = StrokeCap.Round
            )
            drawCircle(
                color = accentColor.copy(alpha = 0.75f),
                radius = 7f,
                center = Offset(doorX - 8f, size.height * 0.50f)
            )
        }
    }
}

private fun DrawScope.drawHumanoid(
    pose: HumanoidPose,
    primary: Color,
    backLimb: Color,
    headFill: Color,
    isGhost: Boolean
) {
    val limbWidth = if (isGhost) 7f else 11f
    val torsoWidth = if (isGhost) 9f else 14f
    val headRadius = size.minDimension * 0.068f

    // Membros de trás (esquerdo)
    drawLine(backLimb, toPx(pose.hip), toPx(pose.kneeL), strokeWidth = limbWidth, cap = StrokeCap.Round)
    drawLine(backLimb, toPx(pose.kneeL), toPx(pose.footL), strokeWidth = limbWidth, cap = StrokeCap.Round)
    drawLine(backLimb, toPx(pose.shoulderL), toPx(pose.elbowL), strokeWidth = limbWidth * 0.9f, cap = StrokeCap.Round)
    drawLine(backLimb, toPx(pose.elbowL), toPx(pose.handL), strokeWidth = limbWidth * 0.9f, cap = StrokeCap.Round)

    // Tronco
    drawLine(primary, toPx(pose.neck), toPx(pose.hip), strokeWidth = torsoWidth, cap = StrokeCap.Round)

    // Membros da frente (direito)
    drawLine(primary, toPx(pose.hip), toPx(pose.kneeR), strokeWidth = limbWidth, cap = StrokeCap.Round)
    drawLine(primary, toPx(pose.kneeR), toPx(pose.footR), strokeWidth = limbWidth, cap = StrokeCap.Round)
    drawLine(primary, toPx(pose.shoulderR), toPx(pose.elbowR), strokeWidth = limbWidth * 0.9f, cap = StrokeCap.Round)
    drawLine(primary, toPx(pose.elbowR), toPx(pose.handR), strokeWidth = limbWidth * 0.9f, cap = StrokeCap.Round)

    // Cabeça
    drawCircle(color = headFill, radius = headRadius, center = toPx(pose.head))

    // Articulações sutis para dar leitura anatômica clara
    if (!isGhost) {
        val dotRadius = 3.5f
        val jointColor = Color.White.copy(alpha = 0.7f)
        listOf(pose.shoulderR, pose.hip, pose.kneeR, pose.elbowR).forEach { j ->
            drawCircle(color = jointColor, radius = dotRadius, center = toPx(j))
        }
    }
}

// ====================== POSES BIOMECÂNICAS ======================

private fun standingFront(
    footSpread: Float = 0.045f,
    armsUp: Boolean = false,
    armsOut: Boolean = false,
    jumpOffsetY: Float = 0f
): HumanoidPose {
    val dy = -jumpOffsetY
    val neck = Vec2(0.50f, 0.30f + dy)
    val hip = Vec2(0.50f, 0.54f + dy)
    val shL = Vec2(0.44f, 0.32f + dy)
    val shR = Vec2(0.56f, 0.32f + dy)
    val (elL, hdL, elR, hdR) = when {
        armsUp -> listOf(
            Vec2(0.36f, 0.21f + dy), Vec2(0.45f, 0.10f + dy),
            Vec2(0.64f, 0.21f + dy), Vec2(0.55f, 0.10f + dy)
        )
        armsOut -> listOf(
            Vec2(0.32f, 0.33f + dy), Vec2(0.20f, 0.33f + dy),
            Vec2(0.68f, 0.33f + dy), Vec2(0.80f, 0.33f + dy)
        )
        else -> listOf(
            Vec2(0.41f, 0.44f + dy), Vec2(0.40f, 0.55f + dy),
            Vec2(0.59f, 0.44f + dy), Vec2(0.60f, 0.55f + dy)
        )
    }
    return HumanoidPose(
        head = Vec2(0.50f, 0.21f + dy),
        neck = neck,
        hip = hip,
        shoulderL = shL,
        shoulderR = shR,
        elbowL = elL,
        elbowR = elR,
        handL = hdL,
        handR = hdR,
        kneeL = Vec2(0.50f - footSpread * 0.8f, 0.71f + dy),
        kneeR = Vec2(0.50f + footSpread * 0.8f, 0.71f + dy),
        footL = Vec2(0.50f - footSpread, 0.87f + dy),
        footR = Vec2(0.50f + footSpread, 0.87f + dy)
    )
}

private fun standingSide(): HumanoidPose = HumanoidPose(
    head = Vec2(0.50f, 0.21f),
    neck = Vec2(0.50f, 0.30f),
    hip = Vec2(0.49f, 0.54f),
    shoulderL = Vec2(0.48f, 0.32f),
    shoulderR = Vec2(0.51f, 0.32f),
    elbowL = Vec2(0.47f, 0.44f),
    elbowR = Vec2(0.53f, 0.44f),
    handL = Vec2(0.48f, 0.55f),
    handR = Vec2(0.55f, 0.54f),
    kneeL = Vec2(0.48f, 0.71f),
    kneeR = Vec2(0.51f, 0.71f),
    footL = Vec2(0.47f, 0.87f),
    footR = Vec2(0.52f, 0.87f)
)

private fun squatSide(deep: Boolean = true): HumanoidPose {
    val drop = if (deep) 0.14f else 0.10f
    return HumanoidPose(
        head = Vec2(0.55f, 0.29f + drop * 0.7f),
        neck = Vec2(0.51f, 0.38f + drop * 0.7f),
        hip = Vec2(0.39f, 0.56f + drop),
        shoulderL = Vec2(0.50f, 0.40f + drop * 0.7f),
        shoulderR = Vec2(0.52f, 0.40f + drop * 0.7f),
        elbowL = Vec2(0.61f, 0.42f + drop * 0.6f),
        elbowR = Vec2(0.63f, 0.42f + drop * 0.6f),
        handL = Vec2(0.71f, 0.41f + drop * 0.5f),
        handR = Vec2(0.73f, 0.41f + drop * 0.5f),
        kneeL = Vec2(0.55f, 0.67f + drop * 0.2f),
        kneeR = Vec2(0.57f, 0.68f + drop * 0.2f),
        footL = Vec2(0.49f, 0.87f),
        footR = Vec2(0.52f, 0.87f)
    )
}

private fun plankHigh(lowChest: Boolean = false, kneeDown: Boolean = false): HumanoidPose {
    val bodyDrop = if (lowChest) 0.12f else 0f
    return HumanoidPose(
        head = Vec2(0.76f, 0.51f + bodyDrop),
        neck = Vec2(0.69f, 0.56f + bodyDrop),
        hip = Vec2(0.46f, (if (kneeDown) 0.65f else 0.66f) + bodyDrop * 0.65f),
        shoulderL = Vec2(0.68f, 0.57f + bodyDrop),
        shoulderR = Vec2(0.70f, 0.57f + bodyDrop),
        elbowL = Vec2(if (lowChest) 0.61f else 0.68f, 0.72f + bodyDrop * 0.4f),
        elbowR = Vec2(if (lowChest) 0.63f else 0.70f, 0.72f + bodyDrop * 0.4f),
        handL = Vec2(0.69f, 0.86f),
        handR = Vec2(0.71f, 0.86f),
        kneeL = Vec2(0.32f, if (kneeDown) 0.86f else 0.76f + bodyDrop * 0.3f),
        kneeR = Vec2(0.34f, if (kneeDown) 0.86f else 0.76f + bodyDrop * 0.3f),
        footL = Vec2(0.18f, if (kneeDown) 0.79f else 0.86f),
        footR = Vec2(0.20f, if (kneeDown) 0.79f else 0.86f)
    )
}

private fun getAnimationSpec(type: ExerciseAnimationType): AnimationSpec = when (type) {
    ExerciseAnimationType.JUMPING_JACK_LIGHT -> AnimationSpec(
        keyframes = listOf(
            standingFront(footSpread = 0.03f, armsUp = false),
            standingFront(footSpread = 0.14f, armsUp = true)
        )
    )
    ExerciseAnimationType.JUMPING_JACK -> AnimationSpec(
        keyframes = listOf(
            standingFront(footSpread = 0.03f, armsUp = false, jumpOffsetY = 0f),
            standingFront(footSpread = 0.17f, armsUp = true, jumpOffsetY = 0.06f)
        )
    )
    ExerciseAnimationType.ARM_CIRCLES -> AnimationSpec(
        keyframes = listOf(standingFront(footSpread = 0.07f, armsOut = true)),
        customArmCircle = true
    )
    ExerciseAnimationType.RUN_IN_PLACE, ExerciseAnimationType.HIGH_KNEES, ExerciseAnimationType.HIGH_MARCH -> {
        val highKnee = type != ExerciseAnimationType.RUN_IN_PLACE
        val lift = if (highKnee) 0.54f else 0.64f
        val jump = if (type == ExerciseAnimationType.HIGH_MARCH) 0f else 0.04f
        val poseA = HumanoidPose(
            head = Vec2(0.51f, 0.21f - jump),
            neck = Vec2(0.50f, 0.30f - jump),
            hip = Vec2(0.49f, 0.54f - jump),
            shoulderL = Vec2(0.49f, 0.32f - jump),
            shoulderR = Vec2(0.51f, 0.32f - jump),
            elbowL = Vec2(0.40f, 0.42f - jump),
            elbowR = Vec2(0.59f, 0.40f - jump),
            handL = Vec2(0.45f, 0.49f - jump),
            handR = Vec2(0.65f, 0.33f - jump),
            kneeL = Vec2(0.62f, lift - jump),
            kneeR = Vec2(0.47f, 0.71f - jump * 0.5f),
            footL = Vec2(0.58f, lift + 0.16f - jump),
            footR = Vec2(0.45f, 0.87f)
        )
        val poseB = HumanoidPose(
            head = Vec2(0.51f, 0.21f - jump),
            neck = Vec2(0.50f, 0.30f - jump),
            hip = Vec2(0.49f, 0.54f - jump),
            shoulderL = Vec2(0.49f, 0.32f - jump),
            shoulderR = Vec2(0.51f, 0.32f - jump),
            elbowL = Vec2(0.59f, 0.40f - jump),
            elbowR = Vec2(0.40f, 0.42f - jump),
            handL = Vec2(0.65f, 0.33f - jump),
            handR = Vec2(0.45f, 0.49f - jump),
            kneeL = Vec2(0.47f, 0.71f - jump * 0.5f),
            kneeR = Vec2(0.62f, lift - jump),
            footL = Vec2(0.45f, 0.87f),
            footR = Vec2(0.58f, lift + 0.16f - jump)
        )
        AnimationSpec(keyframes = listOf(poseA, poseB))
    }
    ExerciseAnimationType.AIR_SQUAT -> AnimationSpec(
        keyframes = listOf(standingSide(), squatSide(deep = true))
    )
    ExerciseAnimationType.SUMO_SQUAT -> AnimationSpec(
        keyframes = listOf(
            standingFront(footSpread = 0.17f, armsUp = false),
            HumanoidPose(
                head = Vec2(0.50f, 0.35f),
                neck = Vec2(0.50f, 0.44f),
                hip = Vec2(0.50f, 0.67f),
                shoulderL = Vec2(0.44f, 0.46f),
                shoulderR = Vec2(0.56f, 0.46f),
                elbowL = Vec2(0.43f, 0.55f),
                elbowR = Vec2(0.57f, 0.55f),
                handL = Vec2(0.48f, 0.53f),
                handR = Vec2(0.52f, 0.53f),
                kneeL = Vec2(0.31f, 0.70f),
                kneeR = Vec2(0.69f, 0.70f),
                footL = Vec2(0.28f, 0.87f),
                footR = Vec2(0.72f, 0.87f)
            )
        )
    )
    ExerciseAnimationType.TRUNK_ROTATION_STAND -> AnimationSpec(
        keyframes = listOf(
            HumanoidPose(
                head = Vec2(0.48f, 0.21f),
                neck = Vec2(0.50f, 0.30f),
                hip = Vec2(0.50f, 0.54f),
                shoulderL = Vec2(0.45f, 0.32f),
                shoulderR = Vec2(0.55f, 0.32f),
                elbowL = Vec2(0.32f, 0.36f),
                elbowR = Vec2(0.42f, 0.38f),
                handL = Vec2(0.24f, 0.38f),
                handR = Vec2(0.34f, 0.40f),
                kneeL = Vec2(0.41f, 0.71f),
                kneeR = Vec2(0.59f, 0.71f),
                footL = Vec2(0.39f, 0.87f),
                footR = Vec2(0.61f, 0.87f)
            ),
            HumanoidPose(
                head = Vec2(0.52f, 0.21f),
                neck = Vec2(0.50f, 0.30f),
                hip = Vec2(0.50f, 0.54f),
                shoulderL = Vec2(0.45f, 0.32f),
                shoulderR = Vec2(0.55f, 0.32f),
                elbowL = Vec2(0.58f, 0.38f),
                elbowR = Vec2(0.68f, 0.36f),
                handL = Vec2(0.66f, 0.40f),
                handR = Vec2(0.76f, 0.38f),
                kneeL = Vec2(0.41f, 0.71f),
                kneeR = Vec2(0.59f, 0.71f),
                footL = Vec2(0.39f, 0.87f),
                footR = Vec2(0.61f, 0.87f)
            )
        )
    )
    ExerciseAnimationType.BURPEE -> AnimationSpec(
        keyframes = listOf(
            standingFront(footSpread = 0.05f, armsUp = true, jumpOffsetY = 0.08f),
            squatSide(deep = true),
            plankHigh(lowChest = true),
            squatSide(deep = true)
        ),
        prop = SceneProp.MAT
    )
    ExerciseAnimationType.BURPEE_NO_JUMP, ExerciseAnimationType.SPRAWL -> AnimationSpec(
        keyframes = listOf(
            standingFront(footSpread = 0.06f, armsUp = type == ExerciseAnimationType.BURPEE_NO_JUMP),
            squatSide(deep = true),
            plankHigh(lowChest = false),
            squatSide(deep = true)
        ),
        prop = SceneProp.MAT
    )
    ExerciseAnimationType.MOUNTAIN_CLIMBER -> {
        val base = plankHigh()
        val kneeInA = base.copy(
            kneeR = Vec2(0.58f, 0.74f),
            footR = Vec2(0.50f, 0.84f),
            kneeL = Vec2(0.32f, 0.76f),
            footL = Vec2(0.18f, 0.86f)
        )
        val kneeInB = base.copy(
            kneeL = Vec2(0.58f, 0.74f),
            footL = Vec2(0.50f, 0.84f),
            kneeR = Vec2(0.32f, 0.76f),
            footR = Vec2(0.18f, 0.86f)
        )
        AnimationSpec(keyframes = listOf(kneeInA, kneeInB), prop = SceneProp.MAT)
    }
    ExerciseAnimationType.SKATER -> AnimationSpec(
        keyframes = listOf(
            HumanoidPose(
                head = Vec2(0.32f, 0.28f),
                neck = Vec2(0.33f, 0.37f),
                hip = Vec2(0.34f, 0.58f),
                shoulderL = Vec2(0.28f, 0.39f),
                shoulderR = Vec2(0.38f, 0.39f),
                elbowL = Vec2(0.21f, 0.48f),
                elbowR = Vec2(0.46f, 0.47f),
                handL = Vec2(0.19f, 0.56f),
                handR = Vec2(0.51f, 0.42f),
                kneeL = Vec2(0.31f, 0.73f),
                kneeR = Vec2(0.44f, 0.72f),
                footL = Vec2(0.29f, 0.87f),
                footR = Vec2(0.51f, 0.80f)
            ),
            HumanoidPose(
                head = Vec2(0.68f, 0.28f),
                neck = Vec2(0.67f, 0.37f),
                hip = Vec2(0.66f, 0.58f),
                shoulderL = Vec2(0.62f, 0.39f),
                shoulderR = Vec2(0.72f, 0.39f),
                elbowL = Vec2(0.54f, 0.47f),
                elbowR = Vec2(0.79f, 0.48f),
                handL = Vec2(0.49f, 0.42f),
                handR = Vec2(0.81f, 0.56f),
                kneeL = Vec2(0.56f, 0.72f),
                kneeR = Vec2(0.69f, 0.73f),
                footL = Vec2(0.49f, 0.80f),
                footR = Vec2(0.71f, 0.87f)
            )
        )
    )
    ExerciseAnimationType.JUMP_SQUAT -> AnimationSpec(
        keyframes = listOf(
            squatSide(deep = true),
            standingFront(footSpread = 0.06f, armsUp = true, jumpOffsetY = 0.11f)
        )
    )
    ExerciseAnimationType.LUNGE, ExerciseAnimationType.REVERSE_LUNGE -> AnimationSpec(
        keyframes = listOf(
            standingSide(),
            HumanoidPose(
                head = Vec2(0.50f, 0.31f),
                neck = Vec2(0.50f, 0.40f),
                hip = Vec2(0.49f, 0.63f),
                shoulderL = Vec2(0.48f, 0.42f),
                shoulderR = Vec2(0.52f, 0.42f),
                elbowL = Vec2(0.44f, 0.53f),
                elbowR = Vec2(0.55f, 0.53f),
                handL = Vec2(0.46f, 0.62f),
                handR = Vec2(0.53f, 0.62f),
                kneeL = Vec2(0.36f, 0.81f),
                kneeR = Vec2(0.66f, 0.66f),
                footL = Vec2(0.24f, 0.86f),
                footR = Vec2(0.66f, 0.87f)
            )
        )
    )
    ExerciseAnimationType.BULGARIAN_SPLIT_SQUAT -> AnimationSpec(
        keyframes = listOf(
            HumanoidPose(
                head = Vec2(0.55f, 0.22f),
                neck = Vec2(0.55f, 0.31f),
                hip = Vec2(0.53f, 0.55f),
                shoulderL = Vec2(0.53f, 0.33f),
                shoulderR = Vec2(0.57f, 0.33f),
                elbowL = Vec2(0.50f, 0.45f),
                elbowR = Vec2(0.60f, 0.45f),
                handL = Vec2(0.52f, 0.54f),
                handR = Vec2(0.58f, 0.54f),
                kneeL = Vec2(0.41f, 0.67f),
                kneeR = Vec2(0.62f, 0.70f),
                footL = Vec2(0.27f, 0.65f),
                footR = Vec2(0.62f, 0.87f)
            ),
            HumanoidPose(
                head = Vec2(0.55f, 0.34f),
                neck = Vec2(0.55f, 0.43f),
                hip = Vec2(0.52f, 0.67f),
                shoulderL = Vec2(0.53f, 0.45f),
                shoulderR = Vec2(0.57f, 0.45f),
                elbowL = Vec2(0.50f, 0.56f),
                elbowR = Vec2(0.60f, 0.56f),
                handL = Vec2(0.52f, 0.65f),
                handR = Vec2(0.58f, 0.65f),
                kneeL = Vec2(0.41f, 0.80f),
                kneeR = Vec2(0.66f, 0.70f),
                footL = Vec2(0.27f, 0.65f),
                footR = Vec2(0.65f, 0.87f)
            )
        ),
        prop = SceneProp.BENCH_LEFT
    )
    ExerciseAnimationType.GLUTE_BRIDGE -> AnimationSpec(
        keyframes = listOf(
            HumanoidPose(
                head = Vec2(0.22f, 0.80f),
                neck = Vec2(0.29f, 0.82f),
                hip = Vec2(0.52f, 0.84f),
                shoulderL = Vec2(0.30f, 0.82f),
                shoulderR = Vec2(0.31f, 0.82f),
                elbowL = Vec2(0.42f, 0.84f),
                elbowR = Vec2(0.43f, 0.84f),
                handL = Vec2(0.54f, 0.86f),
                handR = Vec2(0.55f, 0.86f),
                kneeL = Vec2(0.64f, 0.66f),
                kneeR = Vec2(0.66f, 0.66f),
                footL = Vec2(0.73f, 0.86f),
                footR = Vec2(0.75f, 0.86f)
            ),
            HumanoidPose(
                head = Vec2(0.22f, 0.80f),
                neck = Vec2(0.29f, 0.81f),
                hip = Vec2(0.51f, 0.65f),
                shoulderL = Vec2(0.30f, 0.81f),
                shoulderR = Vec2(0.31f, 0.81f),
                elbowL = Vec2(0.42f, 0.84f),
                elbowR = Vec2(0.43f, 0.84f),
                handL = Vec2(0.54f, 0.86f),
                handR = Vec2(0.55f, 0.86f),
                kneeL = Vec2(0.66f, 0.62f),
                kneeR = Vec2(0.68f, 0.62f),
                footL = Vec2(0.73f, 0.86f),
                footR = Vec2(0.75f, 0.86f)
            )
        ),
        prop = SceneProp.MAT
    )
    ExerciseAnimationType.CALF_RAISE -> AnimationSpec(
        keyframes = listOf(
            standingFront(footSpread = 0.05f, armsUp = false, jumpOffsetY = 0f),
            standingFront(footSpread = 0.05f, armsUp = false, jumpOffsetY = 0.055f)
        )
    )
    ExerciseAnimationType.PUSH_UP, ExerciseAnimationType.DIAMOND_PUSH_UP -> AnimationSpec(
        keyframes = listOf(plankHigh(lowChest = false), plankHigh(lowChest = true)),
        prop = SceneProp.MAT
    )
    ExerciseAnimationType.KNEE_PUSH_UP -> AnimationSpec(
        keyframes = listOf(
            plankHigh(lowChest = false, kneeDown = true),
            plankHigh(lowChest = true, kneeDown = true)
        ),
        prop = SceneProp.MAT
    )
    ExerciseAnimationType.INCLINE_PUSH_UP -> AnimationSpec(
        keyframes = listOf(
            HumanoidPose(
                head = Vec2(0.75f, 0.34f),
                neck = Vec2(0.68f, 0.40f),
                hip = Vec2(0.47f, 0.59f),
                shoulderL = Vec2(0.67f, 0.41f),
                shoulderR = Vec2(0.69f, 0.41f),
                elbowL = Vec2(0.71f, 0.52f),
                elbowR = Vec2(0.73f, 0.52f),
                handL = Vec2(0.73f, 0.64f),
                handR = Vec2(0.75f, 0.64f),
                kneeL = Vec2(0.34f, 0.72f),
                kneeR = Vec2(0.36f, 0.72f),
                footL = Vec2(0.22f, 0.86f),
                footR = Vec2(0.24f, 0.86f)
            ),
            HumanoidPose(
                head = Vec2(0.79f, 0.47f),
                neck = Vec2(0.72f, 0.53f),
                hip = Vec2(0.49f, 0.67f),
                shoulderL = Vec2(0.71f, 0.54f),
                shoulderR = Vec2(0.73f, 0.54f),
                elbowL = Vec2(0.63f, 0.60f),
                elbowR = Vec2(0.65f, 0.60f),
                handL = Vec2(0.73f, 0.64f),
                handR = Vec2(0.75f, 0.64f),
                kneeL = Vec2(0.35f, 0.76f),
                kneeR = Vec2(0.37f, 0.76f),
                footL = Vec2(0.22f, 0.86f),
                footR = Vec2(0.24f, 0.86f)
            )
        ),
        prop = SceneProp.BENCH_RIGHT
    )
    ExerciseAnimationType.CHAIR_DIP -> AnimationSpec(
        keyframes = listOf(
            HumanoidPose(
                head = Vec2(0.63f, 0.38f),
                neck = Vec2(0.64f, 0.47f),
                hip = Vec2(0.60f, 0.67f),
                shoulderL = Vec2(0.65f, 0.48f),
                shoulderR = Vec2(0.67f, 0.48f),
                elbowL = Vec2(0.70f, 0.56f),
                elbowR = Vec2(0.72f, 0.56f),
                handL = Vec2(0.72f, 0.64f),
                handR = Vec2(0.74f, 0.64f),
                kneeL = Vec2(0.43f, 0.67f),
                kneeR = Vec2(0.45f, 0.67f),
                footL = Vec2(0.33f, 0.86f),
                footR = Vec2(0.35f, 0.86f)
            ),
            HumanoidPose(
                head = Vec2(0.62f, 0.50f),
                neck = Vec2(0.63f, 0.58f),
                hip = Vec2(0.59f, 0.78f),
                shoulderL = Vec2(0.64f, 0.59f),
                shoulderR = Vec2(0.66f, 0.59f),
                elbowL = Vec2(0.74f, 0.57f),
                elbowR = Vec2(0.76f, 0.57f),
                handL = Vec2(0.72f, 0.64f),
                handR = Vec2(0.74f, 0.64f),
                kneeL = Vec2(0.42f, 0.74f),
                kneeR = Vec2(0.44f, 0.74f),
                footL = Vec2(0.33f, 0.86f),
                footR = Vec2(0.35f, 0.86f)
            )
        ),
        prop = SceneProp.BENCH_RIGHT
    )
    ExerciseAnimationType.PIKE_PUSH_UP -> AnimationSpec(
        keyframes = listOf(
            HumanoidPose(
                head = Vec2(0.63f, 0.58f),
                neck = Vec2(0.59f, 0.52f),
                hip = Vec2(0.46f, 0.34f),
                shoulderL = Vec2(0.58f, 0.53f),
                shoulderR = Vec2(0.60f, 0.53f),
                elbowL = Vec2(0.64f, 0.69f),
                elbowR = Vec2(0.66f, 0.69f),
                handL = Vec2(0.68f, 0.86f),
                handR = Vec2(0.70f, 0.86f),
                kneeL = Vec2(0.35f, 0.60f),
                kneeR = Vec2(0.37f, 0.60f),
                footL = Vec2(0.26f, 0.86f),
                footR = Vec2(0.28f, 0.86f)
            ),
            HumanoidPose(
                head = Vec2(0.72f, 0.77f),
                neck = Vec2(0.66f, 0.68f),
                hip = Vec2(0.49f, 0.44f),
                shoulderL = Vec2(0.65f, 0.69f),
                shoulderR = Vec2(0.67f, 0.69f),
                elbowL = Vec2(0.57f, 0.76f),
                elbowR = Vec2(0.59f, 0.76f),
                handL = Vec2(0.68f, 0.86f),
                handR = Vec2(0.70f, 0.86f),
                kneeL = Vec2(0.37f, 0.64f),
                kneeR = Vec2(0.39f, 0.64f),
                footL = Vec2(0.26f, 0.86f),
                footR = Vec2(0.28f, 0.86f)
            )
        ),
        prop = SceneProp.MAT
    )
    ExerciseAnimationType.ARCHER_PUSH_UP -> AnimationSpec(
        keyframes = listOf(
            HumanoidPose(
                head = Vec2(0.50f, 0.47f),
                neck = Vec2(0.50f, 0.55f),
                hip = Vec2(0.50f, 0.68f),
                shoulderL = Vec2(0.43f, 0.56f),
                shoulderR = Vec2(0.57f, 0.56f),
                elbowL = Vec2(0.31f, 0.70f),
                elbowR = Vec2(0.69f, 0.70f),
                handL = Vec2(0.22f, 0.86f),
                handR = Vec2(0.78f, 0.86f),
                kneeL = Vec2(0.45f, 0.78f),
                kneeR = Vec2(0.55f, 0.78f),
                footL = Vec2(0.44f, 0.87f),
                footR = Vec2(0.56f, 0.87f)
            ),
            HumanoidPose(
                head = Vec2(0.64f, 0.68f),
                neck = Vec2(0.63f, 0.74f),
                hip = Vec2(0.57f, 0.78f),
                shoulderL = Vec2(0.54f, 0.74f),
                shoulderR = Vec2(0.69f, 0.74f),
                elbowL = Vec2(0.38f, 0.80f),
                elbowR = Vec2(0.81f, 0.75f),
                handL = Vec2(0.22f, 0.86f),
                handR = Vec2(0.78f, 0.86f),
                kneeL = Vec2(0.49f, 0.82f),
                kneeR = Vec2(0.59f, 0.82f),
                footL = Vec2(0.44f, 0.87f),
                footR = Vec2(0.56f, 0.87f)
            )
        ),
        prop = SceneProp.MAT
    )
    ExerciseAnimationType.PULL_UP, ExerciseAnimationType.CHIN_UP -> {
        val gripOffset = if (type == ExerciseAnimationType.CHIN_UP) 0.08f else 0.14f
        AnimationSpec(
            keyframes = listOf(
                HumanoidPose(
                    head = Vec2(0.50f, 0.38f),
                    neck = Vec2(0.50f, 0.45f),
                    hip = Vec2(0.50f, 0.64f),
                    shoulderL = Vec2(0.44f, 0.46f),
                    shoulderR = Vec2(0.56f, 0.46f),
                    elbowL = Vec2(0.41f, 0.32f),
                    elbowR = Vec2(0.59f, 0.32f),
                    handL = Vec2(0.50f - gripOffset, 0.18f),
                    handR = Vec2(0.50f + gripOffset, 0.18f),
                    kneeL = Vec2(0.47f, 0.77f),
                    kneeR = Vec2(0.53f, 0.77f),
                    footL = Vec2(0.48f, 0.85f),
                    footR = Vec2(0.52f, 0.85f)
                ),
                HumanoidPose(
                    head = Vec2(0.50f, 0.15f),
                    neck = Vec2(0.50f, 0.24f),
                    hip = Vec2(0.50f, 0.46f),
                    shoulderL = Vec2(0.43f, 0.26f),
                    shoulderR = Vec2(0.57f, 0.26f),
                    elbowL = Vec2(0.34f, 0.32f),
                    elbowR = Vec2(0.66f, 0.32f),
                    handL = Vec2(0.50f - gripOffset, 0.18f),
                    handR = Vec2(0.50f + gripOffset, 0.18f),
                    kneeL = Vec2(0.47f, 0.62f),
                    kneeR = Vec2(0.53f, 0.62f),
                    footL = Vec2(0.48f, 0.75f),
                    footR = Vec2(0.52f, 0.75f)
                )
            ),
            prop = SceneProp.PULLUP_BAR
        )
    }
    ExerciseAnimationType.AUSTRALIAN_ROW -> AnimationSpec(
        keyframes = listOf(
            HumanoidPose(
                head = Vec2(0.28f, 0.73f),
                neck = Vec2(0.35f, 0.75f),
                hip = Vec2(0.56f, 0.79f),
                shoulderL = Vec2(0.36f, 0.75f),
                shoulderR = Vec2(0.38f, 0.75f),
                elbowL = Vec2(0.38f, 0.61f),
                elbowR = Vec2(0.40f, 0.61f),
                handL = Vec2(0.40f, 0.48f),
                handR = Vec2(0.42f, 0.48f),
                kneeL = Vec2(0.69f, 0.82f),
                kneeR = Vec2(0.71f, 0.82f),
                footL = Vec2(0.81f, 0.86f),
                footR = Vec2(0.83f, 0.86f)
            ),
            HumanoidPose(
                head = Vec2(0.31f, 0.51f),
                neck = Vec2(0.38f, 0.55f),
                hip = Vec2(0.58f, 0.69f),
                shoulderL = Vec2(0.39f, 0.55f),
                shoulderR = Vec2(0.41f, 0.55f),
                elbowL = Vec2(0.31f, 0.64f),
                elbowR = Vec2(0.33f, 0.64f),
                handL = Vec2(0.40f, 0.48f),
                handR = Vec2(0.42f, 0.48f),
                kneeL = Vec2(0.70f, 0.78f),
                kneeR = Vec2(0.72f, 0.78f),
                footL = Vec2(0.81f, 0.86f),
                footR = Vec2(0.83f, 0.86f)
            )
        ),
        prop = SceneProp.LOW_BAR
    )
    ExerciseAnimationType.SUPERMAN -> AnimationSpec(
        keyframes = listOf(
            HumanoidPose(
                head = Vec2(0.68f, 0.81f),
                neck = Vec2(0.62f, 0.83f),
                hip = Vec2(0.44f, 0.84f),
                shoulderL = Vec2(0.61f, 0.83f),
                shoulderR = Vec2(0.63f, 0.83f),
                elbowL = Vec2(0.73f, 0.84f),
                elbowR = Vec2(0.75f, 0.84f),
                handL = Vec2(0.84f, 0.85f),
                handR = Vec2(0.86f, 0.85f),
                kneeL = Vec2(0.30f, 0.84f),
                kneeR = Vec2(0.32f, 0.84f),
                footL = Vec2(0.16f, 0.85f),
                footR = Vec2(0.18f, 0.85f)
            ),
            HumanoidPose(
                head = Vec2(0.69f, 0.70f),
                neck = Vec2(0.62f, 0.75f),
                hip = Vec2(0.45f, 0.84f),
                shoulderL = Vec2(0.61f, 0.75f),
                shoulderR = Vec2(0.63f, 0.75f),
                elbowL = Vec2(0.74f, 0.68f),
                elbowR = Vec2(0.76f, 0.68f),
                handL = Vec2(0.85f, 0.62f),
                handR = Vec2(0.87f, 0.62f),
                kneeL = Vec2(0.31f, 0.76f),
                kneeR = Vec2(0.33f, 0.76f),
                footL = Vec2(0.16f, 0.67f),
                footR = Vec2(0.18f, 0.67f)
            )
        ),
        prop = SceneProp.MAT
    )
    ExerciseAnimationType.TOWEL_DOOR_ROW -> AnimationSpec(
        keyframes = listOf(
            HumanoidPose(
                head = Vec2(0.34f, 0.36f),
                neck = Vec2(0.38f, 0.44f),
                hip = Vec2(0.50f, 0.64f),
                shoulderL = Vec2(0.39f, 0.45f),
                shoulderR = Vec2(0.41f, 0.45f),
                elbowL = Vec2(0.54f, 0.48f),
                elbowR = Vec2(0.56f, 0.48f),
                handL = Vec2(0.72f, 0.50f),
                handR = Vec2(0.74f, 0.50f),
                kneeL = Vec2(0.58f, 0.75f),
                kneeR = Vec2(0.60f, 0.75f),
                footL = Vec2(0.67f, 0.87f),
                footR = Vec2(0.69f, 0.87f)
            ),
            HumanoidPose(
                head = Vec2(0.55f, 0.25f),
                neck = Vec2(0.56f, 0.34f),
                hip = Vec2(0.61f, 0.58f),
                shoulderL = Vec2(0.55f, 0.36f),
                shoulderR = Vec2(0.57f, 0.36f),
                elbowL = Vec2(0.47f, 0.47f),
                elbowR = Vec2(0.49f, 0.47f),
                handL = Vec2(0.63f, 0.48f),
                handR = Vec2(0.65f, 0.48f),
                kneeL = Vec2(0.64f, 0.73f),
                kneeR = Vec2(0.66f, 0.73f),
                footL = Vec2(0.67f, 0.87f),
                footR = Vec2(0.69f, 0.87f)
            )
        ),
        prop = SceneProp.DOOR_TOWEL
    )
    ExerciseAnimationType.PLANK -> {
        val base = HumanoidPose(
            head = Vec2(0.76f, 0.64f),
            neck = Vec2(0.69f, 0.68f),
            hip = Vec2(0.46f, 0.71f),
            shoulderL = Vec2(0.68f, 0.69f),
            shoulderR = Vec2(0.70f, 0.69f),
            elbowL = Vec2(0.67f, 0.85f),
            elbowR = Vec2(0.69f, 0.85f),
            handL = Vec2(0.77f, 0.85f),
            handR = Vec2(0.79f, 0.85f),
            kneeL = Vec2(0.32f, 0.78f),
            kneeR = Vec2(0.34f, 0.78f),
            footL = Vec2(0.18f, 0.86f),
            footR = Vec2(0.20f, 0.86f)
        )
        // Sutil oscilação de respiração/ativação isométrica
        val braced = base.copy(
            hip = Vec2(0.46f, 0.685f),
            neck = Vec2(0.69f, 0.665f),
            head = Vec2(0.76f, 0.625f)
        )
        AnimationSpec(keyframes = listOf(base, braced), prop = SceneProp.MAT)
    }
    ExerciseAnimationType.SIDE_PLANK -> AnimationSpec(
        keyframes = listOf(
            HumanoidPose(
                head = Vec2(0.73f, 0.57f),
                neck = Vec2(0.67f, 0.62f),
                hip = Vec2(0.47f, 0.78f),
                shoulderL = Vec2(0.66f, 0.63f),
                shoulderR = Vec2(0.68f, 0.61f),
                elbowL = Vec2(0.67f, 0.85f),
                elbowR = Vec2(0.64f, 0.50f),
                handL = Vec2(0.76f, 0.85f),
                handR = Vec2(0.62f, 0.37f),
                kneeL = Vec2(0.33f, 0.82f),
                kneeR = Vec2(0.34f, 0.80f),
                footL = Vec2(0.19f, 0.86f),
                footR = Vec2(0.20f, 0.84f)
            ),
            HumanoidPose(
                head = Vec2(0.73f, 0.52f),
                neck = Vec2(0.67f, 0.58f),
                hip = Vec2(0.47f, 0.65f),
                shoulderL = Vec2(0.66f, 0.60f),
                shoulderR = Vec2(0.68f, 0.56f),
                elbowL = Vec2(0.67f, 0.85f),
                elbowR = Vec2(0.68f, 0.43f),
                handL = Vec2(0.76f, 0.85f),
                handR = Vec2(0.68f, 0.28f),
                kneeL = Vec2(0.33f, 0.76f),
                kneeR = Vec2(0.34f, 0.74f),
                footL = Vec2(0.19f, 0.86f),
                footR = Vec2(0.20f, 0.84f)
            )
        ),
        prop = SceneProp.MAT
    )
    ExerciseAnimationType.CRUNCH -> AnimationSpec(
        keyframes = listOf(
            HumanoidPose(
                head = Vec2(0.22f, 0.80f),
                neck = Vec2(0.29f, 0.82f),
                hip = Vec2(0.52f, 0.84f),
                shoulderL = Vec2(0.30f, 0.82f),
                shoulderR = Vec2(0.31f, 0.82f),
                elbowL = Vec2(0.28f, 0.74f),
                elbowR = Vec2(0.30f, 0.74f),
                handL = Vec2(0.24f, 0.78f),
                handR = Vec2(0.26f, 0.78f),
                kneeL = Vec2(0.64f, 0.65f),
                kneeR = Vec2(0.66f, 0.65f),
                footL = Vec2(0.74f, 0.86f),
                footR = Vec2(0.76f, 0.86f)
            ),
            HumanoidPose(
                head = Vec2(0.37f, 0.58f),
                neck = Vec2(0.39f, 0.66f),
                hip = Vec2(0.52f, 0.84f),
                shoulderL = Vec2(0.39f, 0.67f),
                shoulderR = Vec2(0.41f, 0.67f),
                elbowL = Vec2(0.46f, 0.60f),
                elbowR = Vec2(0.48f, 0.60f),
                handL = Vec2(0.40f, 0.58f),
                handR = Vec2(0.42f, 0.58f),
                kneeL = Vec2(0.64f, 0.65f),
                kneeR = Vec2(0.66f, 0.65f),
                footL = Vec2(0.74f, 0.86f),
                footR = Vec2(0.76f, 0.86f)
            )
        ),
        prop = SceneProp.MAT
    )
    ExerciseAnimationType.LEG_RAISE -> AnimationSpec(
        keyframes = listOf(
            HumanoidPose(
                head = Vec2(0.20f, 0.80f),
                neck = Vec2(0.27f, 0.82f),
                hip = Vec2(0.49f, 0.84f),
                shoulderL = Vec2(0.28f, 0.82f),
                shoulderR = Vec2(0.29f, 0.82f),
                elbowL = Vec2(0.39f, 0.84f),
                elbowR = Vec2(0.40f, 0.84f),
                handL = Vec2(0.48f, 0.85f),
                handR = Vec2(0.49f, 0.85f),
                kneeL = Vec2(0.66f, 0.81f),
                kneeR = Vec2(0.68f, 0.81f),
                footL = Vec2(0.83f, 0.78f),
                footR = Vec2(0.85f, 0.78f)
            ),
            HumanoidPose(
                head = Vec2(0.20f, 0.80f),
                neck = Vec2(0.27f, 0.82f),
                hip = Vec2(0.49f, 0.84f),
                shoulderL = Vec2(0.28f, 0.82f),
                shoulderR = Vec2(0.29f, 0.82f),
                elbowL = Vec2(0.39f, 0.84f),
                elbowR = Vec2(0.40f, 0.84f),
                handL = Vec2(0.48f, 0.85f),
                handR = Vec2(0.49f, 0.85f),
                kneeL = Vec2(0.51f, 0.62f),
                kneeR = Vec2(0.53f, 0.62f),
                footL = Vec2(0.52f, 0.40f),
                footR = Vec2(0.54f, 0.40f)
            )
        ),
        prop = SceneProp.MAT
    )
    ExerciseAnimationType.RUSSIAN_TWIST -> AnimationSpec(
        keyframes = listOf(
            HumanoidPose(
                head = Vec2(0.37f, 0.48f),
                neck = Vec2(0.41f, 0.56f),
                hip = Vec2(0.50f, 0.80f),
                shoulderL = Vec2(0.40f, 0.58f),
                shoulderR = Vec2(0.44f, 0.58f),
                elbowL = Vec2(0.46f, 0.67f),
                elbowR = Vec2(0.50f, 0.66f),
                handL = Vec2(0.54f, 0.68f),
                handR = Vec2(0.56f, 0.68f),
                kneeL = Vec2(0.63f, 0.64f),
                kneeR = Vec2(0.65f, 0.64f),
                footL = Vec2(0.75f, 0.77f),
                footR = Vec2(0.77f, 0.77f)
            ),
            HumanoidPose(
                head = Vec2(0.40f, 0.48f),
                neck = Vec2(0.43f, 0.56f),
                hip = Vec2(0.50f, 0.80f),
                shoulderL = Vec2(0.41f, 0.58f),
                shoulderR = Vec2(0.45f, 0.58f),
                elbowL = Vec2(0.35f, 0.67f),
                elbowR = Vec2(0.39f, 0.67f),
                handL = Vec2(0.32f, 0.72f),
                handR = Vec2(0.34f, 0.72f),
                kneeL = Vec2(0.63f, 0.64f),
                kneeR = Vec2(0.65f, 0.64f),
                footL = Vec2(0.75f, 0.77f),
                footR = Vec2(0.77f, 0.77f)
            )
        ),
        prop = SceneProp.MAT
    )
    ExerciseAnimationType.DEAD_BUG -> AnimationSpec(
        keyframes = listOf(
            HumanoidPose(
                head = Vec2(0.24f, 0.80f),
                neck = Vec2(0.31f, 0.82f),
                hip = Vec2(0.54f, 0.84f),
                shoulderL = Vec2(0.32f, 0.82f),
                shoulderR = Vec2(0.33f, 0.82f),
                elbowL = Vec2(0.32f, 0.68f),
                elbowR = Vec2(0.34f, 0.68f),
                handL = Vec2(0.32f, 0.54f),
                handR = Vec2(0.34f, 0.54f),
                kneeL = Vec2(0.54f, 0.64f),
                kneeR = Vec2(0.56f, 0.64f),
                footL = Vec2(0.68f, 0.64f),
                footR = Vec2(0.70f, 0.64f)
            ),
            HumanoidPose(
                head = Vec2(0.24f, 0.80f),
                neck = Vec2(0.31f, 0.82f),
                hip = Vec2(0.54f, 0.84f),
                shoulderL = Vec2(0.32f, 0.82f),
                shoulderR = Vec2(0.33f, 0.82f),
                elbowL = Vec2(0.20f, 0.78f),
                elbowR = Vec2(0.34f, 0.68f),
                handL = Vec2(0.11f, 0.76f),
                handR = Vec2(0.34f, 0.54f),
                kneeL = Vec2(0.54f, 0.64f),
                kneeR = Vec2(0.70f, 0.80f),
                footL = Vec2(0.68f, 0.64f),
                footR = Vec2(0.86f, 0.78f)
            )
        ),
        prop = SceneProp.MAT
    )
    ExerciseAnimationType.BICYCLE_CRUNCH -> AnimationSpec(
        keyframes = listOf(
            HumanoidPose(
                head = Vec2(0.31f, 0.65f),
                neck = Vec2(0.35f, 0.72f),
                hip = Vec2(0.53f, 0.84f),
                shoulderL = Vec2(0.34f, 0.72f),
                shoulderR = Vec2(0.37f, 0.72f),
                elbowL = Vec2(0.45f, 0.65f),
                elbowR = Vec2(0.30f, 0.76f),
                handL = Vec2(0.35f, 0.65f),
                handR = Vec2(0.31f, 0.68f),
                kneeL = Vec2(0.69f, 0.80f),
                kneeR = Vec2(0.50f, 0.65f),
                footL = Vec2(0.85f, 0.76f),
                footR = Vec2(0.63f, 0.68f)
            ),
            HumanoidPose(
                head = Vec2(0.31f, 0.65f),
                neck = Vec2(0.35f, 0.72f),
                hip = Vec2(0.53f, 0.84f),
                shoulderL = Vec2(0.34f, 0.72f),
                shoulderR = Vec2(0.37f, 0.72f),
                elbowL = Vec2(0.30f, 0.76f),
                elbowR = Vec2(0.46f, 0.65f),
                handL = Vec2(0.31f, 0.68f),
                handR = Vec2(0.35f, 0.65f),
                kneeL = Vec2(0.50f, 0.65f),
                kneeR = Vec2(0.69f, 0.80f),
                footL = Vec2(0.63f, 0.68f),
                footR = Vec2(0.85f, 0.76f)
            )
        ),
        prop = SceneProp.MAT
    )
    ExerciseAnimationType.CAT_COW -> AnimationSpec(
        keyframes = listOf(
            // Gato (costas arqueadas para cima)
            HumanoidPose(
                head = Vec2(0.71f, 0.64f),
                neck = Vec2(0.64f, 0.56f),
                hip = Vec2(0.38f, 0.57f),
                shoulderL = Vec2(0.63f, 0.58f),
                shoulderR = Vec2(0.65f, 0.58f),
                elbowL = Vec2(0.64f, 0.72f),
                elbowR = Vec2(0.66f, 0.72f),
                handL = Vec2(0.65f, 0.86f),
                handR = Vec2(0.67f, 0.86f),
                kneeL = Vec2(0.37f, 0.86f),
                kneeR = Vec2(0.39f, 0.86f),
                footL = Vec2(0.24f, 0.86f),
                footR = Vec2(0.26f, 0.86f)
            ),
            // Vaca (peito aberto, abdômen baixo)
            HumanoidPose(
                head = Vec2(0.74f, 0.48f),
                neck = Vec2(0.66f, 0.58f),
                hip = Vec2(0.38f, 0.63f),
                shoulderL = Vec2(0.64f, 0.60f),
                shoulderR = Vec2(0.66f, 0.60f),
                elbowL = Vec2(0.64f, 0.73f),
                elbowR = Vec2(0.66f, 0.73f),
                handL = Vec2(0.65f, 0.86f),
                handR = Vec2(0.67f, 0.86f),
                kneeL = Vec2(0.37f, 0.86f),
                kneeR = Vec2(0.39f, 0.86f),
                footL = Vec2(0.24f, 0.86f),
                footR = Vec2(0.26f, 0.86f)
            )
        ),
        prop = SceneProp.MAT
    )
    ExerciseAnimationType.HAMSTRING_STRETCH -> AnimationSpec(
        keyframes = listOf(
            HumanoidPose(
                head = Vec2(0.34f, 0.44f),
                neck = Vec2(0.35f, 0.53f),
                hip = Vec2(0.36f, 0.82f),
                shoulderL = Vec2(0.34f, 0.55f),
                shoulderR = Vec2(0.37f, 0.55f),
                elbowL = Vec2(0.46f, 0.60f),
                elbowR = Vec2(0.48f, 0.60f),
                handL = Vec2(0.56f, 0.65f),
                handR = Vec2(0.58f, 0.65f),
                kneeL = Vec2(0.57f, 0.84f),
                kneeR = Vec2(0.59f, 0.84f),
                footL = Vec2(0.77f, 0.84f),
                footR = Vec2(0.79f, 0.84f)
            ),
            HumanoidPose(
                head = Vec2(0.57f, 0.58f),
                neck = Vec2(0.52f, 0.64f),
                hip = Vec2(0.36f, 0.82f),
                shoulderL = Vec2(0.51f, 0.65f),
                shoulderR = Vec2(0.53f, 0.65f),
                elbowL = Vec2(0.63f, 0.72f),
                elbowR = Vec2(0.65f, 0.72f),
                handL = Vec2(0.75f, 0.79f),
                handR = Vec2(0.77f, 0.79f),
                kneeL = Vec2(0.57f, 0.84f),
                kneeR = Vec2(0.59f, 0.84f),
                footL = Vec2(0.77f, 0.84f),
                footR = Vec2(0.79f, 0.84f)
            )
        ),
        prop = SceneProp.MAT
    )
    ExerciseAnimationType.HIP_OPENER -> AnimationSpec(
        keyframes = listOf(
            HumanoidPose(
                head = Vec2(0.46f, 0.34f),
                neck = Vec2(0.46f, 0.43f),
                hip = Vec2(0.45f, 0.66f),
                shoulderL = Vec2(0.44f, 0.45f),
                shoulderR = Vec2(0.48f, 0.45f),
                elbowL = Vec2(0.48f, 0.56f),
                elbowR = Vec2(0.52f, 0.56f),
                handL = Vec2(0.56f, 0.63f),
                handR = Vec2(0.58f, 0.63f),
                kneeL = Vec2(0.40f, 0.86f),
                kneeR = Vec2(0.64f, 0.67f),
                footL = Vec2(0.24f, 0.86f),
                footR = Vec2(0.64f, 0.86f)
            ),
            HumanoidPose(
                head = Vec2(0.56f, 0.38f),
                neck = Vec2(0.56f, 0.47f),
                hip = Vec2(0.55f, 0.71f),
                shoulderL = Vec2(0.54f, 0.49f),
                shoulderR = Vec2(0.58f, 0.49f),
                elbowL = Vec2(0.58f, 0.58f),
                elbowR = Vec2(0.62f, 0.58f),
                handL = Vec2(0.65f, 0.64f),
                handR = Vec2(0.67f, 0.64f),
                kneeL = Vec2(0.36f, 0.86f),
                kneeR = Vec2(0.70f, 0.68f),
                footL = Vec2(0.21f, 0.86f),
                footR = Vec2(0.68f, 0.86f)
            )
        ),
        prop = SceneProp.MAT
    )
    ExerciseAnimationType.LYING_TORSO_TWIST -> AnimationSpec(
        keyframes = listOf(
            HumanoidPose(
                head = Vec2(0.22f, 0.80f),
                neck = Vec2(0.29f, 0.82f),
                hip = Vec2(0.53f, 0.84f),
                shoulderL = Vec2(0.30f, 0.82f),
                shoulderR = Vec2(0.31f, 0.82f),
                elbowL = Vec2(0.28f, 0.70f),
                elbowR = Vec2(0.32f, 0.70f),
                handL = Vec2(0.26f, 0.58f),
                handR = Vec2(0.34f, 0.58f),
                kneeL = Vec2(0.64f, 0.64f),
                kneeR = Vec2(0.66f, 0.64f),
                footL = Vec2(0.74f, 0.85f),
                footR = Vec2(0.76f, 0.85f)
            ),
            HumanoidPose(
                head = Vec2(0.22f, 0.80f),
                neck = Vec2(0.29f, 0.82f),
                hip = Vec2(0.53f, 0.84f),
                shoulderL = Vec2(0.30f, 0.82f),
                shoulderR = Vec2(0.31f, 0.82f),
                elbowL = Vec2(0.26f, 0.72f),
                elbowR = Vec2(0.34f, 0.72f),
                handL = Vec2(0.20f, 0.66f),
                handR = Vec2(0.40f, 0.66f),
                kneeL = Vec2(0.66f, 0.79f),
                kneeR = Vec2(0.68f, 0.81f),
                footL = Vec2(0.76f, 0.86f),
                footR = Vec2(0.78f, 0.86f)
            )
        ),
        prop = SceneProp.MAT
    )
    ExerciseAnimationType.CHILDS_POSE -> AnimationSpec(
        keyframes = listOf(
            HumanoidPose(
                head = Vec2(0.49f, 0.51f),
                neck = Vec2(0.46f, 0.59f),
                hip = Vec2(0.35f, 0.76f),
                shoulderL = Vec2(0.45f, 0.60f),
                shoulderR = Vec2(0.47f, 0.60f),
                elbowL = Vec2(0.56f, 0.72f),
                elbowR = Vec2(0.58f, 0.72f),
                handL = Vec2(0.67f, 0.85f),
                handR = Vec2(0.69f, 0.85f),
                kneeL = Vec2(0.45f, 0.86f),
                kneeR = Vec2(0.47f, 0.86f),
                footL = Vec2(0.25f, 0.86f),
                footR = Vec2(0.27f, 0.86f)
            ),
            HumanoidPose(
                head = Vec2(0.57f, 0.77f),
                neck = Vec2(0.51f, 0.78f),
                hip = Vec2(0.31f, 0.79f),
                shoulderL = Vec2(0.50f, 0.79f),
                shoulderR = Vec2(0.52f, 0.79f),
                elbowL = Vec2(0.65f, 0.83f),
                elbowR = Vec2(0.67f, 0.83f),
                handL = Vec2(0.81f, 0.85f),
                handR = Vec2(0.83f, 0.85f),
                kneeL = Vec2(0.45f, 0.86f),
                kneeR = Vec2(0.47f, 0.86f),
                footL = Vec2(0.23f, 0.86f),
                footR = Vec2(0.25f, 0.86f)
            )
        ),
        prop = SceneProp.MAT
    )
}
