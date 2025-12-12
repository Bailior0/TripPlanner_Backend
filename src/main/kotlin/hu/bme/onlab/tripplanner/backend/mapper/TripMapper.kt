package hu.bme.onlab.tripplanner.backend.mapper

import hu.bme.onlab.tripplanner.backend.model.TripDto
import hu.bme.onlab.tripplanner.backend.model.TripEntity

object TripMapper {
    fun toEntity(dto: TripDto) = TripEntity(
        id = dto.id,
        uid = dto.uid ?: "",
        place = dto.place,
        country = dto.country,
        description = dto.description,
        date = dto.date,
        category = dto.category,
        visited = dto.visited,
        coordinateX = dto.coordinateX,
        coordinateY = dto.coordinateY
    )

    fun toDto(entity: TripEntity) = TripDto(
        id = entity.id,
        uid = entity.uid,
        place = entity.place,
        country = entity.country,
        description = entity.description,
        date = entity.date,
        category = entity.category,
        visited = entity.visited,
        coordinateX = entity.coordinateX,
        coordinateY = entity.coordinateY
    )
}
