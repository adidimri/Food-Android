package com.adidimri.foody.ui.components

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material.icons.outlined.Key
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.adidimri.foody.R
import com.adidimri.foody.core.result.DataError

@StringRes
fun DataError.messageRes(): Int = when (this) {
    DataError.MissingApiKey -> R.string.error_missing_api_key
    DataError.InvalidApiKey -> R.string.error_invalid_api_key
    DataError.QuotaExceeded -> R.string.error_quota
    DataError.NoConnection -> R.string.error_no_connection
    DataError.Timeout -> R.string.error_timeout
    is DataError.Server -> R.string.error_server
    DataError.Unknown -> R.string.error_unknown
}

@Composable
fun DataError.message(): String = when (this) {
    is DataError.Server -> stringResource(messageRes(), code)
    else -> stringResource(messageRes())
}

/** Errors that retrying won't fix, so the Retry button is hidden for them. */
val DataError.isRetryable: Boolean
    get() = this !is DataError.MissingApiKey && this !is DataError.InvalidApiKey

val DataError.icon: ImageVector
    get() = when (this) {
        DataError.MissingApiKey, DataError.InvalidApiKey -> Icons.Outlined.Key
        DataError.QuotaExceeded -> Icons.Outlined.HourglassEmpty
        DataError.NoConnection, DataError.Timeout -> Icons.Outlined.CloudOff
        is DataError.Server, DataError.Unknown -> Icons.Outlined.ErrorOutline
    }
