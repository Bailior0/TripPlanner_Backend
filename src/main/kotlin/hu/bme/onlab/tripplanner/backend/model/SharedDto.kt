package hu.bme.onlab.tripplanner.backend.model

data class SharedDto(
    val id: String? = null,
    val uid: String? = null,
    val author: String? = null,
    val nickname: String? = null,
    val title: String? = null,
    val body: String? = null,
    val liked: MutableList<String> = mutableListOf(),
    val town: String? = null,
    val pic: String? = null
)
