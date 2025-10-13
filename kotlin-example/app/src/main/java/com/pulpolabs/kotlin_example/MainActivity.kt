package com.pulpolabs.kotlin_example

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


class MainActivity : AppCompatActivity() {
    private var pulpoARBottomSheet: PulpoARBottomSheet? = null
    private lateinit var eventLogAdapter: EventLogAdapter
    private lateinit var recyclerView: RecyclerView

    companion object {
        var instance: MainActivity? = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.main_activity)
        
        instance = this

        // Setup RecyclerView for event log
        recyclerView = findViewById(R.id.eventLogRecyclerView)
        eventLogAdapter = EventLogAdapter()
        recyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = eventLogAdapter
        }

        // Set up the button to open bottom sheet
        val openButton: Button = findViewById(R.id.openLipFinderButton)
        openButton.setOnClickListener {
            showPulpoARBottomSheet()
        }

        // Setup clear log button
        findViewById<Button>(R.id.btnClearLog).setOnClickListener {
            eventLogAdapter.clear()
            Toast.makeText(this, "Event log cleared", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showPulpoARBottomSheet() {
        if (pulpoARBottomSheet == null) {
            pulpoARBottomSheet = PulpoARBottomSheet.newInstance()
        }
        
        pulpoARBottomSheet?.let { bottomSheet ->
            if (!bottomSheet.isAdded) {
                bottomSheet.show(supportFragmentManager, PulpoARBottomSheet.TAG)
                logEvent("Bottom Sheet Opened", "{}")
            }
        }
    }

    /**
     * Logs an event and displays it in the UI
     */
    fun logEvent(eventName: String, payload: String) {
        runOnUiThread {
            val timestamp = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
            
            // Format JSON payload for better readability (like HTML/JS example)
            val formattedPayload = try {
                // Try to parse as JSONObject first
                try {
                    val jsonObject = org.json.JSONObject(payload)
                    jsonObject.toString(2) // Pretty print with 2 spaces indentation
                } catch (e: Exception) {
                    // If not an object, try as JSONArray
                    val jsonArray = org.json.JSONArray(payload)
                    jsonArray.toString(2)
                }
            } catch (e: Exception) {
                payload // If not valid JSON, use as is
            }
            
            val event = EventLogItem(timestamp, eventName, formattedPayload)
            eventLogAdapter.addEvent(event)
            recyclerView.smoothScrollToPosition(0)
            
            Log.i("EVENT_TEST", "📱 $eventName: $payload")
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        // Forward permission results to the bottom sheet if it exists
        pulpoARBottomSheet?.onRequestPermissionsResult(requestCode, permissions, grantResults)
    }

    override fun onDestroy() {
        super.onDestroy()
        instance = null
    }
}
