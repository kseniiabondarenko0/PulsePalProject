package com.example.pulsepal

// Demo recordings. Later they will come from VitalDB.
fun createSampleRecordings(count: Int = 20): MutableList<Recording> {
    val recordings = mutableListOf<Recording>()

    // newest first: the biggest number is at the top
    for (number in count downTo 1) {
        val recording = Recording(
            id = number,
            durationMin = 5 + (number * 7) % 55,
            imageResId = R.drawable.ic_ecg_thumb
        )
        recordings.add(recording)
    }

    return recordings
}
