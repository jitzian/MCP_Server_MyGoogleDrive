package org.jona.com

// src/main/kotlin/GoogleDriveService.kt

import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport
import com.google.api.client.json.gson.GsonFactory
import com.google.api.services.drive.Drive
import com.google.api.services.drive.DriveScopes
import com.google.auth.http.HttpCredentialsAdapter
import com.google.auth.oauth2.GoogleCredentials
import java.io.FileNotFoundException
import java.io.InputStreamReader

object GoogleDriveService {

    private const val SERVICE_ACCOUNT_FILE = "/service-account.json"
    private const val APPLICATION_NAME = "MCP-Ktor-Drive-Server"
    private val SCOPES = listOf(DriveScopes.DRIVE)
    private val JSON_FACTORY = GsonFactory.getDefaultInstance()
    private val HTTP_TRANSPORT = GoogleNetHttpTransport.newTrustedTransport()

    /**
     * Creates an authorized Drive API client service.
     */
    fun getDriveService(): Drive {
        // Load the service account credentials from the resources folder
        val credentialsStream = GoogleDriveService::class.java.getResourceAsStream(SERVICE_ACCOUNT_FILE)
            ?: throw FileNotFoundException("Resource not found: $SERVICE_ACCOUNT_FILE")

        val credentials = GoogleCredentials.fromStream(credentialsStream)
            .createScoped(SCOPES)

        return Drive.Builder(HTTP_TRANSPORT, JSON_FACTORY, HttpCredentialsAdapter(credentials))
            .setApplicationName(APPLICATION_NAME)
            .build()
    }
}