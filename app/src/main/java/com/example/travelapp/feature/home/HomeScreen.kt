package com.example.travelapp.feature.home

import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.travelapp.R
import com.example.travelapp.core.designsystem.ScreenContent
import com.example.travelapp.core.designsystem.StateContent
import com.example.travelapp.feature.home.data.HomeAction

@Composable
fun HomeScreen(
    onDiscover: () -> Unit,
    onItinerary: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ScreenContent(title = R.string.home_title, description = R.string.home_intro) {
        StateContent(state = state, onRetry = viewModel::loadActions) { actions ->
            actions.forEach { action ->
                when (action) {
                    HomeAction.Discover -> Button(onClick = onDiscover) {
                        Text(stringResource(R.string.home_discover))
                    }
                    HomeAction.Itinerary -> OutlinedButton(onClick = onItinerary) {
                        Text(stringResource(R.string.home_itinerary))
                    }
                }
            }
        }
    }
}
