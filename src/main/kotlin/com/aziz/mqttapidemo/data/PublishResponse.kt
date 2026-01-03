package com.aziz.mqttapidemo.data

import io.micronaut.json.tree.JsonNode
import io.micronaut.serde.annotation.Serdeable

@Serdeable
data class PublishResponse(
    val success: Boolean,
    val topic: String,
    val message: JsonNode,
    val error: String? = null
)
