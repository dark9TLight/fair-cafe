package com.faircafe

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class FairCafeApplication

fun main(args: Array<String>) {
    runApplication<FairCafeApplication>(*args)
}
