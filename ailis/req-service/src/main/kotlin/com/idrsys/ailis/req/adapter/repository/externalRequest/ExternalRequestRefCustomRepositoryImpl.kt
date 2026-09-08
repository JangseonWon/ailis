package com.idrsys.ailis.req.adapter.repository.externalRequest

import com.idrsys.ailis.req.application.dto.payload.Extensions
import com.idrsys.ailis.req.application.required.repository.externalRequest.ExternalRequestRefCustomRepository
import com.idrsys.ailis.req.domain.model.ExternalReferenceInfo
import com.idrsys.ailis.req.generated.jooq.Tables.RUP_API_REQ_REF_STG
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactor.awaitSingle
import org.jooq.DSLContext
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository

@Repository
interface ExternalReferenceRepository : CoroutineCrudRepository<ExternalReferenceInfo, String> {
    fun findAllByCustCdAndCustTstReqNo(custCd: String, custTstReqNo: String): kotlinx.coroutines.flow.Flow<ExternalReferenceInfo>
}

@Repository
class ExternalRequestRefCustomRepositoryImpl(
    private val externalReferenceRepository: ExternalReferenceRepository,
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : ExternalRequestRefCustomRepository {
    override suspend fun saveExtensions(
        custCd: String,
        custTstReqNo: String,
        extensions: List<Extensions>
    ): List<ExternalReferenceInfo> {
        deleteExtensions(custCd, custTstReqNo)

        val entities = extensions.map {
            ExternalReferenceInfo.create(
                custCd = custCd,
                custTstReqNo = custTstReqNo,
                refCd = it.refCd ?: "",
                refCont = it.refCont ?: ""
            )
        }

        if (entities.isEmpty()) return emptyList()

        return externalReferenceRepository.saveAll(entities).toList()
    }

    override suspend fun deleteExtensions(custCd: String, custTstReqNo: String): Long {
        val query = dslContext.deleteFrom(RUP_API_REQ_REF_STG)
            .where(
                RUP_API_REQ_REF_STG.CUST_CD.eq(custCd)
                .and(RUP_API_REQ_REF_STG.CUST_TST_REQ_NO.eq(custTstReqNo))
            )

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.fetch().rowsUpdated().awaitSingle().toLong()
    }

    override suspend fun findExtensions(custCd: String, custTstReqNo: String): List<ExternalReferenceInfo> {
        return externalReferenceRepository.findAllByCustCdAndCustTstReqNo(custCd, custTstReqNo).toList()
    }
}
