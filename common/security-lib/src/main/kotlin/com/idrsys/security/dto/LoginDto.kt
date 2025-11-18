package com.idrsys.security.dto

import com.fasterxml.jackson.annotation.JsonProperty
import com.idrsys.security.domain.LinkSectCd
import java.time.LocalDate
import java.time.format.DateTimeFormatter

interface SnsUserInfo {
    val ci: String
    val tokenId: String
    val lnkSectCd: String
    val email: String
    val userName: String
    val humanName: String
    val phoneNumber: String
    val birthDate: LocalDate?
    val gender: String
}


data class EmailLoginReq(
    val userId: String?,
    val passwd: String?,
    val companyId: Long? = null,    // FO 용 - 로그인하려는 소속 고객사 ID
    val mdexInstMstrId: Long? = null,
    var ipAddress: String = ""
) {
    override fun toString(): String = "userId: $userId, ipAddress: $ipAddress"
}

data class KakaoLoginReq(
    val code: String,
    val companyId: Long? = null,    // FO 용 - 로그인하려는 소속 고객사 ID
    val mdexInstMstrId: Long? = null,
    var ipAddress: String = ""
)

data class NaverLoginReq(
    val code: String,
    val state: String,
    val companyId: Long? = null,    // FO 용 - 로그인하려는 소속 고객사 ID
    val mdexInstMstrId: Long? = null,
    var ipAddress: String = ""
)

data class KakaoUserInfo(
    val id: Long,

    @JsonProperty("kakao_account")
    val kakaoAccount: KakaoAccountV2? = null
) : SnsUserInfo {
    override val ci: String = kakaoAccount?.ci ?: ""
    override val tokenId: String = id.toString()
    override val lnkSectCd: String = LinkSectCd.KAKAO.toString()
    override val email: String = kakaoAccount?.email ?: ""
    override val userName: String = id.toString()
    override val humanName: String = kakaoAccount?.name ?: ""
    override val phoneNumber: String = kakaoAccount?.phoneNumber ?: ""
    override val birthDate: LocalDate? = if (kakaoAccount?.birthyear != null && kakaoAccount?.birthday != null) {
        LocalDate.parse(
            (kakaoAccount.birthyear + kakaoAccount.birthday).replace("-", ""),
            DateTimeFormatter.ofPattern("yyyyMMdd")
        )
    } else null
    override val gender: String = kakaoAccount?.gender ?: ""
}

// https://developers.kakao.com/docs/latest/ko/kakaologin/rest-api#kakaoaccount
data class KakaoAccountV2(
    @JsonProperty("has_email")
    val hasEmail: Boolean? = null,
    @JsonProperty("email_needs_agreement")
    val emailNeedsAgreement: Boolean? = null,
    @JsonProperty("is_email_valid")
    val isEmailValid: Boolean? = null,
    @JsonProperty("is_email_verified")
    val isEmailVerified: Boolean? = null,
    @JsonProperty("email")
    val email: String? = null,

    @JsonProperty("has_age_range")
    val hasAgeRange: Boolean? = null,
    @JsonProperty("age_range_needs_agreement")
    val ageRangeNeedsAgreement: Boolean? = null,
    @JsonProperty("age_range")
    val ageRange: String? = null,

    @JsonProperty("has_birthday")
    val hasBirthday: Boolean? = null,
    @JsonProperty("birthday_needs_agreement")
    val birthdayNeedsAgreement: Boolean? = null,
    @JsonProperty("birthday")
    val birthday: String? = null,

    @JsonProperty("has_birthyear")
    val hasBirthyear: Boolean? = null,
    @JsonProperty("birthyear_needs_agreement")
    val birthyearNeedsAgreement: Boolean? = null,
    @JsonProperty("birthyear")
    val birthyear: String? = null,

    @JsonProperty("has_gender")
    val hasGender: Boolean? = null,
    @JsonProperty("gender_needs_agreement")
    val genderNeedsAgreement: Boolean? = null,
    @JsonProperty("gender")
    val gender: String? = null,

    @JsonProperty("has_phone_number")
    val hasPhoneNumber: Boolean? = null,
    @JsonProperty("phone_number_needs_agreement")
    val phoneNumberNeedsAgreement: Boolean? = null,
    @JsonProperty("phone_number")
    val phoneNumber: String? = null,

    @JsonProperty("has_ci")
    val hasCi: Boolean? = null,
    @JsonProperty("ci_needs_agreement")
    val ciNeedsAgreement: Boolean? = null,
    @JsonProperty("ci")
    val ci: String? = null,

    @JsonProperty("has_name")
    val hasName: Boolean? = null,
    @JsonProperty("name_needs_agreement")
    val nameNeedsAgreement: Boolean? = null,
    @JsonProperty("name")
    val name: String? = null,
)

data class NaverUserInfo(
    val resultcode: Long,
    @JsonProperty("response")
    val naverAccount: NaverAccountV1
) : SnsUserInfo {
    override val ci: String = naverAccount.ci ?: ""
    override val tokenId: String = naverAccount.id
    override val lnkSectCd: String = LinkSectCd.NAVER.toString()
    override val email: String = naverAccount.email ?: ""
    override val userName: String = naverAccount.id
    override val humanName: String = naverAccount.name
    override val phoneNumber: String = naverAccount.mobile ?: ""
    override val birthDate: LocalDate? = LocalDate.parse(
        (naverAccount.birthyear + naverAccount.birthday).replace("-", ""),
        DateTimeFormatter.ofPattern("yyyyMMdd")
    ) ?: null
    override val gender: String = naverAccount.gender ?: ""
}

// https://developers.naver.com/docs/login/profile/profile.md
data class NaverAccountV1(
    val id: String,
    val nickname: String,
    val name: String,
    val email: String,

    val gender: String? = null,
    val age: String? = null,
    val birthyear: String? = null,
    val birthday: String? = null,

    @JsonProperty("profile_image")
    val profileImage: String? = null,

    val mobile: String? = null,

    val ci: String? = null,
)

data class GoogleUserInfo(
    val id: String,
    val email: String,
    @JsonProperty("verified_email")
    val verifiedEmail: Boolean,
    val picture: String?,
    val name: String?,
)

