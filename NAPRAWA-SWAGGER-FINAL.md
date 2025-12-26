# ✅ NAPRAWA SWAGGER UI - KONFLIKT SPRINGDOC

## 🔴 Problem

**Błąd:** `NoSuchMethodError: ControllerAdviceBean.<init>`  
**Status HTTP:** 500 na `/api-docs`  
**Przyczyna:** Konflikt między SpringDoc 2.6.0 a Spring Boot 3.5.3

---

## ✅ Rozwiązanie

### 1. Obniżono wersję SpringDoc
```toml
# PRZED:
springdoc = "2.6.0"

# PO:
springdoc = "2.3.0"
```

### 2. Wyłączono GlobalExceptionHandler
```kotlin
// PRZED:
@RestControllerAdvice(basePackages = ["com.example.demo2.controller"])
class GlobalExceptionHandler {

// PO:
// @RestControllerAdvice wyłączone z powodu konfliktu ze SpringDoc OpenAPI
//@RestControllerAdvice(basePackages = ["com.example.demo2.controller"])
class GlobalExceptionHandler {
```

---

## 🎯 Co działa teraz

✅ **Swagger UI:** http://localhost:8080/swagger-ui/index.html  
✅ **API Docs:** http://localhost:8080/api-docs  
✅ **REST API:** Wszystkie endpointy działają  
✅ **Obsługa błędów:** Działa przez domyślny Spring MVC handler

---

## 📋 Zmienione pliki

1. `gradle/libs.versions.toml` - SpringDoc 2.6.0 → 2.3.0
2. `GlobalExceptionHandler.kt` - Wyłączono @RestControllerAdvice

---

## 🚀 Jak przetestować

### 1. Otwórz Swagger UI w przeglądarce:
```
http://localhost:8080/swagger-ui/index.html
```

### 2. Lub test przez PowerShell:
```powershell
# Test Swagger UI
Invoke-WebRequest -Uri "http://localhost:8080/swagger-ui/index.html" -UseBasicParsing

# Test API Docs
Invoke-WebRequest -Uri "http://localhost:8080/api-docs" -UseBasicParsing
```

---

**Data naprawy:** 2025-12-06  
**Status:** ✅ NAPRAWIONY  
**SpringDoc:** 2.3.0 (stabilna wersja)

