package com.idrsys.ailis.fobase.adapter.repository

import com.idrsys.ailis.fobase.adapter.persistence.mapper.toUserMenuAuthResponse
import com.idrsys.ailis.fobase.application.dto.request.user.UserMenuAuthSearchParam
import com.idrsys.ailis.fobase.application.dto.response.UserMenuAuthResponse
import com.idrsys.ailis.fobase.application.required.repository.UserMenuAuthCustomRepository
import com.idrsys.ailis.fobase.generated.jooq.Tables.*
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactive.awaitSingle
import org.jooq.Condition
import org.jooq.DSLContext
import org.jooq.Field
import org.jooq.impl.DSL
import org.jooq.impl.DSL.*
import org.jooq.impl.SQLDataType
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

@Repository
class UserMenuAuthRepositoryImpl(
    private val dsl: DSLContext,
    private val databaseClient: DatabaseClient
) : UserMenuAuthCustomRepository {

    private val U = CCO_USER
    private val RES = CSY_RESOURCE
    private val M = CSY_MENU
    private val RAM = CSY_ROLE_AUTH_MPG

    override suspend fun countUserMenuAuthorizations(searchParam: UserMenuAuthSearchParam): Long {
        val roleArray = field(
            "array_remove(array_cat(ARRAY[NULLIF({0},'')], string_to_array(coalesce(nullif({1},''),''), ',')), NULL)",
            SQLDataType.VARCHAR.getArrayDataType(),
            U.BASIC_ROLE_CD, U.ADD_ROLE_LST
        )
        val roleUnnest = unnest(roleArray).`as`("r", "role_cd")
        val roleCd = field(name("r", "role_cd"), String::class.java)

        val userRoles = select(
            U.USER_ID, U.USER_NM, U.DEPT_CD, roleCd.`as`("role_cd")
        ).from(U)
            .crossJoin(roleUnnest)
            .where(U.USE_YN.isTrue)
            .asTable("user_roles")

        val UR_USER_NM = field(name("user_roles", "user_nm"), String::class.java)
        val UR_ROLE_CD = field(name("user_roles", "role_cd"), String::class.java)

        val splitAuth = lateral(
            select(
                field(
                    "regexp_split_to_table(coalesce({0},''), ',')",
                    String::class.java,
                    RAM.AUTH_CD_LST
                ).`as`("auth")
            )
        ).`as`("x")
        val xAuth = field(name("x", "auth"), String::class.java)

        val roleToAuth = select(
            RAM.ROLE_CD,
            trim(xAuth).`as`("auth_cd")
        ).from(RAM)
            .crossJoin(splitAuth)
            .where(length(trim(xAuth)).gt(0))
            .asTable("role_to_auth")

        val RTA_ROLE_CD = field(name("role_to_auth", "role_cd"), String::class.java)
        val RTA_AUTH_CD = field(name("role_to_auth", "auth_cd"), String::class.java)

        val rn = rowNumber()
            .over(partitionBy(M.RESOURCE_ID).orderBy(M.UPDATE_DTIME.desc().nullsLast(), M.MENU_ID.desc()))
            .`as`("rn")

        val mLatest = select(
            M.RESOURCE_ID.`as`("resource_id"),
            M.MENU_ID.`as`("menu_id"),
            M.MENU_NM.`as`("menu_nm"),
            rn
        ).from(M)
            .where(M.USE_YN.isTrue)
            .asTable("m_latest")

        val ML_RES_ID = field(name("m_latest", "resource_id"), Long::class.java)
        val ML_MENU_ID = field(name("m_latest", "menu_id"), Long::class.java)
        val ML_MENU_NM = field(name("m_latest", "menu_nm"), String::class.java)
        val ML_RN = field(name("m_latest", "rn"), Int::class.java)

        val resWithMenu = select(
            RES.RESOURCE_ID,
            RES.RESOURCE_NM,
            RES.AUTH_CD,
            RES.CREATOR.`as`("reg_creator"),
            RES.CREATE_DTIME.`as`("reg_create_dtime"),
            ML_MENU_ID,
            ML_MENU_NM
        ).from(RES)
            .leftJoin(mLatest).on(ML_RES_ID.eq(RES.RESOURCE_ID).and(ML_RN.eq(1)))
            .where(RES.USE_YN.isTrue)
            .and(length(trim(RES.AUTH_CD)).gt(0))
            .asTable("res_with_menu")

        val RWM_AUTH_CD = field(name("res_with_menu", "auth_cd"), String::class.java)
        val RWM_MENU_NM = field(name("res_with_menu", "menu_nm"), String::class.java)

        val conditions = buildConditions(
            userNmField = UR_USER_NM,
            menuNmField = RWM_MENU_NM,
            param = searchParam
        )

        val query = dsl.selectCount()
            .from(userRoles)
            .join(roleToAuth).on(RTA_ROLE_CD.eq(UR_ROLE_CD))
            .join(resWithMenu).on(RWM_AUTH_CD.eq(RTA_AUTH_CD))
            .where(conditions)

        val sqlStr = dsl.renderInlined(query)

        return databaseClient.sql(sqlStr)
            .map { row, _ -> row.get(0, java.lang.Number::class.java)!!.longValue() }
            .one()
            .awaitSingle()
    }

    override suspend fun findUserMenuAuthorizations(
        searchParam: UserMenuAuthSearchParam,
        pageable: Pageable
    ): Page<UserMenuAuthResponse> {
        val total = countUserMenuAuthorizations(searchParam)

        val roleArray = field(
            "array_remove(array_cat(ARRAY[NULLIF({0},'')], string_to_array(coalesce(nullif({1},''),''), ',')), NULL)",
            SQLDataType.VARCHAR.getArrayDataType(),
            U.BASIC_ROLE_CD, U.ADD_ROLE_LST
        )
        val roleUnnest = unnest(roleArray).`as`("r", "role_cd")
        val roleCd = field(name("r", "role_cd"), String::class.java)

        val userRoles = select(
            U.USER_ID, U.USER_NM, U.DEPT_CD, roleCd.`as`("role_cd")
        ).from(U)
            .crossJoin(roleUnnest)
            .where(U.USE_YN.isTrue)
            .asTable("user_roles")

        val UR_USER_ID = field(name("user_roles", "user_id"), String::class.java)
        val UR_USER_NM = field(name("user_roles", "user_nm"), String::class.java)
        val UR_DEPT_CD = field(name("user_roles", "dept_cd"), String::class.java)
        val UR_ROLE_CD = field(name("user_roles", "role_cd"), String::class.java)

        val splitAuth = lateral(
            select(
                field(
                    "regexp_split_to_table(coalesce({0},''), ',')",
                    String::class.java,
                    RAM.AUTH_CD_LST
                ).`as`("auth")
            )
        ).`as`("x")
        val xAuth = field(name("x", "auth"), String::class.java)

        val roleToAuth = select(
            RAM.ROLE_CD,
            trim(xAuth).`as`("auth_cd")
        ).from(RAM)
            .crossJoin(splitAuth)
            .where(length(trim(xAuth)).gt(0))
            .asTable("role_to_auth")

        val RTA_ROLE_CD = field(name("role_to_auth", "role_cd"), String::class.java)
        val RTA_AUTH_CD = field(name("role_to_auth", "auth_cd"), String::class.java)

        val rn = rowNumber()
            .over(partitionBy(M.RESOURCE_ID).orderBy(M.UPDATE_DTIME.desc().nullsLast(), M.MENU_ID.desc()))
            .`as`("rn")

        val mLatest = select(
            M.RESOURCE_ID.`as`("resource_id"),
            M.MENU_ID.`as`("menu_id"),
            M.MENU_NM.`as`("menu_nm"),
            rn
        ).from(M)
            .where(M.USE_YN.isTrue)
            .asTable("m_latest")

        val ML_RES_ID = field(name("m_latest", "resource_id"), Long::class.java)
        val ML_MENU_ID = field(name("m_latest", "menu_id"), Long::class.java)
        val ML_MENU_NM = field(name("m_latest", "menu_nm"), String::class.java)
        val ML_RN = field(name("m_latest", "rn"), Int::class.java)

        val resWithMenu = select(
            RES.RESOURCE_ID,
            RES.RESOURCE_NM,
            RES.AUTH_CD,
            RES.CREATOR.`as`("reg_creator"),
            RES.CREATE_DTIME.`as`("reg_create_dtime"),
            ML_MENU_ID,
            ML_MENU_NM
        ).from(RES)
            .leftJoin(mLatest).on(ML_RES_ID.eq(RES.RESOURCE_ID).and(ML_RN.eq(1)))
            .where(RES.USE_YN.isTrue)
            .and(length(trim(RES.AUTH_CD)).gt(0))
            .asTable("res_with_menu")

        val RWM_RES_ID = field(name("res_with_menu", "resource_id"), Long::class.java)
        val RWM_RES_NM = field(name("res_with_menu", "resource_nm"), String::class.java)
        val RWM_AUTH_CD = field(name("res_with_menu", "auth_cd"), String::class.java)
        val RWM_REG_CREATOR = field(name("res_with_menu", "reg_creator"), String::class.java)
        val RWM_REG_CDTIME = field(name("res_with_menu", "reg_create_dtime"), LocalDateTime::class.java)
        val RWM_MENU_NM = field(name("res_with_menu", "menu_nm"), String::class.java)
        val RWM_MENU_ID = field(name("res_with_menu", "menu_id"), Long::class.java)

        val conditions = buildConditions(
            userNmField = UR_USER_NM,
            menuNmField = RWM_MENU_NM,
            param = searchParam
        )
        val rowId = concat(
            UR_USER_ID, inline("|"),
            RWM_RES_ID, inline("|"),
            UR_ROLE_CD
        ).`as`("row_id")

        val base = dsl.select(
            rowId,
            UR_USER_ID.`as`("user_id"),
            UR_USER_NM.`as`("user_nm"),
            UR_DEPT_CD.`as`("dept_cd"),
            RWM_RES_ID.`as`("program_id"),
            RWM_RES_NM.`as`("program_nm"),
            RWM_MENU_NM.`as`("menu_nm"),
            UR_ROLE_CD.`as`("role_cd"),
            RWM_REG_CREATOR.`as`("reg_creator"),
            RWM_REG_CDTIME.`as`("reg_create_dtime")
        ).from(userRoles)
            .join(roleToAuth).on(RTA_ROLE_CD.eq(UR_ROLE_CD))
            .join(resWithMenu).on(RWM_AUTH_CD.eq(RTA_AUTH_CD))
            .where(conditions)
            .orderBy(UR_USER_ID.asc(), RWM_RES_ID.asc(), RWM_MENU_ID.asc().nullsLast())

        val finalQuery = if (pageable.isUnpaged) base else base.limit(pageable.pageSize).offset(pageable.offset.toInt())
        val sqlStr = dsl.renderInlined(finalQuery)

        val content: List<UserMenuAuthResponse> = databaseClient.sql(sqlStr)
            .map { row, _ -> row.toUserMenuAuthResponse() }
            .all()
            .asFlow()
            .toList()

        return PageImpl(content, pageable, total)
    }

    private fun buildConditions(
        userNmField: Field<String>,
        menuNmField: Field<String>,
        param: UserMenuAuthSearchParam
    ): List<Condition> {
        val conds = mutableListOf<Condition>()
        param.userNm?.takeIf { it.isNotBlank() }?.let { conds += userNmField.containsIgnoreCase(it) }
        param.menuNm?.takeIf { it.isNotBlank() }?.let { conds += menuNmField.containsIgnoreCase(it) }
        return if (conds.isEmpty()) listOf(DSL.trueCondition()) else conds
    }
}
