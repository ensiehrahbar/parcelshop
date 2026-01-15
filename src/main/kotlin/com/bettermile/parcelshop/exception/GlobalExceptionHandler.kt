package com.bettermile.parcelshop.exception

import com.bettermile.parcelshop.util.ApplicationLogger
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MissingServletRequestParameterException
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import java.time.Instant

@ControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(InvalidDateFormatException::class)
    fun handleInvalidDateFormatException(
        ex: InvalidDateFormatException
    ): ResponseEntity<ErrorResponse> {
        ApplicationLogger.warn(
            "Invalid date format provided",
            mapOf("error" to (ex.message ?: "Unknown error")),
            ex
        )

        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(
                ErrorResponse(
                    status = HttpStatus.BAD_REQUEST.value(),
                    error = "Bad Request",
                    message = ex.message ?: "Invalid date format",
                    timestamp = Instant.now().toString()
                )
            )
    }

    @ExceptionHandler(MissingServletRequestParameterException::class)
    fun handleMissingParameterException(
        ex: MissingServletRequestParameterException
    ): ResponseEntity<ErrorResponse> {
        ApplicationLogger.warn(
            "Missing required parameter",
            mapOf("parameter" to ex.parameterName),
            ex
        )

        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(
                ErrorResponse(
                    status = HttpStatus.BAD_REQUEST.value(),
                    error = "Bad Request",
                    message = "Required parameter '${ex.parameterName}' is missing",
                    timestamp = Instant.now().toString()
                )
            )
    }

    @ExceptionHandler(Exception::class)
    fun handleGenericException(
        ex: Exception
    ): ResponseEntity<ErrorResponse> {
        ApplicationLogger.error(
            "Unexpected error occurred",
            mapOf("error" to (ex.message ?: "Unknown error")),
            ex
        )

        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(
                ErrorResponse(
                    status = HttpStatus.INTERNAL_SERVER_ERROR.value(),
                    error = "Internal Server Error",
                    message = "An unexpected error occurred",
                    timestamp = Instant.now().toString()
                )
            )
    }
}

data class ErrorResponse(
    val status: Int,
    val error: String,
    val message: String,
    val timestamp: String
)
