package com.idrsys.ailis.req.adapter.repository.tstDoc

import com.idrsys.ailis.req.adapter.persistence.mapper.toTstDocInfo
import com.idrsys.ailis.req.application.dto.query.TstDocInfo
import com.idrsys.ailis.req.application.required.repository.tstDoc.TstDocCustomRepository
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactive.awaitFirstOrNull
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.LocalDate

/**
 * 검사의뢰 제출서류 조회 구현.
 *
 * jOOQ 생성 클래스를 쓰지 않고 raw SQL + named 바인딩을 쓰는 이유
 *   이 프로젝트의 jOOQ 클래스는 dev DB 에 접속해 생성한 뒤 `src/main/generated` 에 커밋하는 방식이다.
 *   rbs_tst_doc 은 신규 테이블이라 아직 DB 에 없어 생성 클래스가 존재하지 않는다.
 *   DDL 적용 후 `./gradlew generateJooq` 를 돌리면 RbsTstDoc 클래스가 생기므로,
 *   그때 다른 리포지토리와 동일한 jOOQ DSL 방식으로 옮길 수 있다.
 *   raw SQL + named 바인딩은 req-service CLAUDE.md 가 예시로 제시한 방식이므로 규약 위반이 아니다.
 *
 * 모든 조회에 use_yn = true 를 붙인다. 소프트 삭제 필터를 호출측에 노출하지 않는다.
 */
