package com.idrsys.ailis.cdcsync

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class MssqlCdcSyncServiceApplication

fun main(args: Array<String>) {
    runApplication<MssqlCdcSyncServiceApplication>(*args)
}
