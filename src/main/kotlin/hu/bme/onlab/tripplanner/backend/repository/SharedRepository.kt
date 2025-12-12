package hu.bme.onlab.tripplanner.backend.repository

import hu.bme.onlab.tripplanner.backend.model.SharedEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface SharedRepository : JpaRepository<SharedEntity, String> {

    fun findAllByTown(town: String): List<SharedEntity>
}
