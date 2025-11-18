package com.idrsys.ailis.base.shared.mapper

import com.idrsys.ailis.base.application.dto.request.role.RoleRegisterCommand
import com.idrsys.ailis.base.application.dto.response.RoleResponse
import com.idrsys.ailis.base.domain.model.RoleAuthMapping
import org.mapstruct.*
import java.time.LocalDateTime

@Mapper(
    componentModel = "spring",
    uses= [RoleMapper.CsvQualifiers::class]
)
interface RoleMapper {

    @Mapping(target = "roleAuthMpgId", source = "roleAuthMpgId")
    @Mapping(target = "authCdList", source = "authCdLst", qualifiedByName = ["splitCsv"])
    fun toResponse(model: RoleAuthMapping): RoleResponse

    @Mapping(target = "roleAuthMpgId", source = "command.roleAuthMpgId")
    @Mapping(target = "creator",     source = "creator")
    @Mapping(target = "updater",     source = "creator")
    @Mapping(target = "createDtime", source = "crDtime")
    @Mapping(target = "updateDtime", source = "crDtime")
    @Mapping(target = "authCdLst",   source = "command.authCdList", qualifiedByName = ["joinCsv"])
    fun toDomain(command: RoleRegisterCommand, creator: String, crDtime: LocalDateTime): RoleAuthMapping

    object CsvQualifiers {
        @JvmStatic
        @Named("joinCsv")
        fun joinCsv(input: List<String>?): String? = input
            ?.asSequence()
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?.distinct()
            ?.joinToString(",")
            ?.ifEmpty { null }

        @JvmStatic
        @Named("splitCsv")
        fun splitCsv(csv: String?): List<String> = csv
            ?.split(",")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?.distinct()
            ?: emptyList()
    }
}