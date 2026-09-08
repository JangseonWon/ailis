package com.idrsys.ailis.req.adapter.persistence.condition

import com.idrsys.ailis.req.domain.enums.TstDocDivision
import org.jooq.Condition
import org.jooq.Field
import org.jooq.impl.DSL
import org.jooq.impl.SQLDataType
import java.time.LocalDate

/**
 * 의뢰서/동의서 등록여부 판정용 jOOQ 조건 조각.
 *
 * 왜 이 파일이 필요한가
 *   기존에는 `rbs_patient.req_reg_yn` / `agmt_reg_yn` 플래그로 등록여부를 판정했다.
 *   그런데 그 플래그는 i-MED 수신, FO 의뢰 저장, BO 저장 등 여러 주체가 각자 갱신하고 있어
 *   S3 매핑 상태와 어긋난다. 그래서 판정 기준을 `tst_scm.rbs_tst_doc` 존재 여부로 옮겼다.
 *   이제 그 플래그는 읽지도 쓰지도 않는다.
 *
 * 왜 jOOQ 생성 클래스를 쓰지 않는가
 *   rbs_tst_doc 은 신규 테이블이라 아직 생성 클래스가 없다.
 *   DDL 적용 후 `./gradlew generateJooq` 를 돌리면 RBS_TST_DOC 이 생기므로 그때 교체할 수 있다.
 *
 * 통합문서 주의
 *   `TST_REQ_DOC_12`(통합문서)는 의뢰서와 동의서 합본이라 **양쪽 판정에 모두 포함**된다.
 *   이 규칙은 [TstDocDivision] 에 정의되어 있고 여기서는 그 목록을 그대로 쓴다.
 *   화면·쿼리마다 코드를 직접 나열하면 반드시 한 곳에서 빠지므로 하드코딩하지 않는다.
 */
internal object TstDocConditions {

    private val TST_DOC_TABLE = DSL.table(DSL.name("tst_scm", "rbs_tst_doc"))

    /**
     * 상관 서브쿼리라 컬럼을 반드시 테이블명으로 수식해야 한다.
     * rbs_patient 와 rbs_tst_doc 둘 다 tst_req_dt / tst_req_no 를 갖고 있어
     * 수식하지 않으면 모호성 오류가 난다.
     */
    private val DOC_TST_REQ_DT: Field<LocalDate> =
        DSL.field(DSL.name("tst_scm", "rbs_tst_doc", "tst_req_dt"), SQLDataType.LOCALDATE)

    private val DOC_TST_REQ_NO: Field<Long> =
        DSL.field(DSL.name("tst_scm", "rbs_tst_doc", "tst_req_no"), SQLDataType.BIGINT)

    private val DOC_DIV_CD: Field<String> =
        DSL.field(DSL.name("tst_scm", "rbs_tst_doc", "doc_div_cd"), SQLDataType.VARCHAR)

    private val DOC_USE_YN: Field<Boolean> =
        DSL.field(DSL.name("tst_scm", "rbs_tst_doc", "use_yn"), SQLDataType.BOOLEAN)

    /** 의뢰서(또는 통합문서)가 등록되어 있는지 */
    fun requestFormExists(
        outerTstReqDt: Field<LocalDate>,
        outerTstReqNo: Field<Long>
    ): Condition = docExists(outerTstReqDt, outerTstReqNo, TstDocDivision.requestFormCodes)

    /** 동의서(또는 통합문서)가 등록되어 있는지 */
    fun consentFormExists(
        outerTstReqDt: Field<LocalDate>,
        outerTstReqNo: Field<Long>
    ): Condition = docExists(outerTstReqDt, outerTstReqNo, TstDocDivision.consentFormCodes)

    private fun docExists(
        outerTstReqDt: Field<LocalDate>,
        outerTstReqNo: Field<Long>,
        docDivCodes: List<String>
    ): Condition =
        DSL.exists(
            DSL.selectOne()
                .from(TST_DOC_TABLE)
                .where(DOC_TST_REQ_DT.eq(outerTstReqDt))
                .and(DOC_TST_REQ_NO.eq(outerTstReqNo))
                .and(DOC_USE_YN.isTrue)
                // DSL.inline 을 쓰는 이유: 이 프로젝트의 R2DBC 바인딩 패턴
                // (query.bindValues.forEachIndexed)은 리스트를 여러 파라미터로 펼치지 못한다.
                // 코드값은 우리 enum 에서 오는 상수이므로 인라인해도 안전하다.
                .and(DOC_DIV_CD.`in`(docDivCodes.map { DSL.inline(it) }))
        )
}
