package hu.bme.onlab.tripplanner.backend.controller

import hu.bme.onlab.tripplanner.backend.events.SharedEventPublisher
import hu.bme.onlab.tripplanner.backend.events.SharedSseEvent
import hu.bme.onlab.tripplanner.backend.mapper.SharedMapper
import hu.bme.onlab.tripplanner.backend.model.SharedDto
import hu.bme.onlab.tripplanner.backend.repository.SharedRepository
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter
import java.io.IOException
import java.util.concurrent.CopyOnWriteArrayList

@RestController
@RequestMapping("/shared")
class SharedSseController(
    private val repo: SharedRepository
) : SharedEventPublisher {

    private val emitters = CopyOnWriteArrayList<Pair<SseEmitter, String>>() // emitter + town

    // ---------------------------------------------------------
    //                   SSE STREAM ENDPOINT
    // ---------------------------------------------------------
    @GetMapping("/stream", produces = [MediaType.TEXT_EVENT_STREAM_VALUE])
    fun stream(@RequestParam("town") town: String): SseEmitter {
        val emitter = SseEmitter(0L)
        emitters.add(emitter to town)

        emitter.onCompletion { emitters.removeIf { it.first == emitter } }
        emitter.onTimeout { emitters.removeIf { it.first == emitter } }

        // Send initial list
        try {
            val all = repo.findAllByTown(town).map { SharedMapper.toDto(it) }
            emitter.send(SseEmitter.event().name("init").data(all))
        } catch (e: IOException) {
            emitter.completeWithError(e)
        }

        return emitter
    }

    // ---------------------------------------------------------
    //                       BROADCAST
    // ---------------------------------------------------------
    private fun broadcast(event: SharedSseEvent) {
        val targetTown = event.town
        val dead = mutableListOf<Pair<SseEmitter, String>>()

        emitters.forEach { (emitter, subscribedTown) ->
            if (subscribedTown == targetTown) {
                try {
                    emitter.send(
                        SseEmitter.event()
                            .name(event.type)    // shared-add / shared-edit / shared-delete
                            .data(event.payload) // PostDto or mapOf("id" to ...)
                    )
                } catch (_: Exception) {
                    dead.add(emitter to subscribedTown)
                }
            }
        }

        emitters.removeAll(dead)
    }

    // ---------------------------------------------------------
    //                  EVENT PUBLISHER CALLBACKS
    // ---------------------------------------------------------

    override fun onPostAdded(post: SharedDto) {
        broadcast(
            SharedSseEvent(
                type = "shared-add",
                town = post.town!!,
                payload = post
            )
        )
    }

    override fun onPostUpdated(post: SharedDto) {
        broadcast(
            SharedSseEvent(
                type = "shared-edit",
                town = post.town!!,
                payload = post
            )
        )
    }

    override fun onPostDeleted(town: String, id: String) {
        broadcast(
            SharedSseEvent(
                type = "shared-delete",
                town = town,
                payload = mapOf("id" to id)
            )
        )
    }
}
