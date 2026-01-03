package com.aziz.mqttapidemo.messaging

import io.micronaut.mqtt.annotation.Topic
import io.micronaut.mqtt.annotation.v5.MqttPublisher

@MqttPublisher
interface MqttMessagePublisher {
    
    @Topic("{topic}")
    fun publish(topic: String, message: ByteArray)

    @Topic("{topic}")
    fun publish(topic: String, message: String)
}
