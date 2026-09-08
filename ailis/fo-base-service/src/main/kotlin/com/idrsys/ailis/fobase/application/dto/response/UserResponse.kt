package com.idrsys.ailis.fobase.application.dto.response

import com.idrsys.ailis.fobase.domain.enums.UserStatEnum
import org.springframework.data.domain.Page
import java.time.LocalDate
import java.time.LocalDateTime

data class UserResponse(
    val userId: String,
    val userNm: String,
    val deptCd: String?,
    val dept: DepartmentDetailResponse?,
    val empNo: String?,
    val langTypeCd: String?,
    val natnCd: String?,
    val userEngNm: String?,
    val ofpoCd: String?,
    val jbpoCd: String?,
    val emailAddr: String?,
    val bzMoblPhno: String?,
    val moblPhno: String?,
    val offcTelNo: String?,
    val emplDivCd: String,
    val userStat: String,
    val lastLoginDtime: LocalDateTime?,
    val ecnyDt: LocalDate,
    val lcnyDt: LocalDate?,
    val basicRoleCd: String,
    val addRoleLst: String?,
    val remark: String?,
    val loginPossYn: Boolean,
    val useYn: Boolean,
)

data class UserListResponse(
    val users: List<UserResponse>,
    val totalElements: Long,
    val totalPages: Int,
    val number: Int,
    val size: Int,
    val hasNext: Boolean,
    val hasPrevious: Boolean
) {
    companion object {
        fun from(page: Page<UserResponse>): UserListResponse {
            return UserListResponse(
                users = page.content,
                totalElements = page.totalElements,
                totalPages = page.totalPages,
                number = page.number,
                size = page.size,
                hasNext = page.hasNext(),
                hasPrevious = page.hasPrevious()
            )
        }
    }
}

data class UserDetailsResponse(
    val adminId: String,
    val email: String?,
    val passwd: String,
    val userStat: UserStatEnum,
    val loginFailNum: Int,
    val loginPossYn: Boolean,
    val roleCodes: List<String> = emptyList(),
    val authorities: List<String>,
    val enabled: Boolean
)

data class AdminInfoResponse(
    val adminId: String,
    val email: String?,
    val adminName: String,
    val deptCd: String?,
    val deptNm: String?,
    val roleCodes: List<String> = emptyList()
)

data class UserAutoCompleteResponse(
    val userId: String,   // NOT NULL (PK)
    val userNm: String    // NOT NULL
)
