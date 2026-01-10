package com.aziz.mqttapidemo

import com.aziz.mqttapidemo.data.PublishResponse
import com.aziz.mqttapidemo.messaging.MqttMessagePublisher
import io.micronaut.http.HttpRequest
import io.micronaut.http.HttpStatus
import io.micronaut.http.MediaType
import io.micronaut.http.client.HttpClient
import io.micronaut.http.client.annotation.Client
import io.micronaut.http.client.exceptions.HttpClientResponseException
import io.micronaut.json.tree.JsonNode
import io.micronaut.test.annotation.MockBean
import io.micronaut.test.extensions.junit5.annotation.MicronautTest
import jakarta.inject.Inject
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

@MicronautTest
class PublishControllerTest {

    @Inject
    @field:Client("/")
    lateinit var client: HttpClient

    @MockBean(MqttMessagePublisher::class)
    fun mockPublisher(): MqttMessagePublisher = object : MqttMessagePublisher {
        override fun publish(topic: String, message: ByteArray) { /* no-op for tests */ }
        override fun publish(topic: String, message: String) { /* no-op for tests */ }
    }

    @Test
    fun publishesStructuredJsonMessage() {
        val payload = mapOf(
            "topic" to "cafe/otaku",
            "message" to listOf(
                mapOf("drink" to "cappuchibro", "drink_qty" to 3, "food" to "pizza", "food_qty" to 4),
                mapOf("drink" to "cuing", "drink_qty" to 3, "food" to "gemet", "food_qty" to 4)
            )
        )
        val request = HttpRequest.POST("/mqtt/publish", payload)
            .contentType(MediaType.APPLICATION_JSON_TYPE)
            .header("X-API-Key", "your-secure-api-key-here")
        val response = client.toBlocking().exchange(request, PublishResponse::class.java)

        assertEquals(HttpStatus.OK, response.status)
        val body = response.body.get()
        assertTrue(body.success)
        assertEquals("cafe/otaku", body.topic)
        val msg: JsonNode = body.message
        assertTrue(msg.isArray)
        assertEquals("cappuchibro", msg.get(0).get("drink").stringValue)
        assertEquals(3L, msg.get(0).get("drink_qty").longValue)
    }

    @Test
    fun rejectsRequestWithoutApiKey() {
        val payload = mapOf(
            "topic" to "test/topic",
            "message" to "test message"
        )
        val request = HttpRequest.POST("/mqtt/publish", payload)
            .contentType(MediaType.APPLICATION_JSON_TYPE)
        
        val exception = assertThrows(HttpClientResponseException::class.java) {
            client.toBlocking().exchange(request, String::class.java)
        }
        
        assertEquals(HttpStatus.UNAUTHORIZED, exception.status)
        val responseBody = exception.response.getBody(String::class.java).orElse("")
        assertTrue(responseBody.contains("Invalid or missing API key"), "Response body: $responseBody")
    }

    @Test
    fun rejectsRequestWithInvalidApiKey() {
        val payload = mapOf(
            "topic" to "test/topic",
            "message" to "test message"
        )
        val request = HttpRequest.POST("/mqtt/publish", payload)
            .contentType(MediaType.APPLICATION_JSON_TYPE)
            .header("X-API-Key", "invalid-api-key")
        
        val exception = assertThrows(HttpClientResponseException::class.java) {
            client.toBlocking().exchange(request, String::class.java)
        }
        
        assertEquals(HttpStatus.UNAUTHORIZED, exception.status)
        val responseBody = exception.response.getBody(String::class.java).orElse("")
        assertTrue(responseBody.contains("Invalid or missing API key"), "Response body: $responseBody")
    }

    @Test
    fun acceptsRequestWithValidApiKey() {
        val payload = mapOf(
            "topic" to "secure/topic",
            "message" to "secure message"
        )
        val request = HttpRequest.POST("/mqtt/publish", payload)
            .contentType(MediaType.APPLICATION_JSON_TYPE)
            .header("X-API-Key", "your-secure-api-key-here")
        
        val response = client.toBlocking().exchange(request, PublishResponse::class.java)
        
        assertEquals(HttpStatus.OK, response.status)
        assertTrue(response.body.get().success)
        assertEquals("secure/topic", response.body.get().topic)
    }

    @Test
    fun rejectsRequestWithWrongCaseApiKey() {
        val payload = mapOf(
            "topic" to "test/topic",
            "message" to "test message"
        )
        val request = HttpRequest.POST("/mqtt/publish", payload)
            .contentType(MediaType.APPLICATION_JSON_TYPE)
            .header("X-API-Key", "YOUR-SECURE-API-KEY-HERE")
        
        val exception = assertThrows(HttpClientResponseException::class.java) {
            client.toBlocking().exchange(request, PublishResponse::class.java)
        }
        
        assertEquals(HttpStatus.UNAUTHORIZED, exception.status)
    }

    @Test
    fun healthEndpointIsNotProtected() {
        val request: HttpRequest<String> = HttpRequest.GET("/mqtt/health")
        val response = client.toBlocking().exchange(request, String::class.java)
        
        assertEquals(HttpStatus.OK, response.status)
        assertEquals("MQTT Controller is running", response.body.get())
    }
}
