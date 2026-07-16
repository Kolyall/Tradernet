package com.nunuchek.tradernet.feature.quotes.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.nunuchek.tradernet.design.theme.extendedColors

@Composable
internal fun QuotesPresentationQuoteRow(
    logoUrl: String,
    ticker: String,
    subtitle: String,
    priceText: String,
    changePointsText: String,
    percentText: String,
    isPositive: Boolean,
    flashDirection: QuotesPresentationFlashDirection,
    // QuotesPresentationUiModel.updateToken — растёт только при реальном изменении цены этого
    // тикера. Меняется -> rememberFlashHighlightColor перезапускает вспышку фона строки.
    flashToken: Any,
    modifier: Modifier = Modifier,
) {
    val extendedColors = MaterialTheme.extendedColors
    val valueColor = if (isPositive) extendedColors.positiveText else extendedColors.negativeText
    val badgeBackgroundColor =
        if (isPositive) extendedColors.positiveBadgeBackground else extendedColors.negativeBadgeBackground
    val flashColor =
        rememberFlashHighlightColor(
            direction = flashDirection,
            token = flashToken,
            upColor = extendedColors.flashPositive,
            downColor = extendedColors.flashNegative,
        )

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .background(flashColor)
                .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model = logoUrl,
            contentDescription = ticker,
            modifier =
                Modifier
                    .size(40.dp)
                    .clip(CircleShape),
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = ticker,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            QuotesPresentationPercentBadge(text = percentText, backgroundColor = badgeBackgroundColor)
            Spacer(Modifier.height(4.dp))
            Row {
                Text(
                    text = priceText,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "($changePointsText)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = valueColor,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun QuotesPresentationQuoteRowPreview() {
    QuotesPresentationQuoteRow(
        logoUrl = "https://tradernet.com/logos/get-logo-by-ticker?ticker=sber",
        ticker = "SBER",
        subtitle = "MCX | Сбербанк России ПАО ао",
        priceText = "288.57",
        changePointsText = "+7.31",
        percentText = "+3.18%",
        isPositive = true,
        flashDirection = QuotesPresentationFlashDirection.NONE,
        flashToken = 0L,
    )
}
