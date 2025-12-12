package hu.bme.onlab.tripplanner.backend.repository

import hu.bme.onlab.tripplanner.backend.model.TripEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface TripRepository : JpaRepository<TripEntity, Long> {
    fun findAllByUid(uid: String): List<TripEntity>
}
