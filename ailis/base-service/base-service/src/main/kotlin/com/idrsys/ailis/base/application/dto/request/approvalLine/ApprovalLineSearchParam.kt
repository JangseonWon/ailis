package com.idrsys.ailis.base.application.dto.request.approvalLine

data class ApprovalLineSearchParam (
  val userId: String? = null,
  val apprDocTypeCd: String? = null,
  val apprDocDtlNo: String? = null
)