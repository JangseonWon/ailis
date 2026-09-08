package com.idrsys.ailis.fobase.domain.model

import com.idrsys.ailis.fobase.domain.enums.AttachedFileType
import com.idrsys.common.kor2dbc.generator.UuidGeneratedId
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDateTime

@Table("base_scm.csy_atch_file")
data class AttachedFile(
    @Id
    @UuidGeneratedId(idFieldName = "attachedFileId")
    @Column("atch_file_id")
    val attachedFileId: String? = null,

    @Column("atch_grup_id")
    val attachedFileGroupId: String?,

    @Column("file_type_cd")
    val fileType: AttachedFileType,

    @Column("file_path")
    val filePath: String,

    @Column("file_nm")
    val fileName: String,

    @Column("origin_file_nm")
    val orgFileName: String,

    @Column("file_ext")
    val fileExtension: String?,  // 없을 경우 빈문자열 사용

    @Column("file_size")
    val fileSize: Long,

    @Column("mime_type_cd")
    val mimeType: String?,

    @Column("add_info_cd")
    val additionalInfoCd: String? = null,

    @Column("use_yn")
    val useYn: Boolean = true,

    @Column("creator")
    val creator: String,

    @Column("create_dtime")
    val createDtime: LocalDateTime,

    @Column("updater")
    val updater: String,

    @Column("update_dtime")
    val updateDtime: LocalDateTime
)
