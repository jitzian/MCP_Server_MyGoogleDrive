plugins {
    kotlin("jvm") version "2.2.0"
    kotlin("plugin.serialization") version "2.2.0" // Updated to match Kotlin version
    application
}

group = "org.jona.com"
version = "1.0-SNAPSHOT"

// Configure Java toolchain to use Java 21 (required by MCP SDK)
java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

kotlin {
    jvmToolchain(21)
}

repositories {
    mavenCentral()
    // Add JetBrains Space repository for MCP SDK
    maven(url = "https://maven.pkg.jetbrains.space/public/p/kotlin-mcp-sdk/sdk")
}

val ktorVersion = "2.3.10"
val mcpVersion = "0.1.0" // Correct version for JetBrains MCP SDK
val googleApiVersion = "2.4.0"
val googleDriveVersion = "v3-rev20220815-2.0.0"


dependencies {
    testImplementation(kotlin("test"))

    // Ktor Server
    implementation("io.ktor:ktor-server-core-jvm:$ktorVersion")
    implementation("io.ktor:ktor-server-cio-jvm:$ktorVersion")

    // Ktor Content Negotiation (for the MCP SDK)
    implementation("io.ktor:ktor-server-content-negotiation-jvm:$ktorVersion")
    implementation("io.ktor:ktor-serialization-kotlinx-json-jvm:$ktorVersion")

    // MCP SDK (JetBrains version)
    implementation("org.jetbrains.kotlinx:kotlinx-mcp-sdk:$mcpVersion")

    // Google Drive API
    implementation("com.google.api-client:google-api-client:$googleApiVersion")
    implementation("com.google.apis:google-api-services-drive:$googleDriveVersion")
    implementation("com.google.auth:google-auth-library-oauth2-http:1.22.0")

    // Logging
    implementation("ch.qos.logback:logback-classic:1.4.14")
}

application {
    mainClass.set("org.jona.com.MainKt")
}