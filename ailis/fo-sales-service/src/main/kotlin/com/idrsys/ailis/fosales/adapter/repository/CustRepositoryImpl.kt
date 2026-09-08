package com.idrsys.ailis.fosales.adapter.repository

import com.idrsys.ailis.fosales.application.dto.response.CustResponse
import com.idrsys.ailis.fosales.application.required.repository.CustRepository
import com.idrsys.ailis.fosales.domain.model.Cust
import com.idrsys.ailis.fosales.generated.jooq.tables.ScsCustMst.SCS_CUST_MST
import kotlinx.coroutines.reactive.awaitFirst
import kotlinx.coroutines.reactive.awaitFirstOrNull
import org.jooq.DSLContext
import org.springframework.data.r2dbc.repository.R2dbcRepository
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

interface CustDataRepository : R2dbcRepository<Cust, String>

@Repository
class CustRepositoryImpl(
    private val custDataRepository: CustDataRepository,
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient,
) : CustRepository {

    override suspend fun save(cust: Cust): Cust =
        custDataRepository.save(cust).awaitFirst()

    override suspend fun findById(custMstId: String): Cust? =
        custDataRepository.findById(custMstId).awaitFirstOrNull()

    override suspend fun generateNextCustCd(): String {
        val nextNum = databaseClient.sql("SELECT nextval('sales_scm.scs_cust_cd_seq')")
            .map { row, _ -> row.get(0, Long::class.java)!! }
            .one()
            .awaitFirst()
        return "O%06d".format(nextNum)
    }

    override suspend fun findByDirectAcctCd(directAcctCd: String): List<CustResponse> {
        val query = dslContext
            .select(
                SCS_CUST_MST.CUST_MST_ID,
                SCS_CUST_MST.CUST_CD,
                SCS_CUST_MST.CUST_NM,
                SCS_CUST_MST.TEL_NO,
                SCS_CUST_MST.ZIPCD,
                SCS_CUST_MST.ADDR1,
                SCS_CUST_MST.ADDR2,
                SCS_CUST_MST.CREATE_DTIME,
            )
            .from(SCS_CUST_MST)
            .where(
                SCS_CUST_MST.DIRECT_ACCT_CD.eq(directAcctCd)
                    .and(SCS_CUST_MST.CUST_TYPE_CD.eq("CSTP_H"))
                    .and(SCS_CUST_MST.CUST_DIV_CD.eq("CSDV_RA"))
            )
            .orderBy(SCS_CUST_MST.CREATE_DTIME.desc())

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ ->
                CustResponse(
                    custMstId = row.get("cust_mst_id", String::class.java)!!,
                    custCd = row.get("cust_cd", String::class.java)!!,
                    custNm = row.get("cust_nm", String::class.java)!!,
                    telNo = row.get("tel_no", String::class.java),
                    zipcd = row.get("zipcd", String::class.java),
                    addr1 = row.get("addr1", String::class.java),
                    addr2 = row.get("addr2", String::class.java),
                    createDtime = row.get("create_dtime", LocalDateTime::class.java)!!,
                )
            }
            .all()
            .collectList()
            .awaitFirst()
    }

    override suspend fun existsByNmAndDirectAcct(custNm: String, directAcctCd: String): Boolean {
        val query = dslContext
            .selectCount()
            .from(SCS_CUST_MST)
            .where(
                SCS_CUST_MST.CUST_NM.eq(custNm)
                    .and(SCS_CUST_MST.DIRECT_ACCT_CD.eq(directAcctCd))
                    .and(SCS_CUST_MST.CUST_TYPE_CD.eq("CSTP_H"))
                    .and(SCS_CUST_MST.CUST_DIV_CD.eq("CSDV_RA"))
            )

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> (row.get(0, Long::class.java) ?: 0L) > 0 }
            .one()
            .awaitFirstOrNull() ?: false
    }
}
