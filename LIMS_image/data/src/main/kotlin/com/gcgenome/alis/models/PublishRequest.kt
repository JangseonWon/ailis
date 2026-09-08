package com.gcgenome.alis.models

import java.time.LocalDate

data class PublishRequest(
    val requestDate : LocalDate,
    val requestNo : Long,
    val service : String
)