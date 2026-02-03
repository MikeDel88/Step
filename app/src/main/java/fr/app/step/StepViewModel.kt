package fr.app.step

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class StepState {
    object Loading: StepState()
    data class Error(val message: String): StepState()
    data class Content(val steps: Long): StepState()
}

class StepViewModel(
    private val stepCounter: StepSensor
): ViewModel() {

    private val _state = MutableStateFlow<StepState>(StepState.Loading)
    val state: StateFlow<StepState>
        get() = _state.asStateFlow()

    fun updatePermission(isGranted: Boolean) {
        if(!isGranted)
            _state.value = StepState.Error("Permissions required for step counter")
        else {
            viewModelScope.launch {
                stepCounter
                    .steps()
                    .collect { step ->
                        _state.value = StepState.Content(steps = step)
                    }

            }
        }
    }
}