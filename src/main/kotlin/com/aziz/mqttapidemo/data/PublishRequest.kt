package com.aziz.mqttapidemo.data

import io.micronaut.json.tree.JsonNode
import io.micronaut.serde.annotation.Serdeable
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size

@Serdeable
data class PublishRequest(
    @field:NotBlank(message = "Topic cannot be blank")
    @field:Size(min = 1, max = 255, message = "Topic must be between 1 and 255 characters")
    val topic: String,

    @field:NotNull(message = "Message cannot be null")
    val message: JsonNode
)
