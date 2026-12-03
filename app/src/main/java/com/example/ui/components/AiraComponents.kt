package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.AppLanguage
import com.example.domain.model.ConnectionMode
import com.example.ui.theme.AiraBorder
import com.example.ui.theme.AiraCard
import com.example.ui.theme.AiraDeepPurple
import com.example.ui.theme.AiraOfflineAmber
import com.example.ui.theme.AiraOnlineGreen
import com.example.ui.theme.AiraSoftPink
import com.example.ui.theme.AiraTextPrimary

@Composable
fun AiraGlowingAvatar(
    size: Dp = 136.dp,
    isActivePulse: Boolean = false,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "aira_avatar_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isActivePulse) 1.12f else 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isActivePulse) 900 else 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = if (isActivePulse) 0.85f else 0.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isActivePulse) 900 else 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size + 28.dp)
    ) {
        Box(
            modifier = Modifier
                .size(size + 22.dp)
                .scale(pulseScale)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            AiraSoftPink.copy(alpha = glowAlpha),
                            AiraDeepPurple.copy(alpha = glowAlpha * 0.7f),
                            Color.Transparent
                        )
                    )
                )
        )
        Box(
            modifier = Modifier
                .size(size + 6.dp)
                .clip(CircleShape)
                .border(
                    width = 2.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(AiraSoftPink, AiraDeepPurple, AiraSoftPink.copy(alpha = 0.6f))
                    ),
                    shape = CircleShape
                )
                .padding(3.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_aira_avatar),
                contentDescription = "AIRA personal AI companion avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(size)
                    .clip(CircleShape)
            )
        }
    }
}

@Composable
fun ConnectionStatusBadge(
    mode: ConnectionMode,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val (label, dotColor, icon) = when (mode) {
        ConnectionMode.ONLINE_READY -> Triple(
            "Online • Placeholder AI",
            AiraOnlineGreen,
            Icons.Rounded.CloudDone
        )
        ConnectionMode.OFFLINE_NO_NETWORK -> Triple(
            "Offline • No Internet",
            AiraOfflineAmber,
            Icons.Rounded.WifiOff
        )
        ConnectionMode.OFFLINE_MANUAL -> Triple(
            "Offline Mode",
            AiraSoftPink,
            Icons.Rounded.CloudOff
        )
    }

    val animatedDot by animateColorAsState(targetValue = dotColor, label = "status_dot")

    Surface(
        shape = RoundedCornerShape(50),
        color = AiraCard.copy(alpha = 0.9f),
        border = BorderStroke(1.dp, animatedDot.copy(alpha = 0.45f)),
        modifier = modifier.then(
            if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
        )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(animatedDot)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = animatedDot,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = AiraTextPrimary,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun LanguageSelectorPill(
    selected: AppLanguage,
    onSelect: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = AiraCard,
        border = BorderStroke(1.dp, AiraBorder),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(4.dp)
        ) {
            AppLanguage.entries.forEach { lang ->
                val isSelected = lang == selected
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isSelected) AiraDeepPurple.copy(alpha = 0.35f) else Color.Transparent,
                    border = if (isSelected) BorderStroke(1.dp, AiraSoftPink.copy(alpha = 0.7f)) else null,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onSelect(lang) }
                ) {
                    Text(
                        text = lang.nativeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) AiraSoftPink else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}
