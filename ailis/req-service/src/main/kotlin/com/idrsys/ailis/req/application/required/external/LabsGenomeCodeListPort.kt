package com.idrsys.ailis.req.application.required.external

data class LabsCodeListItem(
    val itemcd: String,
    val itemname: String,
    val cstcd: String,
    val typecode: String,
    val typename: String
)

interface LabsGenomeCodeListPort {
    suspend fun fetchCodeList(): List<LabsCodeListItem>
}
