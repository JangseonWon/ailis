package com.idrsys.ailis.fobase.shared.mapper

import com.idrsys.ailis.fobase.application.dto.response.AttachedFileAddUserResponse
import com.idrsys.ailis.fobase.application.dto.response.PatientAttachedFileResponse
import com.idrsys.ailis.fobase.domain.model.AttachedFile
import org.mapstruct.Mapper
import org.mapstruct.Mapping

@Mapper(componentModel = "spring")
interface AttachedFileMapper {

    @Mapping(source = "attachedFileId", target = "atchFileId")
    @Mapping(source = "additionalInfoCd", target = "addInfoCd")
    fun toPatientResponse(attachedFile: AttachedFile): PatientAttachedFileResponse

    fun toAttachedFileAddUserResponse(attachedFile: AttachedFile, creatorNm: String, updaterNm: String): AttachedFileAddUserResponse
}