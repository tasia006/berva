package org.example.berva.core.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import org.example.berva.core.domain.model.VolumeUnit
import org.example.berva.core.presentation.theme.LocalDimensions
import org.example.berva.core.util.VolumeFormatter
import org.example.berva.resources.Res
import org.example.berva.resources.water_limit_max_hint
import org.example.berva.resources.water_limit_min_hint
import org.jetbrains.compose.resources.stringResource

private val DecimalRegex = Regex("^[0-9]*[.,]?[0-9]*$")

@Composable
fun VolumeInputPill(
    inputText: String,
    onValueEntered: (String) -> Unit,
    onValueCommitted: (String) -> Unit,
    selectedUnit: VolumeUnit,
    onUnitSelected: (VolumeUnit) -> Unit,
    modifier: Modifier = Modifier
) {
    val dimensions = LocalDimensions.current
    val pillHeight = dimensions.list.itemHeight
    val pillShape = RoundedCornerShape(dimensions.cornerRadius.large)
    val unitShape = RoundedCornerShape(0.dp, dimensions.cornerRadius.large, dimensions.cornerRadius.large, dimensions.cornerRadius.medium)
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val parsedNumber = inputText.replace(',', '.').toDoubleOrNull()
    val rawLiters = if (parsedNumber != null) {
        if (selectedUnit == VolumeUnit.MILLILITERS) parsedNumber / 1000.0 else parsedNumber
    } else null

    val errorHint = buildWaterLimitErrorHint(rawLiters, selectedUnit)
    var isFocused by remember { mutableStateOf(false) }

    Column(modifier = modifier.width(dimensions.dropdown.width)) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(pillHeight)
                    .appShadow(shape = pillShape, elevation = dimensions.elevation),
                shape = pillShape,
                color = MaterialTheme.colorScheme.background
            ) {}

            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                Box(
                    Modifier
                        .weight(1.3f)
                        .height(pillHeight)
                        .padding(horizontal = dimensions.padding.small),
                    contentAlignment = Alignment.CenterStart
                ) {
                    BasicTextField(
                        value = inputText,
                        onValueChange = { if (DecimalRegex.matches(it)) onValueEntered(it) },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onBackground),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.onBackground),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                focusManager.clearFocus()
                                keyboardController?.hide()
                            }
                        ),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { focusState ->
                                if (isFocused && !focusState.isFocused) {
                                    if (rawLiters != null) {
                                        val clampedLiters = rawLiters.coerceIn(
                                            VolumeFormatter.MIN_WATER_LIMIT_LITERS,
                                            VolumeFormatter.MAX_WATER_LIMIT_LITERS
                                        )
                                        val clampedText = if (selectedUnit == VolumeUnit.MILLILITERS) {
                                            (clampedLiters * 1000).toInt().toString()
                                        } else {
                                            clampedLiters.toString()
                                        }
                                        onValueEntered(clampedText)
                                        onValueCommitted(clampedText)
                                    } else {
                                        onValueCommitted(inputText)
                                    }
                                }
                                isFocused = focusState.isFocused
                            }
                    )
                }

                Box(Modifier.height(pillHeight), contentAlignment = Alignment.Center) {
                    VerticalDivider(
                        Modifier.height(24.dp),
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = dimensions.alpha.divider)
                    )
                }

                DropDown(
                    selectedOption = selectedUnit,
                    options = VolumeUnit.entries,
                    optionToText = { stringResource(it.symbolRes) },
                    onOptionSelected = { unit ->
                        onUnitSelected(unit)
                        onValueCommitted(inputText)
                    },
                    modifier = Modifier.weight(1f),
                    shape = unitShape,
                    collapsedElevation = 0.dp
                )
            }
        }
        if (errorHint != null) {
            Text(
                text = errorHint,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = dimensions.spacing.extraSmall, start = dimensions.spacing.extraSmall)
            )
        }
    }
}

@Composable
private fun buildWaterLimitErrorHint(
    rawLiters: Double?,
    selectedUnit: VolumeUnit
): String? {
    if (rawLiters == null) return null
    return when {
        rawLiters < VolumeFormatter.MIN_WATER_LIMIT_LITERS -> {
            val minStr = VolumeFormatter.formatVolumeWithUnit(VolumeFormatter.MIN_WATER_LIMIT_LITERS, selectedUnit)
            stringResource(Res.string.water_limit_min_hint, minStr)
        }
        rawLiters > VolumeFormatter.MAX_WATER_LIMIT_LITERS -> {
            val maxStr = VolumeFormatter.formatVolumeWithUnit(VolumeFormatter.MAX_WATER_LIMIT_LITERS, selectedUnit)
            stringResource(Res.string.water_limit_max_hint, maxStr)
        }
        else -> null
    }
}