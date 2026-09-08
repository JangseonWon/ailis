package com.gcgenome.alis.service

import com.gcgenome.alis.errors.*
import com.gcgenome.alis.models.AlisResponse
import com.gcgenome.alis.models.PublishRequest
import com.gcgenome.alis.models.RequestBundle
import com.gcgenome.alis.service.jandi.MessageHandler
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.time.format.DateTimeFormatter

@Service
class AlisExceptionHandler(private val messageHandler : MessageHandler) {
    private val logger = LoggerFactory.getLogger(AlisExceptionHandler::class.java)
    fun handleUnknownError(bundle : RequestBundle, error : Throwable) : AlisResponse{
        error.printStackTrace()
        return simpleAlert(bundle, error)
    }
    fun handleError(bundle : RequestBundle, error : BaseException) : AlisResponse{
        error.printStackTrace()
        return when(error::class){
            AlisConnectionException::class -> simpleAlert(bundle, error)
            FailedUploadException::class -> simpleAlert(bundle, error)
            CancelRequestException::class -> simpleAlert(bundle, error)
            ImgDivException::class -> simpleAlert(bundle, error)
            PdfException::class -> simpleAlert(bundle, error)
            StateChangeException::class -> simpleAlert(bundle, error)
            TextException::class -> simpleAlert(bundle, error)
            FileNotFoundException::class -> simpleAlert(bundle, error)
            CassandraNotResponsiveException::class -> simpleAlert(bundle, error)
            IllegalRequestException::class -> simpleAlert(bundle, error)
            ResultException::class -> simpleAlert(bundle, error)
            else -> throw IllegalArgumentException("BaseException의 subclass중 처리 안한 경우가 있음?") // 여기에 호출되는 경우 오류!
        }
    }

    private fun simpleAlert(bundle: RequestBundle, error : Throwable) : AlisResponse{
        val errorMsg = getIdentifierString(bundle) + "${error::class.simpleName} : " + (error.message ?: "")
        messageHandler.sendExceptionMessage(bundle.publishModule, errorMsg)
        val operations = bundle.requests.map { it.operation }.toSet()
        return bundle.run { AlisResponse(bundle.identifier, operations, publishBy, publishModule, "FAILURE", errorMsg, publishRequest, medium) }
    }


    private fun getIdentifierString(bundle: RequestBundle) : String{
        return "요청 : ${parseRequestNo(bundle.publishRequest)} ALIS 전송 실패.\n"
    }
    companion object {
        fun parseRequestNo(publishRequest: PublishRequest) : String{
            val requestNumber = publishRequest.requestDate.format(DateTimeFormatter.ofPattern("yyyyMMdd")) + publishRequest.requestNo.toString()
            return "${requestNumber}/${publishRequest.service}"
        }
    }
}

