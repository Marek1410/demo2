package com.example.demo2.service

import com.example.demo2.exception.InvalidSymbolException
import org.springframework.stereotype.Service

@Service
class SymbolValidatorService {

    // Akceptuje: litery A-Z, cyfry 0-9, kropki, myślniki, ^, = (dla futures i indeksów)
    // Przykłady: SPY, GOLD-EUR.PA, GC=F, ^GSPC, V80A.AS
    private val symbolPattern = Regex("^[A-Z0-9.^=\\-]{1,20}$")

    fun validate(symbol: String) {
        if (!symbolPattern.matches(symbol)) {
            throw InvalidSymbolException(symbol)
        }
    }
}

