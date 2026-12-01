package com.example.pomodorain.ui.history

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.pomodorain.R
import com.example.pomodorain.databinding.ItemSessionBinding
import com.example.pomodorain.domain.model.StudySession
import com.example.pomodorain.domain.model.WeatherSnapshot
import com.example.pomodorain.ui.common.toFormattedDuration
import com.example.pomodorain.ui.common.toWeatherDescription
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

class SessionAdapter :
    ListAdapter<StudySession, SessionAdapter.SessionViewHolder>(SessionDiffCallback) {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int,
    ): SessionViewHolder {
        val binding = ItemSessionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return SessionViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: SessionViewHolder,
        position: Int,
    ) {
        holder.bind(getItem(position))
    }

    class SessionViewHolder(
        private val binding: ItemSessionBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(session: StudySession) {
            with(binding) {
                tvSessionDate.text = formatDate(session.startedAtMillis)
                tvSessionDuration.text = session.durationSeconds.toFormattedDuration(
                    root.context,
                    R.string.session_duration_format,
                )

                val (statusTextRes, statusColorRes) = if (session.isCompleted) {
                    R.string.session_completed to R.color.session_completed
                } else {
                    R.string.session_stopped to R.color.session_stopped
                }

                tvSessionStatus.setText(statusTextRes)
                tvSessionStatus.setTextColor(ContextCompat.getColor(root.context, statusColorRes))

                tvStartWeather.text = formatWeather(R.string.temperature, session.startWeather)
                tvEndWeather.text = formatWeather(R.string.temperature, session.endWeather)
            }
        }

        private fun formatDate(millis: Long): String {
            val dateFormatter = DateTimeFormatter.ofPattern(DATE_PATTERN, Locale.getDefault())

            return Instant.ofEpochMilli(millis)
                .atZone(ZoneId.systemDefault())
                .format(dateFormatter)
        }

        private fun formatWeather(
            @StringRes resId: Int,
            weather: WeatherSnapshot?,
        ): String {
            val context = binding.root.context

            return if (weather != null) {
                val textWeather = context.getString(weather.weatherCode.toWeatherDescription())
                context.getString(resId, weather.temperature, textWeather)
            } else {
                context.getString(R.string.temperature_placeholder)
            }
        }

        companion object {
            private const val DATE_PATTERN = "dd.MM.yyyy HH:mm"
        }
    }

    private companion object SessionDiffCallback : DiffUtil.ItemCallback<StudySession>() {
        override fun areItemsTheSame(oldItem: StudySession, newItem: StudySession): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: StudySession, newItem: StudySession): Boolean =
            oldItem == newItem
    }
}

