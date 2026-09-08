package com.idrsys.ailis.fosales.adapter.repository

import com.idrsys.ailis.fosales.application.dto.inner.HpLoginUserResponse
import com.idrsys.ailis.fosales.application.required.repository.HpLoginUserRepository
import com.idrsys.ailis.fosales.domain.model.HpLoginUser
import com.idrsys.ailis.fosales.generated.jooq.tables.ScsCustMst.SCS_CUST_MST
import com.idrsys.ailis.fosales.generated.jooq.tables.ScsHpLoginUser.SCS_HP_LOGIN_USER
import kotlinx.coroutines.reactive.awaitFirst
import kotlinx.coroutines.reactive.awaitFirstOrNull
import org.jooq.Condition
import org.jooq.DSLContext
import org.springframework.data.domain.Pageable
import org.springframework.data.r2dbc.repository.R2dbcRepository
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

interface HpLoginUserDataRepository : R2dbcRepository<HpLoginUser, String>

@Repository
class HpLoginUserRepositoryImpl(
    private val hpLoginUserDataRepository: HpLoginUserDataRepository,
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient,
) : HpLoginUserRepository {

    override suspend fun findById(hpLoginUserId: String): HpLoginUser? {
        return hpLoginUserDataRepository.findById(hpLoginUserId).awaitFirstOrNull()
    }

    override suspend fun findCustMstIdByCustCd(custCd: String): String? {
        val query = dslContext
            .select(SCS_CUST_MST.CUST_MST_ID)
            .from(SCS_CUST_MST)
            .where(SCS_CUST_MST.CUST_CD.eq(custCd))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.get("cust_mst_id", String::class.java) }
            .one()
            .awaitFirstOrNull()
    }

    override suspend fun save(hpLoginUser: HpLoginUser): HpLoginUser {
        return hpLoginUserDataRepository.save(hpLoginUser).awaitFirst()
    }

    override suspend fun deleteById(hpLoginUserId: String) {
        hpLoginUserDataRepository.deleteById(hpLoginUserId).awaitFirstOrNull()
    }

    private fun buildSearchCondition(custMstId: String, loginNm: String?, loginId: String?, useYn: Boolean?): Condition {
        var condition: Condition = SCS_HP_LOGIN_USER.CUST_MST_ID.eq(custMstId)
        if (!loginNm.isNullOrBlank()) condition = condition.and(SCS_HP_LOGIN_USER.LOGIN_NM.containsIgnoreCase(loginNm))
        if (!loginId.isNullOrBlank()) condition = condition.and(SCS_HP_LOGIN_USER.LOGIN_ID.containsIgnoreCase(loginId))
        if (useYn != null) condition = condition.and(SCS_HP_LOGIN_USER.USE_YN.eq(useYn))
        return condition
    }

    override suspend fun findHpLoginUsers(custMstId: String, loginNm: String?, loginId: String?, useYn: Boolean?, pageable: Pageable): List<HpLoginUserResponse> {
        val query = dslContext
            .select(
                SCS_HP_LOGIN_USER.HP_LOGIN_USER_ID,
                SCS_HP_LOGIN_USER.CUST_MST_ID,
                SCS_HP_LOGIN_USER.CUST_CD,
                SCS_HP_LOGIN_USER.HP_CUST_DIV,
                SCS_HP_LOGIN_USER.LOGIN_ID,
                SCS_HP_LOGIN_USER.LOGIN_NM,
                SCS_HP_LOGIN_USER.LOGIN_PERSON_CONTACT,
                SCS_HP_LOGIN_USER.USE_YN,
                SCS_HP_LOGIN_USER.CREATOR,
                SCS_HP_LOGIN_USER.CREATE_DTIME,
                SCS_HP_LOGIN_USER.UPDATER,
                SCS_HP_LOGIN_USER.UPDATE_DTIME,
            )
            .from(SCS_HP_LOGIN_USER)
            .where(buildSearchCondition(custMstId, loginNm, loginId, useYn))
            .orderBy(SCS_HP_LOGIN_USER.CREATE_DTIME.desc())
            .limit(pageable.pageSize)
            .offset(pageable.offset)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ ->
                HpLoginUserResponse(
                    hpLoginUserId = row.get("hp_login_user_id", String::class.java)!!,
                    custMstId = row.get("cust_mst_id", String::class.java)!!,
                    custCd = row.get("cust_cd", String::class.java)!!,
                    hpCustDiv = row.get("hp_cust_div", String::class.java),
                    loginId = row.get("login_id", String::class.java)!!,
                    loginNm = row.get("login_nm", String::class.java),
                    loginPersonContact = row.get("login_person_contact", String::class.java),
                    useYn = row.get("use_yn", Boolean::class.java) ?: true,
                    creator = row.get("creator", String::class.java)!!,
                    createDtime = row.get("create_dtime", LocalDateTime::class.java)!!,
                    updater = row.get("updater", String::class.java)!!,
                    updateDtime = row.get("update_dtime", LocalDateTime::class.java)!!,
                )
            }
            .all()
            .collectList()
            .awaitFirst()
    }

    override suspend fun countHpLoginUsers(custMstId: String, loginNm: String?, loginId: String?, useYn: Boolean?): Long {
        val query = dslContext
            .selectCount()
            .from(SCS_HP_LOGIN_USER)
            .where(buildSearchCondition(custMstId, loginNm, loginId, useYn))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.get(0, Long::class.java) ?: 0L }
            .one()
            .awaitFirst()
    }
}
