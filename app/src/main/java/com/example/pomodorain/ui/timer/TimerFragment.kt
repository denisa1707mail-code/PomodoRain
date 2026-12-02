package com.example.pomodorain.ui.timer

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.annotation.StringRes
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.pomodorain.R
import com.example.pomodorain.databinding.FragmentTimerBinding
import com.example.pomodorain.domain.model.WeatherSnapshot
import com.example.pomodorain.domain.common.WeatherErrorType
import com.example.pomodorain.ui.common.applyStatusBarPadding
import com.example.pomodorain.ui.common.toFormattedDuration
import com.example.pomodorain.ui.common.toMessageRes
import com.example.pomodorain.ui.common.toWeatherDescription
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class TimerFragment : Fragment() {

    private var _binding: FragmentTimerBinding? = null
    private val binding: FragmentTimerBinding
        get() = requireNotNull(_binding) {
            "FragmentTimerBinding for TimerFragment must not be null"
        }

    private val viewModel: TimerViewModel by viewModels()

    private var isProgrammaticCheck = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentTimerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.root.applyStatusBarPadding()

        setupDurationToggle()
        setupButtons()
        observeViewModel()
    }

    private fun setupDurationToggle() {
        binding.tgDuration.addOnButtonCheckedListener { _, btnId, isChecked ->
            if (!isChecked || isProgrammaticCheck) return@addOnButtonCheckedListener

            val durationMinutes = when (btnId) {
                R.id.btnDuration25 -> TimerUiState.DURATION_SHORT_MINUTES
                R.id.btnDuration50 -> TimerUiState.DURATION_MEDIUM_MINUTES
                R.id.btnDuration90 -> TimerUiState.DURATION_LONG_MINUTES
                else -> return@addOnButtonCheckedListener
            }
            viewModel.onDurationSelected(durationMinutes)
        }
    }

    private fun setupButtons() {
        binding.btnStart.setOnClickListener { viewModel.onStart() }
        binding.btnStop.setOnClickListener { viewModel.onPause() }
        binding.btnSave.setOnClickListener { viewModel.onSave() }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.uiState.collect(::render) }
                launch { viewModel.currentWeatherState.collect(::renderCurrentWeather) }
                launch { viewModel.endWeatherState.collect(::renderEndWeather) }
            }
        }
    }

    private fun render(state: TimerUiState) {
        with(binding) {
            tvTimer.text = state.remainingSeconds.toFormattedDuration(
                requireContext(),
                R.string.timer_format,
            )

            btnStart.isEnabled = !state.isRunning
            btnStart.setText(if (state.isPaused) R.string.resume else R.string.start)

            btnSave.isVisible = state.isPaused
            btnStop.isVisible = !state.isPaused
            btnStop.isEnabled = state.isRunning

            updateDurationButtons(state)
        }
    }

    private fun renderCurrentWeather(state: CurrentWeatherUiState) {
        with(binding) {
            crdCurrentWeather.setOnClickListener(null)

            when (state) {
                is CurrentWeatherUiState.Loading -> {
                    renderWeatherPlaceholder(tvCurrentWeather, tvCurrentWind, R.string.loading)
                }

                is CurrentWeatherUiState.Success -> {
                    renderWeatherSuccess(tvCurrentWeather, tvCurrentWind, state.weather)
                }

                is CurrentWeatherUiState.Error -> {
                    renderWeatherError(tvCurrentWeather, tvCurrentWind, state.errorType)
                    crdCurrentWeather.setOnClickListener { viewModel.retryLoadCurrentWeather() }
                }
            }
        }
    }

    private fun renderEndWeather(state: EndWeatherUiState) {
        with(binding) {
            crdEndWeather.setOnClickListener(null)

            when (state) {
                is EndWeatherUiState.Idle -> {
                    renderWeatherPlaceholder(
                        tvEndWeather,
                        tvEndWind,
                        R.string.temperature_placeholder,
                    )
                }

                is EndWeatherUiState.Loading -> {
                    renderWeatherPlaceholder(tvEndWeather, tvEndWind, R.string.loading)
                }

                is EndWeatherUiState.Success -> {
                    renderWeatherSuccess(tvEndWeather, tvEndWind, state.weather)
                }

                is EndWeatherUiState.Error -> {
                    renderWeatherError(tvEndWeather, tvEndWind, state.errorType)
                    crdEndWeather.setOnClickListener { viewModel.retryLoadEndWeather() }
                }
            }
        }
    }

    private fun renderWeatherSuccess(
        tempView: TextView,
        windView: TextView,
        weather: WeatherSnapshot,
    ) {
        val weatherDescription = getString(weather.weatherCode.toWeatherDescription())
        tempView.text = getString(R.string.temperature, weather.temperature, weatherDescription)
        windView.text = getString(R.string.wind_format, weather.windSpeed)
    }

    private fun renderWeatherPlaceholder(
        tempView: TextView,
        windView: TextView,
        @StringRes titleResId: Int,
    ) {
        tempView.setText(titleResId)
        windView.text = getString(R.string.wind_placeholder)
    }

    private fun renderWeatherError(
        tempView: TextView,
        windView: TextView,
        errorType: WeatherErrorType,
    ) {
        tempView.setText(errorType.toMessageRes())
        windView.setText(R.string.tap_to_retry)
    }

    private fun updateDurationButtons(state: TimerUiState) {
        val isEnabled = !state.isRunning

        val targetButton = when (state.selectedDurationMinutes) {
            TimerUiState.DURATION_SHORT_MINUTES -> R.id.btnDuration25
            TimerUiState.DURATION_MEDIUM_MINUTES -> R.id.btnDuration50
            TimerUiState.DURATION_LONG_MINUTES -> R.id.btnDuration90
            else -> View.NO_ID
        }

        with(binding) {
            if (targetButton != View.NO_ID && tgDuration.checkedButtonId != targetButton) {
                try {
                    isProgrammaticCheck = true
                    tgDuration.check(targetButton)
                } finally {
                    isProgrammaticCheck = false
                }
            }

            btnDuration25.isEnabled = isEnabled
            btnDuration50.isEnabled = isEnabled
            btnDuration90.isEnabled = isEnabled
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}