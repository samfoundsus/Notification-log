package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun EmptyStateView(
    isFilteredOrSearching: Boolean,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val badgeShape = MaterialShapes.Cookie9Sided.toShape()
    val actionInteractionSource = remember { MutableInteractionSource() }
    val actionShape = rememberExpressivePressShape(
        interactionSource = actionInteractionSource,
        defaultCorner = 24.dp,
        pressedCorner = 12.dp
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 56.dp)
            .testTag("empty_state_view"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(badgeShape)
                .background(colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center
        ) {
            if (isFilteredOrSearching) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                    tint = colorScheme.onSecondaryContainer
                )
            } else {
                Icon(
                    painter = painterResource(id = R.drawable.ic_glyph_bell),
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                    tint = colorScheme.onSecondaryContainer
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(
                if (isFilteredOrSearching) R.string.empty_state_title else R.string.empty_log_title
            ),
            style = MaterialTheme.typography.titleMedium,
            color = colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        FilledTonalButton(
            onClick = onActionClick,
            interactionSource = actionInteractionSource,
            shape = actionShape,
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = colorScheme.secondaryContainer,
                contentColor = colorScheme.onSecondaryContainer
            ),
            modifier = Modifier
                .heightIn(min = 40.dp)
                .testTag("empty_state_action_button")
        ) {
            Text(
                text = stringResource(
                    if (isFilteredOrSearching) {
                        R.string.empty_state_clear_filters
                    } else {
                        R.string.empty_log_open_settings
                    }
                ),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
