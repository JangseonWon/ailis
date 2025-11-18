package com.idrsys.ailis.base.shared.mapper

import com.idrsys.ailis.base.application.dto.request.menu.MenuRegisterCommand
import com.idrsys.ailis.base.application.dto.response.MenuDetailResponse
import com.idrsys.ailis.base.domain.model.Menu
import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.mapstruct.Mappings
import java.time.LocalDateTime

@Mapper(componentModel = "spring")
abstract class MenuMapper {

    @Mappings(
        Mapping(target = "menuId", constant = "0L"),
        Mapping(target = "useYn", constant = "true"),
        Mapping(target = "creator", source = "creator"),
        Mapping(target = "createDtime", source = "now"),
        Mapping(target = "updater", source = "creator"),
        Mapping(target = "updateDtime", source = "now")
    )
    abstract fun toDomain(command: MenuRegisterCommand, creator: String, now: LocalDateTime): Menu

    open fun toDetailResponse(menuMap: Map<String, Any>): MenuDetailResponse {
        return MenuDetailResponse(
            menuId = menuMap["menu_id"] as Long,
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
            creator = menuMap["creator"] as String,
            createDtime = menuMap["create_dtime"] as LocalDateTime,
            updater = menuMap["updater"] as String,
            updateDtime = menuMap["update_dtime"] as LocalDateTime
        )
    }
}
