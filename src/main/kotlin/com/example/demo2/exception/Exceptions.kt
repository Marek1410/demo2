package com.example.demo2.exception

class SymbolNotFoundException(symbol: String) :
    RuntimeException("Symbol not found: $symbol")

class RateLimitExceededException(val retryAfterSeconds: Long) :
    RuntimeException("Rate limit exceeded. Retry after $retryAfterSeconds seconds")

class TaskNotFoundException(taskId: String) :
    RuntimeException("Task not found: $taskId")

class InvalidSymbolException(symbol: String) :
    RuntimeException("Invalid symbol format: $symbol")

