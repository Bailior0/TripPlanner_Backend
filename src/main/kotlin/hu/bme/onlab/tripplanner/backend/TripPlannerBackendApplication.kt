package hu.bme.onlab.tripplanner.backend

import com.google.auth.oauth2.GoogleCredentials
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import java.io.FileInputStream

@SpringBootApplication
class TripPlannerBackendApplication

fun main(args: Array<String>) {
    // Init Firebase Admin
    val serviceAccountPath = System.getProperty("firebase.serviceAccountPath", "firebase-service-account.json")
    val serviceAccount = FileInputStream(serviceAccountPath)
    val options = FirebaseOptions.builder()
        .setCredentials(GoogleCredentials.fromStream(serviceAccount))
        .build()
    FirebaseApp.initializeApp(options)

    runApplication<TripPlannerBackendApplication>(*args)
}
