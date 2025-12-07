package com.github.redxiiikk.opentelemetry.app.app

import org.slf4j.LoggerFactory
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@SpringBootApplication
class AppApplication

fun main(args: Array<String>) {
    runApplication<AppApplication>(*args)
}


@RestController
class HelloController {

    companion object {
        private val LOGGER = LoggerFactory.getLogger(HelloController::class.java)
    }

    @GetMapping("/hello")
    fun hello(): String {

        LOGGER.info("Received request for /hello endpoint")
        LOGGER.info("password=123456")
        LOGGER.info("apiKey=this-is-a-api-key")
        LOGGER.info("creditCardNumber=1234567890123456")
        LOGGER.info("Email: test@test.com")

        return "Hello, OpenTelemetry!"
    }
}
