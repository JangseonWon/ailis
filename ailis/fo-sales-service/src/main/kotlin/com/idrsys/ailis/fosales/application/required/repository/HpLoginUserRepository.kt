package com.idrsys.ailis.fosales.application.required.repository

import com.idrsys.ailis.fosales.application.dto.inner.HpLoginUserResponse
import com.idrsys.ailis.fosales.domain.model.HpLoginUser
import org.springframework.data.domain.Pageable

interface HpLoginUserRepository {
    suspend fun findById(hpLoginUserId: String): HpLoginUser?
    suspend fun findCustMstIdByCustCd(custCd: String): String?
    suspend fun save(hpLoginUser: HpLoginUser): HpLoginUser
    suspend fun deleteById(hpLoginUserId: String)
    suspend fun findHpLoginUsers(custMstId: String, loginNm: String?, loginId: String?, useYn: Boolean?, pageable: Pageable): List<HpLoginUserResponse>
    suspend fun countHpLoginUsers(custMstId: String, loginNm: String?, loginId: String?, useYn: Boolean?): Long
}
