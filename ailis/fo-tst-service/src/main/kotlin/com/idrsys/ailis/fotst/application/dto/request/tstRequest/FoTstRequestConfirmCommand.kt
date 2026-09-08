package com.idrsys.ailis.fotst.application.dto.request.tstRequest

data class FoTstRequestConfirmCommand(
    val tstItems: List<TstItemConfirmCommand>? = null,
)

data class TstItemConfirmCommand(
    val tstItemId: String,
    val tstCd: String,
    val spcmCd: String? = null,
    val awbCom: String? = null,
    val awbNo: String? = null,
)
