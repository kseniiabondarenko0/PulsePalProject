package com.example.pulsepal

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class RecordingAdapter(

    private val recordings: MutableList<Recording>,

    // called every time the list size changes
    private val onListChanged: (Int) -> Unit,

    // called when an item is clicked
    private val onItemClick: (Recording) -> Unit,
    private val onReviewClick: (Recording) -> Unit

) : RecyclerView.Adapter<RecordingAdapter.RecordingViewHolder>() {

    // Holds the views of one item
    class RecordingViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imageView: ImageView = itemView.findViewById(R.id.recordingImageView)
        val nameTextView: TextView = itemView.findViewById(R.id.nameTextView)
        val durationTextView: TextView = itemView.findViewById(R.id.durationTextView)
        val deleteButton: Button = itemView.findViewById(R.id.deleteButton)
        val reviewButton: Button = itemView.findViewById(R.id.reviewButton)
    }

    // Creates a new item from the XML layout
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecordingViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_recording, parent, false)
        return RecordingViewHolder(view)
    }

    // Puts the data of one recording into the item
    override fun onBindViewHolder(holder: RecordingViewHolder, position: Int) {
        val recording = recordings[position]
        val context = holder.itemView.context

        holder.nameTextView.text = context.getString(R.string.recording_title, recording.id)
        holder.durationTextView.text = context.getString(R.string.recording_duration, recording.durationMin)
        holder.imageView.setImageResource(recording.imageResId)

        holder.itemView.setOnClickListener {
            onItemClick(recording)
        }
        holder.reviewButton.setOnClickListener {
            onReviewClick(recording)
        }

        holder.deleteButton.setOnClickListener {
            removeRecording(recording.id)
        }
    }

    // How many items the list has
    override fun getItemCount(): Int {
        return recordings.size
    }

    // Adds a recording at the top of the list
    fun addRecording(recording: Recording) {
        recordings.add(0, recording)
        notifyItemInserted(0)
        onListChanged(recordings.size)
    }

    // Removes the recording with this id
    private fun removeRecording(recordingId: Int) {
        val position = recordings.indexOfFirst { recording ->
            recording.id == recordingId
        }

        if (position == -1) {
            return
        }

        recordings.removeAt(position)
        notifyItemRemoved(position)
        onListChanged(recordings.size)
    }
}
