package com.adidimri.foody.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.adidimri.foody.R
import com.adidimri.foody.core.model.DietFlags
import com.adidimri.foody.ui.theme.LocalFoodyAccents

fun DietFlags.labels(): List<Int> = buildList {
    if (vegan) add(R.string.badge_vegan)
    if (vegetarian) add(R.string.badge_vegetarian)
    if (glutenFree) add(R.string.badge_gluten_free)
    if (dairyFree) add(R.string.badge_dairy_free)
    if (veryHealthy) add(R.string.badge_healthy)
    if (cheap) add(R.string.badge_cheap)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DietBadges(diet: DietFlags, modifier: Modifier = Modifier) {
    val labels = diet.labels()
    if (labels.isEmpty()) return
    val accent = LocalFoodyAccents.current.diet
    FlowRow(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        labels.forEach { label ->
            AssistChip(
                onClick = {},
                label = { Text(stringResource(label)) },
                leadingIcon = { Icon(Icons.Filled.Check, null, Modifier.size(AssistChipDefaults.IconSize)) },
                colors = AssistChipDefaults.assistChipColors(leadingIconContentColor = accent),
            )
        }
    }
}
