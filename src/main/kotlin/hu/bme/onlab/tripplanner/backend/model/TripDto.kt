package hu.bme.onlab.tripplanner.backend.model

data class TripDto(
    val id: Long? = null,
    val uid: String? = null,
    val place: String,
    val country: String,
    val description: String = "",
    val date: String = "",
    val category: TripEntity.Category = TripEntity.Category.OUTDOORS,
    val visited: Boolean = true,
    val coordinateX: String = "",
    val coordinateY: String = ""
)
