package com.idrsys.ailis.base.adapter.repository

import com.idrsys.ailis.base.application.required.repository.MenuCustomRepository
import com.idrsys.ailis.base.domain.model.Menu
import com.idrsys.ailis.base.generated.jooq.tables.CsyMenu.CSY_MENU
import com.idrsys.ailis.base.generated.jooq.tables.CsyResource.CSY_RESOURCE
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.reactive.asFlow
import org.jooq.DSLContext
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.LocalDateTime


@Repository
interface MenuDataRepository : CoroutineCrudRepository<Menu, Long> {
    fun findByResourceIdAndUseYnIsTrue(resourceId: Long): Flow<Menu>
}

@Repository
class MenuRepositoryImpl(
    private val menuDataRepository: MenuDataRepository,
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : MenuCustomRepository {

    override fun findForTree(): Flow<Map<String, Any>> {
        val query = dslContext.select(CSY_MENU.asterisk(), CSY_RESOURCE.PATH, CSY_RESOURCE.AUTH_CD)
            .from(CSY_MENU)
            .leftJoin(CSY_RESOURCE).on(CSY_MENU.RESOURCE_ID.eq(CSY_RESOURCE.RESOURCE_ID).and(CSY_RESOURCE.USE_YN.isTrue))
            .where(CSY_MENU.USE_YN.isTrue)
            .orderBy(CSY_MENU.DEPTH.asc(), CSY_MENU.SORT_ORDER.asc())

        val statement = databaseClient.sql(query.sql)

        return statement.fetch()
            .all()
            .asFlow()
    }

    override fun findMenuTreeByAuthCodes(authCodes: List<String>): Flow<Map<String, Any>> {
        val query = dslContext.select(CSY_MENU.asterisk(), CSY_RESOURCE.PATH, CSY_RESOURCE.AUTH_CD)
            .from(CSY_MENU)
            .leftJoin(CSY_RESOURCE).on(CSY_MENU.RESOURCE_ID.eq(CSY_RESOURCE.RESOURCE_ID).and(CSY_RESOURCE.USE_YN.isTrue))
            .where(
                CSY_MENU.USE_YN.isTrue
                    .and(
                        // 리소스가 있으면 하위(MT_TE), 없으면 상위(MT_IN)로 저장되는 규칙이 깨진 데이터가 노출되지 않도록 가드
                        // 리소스가 없는 폴더형(상위) 메뉴 또는
                        CSY_MENU.RESOURCE_ID.isNull.and(CSY_MENU.MENU_TYPE.eq("MT_IN"))
                            // 리소스가 존재하는 하위 메뉴
                            .or(
                                CSY_RESOURCE.RESOURCE_ID.isNotNull.and(
                                    // 리소스의 권한이 사용자 권한에 포함되거나
                                    CSY_RESOURCE.AUTH_CD.`in`(authCodes)
                                        // 리소스의 권한이 설정되지 않은 경우(공개 메뉴)
                                        .or(CSY_RESOURCE.AUTH_CD.isNull)
                                )
                            )
                    )
            )
            .orderBy(CSY_MENU.DEPTH.asc(), CSY_MENU.SORT_ORDER.asc())

        var statement = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { index, value ->
            statement = statement.bind(index, value!!)
        }

        return statement.fetch()
            .all()
            .asFlow()
    }

    override fun findByIdWithDetails(menuId: Long): Flow<Map<String, Any>> {
        val query = dslContext.select(CSY_MENU.asterisk(), CSY_RESOURCE.PATH, CSY_RESOURCE.AUTH_CD)
            .from(CSY_MENU)
            .leftJoin(CSY_RESOURCE).on(CSY_MENU.RESOURCE_ID.eq(CSY_RESOURCE.RESOURCE_ID))
            .where(CSY_MENU.MENU_ID.eq(menuId))

        var statement = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { index, value ->
            statement = statement.bind(index, value!!)
        }
        return statement.fetch().all().asFlow()
    }

    private fun toMenu(row: Map<String, Any>): Menu {
        return Menu(
            menuId = (row["menu_id"] as Number).toLong(),
            menuNm = row["menu_nm"] as String,
            siteCd = row["site_cd"] as String?,
            upMenuId = (row["up_menu_id"] as Number?)?.toLong(),
            menuDesc = row["menu_desc"] as String?,
            depth = row["depth"] as Int,
            sortOrder = row["sort_order"] as Int,
            menuType = row["menu_type"] as String,
            menuIcon = row["menu_icon"] as String?,
            resourceId = (row["resource_id"] as Number?)?.toLong(),
            useYn = row["use_yn"] as Boolean,
            creator = row["creator"] as String,
            createDtime = row["create_dtime"] as LocalDateTime,
            updater = row["updater"] as String,
            updateDtime = row["update_dtime"] as LocalDateTime
        )
    }

    override suspend fun save(menu: Menu): Menu {
        return menuDataRepository.save(menu)
    }

    override suspend fun findById(menuId: Long): Menu? {
        return menuDataRepository.findById(menuId)
    }

    override fun findActiveByResourceId(resourceId: Long): Flow<Menu> {
        return menuDataRepository.findByResourceIdAndUseYnIsTrue(resourceId)
    }
}