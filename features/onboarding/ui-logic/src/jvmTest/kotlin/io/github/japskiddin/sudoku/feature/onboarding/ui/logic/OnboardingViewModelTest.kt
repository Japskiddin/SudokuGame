package io.github.japskiddin.sudoku.feature.onboarding.ui.logic

import androidx.datastore.core.DataStore
import androidx.datastore.core.IOException
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import io.github.japskiddin.sudoku.data.SettingsDataSourceImpl
import io.github.japskiddin.sudoku.data.SettingsRepositoryImpl
import io.github.japskiddin.sudoku.datastore.SettingsDatastore
import io.github.japskiddin.sudoku.feature.onboarding.ui.logic.OnboardingViewModel.UiState
import io.github.japskiddin.sudoku.navigation.AppNavigatorImpl
import io.github.japskiddin.sudoku.navigation.Destination
import io.github.japskiddin.sudoku.navigation.NavigationIntent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingViewModelTest {
    @Test
    fun navigationWaitsForSuccessfulSaveAndReplacesOnboarding() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val dataStore = TestPreferences()
            val settings = SettingsRepositoryImpl(SettingsDataSourceImpl(SettingsDatastore(dataStore)))
            val navigator = AppNavigatorImpl()
            val viewModel = OnboardingViewModel(settings, navigator)
            val openHome = NavigationIntent.NavigateTo(
                route = Destination.Home(),
                popUpToRoute = Destination.Onboarding(),
                inclusive = true,
                isSingleTop = true,
            )

            runCurrent()
            assertEquals(UiState.Ready, viewModel.uiState.value)
            assertTrue(navigator.navigationChannel.tryReceive().isFailure)

            viewModel.onFinish()
            runCurrent()
            assertEquals(UiState.SaveFailed, viewModel.uiState.value)
            assertFalse(settings.isOnboardingCompleted().first())
            assertTrue(navigator.navigationChannel.tryReceive().isFailure)

            dataStore.canWrite = true
            viewModel.onFinish()
            viewModel.onFinish()
            runCurrent()
            assertTrue(settings.isOnboardingCompleted().first())
            assertEquals(openHome, navigator.navigationChannel.tryReceive().getOrThrow())
            assertTrue(navigator.navigationChannel.tryReceive().isFailure)

            OnboardingViewModel(settings, navigator)
            runCurrent()
            assertEquals(openHome, navigator.navigationChannel.tryReceive().getOrThrow())
        } finally {
            Dispatchers.resetMain()
        }
    }

    private class TestPreferences : DataStore<Preferences> {
        override val data = MutableStateFlow(emptyPreferences())
        var canWrite = false

        override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences {
            if (!canWrite) throw IOException("Write failed")
            return transform(data.value).also { data.value = it }
        }
    }
}
