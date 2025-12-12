package hu.bme.onlab.tripplanner.backend.service

import hu.bme.onlab.tripplanner.backend.events.TripEventPublisher
import hu.bme.onlab.tripplanner.backend.mapper.TripMapper
import hu.bme.onlab.tripplanner.backend.model.TripDto
import hu.bme.onlab.tripplanner.backend.repository.TripRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class TripService(
    private val repo: TripRepository,
    private val publisher: TripEventPublisher
) {
    fun getAllTrips(): List<TripDto> =
        repo.findAll().map { TripMapper.toDto(it) }

    fun addTrip(dto: TripDto): TripDto {
        val saved = repo.save(TripMapper.toEntity(dto))
        val out = TripMapper.toDto(saved)
        publisher.onTripAdded(out.uid!!, out)
        return out
    }

    fun updateTrip(id: Long, uid: String, dto: TripDto): TripDto {
        val existing = repo.findById(id).orElseThrow()
        val updated = existing.copy(
            place = dto.place,
            country = dto.country,
            description = dto.description,
            date = dto.date,
            category = dto.category,
            visited = dto.visited,
            coordinateX = dto.coordinateX,
            coordinateY = dto.coordinateY
        )
        val saved = repo.save(updated)
        val out = TripMapper.toDto(saved)
        publisher.onTripUpdated(out.uid!!, out)
        return out
    }

    fun deleteTrip(id: Long, uid: String) {
        val existing = repo.findById(id).orElseThrow()

        if (existing.uid != uid) {
            throw IllegalAccessException("You can delete only your own trips")
        }

        repo.deleteById(id)
        publisher.onTripDeleted(uid, id)
    }


    fun getTripsForUser(uid: String): List<TripDto> =
        repo.findAllByUid(uid).map { TripMapper.toDto(it) }
}
