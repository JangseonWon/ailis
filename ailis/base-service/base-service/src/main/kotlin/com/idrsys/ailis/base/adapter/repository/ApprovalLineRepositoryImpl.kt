package com.idrsys.ailis.base.adapter.repository

import com.idrsys.ailis.base.adapter.persistence.mapper.toApprovalLine
import com.idrsys.ailis.base.application.dto.request.approvalLine.ApprovalLineSearchParam
import com.idrsys.ailis.base.application.required.repository.ApprovalLineCustomRepository
import com.idrsys.ailis.base.domain.model.ApprovalLine
import com.idrsys.ailis.base.domain.model.User
import com.idrsys.ailis.base.generated.jooq.tables.CcoApprLine.CCO_APPR_LINE
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactive.awaitFirstOrNull
import org.jooq.DSLContext
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository

@Repository
class ApprovalLineRepositoryImpl (
  private val dslContext: DSLContext,
  private val databaseClient: DatabaseClient,
) : ApprovalLineCustomRepository {

  override suspend fun findBy(param: ApprovalLineSearchParam, user: User): Flow<ApprovalLine> {
    // 문서 유형이 같은 것만 가져오기
    var condition = CCO_APPR_LINE.APPR_DOC_TYPE_CD.eq(param.apprDocTypeCd)

    // 만약 자기자신이 테이블에 있다면 apprSeq가 더 큰 것만 가져오기
    val apprSeq = param.apprDocTypeCd?.let { findIsDeptHead(user.userId, it) }
    if (apprSeq != null) {
      condition = condition.and(CCO_APPR_LINE.APPR_SEQ.gt(apprSeq))
    }

    val query = dslContext.selectFrom(CCO_APPR_LINE)
      .where(condition)

    var sql = databaseClient.sql(query.sql)

    // bindValues 처리 (필수)
    query.bindValues.forEachIndexed { i, v ->
      sql = sql.bind(i, v)
    }

    return sql
      .map { row, _ ->
          row.toApprovalLine()
      }
      .all()
      .asFlow()
  }

  override suspend fun findIsDeptHead(userId: String, apprDocTypeCd: String): Int? {
    val query = dslContext
      .select(CCO_APPR_LINE.APPR_SEQ)
      .from(CCO_APPR_LINE)
      .where(
        CCO_APPR_LINE.APPR_DOC_TYPE_CD.eq(apprDocTypeCd)
          .and(CCO_APPR_LINE.APPR_PERSON_EMP_NO.eq(userId))
      )

    // SQL 추출
    var sql = databaseClient.sql(query.sql)

    // bindValues 처리
    query.bindValues.forEachIndexed { idx, value ->
      sql = sql.bind(idx, value)
    }

    // 단일 값 조회 → Int? 로 반환
    return sql
      .map { row, _ -> row.get(0, java.lang.Integer::class.java)?.toInt() }
      .one()
      .awaitFirstOrNull()
  }
}