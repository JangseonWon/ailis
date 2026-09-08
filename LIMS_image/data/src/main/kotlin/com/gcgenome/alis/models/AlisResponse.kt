package com.gcgenome.alis.models

import java.util.*

data class AlisResponse(
    val identifier : UUID,
    val operations : Set<Operation>,
    val publishBy : String,
    val publishModule : String,
    val outcome : String,
    val details : String? = null,
    val publishRequest: PublishRequest
)