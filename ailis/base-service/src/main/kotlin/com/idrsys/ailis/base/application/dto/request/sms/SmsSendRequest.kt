package com.idrsys.ailis.base.application.dto.request.sms

data class SmsSendRequest(
    val tstReqDt: String? = null,
    val tstReqNo: String? = null,
    val patNm: String? = null,
    val custCd: String? = null,
    val custNm: String? = null,
    val creator: String? = null,
    val atchFileGrupId: String? = null,
    val receiveList: List<SmsReceiver>,
    val messageInfo: SmsMessageInfo
)

data class SmsReceiver(
    val receiveNum: String
)

data class SmsMessageInfo(
    val msgKind: String,
    val content: String,
    val callbackNum: String,
    val channel: String? = null,
    val subject: String? = null,
    val fileList: List<SmsFile>? = null
)

data class SmsFile(
    val file: String,
    val fileName: String,
    val fileNo: String
)

data class SmsSendMessage(
    val receiveList: List<SmsReceiver>,
    val messageInfo: SmsMessageInfo
)
