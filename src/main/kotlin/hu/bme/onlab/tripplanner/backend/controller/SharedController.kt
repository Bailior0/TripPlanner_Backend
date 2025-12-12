package hu.bme.onlab.tripplanner.backend.controller

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseToken
import hu.bme.onlab.tripplanner.backend.model.SharedDto
import hu.bme.onlab.tripplanner.backend.service.SharedService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/shared")
class SharedController(
    private val service: SharedService
) {

    private fun uidFromAuthHeader(authHeader: String?): String {
        if (authHeader == null || !authHeader.startsWith("Bearer "))
            throw RuntimeException("Missing Authorization header")

        val token = authHeader.substringAfter("Bearer ").trim()
        val decoded: FirebaseToken = FirebaseAuth.getInstance().verifyIdToken(token)
        return decoded.uid
    }

    @GetMapping
    fun listByTown(
        @RequestHeader("Authorization") authorization: String?,
        @RequestParam("town") town: String
    ): ResponseEntity<List<SharedDto>> {
        // itt is ellenőrzünk tokent, de csak a uid érvényessége miatt
        uidFromAuthHeader(authorization)
        val list = service.getByTown(town)
        return ResponseEntity.ok(list)
    }

    @PostMapping
    fun create(
        @RequestHeader("Authorization") authorization: String?,
        @Valid @RequestBody dto: SharedDto
    ): ResponseEntity<SharedDto> {
        val uid = uidFromAuthHeader(authorization)
        val withUid = dto.copy(uid = uid)
        val saved = service.create(withUid)
        return ResponseEntity.status(HttpStatus.CREATED).body(saved)
    }

    @PutMapping
    fun edit(
        @RequestHeader("Authorization") authorization: String?,
        @Valid @RequestBody dto: SharedDto
    ): ResponseEntity<SharedDto> {
        val uid = uidFromAuthHeader(authorization)
        val dtoWithUid = dto.copy(uid = uid)
        val saved = service.edit(dtoWithUid)
        return ResponseEntity.ok(saved)
    }

    @DeleteMapping("/{id}")
    fun delete(
        @RequestHeader("Authorization") authorization: String?,
        @PathVariable id: String
    ): ResponseEntity<Void> {
        val uid = uidFromAuthHeader(authorization)
        service.delete(id, uid)
        return ResponseEntity.noContent().build()
    }

    @PostMapping("/{id}/like")
    fun like(
        @RequestHeader("Authorization") authorization: String?,
        @PathVariable id: String
    ): ResponseEntity<SharedDto> {
        val uid = uidFromAuthHeader(authorization)
        val updated = service.likeToggle(id, uid)
        return ResponseEntity.ok(updated)
    }

    @PostMapping("/{id}/unlike")
    fun unlike(
        @RequestHeader("Authorization") authorization: String?,
        @PathVariable id: String
    ): ResponseEntity<SharedDto> {
        val uid = uidFromAuthHeader(authorization)
        val updated = service.likeToggle(id, uid)
        return ResponseEntity.ok(updated)
    }
}
