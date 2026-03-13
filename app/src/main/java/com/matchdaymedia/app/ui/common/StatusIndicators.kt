package com.matchdaymedia.app.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.matchdaymedia.app.domain.model.MatchStatus
import com.matchdaymedia.app.ui.theme.StatusFinished
import com.matchdaymedia.app.ui.theme.StatusLive
import com.matchdaymedia.app.ui.theme.StatusUpcoming

@Composable
fun MatchStatusPill(status: MatchStatus) {
    StatusPill(
        label = statusLabel(status),
        color = statusColor(status),
    )
}

@Composable
fun StatusPill(
    label: String,
    color: Color,
) {
    Text(
        text = label,
        modifier = Modifier
            .background(color.copy(alpha = 0.20f), RoundedCornerShape(999.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        style = MaterialTheme.typography.labelMedium,
        color = color,
        fontWeight = FontWeight.SemiBold,
    )
}

fun statusLabel(status: MatchStatus): String {
    return when (status) {
        MatchStatus.UPCOMING -> "Upcoming"
        MatchStatus.LIVE -> "Live"
        MatchStatus.FINISHED -> "Finished"
    }
}

fun statusColor(status: MatchStatus): Color {
    return when (status) {
        MatchStatus.UPCOMING -> StatusUpcoming
        MatchStatus.LIVE -> StatusLive
        MatchStatus.FINISHED -> StatusFinished
    }
}
