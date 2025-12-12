package hu.bme.onlab.tripplanner.backend.service

import hu.bme.onlab.tripplanner.backend.events.SharedEventPublisher
import hu.bme.onlab.tripplanner.backend.mapper.SharedMapper
import hu.bme.onlab.tripplanner.backend.model.SharedDto
import hu.bme.onlab.tripplanner.backend.repository.SharedRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class SharedService(
    private val repo: SharedRepository,
    private val publisher: SharedEventPublisher
) {

    fun getByTown(town: String): List<SharedDto> =
        repo.findAllByTown(town).map { SharedMapper.toDto(it) }

    fun getAll(): List<SharedDto> =
        repo.findAll().map { SharedMapper.toDto(it) }

    @Transactional
    fun create(dto: SharedDto): SharedDto {
        val id = dto.id ?: UUID.randomUUID().toString()
        val entity = SharedMapper.toEntity(dto.copy(id = id))
        val saved = repo.save(entity)
        val out = SharedMapper.toDto(saved)
        publisher.onPostAdded(out)
        return out
    }

    @Transactional
    fun edit(dto: SharedDto): SharedDto {
        val id = dto.id ?: throw IllegalArgumentException("id required")
        val existing = repo.findById(id).orElseThrow()

        if (existing.uid != dto.uid)
            throw IllegalAccessException("Cannot modify someone else's post")

        val updated = existing.copy(
            nickname = dto.nickname,
            title = dto.title,
            body = dto.body,
            town = dto.town,
            pic = dto.pic
        )
        val saved = repo.save(updated)
        val out = SharedMapper.toDto(saved)
        publisher.onPostUpdated(out)
        return out
    }

    @Transactional
    fun delete(id: String, uid: String) {
        val entity = repo.findById(id).orElseThrow()

        if (entity.uid != uid) {
            throw IllegalAccessException("Not your post")
        }

        val town = entity.town

        repo.deleteById(id)

        publisher.onPostDeleted(town!!, id)
    }

    @Transactional
    fun likeToggle(id: String, uid: String): SharedDto {
        val entity = repo.findById(id).orElseThrow()
        val list = entity.liked

        if (list.contains(uid)) {
            list.remove(uid)
        } else {
            list.add(uid)
        }

        entity.liked = list
        val saved = repo.save(entity)
        val out = SharedMapper.toDto(saved)
        publisher.onPostUpdated(out)
        return out
    }
}
