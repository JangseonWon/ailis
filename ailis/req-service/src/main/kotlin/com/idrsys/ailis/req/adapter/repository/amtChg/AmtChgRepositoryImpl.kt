package com.idrsys.ailis.req.adapter.repository.amtChg

import com.idrsys.ailis.req.application.required.repository.amtChg.AmtChgRepository
import com.idrsys.ailis.req.domain.model.AmtChg
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
interface AmtChgDataRepository : CoroutineCrudRepository<AmtChg, String> {
    suspend fun findByTstReqDtAndTstReqNoAndTstCd(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String
    ): AmtChg?
}

@Repository
class AmtChgRepositoryImpl(
    private val amtChgDataRepository: AmtChgDataRepository
) : AmtChgRepository {

    override suspend fun save(amtChg: AmtChg): AmtChg {
        return amtChgDataRepository.save(amtChg)
    }

    override suspend fun findById(id: String): AmtChg? {
        return amtChgDataRepository.findById(id)
    }

    override suspend fun findByTstReqDtAndTstReqNoAndTstCd(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String
    ): AmtChg? {
        return amtChgDataRepository.findByTstReqDtAndTstReqNoAndTstCd(tstReqDt, tstReqNo, tstCd)
    }
}
