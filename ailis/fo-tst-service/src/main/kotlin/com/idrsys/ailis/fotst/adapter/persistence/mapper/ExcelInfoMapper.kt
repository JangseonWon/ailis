package com.idrsys.ailis.fotst.adapter.persistence.mapper

import com.idrsys.ailis.fotst.domain.model.ExcelInfo
import io.r2dbc.spi.Row
import java.time.LocalDateTime

internal fun Row.toExcelInfo(): ExcelInfo {
    return ExcelInfo(
        excelInfoId = this.get("excel_info_id", String::class.java),
        custCd = this.get("cust_cd", String::class.java)!!,
        reqCreateYn = this.get("req_create_yn", Boolean::class.java)!!,
        reqCreateDtime = this.get("req_create_dtime", LocalDateTime::class.java),
        reqCreatorId = this.get("req_creator_id", String::class.java),
        uploadFileNm = this.get("upload_file_nm", String::class.java)!!,
        uploadFilePath = this.get("upload_file_path", String::class.java)!!,
        saveFileNm = this.get("save_file_nm", String::class.java)!!,
        uploadDtime = this.get("upload_dtime", LocalDateTime::class.java)!!,
        uploadUserId = this.get("upload_user_id", String::class.java)!!,
        fileExt = this.get("file_ext", String::class.java)!!,
        fileSize = this.get("file_size", Integer::class.java)!!.toInt(),
        atchFileGrupId = this.get("atch_file_grup_id", String::class.java),
        creator = this.get("creator", String::class.java)!!,
        createDtime = this.get("create_dtime", LocalDateTime::class.java)!!,
        updater = this.get("updater", String::class.java)!!,
        updateDtime = this.get("update_dtime", LocalDateTime::class.java)!!
    )
}
