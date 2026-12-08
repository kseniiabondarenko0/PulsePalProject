package com.example.pulsepal

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class RecordingAdapter(
    private val items: List<Recording>,
    private val onClick: (Recording) -> Unit
) : RecyclerView.Adapter<RecordingAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.tvRecordingTitle)
        val meta: TextView = view.findViewById(R.id.tvRecordingMeta)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_recording, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val rec = items[position]
        val ctx = holder.itemView.context
        holder.title.text = ctx.getString(R.string.recording_title, rec.id)
        holder.meta.text = ctx.getString(R.string.recording_meta)
        holder.itemView.setOnClickListener { onClick(rec) }
    }

    override fun getItemCount() = items.size
}