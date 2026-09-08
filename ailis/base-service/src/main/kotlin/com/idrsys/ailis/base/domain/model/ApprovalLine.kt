package com.idrsys.ailis.base.domain.model

import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDateTime

/**
 * 검사 수가의 대한 결제 라인 조회를 위한 하나의 케이스만을 위한 비지니스 모델
 * */
@Table("base_scm.cco_appr_line")
class ApprovalLine(
  apprLineId: String,
  apprDocTypeCd: String,
  apprSeq: Int,
  apprPersonEmpNo: String,
  creator: String,
  createDtime: LocalDateTime,
  updater: String,
  updateDtime: LocalDateTime
) {
  @Id
  @Column("appr_line_id")
  val apprLineId: String = apprLineId

  @Column("appr_doc_type_cd")
  var apprDocTypeCd: String = apprDocTypeCd
    private set

  @Column("appr_seq")
  var apprSeq: Int = apprSeq
    private set

  @Column("appr_person_emp_no")
  var apprPersonEmpNo: String = apprPersonEmpNo
    private set

  @Column("creator")
  var creator: String = creator
    private set

  @Column("create_dtime")
  var createDtime: LocalDateTime = createDtime
    private set

  @Column("updater")
  var updater: String = updater
    private set

  @Column("update_dtime")
  var updateDtime: LocalDateTime = updateDtime
    private set
}