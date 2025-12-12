package hu.bme.onlab.tripplanner.backend.controller

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseToken
import hu.bme.onlab.tripplanner.backend.model.TripDto
import hu.bme.onlab.tripplanner.backend.service.TripService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/trips")
class TripController(private val service: TripService) {

    // Expect Authorization: Bearer <idToken>
    private fun verifyTokenAndGetUid(authHeader: String?): String {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) throw RuntimeException("Missing token")
        val idToken = authHeader.substringAfter("Bearer ").trim()
        val decoded: FirebaseToken = FirebaseAuth.getInstance().verifyIdToken(idToken)
        return decoded.uid
    }

    @GetMapping
    fun getTrips(@RequestHeader("Authorization") authorization: String?): ResponseEntity<List<TripDto>> {
        val uid = verifyTokenAndGetUid(authorization)
        val list = service.getTripsForUser(uid)
        return ResponseEntity.ok(list)
    }

    @PostMapping
    fun createTrip(@RequestHeader("Authorization") authorization: String?, @Valid @RequestBody trip: TripDto): ResponseEntity<TripDto> {
        val uid = verifyTokenAndGetUid(authorization)
        val tripWithUid = trip.copy(uid = uid)
        val saved = service.addTrip(tripWithUid)
        return ResponseEntity.status(HttpStatus.CREATED).body(saved)
    }

    @PutMapping("/{id}")
    fun editTrip(@RequestHeader("Authorization") authorization: String?, @PathVariable id: Long, @Valid @RequestBody trip: TripDto): ResponseEntity<TripDto> {
        val uid = verifyTokenAndGetUid(authorization)
        val saved = service.updateTrip(id, uid, trip)
        return ResponseEntity.ok(saved)
    }

    @DeleteMapping("/{id}")
    fun deleteTrip(@RequestHeader("Authorization") authorization: String?, @PathVariable id: Long): ResponseEntity<Void> {
        val uid = verifyTokenAndGetUid(authorization)
        service.deleteTrip(id, uid)
        return ResponseEntity.noContent().build()
    }
}
