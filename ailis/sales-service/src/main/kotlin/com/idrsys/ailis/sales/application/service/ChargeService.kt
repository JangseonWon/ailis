package com.idrsys.ailis.sales.application.service

import com.idrsys.ailis.sales.adapter.external.BaseServiceClient
import com.idrsys.ailis.sales.application.dto.request.charge.ChargeCommand
import com.idrsys.ailis.sales.application.dto.request.charge.ChargeSearchParam
import com.idrsys.ailis.sales.application.dto.response.ChargeResponse
import com.idrsys.ailis.sales.application.dto.response.inner.BaseDepartmentResponse
import com.idrsys.ailis.sales.application.required.repository.charge.ChargeCustomRepository
import com.idrsys.ailis.sales.application.required.repository.charge.ChargeRepository
import com.idrsys.ailis.sales.application.usecase.charge.ChargeUseCase
import com.idrsys.ailis.sales.domain.model.Charge
import com.idrsys.ailis.sales.shared.mapper.ChargeMapper
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toList
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import java.time.LocalDateTime

@Service
class ChargeService(
    private val chargeRepository: ChargeRepository,
    private val chargeCustomRepository: ChargeCustomRepository,
    private val chargeMapper: ChargeMapper,
    private val baseServiceClient: BaseServiceClient,
) : ChargeUseCase {

    override suspend fun getChargePage(
        searchParam: ChargeSearchParam,
        pageable: Pageable
    ): Page<ChargeResponse> {
        val total = chargeCustomRepository.countCharge(searchParam)
        if (total == 0L) return PageImpl(emptyList(), pageable, 0)

        val charges: List<ChargeResponse> = chargeCustomRepository.findCharges(searchParam, pageable)
            .map(chargeMapper::toResponse)
            .toList()

        val departments = baseServiceClient.getDepartments() ?: emptyList()
        val deptNameByCd = departments.associate { it.deptCd to it.deptNm }

        val chargeResponses = charges.map { charge ->
            val deptName = deptNameByCd[charge.bzoffiCd]
            if (deptName != null) charge.copy(bzoffiNm = deptName) else charge
        }

        return PageImpl(chargeResponses, pageable, total)
    }

    override suspend fun getCharge(custChargeId: String): ChargeResponse {
        val charge = chargeRepository.findById(custChargeId)
            ?: throw NoSuchElementException("Charge not found with id: $custChargeId")

        return chargeMapper.toResponse(charge)
    }

    override suspend fun createCharge(command: ChargeCommand, creator: String): ChargeResponse {
        val now = LocalDateTime.now()
        val charge = Charge(
            custMstId = command.custMstId,
            custCd = command.custCd,
            applyStartDt = command.applyStartDt,
            applyEndDt = command.applyEndDt,
            tstCd = command.tstCd,
            crcyCd = command.crcyCd,
            stndPrice = command.stndPrice,
            specialCharge = command.specialCharge,
            supval = command.supval,
            addtax = command.addtax,
            remark = command.remark,
            apprInfoId = command.apprInfoId,
            currApprSeq = command.currApprSeq,
            apprSubmsEmpNo = command.apprSubmsEmpNo,
            apprSubmsDtime = command.apprSubmsDtime,
            lastApprStatCd = command.lastApprStatCd,
            apprLvlCd = command.apprLvlCd,
            creator = creator,
            createDtime = now,
            updater = creator,
            updateDtime = now
        ).apply { setAsNew() }

        val savedCharge = chargeRepository.save(charge)
        return chargeMapper.toResponse(savedCharge)
    }

    override suspend fun updateCharge(custChargeId: String, command: ChargeCommand, updater: String): ChargeResponse {
        val charge = chargeRepository.findById(custChargeId)
            ?: throw NoSuchElementException("Charge not found with id: $custChargeId")

        charge.update(command, updater)

        val updatedCharge = chargeRepository.save(charge)
        return chargeMapper.toResponse(updatedCharge)
    }

    override suspend fun deleteCharge(custChargeId: String) {
        chargeRepository.deleteById(custChargeId)
    }

}
