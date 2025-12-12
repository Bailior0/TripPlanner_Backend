package hu.bme.onlab.tripplanner.backend.model

import jakarta.persistence.*

@Entity
@Table(name = "trips")
data class TripEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(nullable = false)
    var uid: String = "",

    var place: String = "",
    var country: String = "",
    var description: String = "",
    var date: String = "", // ISO yyyy-MM-dd

    @Enumerated(EnumType.STRING)
    var category: Category = Category.OUTDOORS,

    var visited: Boolean = true,
    val coordinateX: String = "",
    val coordinateY: String = ""
) {
    enum class Category { OUTDOORS, BEACHES, SIGHTSEEING, SKIING, BUSINESS }
}
