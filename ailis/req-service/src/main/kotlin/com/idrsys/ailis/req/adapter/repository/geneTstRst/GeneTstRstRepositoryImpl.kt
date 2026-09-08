package com.idrsys.ailis.req.adapter.repository.geneTstRst

import com.idrsys.ailis.req.application.required.repository.geneTstRst.GeneTstRstRepository
import com.idrsys.ailis.req.domain.model.GeneTstRst
import kotlinx.coroutines.flow.asFlow
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.stereotype.Repository
import java.time.LocalDate
import java.util.UUID

@Repository
interface GeneTstRstDataRepository : CoroutineCrudRepository<GeneTstRst, UUID> {
    suspend fun deleteAllByTstReqDtAndTstReqNoAndTstCd(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String)
}

@Repository
class GeneTstRstRepositoryImpl(
    private val geneTstRstDataRepository: GeneTstRstDataRepository
) : GeneTstRstRepository {

    override suspend fun saveAll(entities: List<GeneTstRst>) {
        geneTstRstDataRepository.saveAll(entities.asFlow()).collect {}
    }

    override suspend fun deleteAllByKey(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String) {
        geneTstRstDataRepository.deleteAllByTstReqDtAndTstReqNoAndTstCd(tstReqDt, tstReqNo, tstCd)
    }
}
