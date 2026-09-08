package com.idrsys.ailis.fotst.adapter.repository.reqNoMst

import com.idrsys.ailis.fotst.application.required.repository.reqNoMst.ReqNoMstRepository
import com.idrsys.ailis.fotst.generated.jooq.tables.RbsReqNoMst.RBS_REQ_NO_MST
import io.r2dbc.spi.Row
import io.r2dbc.spi.RowMetadata
import kotlinx.coroutines.reactor.awaitSingle
import org.jooq.DSLContext
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.LocalDate
import java.time.LocalDateTime

@Repository
class ReqNoMstRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : ReqNoMstRepository {

    companion object {
        private const val INITIAL_SEQ = 5001
    }

    override suspend fun getNextTstReqNo(targetDt: LocalDate, bzoffiCd: String): Long {
        val query = dslContext
            .insertInto(
                RBS_REQ_NO_MST,
                RBS_REQ_NO_MST.TARGET_DT,
                RBS_REQ_NO_MST.BZOFFI_CD,
                RBS_REQ_NO_MST.LAST_SEQ,
                RBS_REQ_NO_MST.UPDATE_DTIME
            )
            .values(targetDt, bzoffiCd, INITIAL_SEQ, LocalDateTime.now())
            .onConflict(RBS_REQ_NO_MST.TARGET_DT, RBS_REQ_NO_MST.BZOFFI_CD)
            .doUpdate()
            .set(RBS_REQ_NO_MST.LAST_SEQ, RBS_REQ_NO_MST.LAST_SEQ.plus(1))
            .set(RBS_REQ_NO_MST.UPDATE_DTIME, LocalDateTime.now())
            .returning(RBS_REQ_NO_MST.LAST_SEQ)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v ->
            sql = if (v == null) sql.bindNull(i, Any::class.java) else sql.bind(i, v)
        }

        val lastSeq = sql
            .map { row: Row, _: RowMetadata ->
                row.get(RBS_REQ_NO_MST.LAST_SEQ.name, Integer::class.java)?.toInt()
                    ?: row.get(RBS_REQ_NO_MST.LAST_SEQ.name, Long::class.java)?.toInt()
                    ?: throw IllegalStateException("last_seq is null")
            }
            .one()
            .awaitSingle()

        val bzoffiCdNum = bzoffiCd.toInt()
        val reqNo = bzoffiCdNum * 10000L + lastSeq.toLong()

        require(reqNo in 1_000_000L..9_999_999L) {
            "Invalid reqNo=$reqNo (bzoffiCd=$bzoffiCd, lastSeq=$lastSeq)"
        }

        return reqNo
    }
}
