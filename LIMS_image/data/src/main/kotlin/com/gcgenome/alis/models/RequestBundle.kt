package com.gcgenome.alis.models

import java.util.*

class RequestBundle(
    val identifier : UUID,
    val requests : List<AlisRequest>,
    val publishBy : String,
    val publishModule : String,
    val publishRequest: PublishRequest,
    val machineId : String = "LIMS"
)