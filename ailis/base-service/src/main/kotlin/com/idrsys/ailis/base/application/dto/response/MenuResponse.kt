package com.idrsys.ailis.base.application.dto.response

import java.time.LocalDateTime

data class MenuListResponse(
    val menuId: Long,
    val menuNm: String,
    val siteCd: String?,
    val upMenuId: Long?,
    val menuDesc: String?,
    val depth: Int,
    val sortOrder: Int,
    val menuType: String,
    val menuIcon: String?,
    val resourceId: Long?,
    val useYn: Boolean
)

data class MenuDetailResponse(
    val menuId: Long,
    val menuNm: String,
    val siteCd: String?,
    val upMenuId: Long?,
    val menuDesc: String?,
    val depth: Int,
    val sortOrder: Int,
    val menuType: String,
    val menuIcon: String?,
    val resourceId: Long?,
    val resourcePath: String?,
    val authCd: String?,
    val useYn: Boolean,
    val creator: String,
    val createDtime: LocalDateTime,
    val updater: String,
    val updateDtime: LocalDateTime
)

data class MenuTreeResponse(
    val menuId: Long,
    val menuNm: String,
    val siteCd: String?,
    val upMenuId: Long?,
    val menuDesc: String?,
    val depth: Int,
    val sortOrder: Int,
    val menuType: String,
    val menuIcon: String?,
    val resourceId: Long?,
    val resourcePath: String?,
    val authCd: String?,
    val useYn: Boolean,
    val children: List<MenuTreeResponse> = emptyList()
)
