package com.idrsys.ailis.req.adapter.persistence.mapper

import com.idrsys.ailis.req.application.dto.query.TstDocInfo
import io.r2dbc.spi.Row
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Row -> [TstDocInfo] 매핑.
 *
 * nullable 컬럼에는 `!!` 를 붙이지 않는다. rbs_tst_doc 에서 nullable 인 컬럼은
 * tst_cd / obj_ver_id / org_file_nm / file_ext / file_size / mime_type_cd / map_user / map_dtime 이다.
 *
 * bigint 는 `Long::class.javaObjectType`, integer 는 `Integer::class.javaObjectType` 으로 읽는다.
 * 원시 타입 클래스(`Long::class.java`)를 쓰면 드라이버가 박싱 타입을 돌려줄 때 변환에 실패할 수 있다.
 */
internal fun Row.toTstDocInfo(): TstDocInfo {
    return TstDocInfo(
        tstDocId = this.get("tst_doc_id", String::class.java)!!,
        tstReqDt = this.get("tst_req_dt", LocalDate::class.java)!!,
        tstReqNo = this.get("tst_req_no", Long::class.javaObjectType)!!,
        tstCd = this.get("tst_cd", String::class.java),
        docDivCd = this.get("doc_div_cd", String::class.java)!!,
        docSeq = this.get("doc_seq", Integer::class.javaObjectType)!!.toInt(),
        bucketNm = this.get("bucket_nm", String::class.java)!!,
        objKey = this.get("obj_key", String::class.java)!!,
        objVerId = this.get("obj_ver_id", String::class.java),
        orgFileNm = this.get("org_file_nm", String::class.java),
        fileExt = this.get("file_ext", String::class.java),
        fileSize = this.get("file_size", Long::class.javaObjectType),
        mimeTypeCd = this.get("mime_type_cd", String::class.java),
        mapUser = this.get("map_user", String::class.java),
        mapDtime = this.get("map_dtime", LocalDateTime::class.java),
        createDtime = this.get("create_dtime", LocalDateTime::class.java)!!
    )
}
