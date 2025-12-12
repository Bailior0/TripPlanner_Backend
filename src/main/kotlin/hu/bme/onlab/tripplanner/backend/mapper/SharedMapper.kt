package hu.bme.onlab.tripplanner.backend.mapper

import hu.bme.onlab.tripplanner.backend.model.SharedDto
import hu.bme.onlab.tripplanner.backend.model.SharedEntity

object SharedMapper {

    fun toEntity(dto: SharedDto): SharedEntity =
        SharedEntity(
            id = dto.id ?: "",
            uid = dto.uid,
            author = dto.author,
            nickname = dto.nickname,
            title = dto.title,
            body = dto.body,
            liked = dto.liked.toMutableList(),
            town = dto.town,
            pic = dto.pic
        )

    fun toDto(entity: SharedEntity): SharedDto =
        SharedDto(
            id = entity.id,
            uid = entity.uid,
            author = entity.author,
            nickname = entity.nickname,
            title = entity.title,
            body = entity.body,
            liked = entity.liked.toMutableList(),
            town = entity.town,
            pic = entity.pic
        )
}
