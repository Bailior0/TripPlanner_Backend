package hu.bme.onlab.tripplanner.backend.events

data class SharedSseEvent(
    val type: String,
    val town: String,
    val payload: Any?
)
