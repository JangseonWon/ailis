package com.idrsys.ailis.base.application.service

import com.idrsys.ailis.base.application.dto.request.menu.MenuRegisterCommand
import com.idrsys.ailis.base.application.dto.request.menu.MenuUpdateCommand
import com.idrsys.ailis.base.application.dto.response.MenuDetailResponse
import com.idrsys.ailis.base.application.dto.response.MenuTreeResponse
import com.idrsys.ailis.base.application.required.repository.MenuCustomRepository
import com.idrsys.ailis.base.application.required.repository.RoleAuthMappingCustomRepository
import com.idrsys.ailis.base.application.required.repository.UserCustomRepository
import com.idrsys.ailis.base.application.usecase.MenuUseCase
import com.idrsys.ailis.base.domain.model.Menu
import com.idrsys.ailis.base.shared.exception.MenuNotFoundException
import com.idrsys.ailis.base.shared.mapper.MenuMapper
import kotlinx.coroutines.flow.singleOrNull
import kotlinx.coroutines.flow.toList
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
@Transactional(readOnly = false)
class MenuService(
    private val menuRepository: MenuCustomRepository,
    private val userRepository: UserCustomRepository,
    private val roleAuthMappingRepository: RoleAuthMappingCustomRepository,
    private val menuMapper: MenuMapper
) : MenuUseCase {

    @Transactional(readOnly = true)
    override suspend fun findAllAsTree(): List<MenuTreeResponse> {
        val menus = menuRepository.findForTree().toList()
        return buildMenuTree(menus)
    }

    @Transactional(readOnly = true)
    override suspend fun findMyMenuTree(adminId: String): List<MenuTreeResponse> {
        // 1. 사용자 조회
        val user = userRepository.findById(adminId)
            ?: throw IllegalArgumentException("사용자를 찾을 수 없습니다: $adminId")

        // 2. 사용자의 모든 역할 코드 수집 (기본 역할 + 추가 역할)
        val roleCodes = mutableListOf(user.basicRoleCd)
        user.addRoleLst?.split(",")?.forEach { roleCode ->
            roleCodes.add(roleCode.trim())
        }

        // 3. 역할별 권한 코드 수집
        val roleAuthMappings = roleAuthMappingRepository.findByRoleCdIn(roleCodes)
        val authCodes = mutableSetOf<String>()
        roleAuthMappings.forEach { mapping ->
            mapping.authCdLst?.split(",")?.forEach { authCode ->
                authCodes.add(authCode.trim())
            }
        }

        // 4. 권한 코드로 메뉴 트리 조회
        if (authCodes.isEmpty()) {
            return emptyList()
        }

        val menus = menuRepository.findMenuTreeByAuthCodes(authCodes.toList()).toList()
        return buildMenuTree(menus)
    }

    private fun buildMenuTree(menus: List<Map<String, Any>>): List<MenuTreeResponse> {
        val menusByParent = menus.groupBy { it["up_menu_id"] as Long? }

        fun buildTree(parentId: Long?): List<MenuTreeResponse> {
            val children = menusByParent[parentId] ?: return emptyList()
            return children.map { menuMap ->
                val menuId = menuMap["menu_id"] as Long
                MenuTreeResponse(
                    menuId = menuId,
                    menuNm = menuMap["menu_nm"] as String,
                    siteCd = menuMap["site_cd"] as String?,
                    upMenuId = menuMap["up_menu_id"] as Long?,
                    menuDesc = menuMap["menu_desc"] as String?,
                    depth = menuMap["depth"] as Int,
                    sortOrder = menuMap["sort_order"] as Int,
                    menuType = menuMap["menu_type"] as String,
                    menuIcon = menuMap["menu_icon"] as String?,
                    resourceId = menuMap["resource_id"] as Long?,
                    resourcePath = menuMap["path"] as String?,
                    authCd = menuMap["auth_cd"] as String?,
                    useYn = menuMap["use_yn"] as Boolean,
                    children = buildTree(menuId)
                )
            }.filter { it.menuType == "MT_TE" || it.children.isNotEmpty() }
        }
        return buildTree(null)
    }


    @Transactional(readOnly = true)
    override suspend fun findMenuById(menuId: Long): MenuDetailResponse {
        val menuMap = menuRepository.findByIdWithDetails(menuId).singleOrNull()
            ?: throw MenuNotFoundException("메뉴를 찾을 수 없습니다: $menuId")

        return menuMapper.toDetailResponse(menuMap)
    }

    override suspend fun registerMenu(command: MenuRegisterCommand, creator: String): Menu {
        val newMenu = menuMapper.toDomain(command, creator, LocalDateTime.now()).apply { setAsNew() }
        return menuRepository.save(newMenu)
    }

    override suspend fun updateMenu(menuId: Long, command: MenuUpdateCommand, updater: String): Menu {
        val menu = menuRepository.findById(menuId)
            ?: throw MenuNotFoundException("메뉴를 찾을 수 없습니다: $menuId")

        menu.update(command, updater)

        return menuRepository.save(menu)
    }

    override suspend fun deleteMenu(menuId: Long, updater: String) {
        val menu = menuRepository.findById(menuId)
            ?: throw MenuNotFoundException("메뉴를 찾을 수 없습니다: $menuId")

        menu.delete(updater)

        menuRepository.save(menu)
    }
}
