package com.idrsys.ailis.req.adapter.repository.limsSendRule

import com.idrsys.ailis.req.application.dto.query.LimsSendFieldInfo
import com.idrsys.ailis.req.application.dto.query.LimsSendRuleInfo
import com.idrsys.ailis.req.application.required.repository.limsSendRule.LimsSendRuleCustomRepository
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository

@Repository
class LimsSendRuleCustomRepositoryImpl(
    private val databaseClient: DatabaseClient
) : LimsSendRuleCustomRepository {

    override suspend fun findAllRules(): List<LimsSendRuleInfo> {
        val sql = """
            SELECT m.tst_cd, m.use_yn, d.field_cd, f.field_nm, f.source_column, d.required_yn
            FROM tst_scm.bbs_lims_send_rule_m m
            LEFT JOIN tst_scm.bbs_lims_send_rule_d d ON d.lims_send_rule_id = m.lims_send_rule_id
            LEFT JOIN tst_scm.bbs_lims_send_field f ON f.field_cd = d.field_cd
            ORDER BY m.tst_cd, d.sort_ord NULLS LAST
        """.trimIndent()

        data class Row(
            val tstCd: String, val useYn: Boolean,
            val fieldCd: String?, val fieldNm: String?,
            val sourceColumn: String?, val requiredYn: Boolean?
        )

        val rows = databaseClient.sql(sql)
            .map { row, _ ->
                Row(
                    tstCd        = row.get("tst_cd", String::class.java)!!,
                    useYn        = row.get("use_yn", Boolean::class.java)!!,
                    fieldCd      = row.get("field_cd", String::class.java),
                    fieldNm      = row.get("field_nm", String::class.java),
                    sourceColumn = row.get("source_column", String::class.java),
                    requiredYn   = row.get("required_yn", Boolean::class.java)
                )
            }
            .all()
            .asFlow()
            .toList()

        return rows
            .groupBy { it.tstCd }
            .map { (tstCd, group) ->
                LimsSendRuleInfo(
                    tstCd          = tstCd,
                    useYn          = group.first().useYn,
                    requiredFields = group.mapNotNull { row ->
                        if (row.fieldCd != null && row.fieldNm != null)
                            LimsSendFieldInfo(
                                fieldCd      = row.fieldCd,
                                fieldNm      = row.fieldNm,
                                sourceColumn = row.sourceColumn,
                                requiredYn   = row.requiredYn ?: false
                            )
                        else null
                    }
                )
            }
    }
}