@Repository
class TstDocCustomRepositoryImpl(
    private val databaseClient: DatabaseClient
) : TstDocCustomRepository {

    companion object {
        /** 조회에 공통으로 쓰는 컬럼 목록. SELECT * 를 피해 컬럼 추가 시 매퍼와 어긋나지 않게 한다. */
        private const val COLUMNS = """
            tst_doc_id, tst_req_dt, tst_req_no, tst_cd, doc_div_cd, doc_seq,
            bucket_nm, obj_key, obj_ver_id, org_file_nm, file_ext, file_size,
            mime_type_cd, map_user, map_dtime, create_dtime
        """
    }

    override suspend fun findByTstReq(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String?
    ): List<TstDocInfo> {
        // 분기
        //   [1] tstCd == null : 해당 의뢰의 모든 문서(의뢰 단위 + 아이템 단위 전부)
        //   [2] tstCd != null : 의뢰 단위 문서(tst_cd IS NULL) + 그 검사코드 문서만
        //       검사코드로 필터할 때 의뢰 단위 문서를 빼면 안 된다.
        //       의뢰서는 검사코드 없이 의뢰에 붙는 것이 정상이기 때문이다.
        val tstCdCondition = if (tstCd == null) "" else " AND (tst_cd IS NULL OR tst_cd = :tstCd)"

        val sql = """
            SELECT $COLUMNS
              FROM tst_scm.rbs_tst_doc
             WHERE tst_req_dt = :tstReqDt
               AND tst_req_no = :tstReqNo
               AND use_yn = true
                   $tstCdCondition
             ORDER BY doc_div_cd, doc_seq, create_dtime
        """.trimIndent()

        var spec = databaseClient.sql(sql)
            .bind("tstReqDt", tstReqDt)
            .bind("tstReqNo", tstReqNo)
        if (tstCd != null) {
            spec = spec.bind("tstCd", tstCd)
        }

        return spec.map { row, _ -> row.toTstDocInfo() }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun findByTstReqPairs(pairs: List<Pair<LocalDate, Long>>): List<TstDocInfo> {
        if (pairs.isEmpty()) return emptyList()

        // (의뢰일자, 의뢰번호) 복합키를 OR 로 묶는다.
        // 파라미터를 :d0/:n0, :d1/:n1 ... 로 직접 펼쳐 컬렉션 바인딩에 의존하지 않는다.
        val pairConditions = pairs.indices.joinToString(" OR ") { "(tst_req_dt = :d$it AND tst_req_no = :n$it)" }

        val sql = """
            SELECT $COLUMNS
              FROM tst_scm.rbs_tst_doc
             WHERE use_yn = true
               AND ($pairConditions)
             ORDER BY tst_req_dt, tst_req_no, doc_div_cd, doc_seq
        """.trimIndent()

        var spec = databaseClient.sql(sql)
        pairs.forEachIndexed { index, (tstReqDt, tstReqNo) ->
            spec = spec.bind("d$index", tstReqDt).bind("n$index", tstReqNo)
        }

        return spec.map { row, _ -> row.toTstDocInfo() }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun findById(tstDocId: String): TstDocInfo? {
        val sql = """
            SELECT $COLUMNS
              FROM tst_scm.rbs_tst_doc
             WHERE tst_doc_id = :tstDocId
               AND use_yn = true
        """.trimIndent()

        return databaseClient.sql(sql)
            .bind("tstDocId", tstDocId)
            .map { row, _ -> row.toTstDocInfo() }
            .one()
            .awaitFirstOrNull()
    }

    override suspend fun findByObjectCoordinate(
        bucketNm: String,
        objKey: String,
        objVerId: String?
    ): TstDocInfo? {
        // rbs_tst_doc_uk1 과 동일한 기준으로 비교해야 멱등 판정이 인덱스와 어긋나지 않는다.
        // null 을 바인딩하면 PostgreSQL 이 coalesce 안에서 타입을 추론하지 못할 수 있으므로
        // 애플리케이션에서 빈 문자열로 정규화해 넘긴다.
        val sql = """
            SELECT $COLUMNS
              FROM tst_scm.rbs_tst_doc
             WHERE bucket_nm = :bucketNm
               AND obj_key = :objKey
               AND coalesce(obj_ver_id, '') = :objVerKey
               AND use_yn = true
        """.trimIndent()

        return databaseClient.sql(sql)
            .bind("bucketNm", bucketNm)
            .bind("objKey", objKey)
            .bind("objVerKey", objVerId ?: "")
            .map { row, _ -> row.toTstDocInfo() }
            .one()
            .awaitFirstOrNull()
    }

    override suspend fun findForDelete(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        objectKeys: List<String>
    ): List<TstDocInfo> {
        // 분기
        //   [1] objectKeys 비어 있음 : 해당 의뢰의 전체 문서가 대상 (매핑 일괄 해제)
        //   [2] objectKeys 있음      : 지정된 S3 키만 대상
        //
        // IN 절은 컬렉션 바인딩에 의존하지 않고 :k0, :k1 ... 로 직접 펼친다.
        // jOOQ bindValues 경로에서 리스트가 단일 파라미터로 묶여 IN (:1) 이 되는 사고가 있었고,
        // 명시적으로 펼치면 그런 여지가 없다.
        val keyParams = objectKeys.indices.joinToString(", ") { ":k$it" }
        val keyCondition = if (objectKeys.isEmpty()) "" else " AND obj_key IN ($keyParams)"

        val sql = """
            SELECT $COLUMNS
              FROM tst_scm.rbs_tst_doc
             WHERE tst_req_dt = :tstReqDt
               AND tst_req_no = :tstReqNo
               AND use_yn = true
                   $keyCondition
             ORDER BY doc_div_cd, doc_seq
        """.trimIndent()

        var spec = databaseClient.sql(sql)
            .bind("tstReqDt", tstReqDt)
            .bind("tstReqNo", tstReqNo)
        objectKeys.forEachIndexed { index, key -> spec = spec.bind("k$index", key) }

        return spec.map { row, _ -> row.toTstDocInfo() }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun findMaxDocSeq(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String?,
        docDivCd: String
    ): Int {
        // tst_cd 가 nullable 이라 `= :tstCd` 로는 NULL 행이 잡히지 않는다.
        // coalesce 로 정규화해 의뢰 단위(null)와 아이템 단위를 같은 방식으로 비교한다.
        val sql = """
            SELECT coalesce(max(doc_seq), 0) AS max_seq
              FROM tst_scm.rbs_tst_doc
             WHERE tst_req_dt = :tstReqDt
               AND tst_req_no = :tstReqNo
               AND doc_div_cd = :docDivCd
               AND coalesce(tst_cd, '') = :tstCdKey
               AND use_yn = true
        """.trimIndent()

        return databaseClient.sql(sql)
            .bind("tstReqDt", tstReqDt)
            .bind("tstReqNo", tstReqNo)
            .bind("docDivCd", docDivCd)
            .bind("tstCdKey", tstCd ?: "")
            .map { row, _ -> row.get("max_seq", Integer::class.javaObjectType)?.toInt() ?: 0 }
            .one()
            .awaitFirstOrNull()
            ?: 0
    }
}
