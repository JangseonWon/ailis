package com.idrsys.ailis.fobase.shared.mapper

import com.idrsys.ailis.fobase.application.dto.query.UserAutoCompleteInfo
import com.idrsys.ailis.fobase.application.dto.request.user.UserRegisterCommand
import com.idrsys.ailis.fobase.application.dto.response.UserAutoCompleteResponse
import com.idrsys.ailis.fobase.application.dto.response.UserResponse
import com.idrsys.ailis.fobase.domain.model.User
import org.mapstruct.*
import java.time.LocalDateTime

@Mapper(componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE)
interface UserMapper {
    fun toResponse(model: User): UserResponse

    fun toResponse(models: List<User>): List<UserResponse>

    @Mapping(target = "creator",     source = "creator")
    @Mapping(target = "updater",     source = "creator")
    @Mapping(target = "createDtime", source = "crDtime")
    @Mapping(target = "updateDtime", source = "crDtime")
    @Mapping(target = "pswd",        source = "encodedPassword")
    fun toDomain(userRegisterCommand: UserRegisterCommand, creator: String, crDtime: LocalDateTime, encodedPassword: String): User

    fun toUserAutoCompleteResponse(model: UserAutoCompleteInfo): UserAutoCompleteResponse
}