package hu.bme.onlab.tripplanner.backend.events

import hu.bme.onlab.tripplanner.backend.model.SharedDto

interface SharedEventPublisher {
    fun onPostAdded(post: SharedDto)
    fun onPostUpdated(post: SharedDto)
    fun onPostDeleted(town: String, id: String)
}
