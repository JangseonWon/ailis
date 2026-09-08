package com.idrsys.ailis.req.domain.model

import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * 검사의뢰 제출서류(의뢰서/동의서) S3 매핑.
 *
 * 파일 실물은 LIMS 가 관리하는 S3 에만 존재하고, ARIS 는 "의뢰 <-> S3 객체" 매핑만 보관한다.
 * 적재/삭제는 LIMS 가 Create/Delete API 를 호출할 때만 발생하며 ARIS 화면에서는 CUD 를 하지 않는다.
 *
 * 유니크 판정 기준은 S3 객체 좌표 (bucketNm, objKey, objVerId) 이며
 * DB 의 rbs_tst_doc_uk1 부분 유니크 인덱스(use_yn = true 조건)가 보장한다.
 * 그래서 소프트 삭제된 문서와 같은 객체를 다시 등록하는 것은 허용된다.
 */
@Table("tst_scm.rbs_tst_doc")
data class TstDoc(
    @Id
    @Column("tst_doc_id")
    val tstDocId: String,

    @Column("tst_req_dt")
    val tstReqDt: LocalDate,

    @Column("tst_req_no")
    val tstReqNo: Long,

    /** 검사코드. null 이면 의뢰 단위 서류. S3 키에는 검사코드가 없어 현재는 대부분 null 로 들어온다. */
    @Column("tst_cd")
    val tstCd: String? = null,

    /** 서류구분코드 (TST_REQ_DOC). 10:동의서 / 20:의뢰서 / 12:통합문서 */
    @Column("doc_div_cd")
    val docDivCd: String,

    /** 동일 구분 내 연번. S3 파일명의 `_1`, `_2` 에 대응한다. */
    @Column("doc_seq")
    val docSeq: Int = 1,

    @Column("bucket_nm")
    val bucketNm: String,

    @Column("obj_key")
    val objKey: String,

    /** S3 오브젝트 버전. null 이면 최신 버전을 읽는다. */
    @Column("obj_ver_id")
    val objVerId: String? = null,

    @Column("org_file_nm")
    val orgFileNm: String? = null,

    @Column("file_ext")
    val fileExt: String? = null,

    @Column("file_size")
    val fileSize: Long? = null,

    @Column("mime_type_cd")
    val mimeTypeCd: String? = null,

    /** LIMS 에서 매핑을 수행한 사용자 */
    @Column("map_user")
    val mapUser: String? = null,

    @Column("map_dtime")
    val mapDtime: LocalDateTime? = null,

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
