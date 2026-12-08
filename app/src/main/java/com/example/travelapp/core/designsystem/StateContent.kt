package com.example.travelapp.core.designsystem

import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.travelapp.R
import com.example.travelapp.core.common.AppError
import com.example.travelapp.core.common.UiState

@Composable
fun <T> StateContent(state: UiState<T>, onRetry: () -> Unit, content: @Composable (T) -> Unit) {
    when (state) {
        UiState.Loading -> {
            CircularProgressIndicator()
            Text(stringResource(R.string.state_loading))
        }
        UiState.Empty -> Text(stringResource(R.string.travel_state_empty))
        is UiState.Success -> content(state.data)
        is UiState.Error -> {
            val message = when (state.reason) {
                AppError.Network -> R.string.error_network
                AppError.AuthenticationRequired -> R.string.error_authentication
                AppError.Forbidden -> R.string.error_forbidden
                is AppError.Http -> R.string.error_http
                AppError.InvalidResponse -> R.string.error_invalid_response
            }
            Text(stringResource(message))
            OutlinedButton(onClick = onRetry) { Text(stringResource(R.string.state_retry)) }
        }
    }
}
