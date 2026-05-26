package com.example

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.GeminiService
import com.example.data.Task
import com.example.data.TaskRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TaskViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: TaskRepository
    val allTasks: StateFlow<List<Task>>

    // Focus Timer State
    private val _timerActive = MutableStateFlow(false)
    val timerActive = _timerActive.asStateFlow()

    private val _timerSecondsLeft = MutableStateFlow(1500) // Default 25 min
    val timerSecondsLeft = _timerSecondsLeft.asStateFlow()

    private val _timerTotalSeconds = MutableStateFlow(1500)
    val timerTotalSeconds = _timerTotalSeconds.asStateFlow()

    // Breathing guidance state (Box Breathing: Inhale 4s, Hold 4s, Exhale 4s, Hold 4s)
    private val _breathingState = MutableStateFlow("Ready to Focus")
    val breathingState = _breathingState.asStateFlow()

    private val _breathingProgress = MutableStateFlow(1.0f) // Scale multiplier: 1.0f to 1.8f
    val breathingProgress = _breathingProgress.asStateFlow()

    private val _focusCount = MutableStateFlow(0)
    val focusCount = _focusCount.asStateFlow()

    // AI suggestions state
    private val _aiSuggestions = MutableStateFlow("")
    val aiSuggestions = _aiSuggestions.asStateFlow()

    private val _aiLoading = MutableStateFlow(false)
    val aiLoading = _aiLoading.asStateFlow()

    private var timerJob: Job? = null
    private var breathingJob: Job? = null

    init {
        val taskDao = AppDatabase.getDatabase(application).taskDao()
        repository = TaskRepository(taskDao)
        allTasks = repository.allTasks.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    fun addTask(title: String, priority: String = "Medium") {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.insert(Task(title = title, priority = priority))
        }
    }

    // Toggle complete in database
    fun toggleTask(task: Task) {
        viewModelScope.launch {
            repository.update(task.copy(completed = !task.completed))
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            repository.delete(task)
        }
    }

    fun updateTimerDuration(minutes: Int) {
        _timerTotalSeconds.value = minutes * 60
        _timerSecondsLeft.value = minutes * 60
        if (_timerActive.value) {
            stopTimer()
        }
    }

    fun startTimer() {
        if (_timerActive.value) return
        _timerActive.value = true
        startBreathingAnimation()

        timerJob = viewModelScope.launch {
            while (_timerSecondsLeft.value > 0) {
                delay(1000)
                _timerSecondsLeft.value -= 1
            }
            // Timer finished
            _focusCount.value += 1
            stopTimer()
            _timerSecondsLeft.value = _timerTotalSeconds.value
        }
    }

    fun pauseTimer() {
        _timerActive.value = false
        timerJob?.cancel()
        breathingJob?.cancel()
        _breathingState.value = "Paused"
        _breathingProgress.value = 1.0f
    }

    fun stopTimer() {
        _timerActive.value = false
        timerJob?.cancel()
        breathingJob?.cancel()
        _timerSecondsLeft.value = _timerTotalSeconds.value
        _breathingState.value = "Ready to Focus"
        _breathingProgress.value = 1.0f
    }

    private fun startBreathingAnimation() {
        breathingJob?.cancel()
        breathingJob = viewModelScope.launch {
            var ticks = 0
            while (_timerActive.value) {
                // Box Breathing Cycle: 16 seconds total
                val cyclePos = ticks % 16
                when (cyclePos) {
                    in 0..3 -> {
                        _breathingState.value = "Inhale slowly..."
                        // smooth expansion from 1.0f to 1.8f over 4 seconds
                        val pct = (cyclePos + 1) / 4.0f
                        _breathingProgress.value = 1.0f + 0.8f * pct
                    }
                    in 4..7 -> {
                        _breathingState.value = "Hold breath..."
                        _breathingProgress.value = 1.8f
                    }
                    in 8..11 -> {
                        _breathingState.value = "Exhale slowly..."
                        val pct = (cyclePos - 7) / 4.0f
                        _breathingProgress.value = 1.8f - 0.8f * pct
                    }
                    else -> {
                        _breathingState.value = "Hold empty..."
                        _breathingProgress.value = 1.0f
                    }
                }
                ticks++
                delay(1000)
            }
        }
    }

    fun fetchAISuggestions() {
        viewModelScope.launch {
            _aiLoading.value = true
            val titles = allTasks.value.map { it.title }
            val response = GeminiService.generateTaskSuggestions(titles)
            _aiSuggestions.value = response
            _aiLoading.value = false
        }
    }
}
