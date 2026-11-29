package com.adidimri.foody.ui.recipes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.adidimri.foody.R
import com.adidimri.foody.core.model.DietType
import com.adidimri.foody.core.model.MealType
import com.adidimri.foody.core.model.SearchParams

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterSheet(
    initialMealType: MealType?,
    initialDietType: DietType?,
    onApply: (MealType?, DietType?) -> Unit,
    onDismiss: () -> Unit,
    // Fully expanded or hidden: the sheet is short, a half-open state adds nothing.
    sheetState: SheetState = rememberBottomSheetState(SheetValue.Hidden, setOf(SheetValue.Hidden, SheetValue.Expanded)),
) {
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        FilterSheetContent(initialMealType, initialDietType, onApply)
    }
}

/** The sheet body, separate from [ModalBottomSheet] so it can be tested and screenshotted directly. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FilterSheetContent(
    initialMealType: MealType?,
    initialDietType: DietType?,
    onApply: (MealType?, DietType?) -> Unit,
    modifier: Modifier = Modifier,
) {
    var mealType by rememberSaveable { mutableStateOf(initialMealType) }
    var dietType by rememberSaveable { mutableStateOf(initialDietType) }

    Column(
        modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .navigationBarsPadding()
            .testTag("filter_sheet"),
    ) {
        Text(stringResource(R.string.meal_type), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ChoiceChip(stringResource(R.string.any), selected = mealType == null) { mealType = null }
            MealType.entries.forEach { type ->
                ChoiceChip(stringResource(type.labelRes), selected = mealType == type) { mealType = type }
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(stringResource(R.string.diet_type), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ChoiceChip(stringResource(R.string.any), selected = dietType == null) { dietType = null }
            DietType.entries.forEach { type ->
                ChoiceChip(stringResource(type.labelRes), selected = dietType == type) { dietType = type }
            }
        }
        Spacer(Modifier.height(24.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TextButton(
                onClick = {
                    mealType = SearchParams.DEFAULT_MEAL_TYPE
                    dietType = null
                },
                modifier = Modifier.weight(1f),
            ) { Text(stringResource(R.string.reset)) }
            Button(onClick = { onApply(mealType, dietType) }, modifier = Modifier.weight(2f)) {
                Text(stringResource(R.string.apply))
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun ChoiceChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        leadingIcon = if (selected) {
            { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(FilterChipDefaults.IconSize)) }
        } else {
            null
        },
    )
}
