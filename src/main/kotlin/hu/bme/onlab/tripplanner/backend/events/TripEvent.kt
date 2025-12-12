package hu.bme.onlab.tripplanner.backend.events

data class TripEvent(
    val type: String,
    val payload: Any
)