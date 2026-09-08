package com.idrsys.ailis.req.domain.model

import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * 의뢰번호 채번 마스터
 * - 영업소별/일자별 채번 관리
 * - PK: (target_dt, bzoffi_cd) 복합키
 */
@Table("tst_scm.rbs_req_no_mst")
class ReqNoMst(
    targetDt: LocalDate,
    bzoffiCd: String,
    lastSeq: Int = 0,
    updateDtime: LocalDateTime
) {
    @Column("target_dt")
    val targetDt: LocalDate = targetDt

    @Column("bzoffi_cd")
    val bzoffiCd: String = bzoffiCd

    @Column("last_seq")
    var lastSeq: Int = lastSeq
        private set

    @Column("update_dtime")
    var updateDtime: LocalDateTime = updateDtime
        private set
}
