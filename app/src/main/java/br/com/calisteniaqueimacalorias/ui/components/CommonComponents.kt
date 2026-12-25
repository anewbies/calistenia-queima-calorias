package br.com.calisteniaqueimacalorias.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.calisteniaqueimacalorias.domain.model.DifficultyLevel
import br.com.calisteniaqueimacalorias.domain.model.ImpactType
import br.com.calisteniaqueimacalorias.domain.model.UserSettings
import br.com.calisteniaqueimacalorias.ui.theme.LevelAdvancedRed
import br.com.calisteniaqueimacalorias.ui.theme.LevelBeginnerGreen
import br.com.calisteniaqueimacalorias.ui.theme.LevelIntermediateAmber

@Composable
fun InfoBadge(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = containerColor
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun LevelBadge(level: DifficultyLevel, modifier: Modifier = Modifier) {
    val bg = when (level) {
        DifficultyLevel.INICIANTE -> LevelBeginnerGreen.copy(alpha = 0.16f)
        DifficultyLevel.INTERMEDIARIO -> LevelIntermediateAmber.copy(alpha = 0.18f)
        DifficultyLevel.AVANCADO -> LevelAdvancedRed.copy(alpha = 0.18f)
    }
    val fg = when (level) {
        DifficultyLevel.INICIANTE -> LevelBeginnerGreen
        DifficultyLevel.INTERMEDIARIO -> LevelIntermediateAmber
        DifficultyLevel.AVANCADO -> LevelAdvancedRed
    }
    InfoBadge(text = level.label, containerColor = bg, contentColor = fg, modifier = modifier)
}

@Composable
fun ImpactBadge(impact: ImpactType, modifier: Modifier = Modifier) {
    val isLow = impact == ImpactType.SEM_IMPACTO
    val bg = if (isLow) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.primaryContainer
    }
    val fg = if (isLow) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onPrimaryContainer
    }
    InfoBadge(text = impact.label, containerColor = bg, contentColor = fg, modifier = modifier)
}

/**
 * Banner exibido quando o usuário ainda não informou seu peso corporal (referência explícita de 80 kg).
 */
@Composable
fun DefaultWeightNoticeBanner(
    settings: UserSettings,
    onSetWeightClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!settings.isUsingDefaultWeight) return
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Scale,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Peso não informado: usando referência de 80 kg para estimar kcal.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            TextButton(onClick = onSetWeightClick) {
                Text("Informar")
            }
        }
    }
}

/**
 * Aviso obrigatório de saúde, estimativa calórica e segurança (parar em caso de dor).
 */
@Composable
fun HealthDisclaimerCard(
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = if (compact) Icons.Filled.Info else Icons.Filled.HealthAndSafety,
                contentDescription = "Aviso de saúde e segurança",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                if (!compact) {
                    Text(
                        text = "Aviso importante de saúde e estimativa",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = "As calorias exibidas são apenas estimativas (fórmula MET × peso × tempo). Este aplicativo não substitui a orientação de um profissional de educação física ou médico. Interrompa imediatamente o exercício em caso de dor, tontura ou desconforto.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
