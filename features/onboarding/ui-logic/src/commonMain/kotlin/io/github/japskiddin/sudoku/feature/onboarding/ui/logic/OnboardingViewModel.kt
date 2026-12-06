package io.github.japskiddin.sudoku.feature.onboarding.ui.logic

import androidx.datastore.core.IOException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import io.github.japskiddin.sudoku.datastore.SettingsDatastore
import io.github.japskiddin.sudoku.navigation.AppNavigator
import io.github.japskiddin.sudoku.navigation.Destination
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
public class OnboardingViewModel(
    private val settingsDatastore: SettingsDatastore,
    private val appNavigator: AppNavigator,
) : ViewModel() {
    public val uiState: StateFlow<UiState>
        field = MutableStateFlow(UiState.Loading)

    init {
        viewModelScope.launch {
            val isCompleted = try {
                settingsDatastore.isOnboardingCompleted.first()
            } catch (_: IOException) {
                false
            }
            if (isCompleted) {
                openHome()
            } else {
                uiState.value = UiState.Ready
            }
        }
    }

    public fun onFinish() {
        val state = uiState.value
        if (state != UiState.Ready && state != UiState.SaveFailed) return
        if (!uiState.compareAndSet(state, UiState.Saving)) return

        viewModelScope.launch {
            try {
                settingsDatastore.completeOnboarding()
            } catch (_: IOException) {
                uiState.value = UiState.SaveFailed
                return@launch
            }
            openHome()
        }
    }

    private fun openHome() {
        appNavigator.tryNavigateTo(
            route = Destination.Home(),
            popUpToRoute = Destination.Onboarding(),
            inclusive = true,
            isSingleTop = true,
        )
    }

    public enum class UiState {
        Loading,
        Ready,
        Saving,
        SaveFailed,
    }
}
