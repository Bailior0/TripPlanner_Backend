package hu.bme.onlab.tripplanner.backend.controller

import hu.bme.onlab.tripplanner.backend.events.TripEvent
import hu.bme.onlab.tripplanner.backend.events.TripEventPublisher
import hu.bme.onlab.tripplanner.backend.mapper.TripMapper
import hu.bme.onlab.tripplanner.backend.model.TripDto
import hu.bme.onlab.tripplanner.backend.repository.TripRepository
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter
import java.io.IOException
import java.util.concurrent.CopyOnWriteArrayList

@RestController
@RequestMapping("/trips")
class TripSseController(
    private val repo: TripRepository
) {

    private val emitters = CopyOnWriteArrayList<EmitterWithUid>()

    data class EmitterWithUid(
        val uid: String,
        val emitter: SseEmitter
    )

    @GetMapping("/stream", produces = [MediaType.TEXT_EVENT_STREAM_VALUE])
    fun streamTrips(
        @RequestHeader("Authorization") authorization: String?
    ): SseEmitter {
        val uid = uidFromAuthHeader(authorization)
        val emitter = SseEmitter(0L)

        val wrapper = EmitterWithUid(uid, emitter)
        emitters.add(wrapper)

        emitter.onCompletion { emitters.remove(wrapper) }
        emitter.onTimeout { emitters.remove(wrapper) }
        emitter.onError { emitters.remove(wrapper) }

        // --- FONTOS: DB LEKÉRÉS KÜLÖN, NEM TARTUNK NYITVA CONNECTION-T ---
        try {
            val existing = repo.findAllByUid(uid)       // gyors, egyszeri query
                .map { TripMapper.toDto(it) }

            emitter.send(SseEmitter.event().name("init").data(existing))
        } catch (e: IOException) {
            emitter.completeWithError(e)
        }

        return emitter
    }

    private fun broadcast(uid: String, event: TripEvent) {
        val dead = mutableListOf<EmitterWithUid>()

        emitters.filter { it.uid == uid }.forEach { wrapper ->
            try {
                wrapper.emitter.send(
                    SseEmitter.event()
                        .name("trip-event")
                        .data(event)
                )
            } catch (_: Exception) {
                dead.add(wrapper)
            }
        }

        emitters.removeAll(dead)
    }

    // PUBLISHER HÍVJA MEG
    fun onTripAdded(uid: String, dto: TripDto) {
        broadcast(uid, TripEvent("trip-add", dto))
    }

    fun onTripUpdated(uid: String, dto: TripDto) {
        broadcast(uid, TripEvent("trip-edit", dto))
    }

    fun onTripDeleted(uid: String, id: Long) {
        broadcast(uid, TripEvent("trip-delete", id))
    }


    private fun uidFromAuthHeader(authHeader: String?): String {
        if (authHeader == null || !authHeader.startsWith("Bearer "))
            throw RuntimeException("Missing Authorization header")

        val token = authHeader.substringAfter("Bearer ").trim()
        val decoded = com.google.firebase.auth.FirebaseAuth.getInstance().verifyIdToken(token)
        return decoded.uid
    }
}
