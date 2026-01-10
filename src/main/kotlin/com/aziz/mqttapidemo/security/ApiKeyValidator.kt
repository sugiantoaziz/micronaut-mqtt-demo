package com.aziz.mqttapidemo.security

import io.micronaut.http.HttpRequest
import io.micronaut.http.HttpResponse
import io.micronaut.http.HttpStatus
import io.micronaut.http.MutableHttpResponse
import io.micronaut.http.annotation.Filter
import io.micronaut.http.filter.HttpServerFilter
import io.micronaut.http.filter.ServerFilterChain
import org.reactivestreams.Publisher
import org.slf4j.LoggerFactory
import io.micronaut.core.async.publisher.Publishers

@Filter(patterns = ["/mqtt/publish"])
class ApiKeyValidator(private val apiKeyConfig: ApiKeyConfig) : HttpServerFilter {
    
    private val logger = LoggerFactory.getLogger(ApiKeyValidator::class.java)
    
    override fun doFilter(request: HttpRequest<*>, chain: ServerFilterChain): Publisher<MutableHttpResponse<*>> {
        if (!apiKeyConfig.enabled) {
            return chain.proceed(request)
        }
        
        val apiKey = request.headers.get(apiKeyConfig.headerName)
        
        return if (apiKey != null && apiKey == apiKeyConfig.apiKey) {
            logger.debug("Valid API key provided")
            chain.proceed(request)
        } else {
            logger.warn("Invalid or missing API key in request")
            Publishers.just(
                HttpResponse.status<String>(HttpStatus.UNAUTHORIZED)
                    .body("Invalid or missing API key. Please provide a valid API key in the '${apiKeyConfig.headerName}' header.") as MutableHttpResponse<*>
            )
        }
    }
}
