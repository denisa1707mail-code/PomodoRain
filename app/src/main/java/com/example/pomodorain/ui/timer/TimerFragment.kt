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
import com.example.pomodorain.domain.util.WeatherErrorType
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

    private var isMbProgramChecked = false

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
            if (!isChecked || isMbProgramChecked) return@addOnButtonCheckedListener

            val index = when (btnId) {
                R.id.btnDuration25 -> 0
                R.id.btnDuration50 -> 1
                R.id.btnDuration90 -> 2
                else -> return@addOnButtonCheckedListener
            }
            viewModel.onDurationSelected(index)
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
            when (state) {
                is CurrentWeatherUiState.Loading -> {
                    crdCurrentWeather.setOnClickListener(null)
                    renderWeatherPlaceholder(tvCurrentWeather, tvCurrentWind, R.string.loading)
                }

                is CurrentWeatherUiState.Success -> {
                    crdCurrentWeather.setOnClickListener(null)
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
            when (state) {
                is EndWeatherUiState.Idle -> {
                    crdEndWeather.setOnClickListener(null)
                    renderWeatherPlaceholder(
                        tvEndWeather,
                        tvEndWind,
                        R.string.temperature_placeholder
                    )
                }

                is EndWeatherUiState.Loading -> {
                    crdEndWeather.setOnClickListener(null)
                    renderWeatherPlaceholder(tvEndWeather, tvEndWind, R.string.loading)
                }

                is EndWeatherUiState.Success -> {
                    crdEndWeather.setOnClickListener(null)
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
        val textWeather = getString(weather.weatherCode.toWeatherDescription())

        tempView.text = getString(R.string.temperature, weather.temperature, textWeather)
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
            25 -> R.id.btnDuration25
            50 -> R.id.btnDuration50
            90 -> R.id.btnDuration90
            else -> View.NO_ID
        }

        with(binding) {
            if (targetButton != View.NO_ID && tgDuration.checkedButtonId != targetButton) {
                isMbProgramChecked = true
                tgDuration.check(targetButton)
                isMbProgramChecked = false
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