package com.example.offlinemcqquizscreen.viewMdodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.offlinemcqquizscreen.repository.QuizRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.launch

class QuizViewModel(private val repository: QuizRepository) : ViewModel(){


    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState : StateFlow<QuizUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getQuestions().collect {list->
                _uiState.update { it.copy(questions = list , loading = false) }
            }
        }
    }

    fun onOptionsSelected(selectIndex : Int){
        val q  = _uiState.value.currentQuestion ?: return
        _uiState.update {
            it.copy(selectAnswer = it.selectAnswer+ (q.id to selectIndex))
        }
    }

    fun onNextOrSubmit(){
        val state = _uiState.value
        val lastIndex = state.questions.lastIndex

        if(state.currentIndex < lastIndex){
            _uiState.update { it.copy(currentIndex = it.currentIndex+1) }
        }
        else{
            val score =  state.questions.count(){ q->
                state.selectAnswer[q.id] == q.correctIndex
            }
            _uiState.update { it.copy(score =score , showResultDialog = true) }
        }
    }

    fun restartQuiz(){
        _uiState.update {
            it.copy(
                currentIndex = 0,
                selectAnswer = emptyMap(),
                showResultDialog = false ,
                score = 0
            )
        }
    }
    fun dismissResultDialog(){
        _uiState.updateAndGet { it.copy(showResultDialog = false) }
    }

}

class QuizViewModelFactory(
    private val repository: QuizRepository
): ViewModelProvider.Factory{

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return QuizViewModel(repository) as T
    }

}