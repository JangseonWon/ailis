package com.idrsys.ailis.req.adapter.repository.tstDoc

import com.idrsys.ailis.req.application.required.repository.tstDoc.TstDocRepository
import com.idrsys.ailis.req.domain.model.TstDoc
import kotlinx.coroutines.reactor.awaitSingle
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

/**
 * 검사의뢰 제출서류 CUD 구현.
 *
 * raw SQL 을 쓰는 이유는 [TstDocCustomRepositoryImpl] 의 주석과 같다(jOOQ 생성 클래스 미존재).
 */
@Repository
class TstDocRepositoryImpl(
    private val databaseClient: DatabaseClient
) : TstDocRepository {

    override suspend fun insert(tstDoc: TstDoc): TstDoc {
        val sql = """
            INSERT INTO tst_scm.rbs_tst_doc (
                tst_doc_id, tst_req_dt, tst_req_no, tst_cd, doc_div_cd, doc_seq,
                bucket_nm, obj_key, obj_ver_id, org_file_nm, file_ext, file_size,
                mime_type_cd, map_user, map_dtime, use_yn,
                creator, create_dtime, updater, update_dtime
            ) VALUES (
                :tstDocId, :tstReqDt, :tstReqNo, :tstCd, :docDivCd, :docSeq,
                :bucketNm, :objKey, :objVerId, :orgFileNm, :fileExt, :fileSize,
                :mimeTypeCd, :mapUser, :mapDtime, :useYn,
                :creator, :createDtime, :updater, :updateDtime
            )
        """.trimIndent()

        // nullable 컬럼은 bind() 에 null 을 넘길 수 없어 bindNull() 로 타입을 명시해야 한다.
        var spec = databaseClient.sql(sql)
            .bind("tstDocId", tstDoc.tstDocId)
            .bind("tstReqDt", tstDoc.tstReqDt)
            .bind("tstReqNo", tstDoc.tstReqNo)
            .bind("docDivCd", tstDoc.docDivCd)
            .bind("docSeq", tstDoc.docSeq)
            .bind("bucketNm", tstDoc.bucketNm)
            .bind("objKey", tstDoc.objKey)
            .bind("useYn", tstDoc.useYn)
            .bind("creator", tstDoc.creator)
            .bind("createDtime", tstDoc.createDtime)
            .bind("updater", tstDoc.updater)
            .bind("updateDtime", tstDoc.updateDtime)

        spec = spec.bindNullable("tstCd", tstDoc.tstCd, String::class.java)
        spec = spec.bindNullable("objVerId", tstDoc.objVerId, String::class.java)
        spec = spec.bindNullable("orgFileNm", tstDoc.orgFileNm, String::class.java)
        spec = spec.bindNullable("fileExt", tstDoc.fileExt, String::class.java)
        spec = spec.bindNullable("fileSize", tstDoc.fileSize, Long::class.javaObjectType)
        spec = spec.bindNullable("mimeTypeCd", tstDoc.mimeTypeCd, String::class.java)
        spec = spec.bindNullable("mapUser", tstDoc.mapUser, String::class.java)
        spec = spec.bindNullable("mapDtime", tstDoc.mapDtime, LocalDateTime::class.java)

        spec.fetch().rowsUpdated().awaitSingle()
        return tstDoc
    }

    override suspend fun softDeleteByIds(tstDocIds: List<String>, updater: String): Int {
        if (tstDocIds.isEmpty()) return 0

        // IN 절은 컬렉션 바인딩에 의존하지 않고 명시적으로 펼친다.
        val idParams = tstDocIds.indices.joinToString(", ") { ":id$it" }

        val sql = """
            UPDATE tst_scm.rbs_tst_doc
               SET use_yn = false,
                   updater = :updater,
                   update_dtime = :updateDtime
             WHERE tst_doc_id IN ($idParams)
               AND use_yn = true
        """.trimIndent()

        var spec = databaseClient.sql(sql)
            .bind("updater", updater)
            .bind("updateDtime", LocalDateTime.now())
        tstDocIds.forEachIndexed { index, id -> spec = spec.bind("id$index", id) }

        return spec.fetch().rowsUpdated().awaitSingle().toInt()
    }
}

/**
 * null 이면 [DatabaseClient.GenericExecuteSpec.bindNull], 아니면 bind 를 호출한다.
 *
 * Spring 의 bind() 는 null 을 허용하지 않아 매 컬럼마다 if 문을 쓰게 되는데,
 * INSERT 컬럼이 20개라 가독성이 크게 떨어지므로 확장 함수로 감쌌다.
 */
private fun DatabaseClient.GenericExecuteSpec.bindNullable(
    name: String,
    value: Any?,
    type: Class<*>
): DatabaseClient.GenericExecuteSpec =
    if (value != null) this.bind(name, value) else this.bindNull(name, type)
