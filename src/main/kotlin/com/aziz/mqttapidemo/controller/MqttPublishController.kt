package com.aziz.mqttapidemo.controller

import com.aziz.mqttapidemo.data.PublishRequest
import com.aziz.mqttapidemo.data.PublishResponse
import com.aziz.mqttapidemo.service.MqttPublishService
import io.micronaut.http.HttpResponse
import io.micronaut.http.MediaType
import io.micronaut.http.annotation.*
import jakarta.validation.Valid
import org.slf4j.LoggerFactory

@Controller("/mqtt")
class MqttPublishController(private val mqttPublishService: MqttPublishService) {
    
    private val logger = LoggerFactory.getLogger(MqttPublishController::class.java)
    
    /**
     * Publishes a message to the specified MQTT topic.
     * Requires valid API key in X-API-Key header.
     *
     * @param request The publish request containing topic and message
     * @return HttpResponse with publish result
     */
    @Post("/publish")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    fun publish(@Valid @Body request: PublishRequest): HttpResponse<PublishResponse> {
        return try {
            val success = mqttPublishService.publishMessage(request.topic, request.message)
            if (success) {
                HttpResponse.ok(PublishResponse(
                    success = true,
                    topic = request.topic,
                    message = request.message
                ))
            } else {
                HttpResponse.serverError(PublishResponse(
                    success = false,
                    topic = request.topic,
                    message = request.message,
                    error = "Failed to publish message to MQTT broker"
                ))
            }
        } catch (e: Exception) {
            logger.error("Error publishing message", e)
            HttpResponse.serverError(PublishResponse(
                success = false,
                topic = request.topic,
                message = request.message,
                error = e.message ?: "Unknown error occurred"
            ))
        }
    }
    
    @Get("/health")
    @Produces(MediaType.TEXT_PLAIN)
    fun health(): String {
        return "MQTT Controller is running"
    }
}
