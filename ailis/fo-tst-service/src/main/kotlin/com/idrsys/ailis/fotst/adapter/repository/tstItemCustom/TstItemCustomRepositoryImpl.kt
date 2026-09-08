package com.idrsys.ailis.fotst.adapter.repository.tstItemCustom

import com.idrsys.ailis.fotst.application.dto.query.TatInfo
import com.idrsys.ailis.fotst.application.required.external.SalesServicePort
import com.idrsys.ailis.fotst.application.required.repository.tstItemCustom.TstItemCustomRepository
import com.idrsys.ailis.fotst.domain.model.RbsTstItem
import com.idrsys.ailis.fotst.generated.jooq.tables.BtsItem.BTS_ITEM
import com.idrsys.ailis.fotst.generated.jooq.tables.BtsStndCharge.BTS_STND_CHARGE
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import org.jooq.DSLContext
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.math.BigDecimal
import java.time.LocalDate

private data class StandardChargeInfo(
    val tstCd: String,
    val stndPrice: BigDecimal,
    val insurePrice: BigDecimal,
    val supval: BigDecimal,
    val addtax: BigDecimal
)

private data class CustomerChargeInfo(
    val custCd: String,
    val tstCd: String,
    val crcyCd: String,
    val specialCharge: BigDecimal,
    val supval: BigDecimal,
    val addtax: BigDecimal
)

@Repository
class TstItemCustomRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient,
    private val salesServicePort: SalesServicePort
) : TstItemCustomRepository {

    override suspend fun fetchAndApplyCharges(tstItems: List<RbsTstItem>, custCd: String, tstReqDt: LocalDate) {
        if (tstItems.isEmpty()) return

        val tstCds = tstItems.map { it.tstCd }.distinct()

        val standardChargeMap = fetchActiveCharges(tstCds)
        val customerChargeMap = fetchCustomerCharges(custCd, tstCds, tstReqDt)

        tstItems.forEach { tstItem ->
            val standardCharge = standardChargeMap[tstItem.tstCd]
            if (standardCharge != null) {
                tstItem.applyCharges(
                    stndPrice = standardCharge.stndPrice,
                    insurePrice = standardCharge.insurePrice,
                    crcyCd = "CRCY_KRW",
                    demandCharge = standardCharge.stndPrice,
                    supval = standardCharge.supval,
                    addtax = standardCharge.addtax
                )

                val customerCharge = customerChargeMap[tstItem.tstCd]
                if (customerCharge != null) {
                    tstItem.applyCustomerChargeOverride(
                        crcyCd = customerCharge.crcyCd,
                        demandCharge = customerCharge.specialCharge,
                        supval = customerCharge.supval,
                        addtax = customerCharge.addtax
                    )
                }
            }
        }
    }

    override suspend fun findTatInfoMap(tstCds: List<String>, tstReqDt: LocalDate): Map<String, TatInfo> {
        if (tstCds.isEmpty()) return emptyMap()

        val query = dslContext
            .select(
                BTS_ITEM.TST_CD,
                BTS_ITEM.TST_TATDAY,
                BTS_ITEM.TST_DAYWEEK
            )
            .distinctOn(BTS_ITEM.TST_CD)
            .from(BTS_ITEM)
            .where(BTS_ITEM.TST_CD.`in`(tstCds))
            .and(BTS_ITEM.USE_YN.isTrue)
            .and(BTS_ITEM.TST_DAYWEEK.isNotNull)
            .and(BTS_ITEM.TST_TATDAY.isNotNull)
            .and(BTS_ITEM.START_DT.lessOrEqual(tstReqDt))
            .and(BTS_ITEM.END_DT.greaterOrEqual(tstReqDt))
            .orderBy(BTS_ITEM.TST_CD.asc(), BTS_ITEM.START_DT.desc())

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ ->
                val tstCd = row.get("tst_cd", String::class.java)!!
                val tatday = row.get("tst_tatday", Integer::class.java)!!.toInt()
                val dayweek = row.get("tst_dayweek", String::class.java)!!
                tstCd to TatInfo(tstTatday = tatday, tstDayweek = dayweek)
            }
            .all()
            .asFlow()
            .toList()
            .toMap()
    }

    private suspend fun fetchActiveCharges(tstCds: List<String>): Map<String, StandardChargeInfo> {
        if (tstCds.isEmpty()) return emptyMap()

        val today = LocalDate.now()

        val query = dslContext.select(
            BTS_STND_CHARGE.TST_CD,
            BTS_STND_CHARGE.STND_PRICE,
            BTS_STND_CHARGE.INSURE_PRICE,
            BTS_STND_CHARGE.SUPVAL,
            BTS_STND_CHARGE.ADDTAX
        )
            .from(BTS_STND_CHARGE)
            .where(BTS_STND_CHARGE.TST_CD.`in`(tstCds))
            .and(BTS_STND_CHARGE.APPLY_START_DT.lessOrEqual(today))
            .and(BTS_STND_CHARGE.APPLY_END_DT.greaterOrEqual(today))
            .orderBy(
                BTS_STND_CHARGE.TST_CD.asc(),
                BTS_STND_CHARGE.APPLY_START_DT.desc(),
                BTS_STND_CHARGE.APPLY_END_DT.desc()
            )

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        val allCharges = sql
            .map { row, _ ->
                StandardChargeInfo(
                    tstCd = row.get("tst_cd", String::class.java)!!,
                    stndPrice = row.get("stnd_price", BigDecimal::class.java) ?: BigDecimal.ZERO,
                    insurePrice = row.get("insure_price", BigDecimal::class.java) ?: BigDecimal.ZERO,
                    supval = row.get("supval", BigDecimal::class.java) ?: BigDecimal.ZERO,
                    addtax = row.get("addtax", BigDecimal::class.java) ?: BigDecimal.ZERO
                )
            }
            .all()
            .asFlow()
            .toList()

        return allCharges
            .groupBy { it.tstCd }
            .mapValues { (_, charges) -> charges.first() }
    }

    private suspend fun fetchCustomerCharges(
        custCd: String,
        tstCds: List<String>,
        tstReqDt: LocalDate
    ): Map<String, CustomerChargeInfo> {
        if (tstCds.isEmpty()) return emptyMap()

        val custCharges = try {
            salesServicePort.getCustCharges(
                custCds = listOf(custCd),
                tstCds = tstCds,
                startDt = tstReqDt,
                endDt = tstReqDt
            ) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }

        return custCharges
            .filter { it.tstCd != null }
            .associate { charge ->
                charge.tstCd!! to CustomerChargeInfo(
                    custCd = charge.custCd,
                    tstCd = charge.tstCd,
                    crcyCd = charge.crcyCd ?: "CRCY_KRW",
                    specialCharge = charge.specialCharge?.toBigDecimal() ?: BigDecimal.ZERO,
                    supval = charge.supval?.toBigDecimal() ?: BigDecimal.ZERO,
                    addtax = charge.addtax?.toBigDecimal() ?: BigDecimal.ZERO
                )
            }
    }
}
