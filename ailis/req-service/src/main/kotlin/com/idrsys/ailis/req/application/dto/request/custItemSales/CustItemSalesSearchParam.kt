package com.idrsys.ailis.req.application.dto.request.custItemSales

data class FilterCondition(
    val field: String,
    val operator: String,  // EQ, NEQ, CONTAINS, GTE, LTE, GT, LT
    val value: String,
)

data class CustItemSalesSearchParam(
    val filters: List<FilterCondition> = emptyList(),
)
