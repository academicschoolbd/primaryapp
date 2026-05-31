package com.primaryschool.nbgps.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.primaryschool.nbgps.data.model.Notice
import com.primaryschool.nbgps.data.remote.NetworkResponse
import com.primaryschool.nbgps.data.repository.AcademicRepository
import com.primaryschool.nbgps.di.NetworkConfig
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HomeUiState(
    val notices: List<Notice> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    /**
     * Per-class WhatsApp group invite URLs (keys match SchoolCatalog.classes
     * names). Empty values render as a "শীঘ্রই আসছে" disabled button.
     */
    val classWhatsAppUrls: Map<String, String> = emptyMap()
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val academicRepository: AcademicRepository,
    private val networkConfig: NetworkConfig
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        HomeUiState(classWhatsAppUrls = networkConfig.classWhatsAppUrls)
    )
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            when (val res = academicRepository.getNotices()) {
                is NetworkResponse.Success ->
                    _uiState.value = _uiState.value.copy(
                        notices = res.data,
                        isLoading = false
                    )
                is NetworkResponse.Error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = res.message
                    )
                NetworkResponse.Loading -> Unit
            }
        }
    }
}
