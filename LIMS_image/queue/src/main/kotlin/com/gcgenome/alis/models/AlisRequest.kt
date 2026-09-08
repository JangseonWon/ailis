package com.gcgenome.alis.models

import com.fasterxml.jackson.annotation.JsonIgnore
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
{
    @JsonIgnore
    lateinit var bundle : RequestBundle
    @JsonIgnore
    var data: ByteArray? = null
}
