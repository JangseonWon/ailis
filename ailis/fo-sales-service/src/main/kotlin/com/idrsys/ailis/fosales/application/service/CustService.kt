package com.idrsys.ailis.fosales.application.service

import com.idrsys.ailis.fosales.application.dto.request.CustCommand
import com.idrsys.ailis.fosales.application.dto.response.CustResponse
import com.idrsys.ailis.fosales.application.required.repository.CustRepository
import com.idrsys.ailis.fosales.domain.model.Cust
import com.idrsys.ailis.fosales.shared.exception.DuplicateKeyException
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException
import java.time.LocalDateTime
import java.util.UUID

@Service
class CustService(private val custRepository: CustRepository) {

    suspend fun getList(directAcctCd: String): List<CustResponse> =
        custRepository.findByDirectAcctCd(directAcctCd)

    suspend fun create(command: CustCommand, directAcctCd: String, creator: String): CustResponse {
        if (custRepository.existsByNmAndDirectAcct(command.custNm, directAcctCd)) {
            throw DuplicateKeyException("이미 등록된 병원입니다.")
        }
        val custCd = custRepository.generateNextCustCd()
        val now = LocalDateTime.now()
        val cust = Cust(
            custMstId = UUID.randomUUID().toString(),
            custCd = custCd,
            custNm = command.custNm,
            custDivCd = command.custDivCd,
            directAcctCd = directAcctCd,
            rprsCustYn = command.rprsCustYn,
            frgnAcctYn = command.frgnAcctYn,
            studyProjCustYn = command.studyProjCustYn,
            natnCd = command.natnCd,
            useLangCd = command.useLangCd,
            crcyCd = command.crcyCd,
            custStatCd = command.custStatCd,
            reqPossYn = command.reqPossYn,
            custTypeCd = command.custTypeCd,
            telNo = command.telNo,
            zipcd = command.zipcd,
            addr1 = command.addr1,
            addr2 = command.addr2,
            billPublYn = command.billPublYn,
            billAutoPublTargetYn = false,
            addtaxInclYn = command.addtaxInclYn,
            taxDivCd = "TXDV_TX",
            rprsAcctBillCombPublYn = command.rprsAcctBillCombPublYn,
            gccStmtMethodCd = command.gccStmtMethodCd,
            spcmPickupMethodCd = command.spcmPickupMethodCd,
            invcEmailRecpYn = false,
            outamtWritingYn = command.outamtWritingYn,
            sotOutputYn = false,
            sotOutputQnty = 0,
            rstNtcnRecpYn = false,
            reqDivCd = command.reqDivCd,
            creator = creator,
            createDtime = now,
            updater = creator,
            updateDtime = now,
        ).also { it.setAsNew() }
        return custRepository.save(cust).toResponse()
    }

    suspend fun update(custMstId: String, command: CustCommand, updater: String): CustResponse {
        val cust = custRepository.findById(custMstId)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND)
        cust.update(command.custNm, command.telNo, command.zipcd, command.addr1, command.addr2, updater)
        return custRepository.save(cust).toResponse()
    }

    private fun Cust.toResponse() = CustResponse(
        custMstId = this.custMstId!!,
        custCd = this.custCd,
        custNm = this.custNm,
        telNo = this.telNo,
        zipcd = this.zipcd,
        addr1 = this.addr1,
        addr2 = this.addr2,
        createDtime = this.createDtime,
    )
}
