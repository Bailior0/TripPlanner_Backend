package hu.bme.onlab.tripplanner.backend.model

import jakarta.persistence.*

@Entity
@Table(name = "shared_posts")
data class SharedEntity(

    @Id
    @Column(length = 64)
    var id: String = "",

    @Column(nullable = true)
    var uid: String? = null,

    @Column(nullable = true)
    var author: String? = null,

    var nickname: String? = null,
    var title: String? = null,

    @Column(columnDefinition = "TEXT")
    var body: String? = null,

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
        name = "shared_likes",
        joinColumns = [JoinColumn(name = "post_id")]
    )
    @Column(name = "user_id")
    var liked: MutableList<String> = mutableListOf(),

    var town: String? = null,
    var pic: String? = null
)
