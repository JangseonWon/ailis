package com.idrsys.ailis.sales.adapter.repository.collection

import com.idrsys.ailis.sales.application.dto.response.CollectionLedgerTransaction
import com.idrsys.ailis.sales.application.required.repository.collection.CollectionLedgerRepository
import com.idrsys.ailis.sales.domain.model.CollectionLedger
import com.idrsys.ailis.sales.generated.jooq.SalesScm
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import org.jooq.DSLContext
import org.jooq.impl.DSL
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.math.BigDecimal
import java.time.LocalDate

@Repository
class CollectionLedgerRepositoryImpl(
    private val collectionLedgerDataRepository: CollectionLedgerDataRepository,
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : CollectionLedgerRepository {

    // Basic CRUD operations (delegated to Spring Data R2DBC)
    override suspend fun save(collectionLedger: CollectionLedger): CollectionLedger {
        return collectionLedgerDataRepository.save(collectionLedger)
    }

    override suspend fun findById(id: String): CollectionLedger? {
        return collectionLedgerDataRepository.findById(id)
    }

    override suspend fun delete(collectionLedger: CollectionLedger) {
        collectionLedgerDataRepository.delete(collectionLedger)
    }

    override fun findByCustCdOrderByColbillDtAsc(
        custCd: String,
    ): Flow<CollectionLedger> {
        return collectionLedgerDataRepository.findByCustCd(custCd)
    }

    override fun findLedgerTransactionsWithBalance(custCds: List<String>, rprsCustCd: String): Flow<CollectionLedgerTransaction> {
        val cl = SalesScm.SALES_SCM.SBL_COLLEDGER
        val cb = SalesScm.SALES_SCM.SBL_COLBILL
        val cm = SalesScm.SALES_SCM.SCS_CUST_MST

        // 서브쿼리: 거래처별 + 날짜 + 구분코드별 집계
        val summary = dslContext
            .select(
                cl.CUST_CD.`as`("cust_cd"),
                cl.COLBILL_DT.`as`("colbill_dt"),
                cl.COLBILL_DIV_CD.`as`("colbill_div_cd"),
                DSL.max(cl.COLLEDGER_ID).`as`("colledger_id"),
                DSL.sum(cl.COLBILL_AMT).`as`("colbill_amt"),
                DSL.sum(
                    DSL.case_()
                        .`when`(cl.COLBILL_DIV_CD.eq("0"), cl.COLBILL_AMT)
                        .otherwise(BigDecimal.ZERO)
                ).`as`("demand"),
                DSL.sum(
                    DSL.case_()
                        .`when`(cl.COLBILL_DIV_CD.eq("1"), cl.COLBILL_AMT)
                        .otherwise(BigDecimal.ZERO)
                ).`as`("collect"),
                DSL.sum(
                    DSL.case_()
                        .`when`(cl.COLBILL_DIV_CD.eq("0"), cl.COLBILL_AMT)
                        .otherwise(BigDecimal.ZERO)
                ).minus(
                    DSL.sum(
                        DSL.case_()
                            .`when`(cl.COLBILL_DIV_CD.eq("1"), cl.COLBILL_AMT)
                            .otherwise(BigDecimal.ZERO)
                    )
                ).`as`("rest"),
                DSL.max(cl.COLBILL_ITEM_NM).`as`("colbill_item_nm"),
                DSL.field(
                    DSL.select(cb.ADVRECE_YN)
                        .from(cb)
                        .where(cb.COLLEDGER_ID.eq(DSL.max(cl.COLLEDGER_ID)))
                        .limit(1)
                ).`as`("advrece_yn")
            )
            .from(cl)
            .where(cl.CUST_CD.`in`(custCds.map { DSL.inline(it) }))
            .groupBy(cl.CUST_CD, cl.COLBILL_DT, cl.COLBILL_DIV_CD)
            .orderBy(
                DSL.field("colbill_dt"),
                DSL.field("colbill_div_cd"),
                DSL.field("cust_cd")
            )

        // 메인 쿼리: 누적 잔액 계산 + 거래처명 조인
        val finalQuery = dslContext
            .select(
                DSL.field("sub.colledger_id", String::class.java),
                DSL.field("sub.cust_cd", String::class.java),
                cm.CUST_NM.`as`("cust_nm"),
                DSL.case_()
                    .`when`(DSL.field("sub.cust_cd").eq(DSL.inline(rprsCustCd)), DSL.inline(true))
                    .otherwise(DSL.inline(false))
                    .`as`("is_rprs"),
                DSL.field("sub.colbill_div_cd", String::class.java),
                DSL.case_()
                    .`when`(DSL.field("sub.colbill_div_cd").eq("0"), DSL.inline("청구"))
                    .otherwise(DSL.inline("수금"))
                    .`as`("colbill_div_nm"),
                DSL.field("sub.colbill_dt", LocalDate::class.java),
                DSL.field("sub.colbill_amt", BigDecimal::class.java),
                DSL.field("sub.demand", BigDecimal::class.java),
                DSL.field("sub.collect", BigDecimal::class.java),
                DSL.sum(DSL.field("sub.rest", BigDecimal::class.java))
                    .over()
                    .orderBy(
                        DSL.field("sub.colbill_dt"),
                        DSL.field("sub.colbill_div_cd"),
                        DSL.field("sub.cust_cd")
                    )
                    .`as`("balance"),
                DSL.field("sub.colbill_item_nm", String::class.java),
                DSL.field("sub.advrece_yn", Boolean::class.java)
            )
            .from(summary.asTable("sub"))
            .leftJoin(cm).on(cm.CUST_CD.eq(DSL.field("sub.cust_cd", String::class.java)))
            .orderBy(
                DSL.field("sub.colbill_dt"),
                DSL.field("sub.colbill_div_cd"),
                DSL.field("sub.cust_cd")
            )

        var executeSpec = databaseClient.sql { finalQuery.sql }
        finalQuery.bindValues.forEachIndexed { index, value ->
            if (value != null) {
                executeSpec = executeSpec.bind(index, value)
            } else {
                executeSpec = executeSpec.bindNull(index, String::class.java)
            }
        }

        return executeSpec
            .fetch()
            .all()
            .map { row -> toCollectionLedgerTransaction(row) }
            .asFlow()
    }

    /**
     * 수금 원장(div=1) 행을 거래처+날짜 기준으로 집계하여 반환.
     * sbl_colbill_detail 이 존재하면 거래처별(대표/부속)로 분리하고,
     * detail 이 없는 건(현금·어음 단건, 구형 분할)은 colledger 원본 custCd(대표)로 폴백한다.
     * 잔액, custNm, isRprs 는 서비스 레이어에서 채운다.
     */
    override suspend fun findCollectionTransactionRows(custCds: List<String>): List<CollectionLedgerTransaction> {
        if (custCds.isEmpty()) return emptyList()

        val cl = SalesScm.SALES_SCM.SBL_COLLEDGER
        val cb = SalesScm.SALES_SCM.SBL_COLBILL
        val cd = SalesScm.SALES_SCM.SBL_COLBILL_DETAIL

        // detail 있으면 거래처별 cust_cd, 없으면 colledger 대표 custCd 폴백
        val effCustCd = DSL.coalesce(cd.CUST_CD, cl.CUST_CD)

        val query = dslContext
            .select(
                effCustCd.`as`("eff_cust_cd"),
                cl.COLBILL_DT.`as`("colbill_dt"),
                DSL.max(cl.COLLEDGER_ID).`as`("colledger_id"),
                // detail 있으면 거래처별 분배액, 없으면 colledger 합계액
                DSL.sum(DSL.coalesce(cd.PAY_AMT, cl.COLBILL_AMT)).`as`("colbill_amt"),
                DSL.max(cl.COLBILL_ITEM_NM).`as`("colbill_item_nm"),
                DSL.field(
                    DSL.select(cb.ADVRECE_YN)
                        .from(cb)
                        .where(cb.COLLEDGER_ID.eq(DSL.max(cl.COLLEDGER_ID)))
                        .limit(1)
                ).`as`("advrece_yn")
            )
            .from(cl)
            .leftJoin(cb).on(cb.COLLEDGER_ID.eq(cl.COLLEDGER_ID))
            .leftJoin(cd).on(cd.COLBILL_ID.eq(cb.COLBILL_ID))
            .where(
                cl.CUST_CD.`in`(custCds.map { DSL.inline(it) })
                    .and(cl.COLBILL_DIV_CD.eq(DSL.inline(CollectionLedger.DIV_COLLECTION)))
            )
            .groupBy(effCustCd, cl.COLBILL_DT)
            .orderBy(cl.COLBILL_DT.asc(), effCustCd.asc())

        var executeSpec = databaseClient.sql { query.sql }
        query.bindValues.forEachIndexed { index, value ->
            if (value != null) {
                executeSpec = executeSpec.bind(index, value)
            } else {
                executeSpec = executeSpec.bindNull(index, String::class.java)
            }
        }

        return executeSpec
            .fetch()
            .all()
            .map { row ->
                val custCd = row["eff_cust_cd"] as String
                val colledgerId = row["colledger_id"] as String
                CollectionLedgerTransaction(
                    // 같은 colledger가 여러 거래처로 분리될 수 있으므로 행마다 고유 ID 생성
                    // (청구 가상 ID "${colledgerId}-${custCd}" 패턴과 동일)
                    colledgerId = "$colledgerId-$custCd",
                    custCd = custCd,
                    custNm = null,
                    isRprs = false,
                    colbillDt = row["colbill_dt"] as LocalDate,
                    division = "수금",
                    colbillItemNm = row["colbill_item_nm"] as? String,
                    colbillAmt = row["colbill_amt"] as BigDecimal,
                    demandAmt = BigDecimal.ZERO,
                    collectAmt = row["colbill_amt"] as BigDecimal,
                    balance = BigDecimal.ZERO,
                    advreceYn = row["advrece_yn"] as? Boolean ?: false
                )
            }
            .asFlow()
            .toList()
    }

    private fun toCollectionLedgerTransaction(row: Map<String, Any>): CollectionLedgerTransaction {
        return CollectionLedgerTransaction(
            colledgerId = row["colledger_id"] as String,
            custCd = row["cust_cd"] as String,
            custNm = row["cust_nm"] as? String,
            isRprs = row["is_rprs"] as? Boolean ?: false,
            colbillDt = row["colbill_dt"] as LocalDate,
            division = row["colbill_div_nm"] as String,
            colbillItemNm = row["colbill_item_nm"] as? String,
            colbillAmt = row["colbill_amt"] as BigDecimal,
            demandAmt = row["demand"] as BigDecimal,
            collectAmt = row["collect"] as BigDecimal,
            balance = row["balance"] as BigDecimal,
            advreceYn = row["advrece_yn"] as? Boolean ?: false
        )
    }

}
