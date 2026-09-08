package com.idrsys.ailis.base.shared.mapper

import com.idrsys.ailis.base.application.dto.response.AttachedFileAddUserResponse
import com.idrsys.ailis.base.application.dto.response.PatientAttachedFileResponse
import com.idrsys.ailis.base.domain.model.AttachedFile
import org.mapstruct.Mapper
import org.mapstruct.Mapping

@Mapper(componentModel = "spring")
interface AttachedFileMapper {

    @Mapping(source = "attachedFileId", target = "atchFileId")
    @Mapping(source = "additionalInfoCd", target = "addInfoCd")
    fun toPatientResponse(attachedFile: AttachedFile): PatientAttachedFileResponse

    fun toAttachedFileAddUserResponse(attachedFile: AttachedFile, creatorNm: String, updaterNm: String): AttachedFileAddUserResponse
}