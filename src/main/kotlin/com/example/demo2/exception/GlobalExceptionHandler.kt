package com.example.demo2.exception

import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException

// @RestControllerAdvice wyłączone z powodu konfliktu ze SpringDoc OpenAPI
// Obsługa błędów działa przez domyślny Spring MVC error handler
//@RestControllerAdvice(basePackages = ["com.example.demo2.controller"])
class GlobalExceptionHandler {

    private val logger = LoggerFactory.getLogger(javaClass)

    @ExceptionHandler(SymbolNotFoundException::class)
    fun handleSymbolNotFound(ex: SymbolNotFoundException): ResponseEntity<Map<String, Any>> {
        logger.warn("Symbol not found: ${ex.message}")
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
            mapOf(
                "error" to "Symbol not found",
                "message" to ex.message!!,
                "status" to 404
            )
        )
    }

    @ExceptionHandler(RateLimitExceededException::class)
    fun handleRateLimitExceeded(ex: RateLimitExceededException): ResponseEntity<Map<String, Any>> {
        logger.warn("Rate limit exceeded: ${ex.message}")
        return ResponseEntity.status(429).body(
            mapOf(
                "error" to "Rate limit exceeded",
                "message" to ex.message!!,
                "retryAfter" to ex.retryAfterSeconds,
                "status" to 429
            )
        )
    }

    @ExceptionHandler(TaskNotFoundException::class)
    fun handleTaskNotFound(ex: TaskNotFoundException): ResponseEntity<Map<String, Any>> {
        logger.warn("Task not found: ${ex.message}")
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
            mapOf(
                "error" to "Task not found",
                "message" to ex.message!!,
                "status" to 404
            )
        )
    }

    @ExceptionHandler(InvalidSymbolException::class)
    fun handleInvalidSymbol(ex: InvalidSymbolException): ResponseEntity<Map<String, Any>> {
        logger.warn("Invalid symbol: ${ex.message}")
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
            mapOf(
                "error" to "Invalid symbol format",
                "message" to ex.message!!,
                "status" to 400
            )
        )
    }

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidationErrors(ex: MethodArgumentNotValidException): ResponseEntity<Map<String, Any>> {
        val errors = ex.bindingResult.fieldErrors.associate {
            it.field to (it.defaultMessage ?: "Invalid value")
        }
        logger.warn("Validation errors: $errors")
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
            mapOf(
                "error" to "Validation failed",
                "fields" to errors,
                "status" to 400
            )
        )
    }

    // Constraint Violation Handler - wyłączony z powodu braku zależności javax.validation
    // @ExceptionHandler(ConstraintViolationException::class)
    // fun handleConstraintViolation(ex: ConstraintViolationException): ResponseEntity<Map<String, Any>> {
    //     val errors = ex.constraintViolations.associate {
    //         it.propertyPath.toString() to it.message
    //     }
    //     logger.warn("Constraint violations: $errors")
    //     return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
    //         mapOf(
    //             "error" to "Validation failed",
    //             "violations" to errors,
    //             "status" to 400
    //         )
    //     )
    // }

    @ExceptionHandler(IllegalArgumentException::class)
    fun handleIllegalArgument(ex: IllegalArgumentException): ResponseEntity<Map<String, Any>> {
        logger.warn("Illegal argument: ${ex.message}")
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
            mapOf(
                "error" to "Invalid argument",
                "message" to (ex.message ?: "Bad request"),
                "status" to 400
            )
        )
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException::class)
    fun handleTypeMismatch(ex: MethodArgumentTypeMismatchException): ResponseEntity<Map<String, Any>> {
        logger.warn("Type mismatch: ${ex.message}")
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
            mapOf(
                "error" to "Invalid parameter type",
                "parameter" to ex.name,
                "message" to "Expected type: ${ex.requiredType?.simpleName}",
                "status" to 400
            )
        )
    }

    @ExceptionHandler(Exception::class)
    fun handleGeneralException(ex: Exception): ResponseEntity<Map<String, Any>> {
        logger.error("Unexpected error", ex)
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
            mapOf(
                "error" to "Internal server error",
                "message" to "An unexpected error occurred. Please try again later.",
                "status" to 500
            )
        )
    }
}

