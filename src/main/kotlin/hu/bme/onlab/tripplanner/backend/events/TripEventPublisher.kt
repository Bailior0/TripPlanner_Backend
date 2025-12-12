package hu.bme.onlab.tripplanner.backend.events

import hu.bme.onlab.tripplanner.backend.controller.TripSseController
import hu.bme.onlab.tripplanner.backend.model.TripDto
import org.springframework.stereotype.Component

@Component
class TripEventPublisher(
    private val controller: TripSseController
) {

    fun onTripAdded(uid: String, dto: TripDto) {
        controller.onTripAdded(uid, dto)
    }

    fun onTripUpdated(uid: String, dto: TripDto) {
        controller.onTripUpdated(uid, dto)
    }

    fun onTripDeleted(uid: String, id: Long) {
        controller.onTripDeleted(uid, id)
    }
}
