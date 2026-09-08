package com.idrsys.ailis.fobase.adapter.persistence.mapper

import com.idrsys.ailis.fobase.domain.enums.AttachedFileType
import com.idrsys.ailis.fobase.domain.model.AttachedFile
import com.idrsys.ailis.fobase.generated.jooq.tables.CcoCompany.CCO_COMPANY
import com.idrsys.ailis.fobase.generated.jooq.tables.CsyAtchFile.CSY_ATCH_FILE
import com.idrsys.reactive.upload.FileUploadException
import io.r2dbc.spi.Row

internal fun Row.toAttachedFile(): AttachedFile {
    return AttachedFile(
        attachedFileId = req(CSY_ATCH_FILE.ATCH_FILE_ID),
        attachedFileGroupId = req(CSY_ATCH_FILE.ATCH_GRUP_ID),
        fileType = AttachedFileType.valueOf(req(CSY_ATCH_FILE.FILE_TYPE_CD)),
        filePath = req(CSY_ATCH_FILE.FILE_PATH),
        fileName = req(CSY_ATCH_FILE.FILE_NM),
        orgFileName = req(CSY_ATCH_FILE.ORIGIN_FILE_NM),
        fileExtension = req(CSY_ATCH_FILE.FILE_EXT),
        fileSize = req(CSY_ATCH_FILE.FILE_SIZE).toLong(),
        mimeType = req(CSY_ATCH_FILE.MIME_TYPE_CD),
        additionalInfoCd = opt(CSY_ATCH_FILE.ADD_INFO_CD),
        useYn = req(CSY_ATCH_FILE.USE_YN),
        creator = req(CCO_COMPANY.CREATOR),
        createDtime = req(CCO_COMPANY.CREATE_DTIME),
        updater = req(CCO_COMPANY.UPDATER),
        updateDtime = req(CCO_COMPANY.UPDATE_DTIME)
    )
}
