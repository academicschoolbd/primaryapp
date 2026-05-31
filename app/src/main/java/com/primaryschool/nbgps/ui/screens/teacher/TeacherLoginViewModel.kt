package com.primaryschool.nbgps.ui.screens.teacher

import androidx.lifecycle.ViewModel
import com.primaryschool.nbgps.di.NetworkConfig
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class TeacherLoginUiState(
    val pin: String = "",
    val error: String? = null,
    val authenticated: Boolean = false
)

@HiltViewModel
class TeacherLoginViewModel @Inject constructor(
    private val networkConfig: NetworkConfig
) : ViewModel() {

    private val _uiState = MutableStateFlow(TeacherLoginUiState())
    val uiState: StateFlow<TeacherLoginUiState> = _uiState.asStateFlow()

    fun onPinChange(value: String) {
        // Cap at 8 digits to avoid runaway input.
        val sanitized = value.filter { it.isLetterOrDigit() }.take(8)
        _uiState.update { it.copy(pin = sanitized, error = null) }
    }

    /**
     * Validates the entered PIN against [NetworkConfig.teacherPin].
     *
     * Returns true on success; the screen should then navigate to the panel.
     */
    fun submit(): Boolean {
        val state = _uiState.value
        return if (state.pin == networkConfig.teacherPin) {
            _uiState.update { it.copy(authenticated = true, error = null) }
            true
        } else {
            _uiState.update { it.copy(error = "ভুল PIN। আবার চেষ্টা করুন।") }
            false
        }
    }
}
