package com.pulpolabs.kotlin_example

/**
 * Data class representing a single event log entry
 */
data class EventLogItem(
    val timestamp: String,
    val eventName: String,
    val payload: String
)

