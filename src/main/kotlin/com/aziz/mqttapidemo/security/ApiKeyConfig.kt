package com.aziz.mqttapidemo.security

import io.micronaut.context.annotation.ConfigurationProperties

@ConfigurationProperties("api.security")
class ApiKeyConfig {
    var apiKey: String = "default-api-key-change-in-production"
    var enabled: Boolean = true
    var headerName: String = "X-API-Key"
}
