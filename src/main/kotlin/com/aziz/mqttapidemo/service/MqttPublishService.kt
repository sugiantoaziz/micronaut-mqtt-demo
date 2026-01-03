package com.aziz.mqttapidemo.service

import com.aziz.mqttapidemo.messaging.MqttMessagePublisher
import io.micronaut.json.tree.JsonNode
import io.micronaut.serde.ObjectMapper
import jakarta.inject.Singleton
import org.slf4j.LoggerFactory

@Singleton
class MqttPublishService(
    private val mqttMessagePublisher: MqttMessagePublisher,
    private val objectMapper: ObjectMapper
) {

    private val logger = LoggerFactory.getLogger(MqttPublishService::class.java)

    // Publish arbitrary JSON by serializing to bytes
    fun publishMessage(topic: String, message: JsonNode): Boolean {
        return try {
            val bytes = objectMapper.writeValueAsBytes(message)
            mqttMessagePublisher.publish(topic, bytes)
            logger.info("Message published to topic: $topic")
            true
        } catch (e: Exception) {
            logger.error("Failed to publish JSON message to topic: $topic", e)
            false
        }
    }

    fun publishMessage(topic: String, message: ByteArray): Boolean {
        return try {
            mqttMessagePublisher.publish(topic, message)
            logger.info("Message published to topic: $topic")
            true
        } catch (e: Exception) {
            logger.error("Failed to publish message to topic: $topic", e)
            false
        }
    }

    // Overload: publish already-serialized bytes
}
