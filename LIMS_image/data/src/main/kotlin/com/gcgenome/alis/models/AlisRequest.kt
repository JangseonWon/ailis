package com.gcgenome.alis.models

import java.io.Serializable

data class AlisRequest(
    val fileId : String? = null,
    var payload: String? = null,
    val operation : Operation,
    val results: List<AlisResult>? = null,
    val variantResults: List<AlisVariantResult>? = null,
    var text: String? = null,
    var textShort: String? = null
) : Serializable
