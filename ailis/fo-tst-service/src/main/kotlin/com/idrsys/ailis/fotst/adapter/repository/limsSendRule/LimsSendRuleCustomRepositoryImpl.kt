package com.idrsys.ailis.fotst.adapter.repository.limsSendRule

import com.idrsys.ailis.fotst.application.dto.query.LimsSendFieldInfo
import com.idrsys.ailis.fotst.application.dto.query.LimsSendRuleInfo
import com.idrsys.ailis.fotst.application.required.repository.limsSendRule.LimsSendRuleCustomRepository
import com.idrsys.ailis.fotst.generated.jooq.tables.BbsLimsSendField.BBS_LIMS_SEND_FIELD
import com.idrsys.ailis.fotst.generated.jooq.tables.BbsLimsSendRuleD.BBS_LIMS_SEND_RULE_D
import com.idrsys.ailis.fotst.generated.jooq.tables.BbsLimsSendRuleM.BBS_LIMS_SEND_RULE_M
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import org.jooq.DSLContext
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository

@Repository
class LimsSendRuleCustomRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : LimsSendRuleCustomRepository {

    override suspend fun findRulesByTstCds(tstCds: List<String>): List<LimsSendRuleInfo> {
        if (tstCds.isEmpty()) return emptyList()

        val query = dslContext.select(
            BBS_LIMS_SEND_RULE_M.TST_CD,
            BBS_LIMS_SEND_RULE_M.USE_YN,
            BBS_LIMS_SEND_RULE_D.FIELD_CD,
            BBS_LIMS_SEND_RULE_D.REQUIRED_YN,
            BBS_LIMS_SEND_FIELD.FIELD_NM,
            BBS_LIMS_SEND_FIELD.SOURCE_COLUMN
        )
            .from(BBS_LIMS_SEND_RULE_M)
            .join(BBS_LIMS_SEND_RULE_D)
            .on(BBS_LIMS_SEND_RULE_D.LIMS_SEND_RULE_ID.eq(BBS_LIMS_SEND_RULE_M.LIMS_SEND_RULE_ID))
            .join(BBS_LIMS_SEND_FIELD)
            .on(BBS_LIMS_SEND_FIELD.FIELD_CD.eq(BBS_LIMS_SEND_RULE_D.FIELD_CD))
            .where(BBS_LIMS_SEND_RULE_M.TST_CD.`in`(tstCds))
            .and(BBS_LIMS_SEND_RULE_M.USE_YN.eq(true))
            .orderBy(BBS_LIMS_SEND_RULE_M.TST_CD, BBS_LIMS_SEND_RULE_D.SORT_ORD.asc().nullsLast())

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        data class FlatRow(
            val tstCd: String,
            val useYn: Boolean,
            val fieldCd: String,
            val requiredYn: Boolean,
            val fieldNm: String,
            val sourceColumn: String?
        )

        val rows = sql.map { row, _ ->
            FlatRow(
                tstCd = row.get("tst_cd", String::class.java)!!,
                useYn = row.get("use_yn", Boolean::class.java)!!,
                fieldCd = row.get("field_cd", String::class.java)!!,
                requiredYn = row.get("required_yn", Boolean::class.java) ?: false,
                fieldNm = row.get("field_nm", String::class.java)!!,
                sourceColumn = row.get("source_column", String::class.java)
            )
        }
            .all()
            .asFlow()
            .toList()

        return rows
            .groupBy { it.tstCd }
            .map { (tstCd, group) ->
                LimsSendRuleInfo(
                    tstCd = tstCd,
                    useYn = group.first().useYn,
                    requiredFields = group.map { row ->
                        LimsSendFieldInfo(
                            fieldCd = row.fieldCd,
                            fieldNm = row.fieldNm,
                            sourceColumn = row.sourceColumn,
                            requiredYn = row.requiredYn
                        )
                    }
                )
            }
    }
}
