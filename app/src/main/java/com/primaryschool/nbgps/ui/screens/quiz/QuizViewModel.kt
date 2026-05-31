package com.primaryschool.nbgps.ui.screens.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.primaryschool.nbgps.data.model.QuizPack
import com.primaryschool.nbgps.data.model.QuizQuestion
import com.primaryschool.nbgps.data.repository.ContentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class QuizUiState(
    val pack: QuizPack? = null,
    val currentIndex: Int = 0,
    val selectedOption: Int? = null,
    val correctCount: Int = 0,
    val finished: Boolean = false,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
) {
    val currentQuestion: QuizQuestion?
        get() = pack?.questions?.getOrNull(currentIndex)

    val totalQuestions: Int get() = pack?.questions?.size ?: 0
}

@HiltViewModel
class QuizViewModel @Inject constructor(
    private val contentRepository: ContentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    init {
        loadPack()
    }

    fun loadPack() {
        _uiState.value = QuizUiState(isLoading = true)
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val pack = contentRepository.loadOfflineQuizPack()
                _uiState.value = QuizUiState(pack = pack, isLoading = false)
            } catch (t: Throwable) {
                _uiState.value = QuizUiState(
                    isLoading = false,
                    errorMessage = t.message ?: "Failed to load quiz"
                )
            }
        }
    }

    fun selectOption(index: Int) {
        val s = _uiState.value
        if (s.selectedOption != null || s.finished) return
        _uiState.value = s.copy(selectedOption = index)
    }

    fun next() {
        val s = _uiState.value
        val q = s.currentQuestion ?: return
        val isCorrect = s.selectedOption == q.answerIndex
        val newCorrect = s.correctCount + if (isCorrect) 1 else 0
        val nextIndex = s.currentIndex + 1
        val finished = nextIndex >= s.totalQuestions

        _uiState.value = s.copy(
            currentIndex = if (finished) s.currentIndex else nextIndex,
            selectedOption = null,
            correctCount = newCorrect,
            finished = finished
        )

        if (finished) {
            viewModelScope.launch {
                contentRepository.saveQuizScore(
                    packTitle = s.pack?.title ?: "Quiz",
                    total = s.totalQuestions,
                    correct = newCorrect
                )
            }
        }
    }

    fun restart() = loadPack()
}
