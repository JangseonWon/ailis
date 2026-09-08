package com.idrsys.ailis.fotst.adapter.repository.rbsSpcm

import com.idrsys.ailis.fotst.application.required.repository.rbsSpcm.RbsSpcmRepository
import com.idrsys.ailis.fotst.domain.model.RbsSpcm
import com.idrsys.ailis.fotst.generated.jooq.tables.RbsSpcm.RBS_SPCM
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactor.awaitSingle
import org.jooq.DSLContext
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
interface RbsSpcmDataRepository : CoroutineCrudRepository<RbsSpcm, String> {
    fun findByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): kotlinx.coroutines.flow.Flow<RbsSpcm>
}

@Repository
class RbsSpcmRepositoryImpl(
    private val rbsSpcmDataRepository: RbsSpcmDataRepository,
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient,
) : RbsSpcmRepository {

    override suspend fun saveAll(spcms: List<RbsSpcm>): List<RbsSpcm> {
        return rbsSpcmDataRepository.saveAll(spcms).toList()
    }

    override suspend fun deleteByRequest(tstReqDt: LocalDate, tstReqNo: Long) {
        val query = dslContext.deleteFrom(RBS_SPCM)
            .where(RBS_SPCM.TST_REQ_DT.eq(tstReqDt))
            .and(RBS_SPCM.TST_REQ_NO.eq(tstReqNo))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }
        sql.fetch().rowsUpdated().awaitSingle()
    }

    override suspend fun findByRequest(tstReqDt: LocalDate, tstReqNo: Long): List<RbsSpcm> {
        return rbsSpcmDataRepository.findByTstReqDtAndTstReqNo(tstReqDt, tstReqNo).toList()
    }
}
