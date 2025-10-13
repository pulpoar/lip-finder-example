package com.pulpolabs.kotlin_example

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView

/**
 * RecyclerView adapter for displaying event logs
 */
class EventLogAdapter : RecyclerView.Adapter<EventLogAdapter.EventLogViewHolder>() {

    private val events = mutableListOf<EventLogItem>()
    private val MAX_LOG_ENTRIES = 50

    fun addEvent(event: EventLogItem) {
        events.add(0, event) // Add to the beginning (newest first)
        if (events.size > MAX_LOG_ENTRIES) {
            events.removeAt(events.size - 1) // Remove oldest if over limit
        }
        notifyItemInserted(0)
    }

    fun clear() {
        events.clear()
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventLogViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_event_log, parent, false)
        return EventLogViewHolder(view)
    }

    override fun onBindViewHolder(holder: EventLogViewHolder, position: Int) {
        holder.bind(events[position])
    }

    override fun getItemCount(): Int = events.size

    class EventLogViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val cardView: CardView = itemView.findViewById(R.id.eventCardView)
        private val timestampTextView: TextView = itemView.findViewById(R.id.eventTime)
        private val eventNameTextView: TextView = itemView.findViewById(R.id.eventName)
        private val payloadTextView: TextView = itemView.findViewById(R.id.eventPayload)

        fun bind(event: EventLogItem) {
            timestampTextView.text = event.timestamp
            eventNameTextView.text = event.eventName
            payloadTextView.text = event.payload
        }
    }
}

