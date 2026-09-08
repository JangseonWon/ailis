package com.idrsys.ailis.req.application.required.repository.tstDoc

import com.idrsys.ailis.req.application.dto.query.TstDocInfo
import java.time.LocalDate

/**
 * 검사의뢰 제출서류 조회 전용 포트.
 *
 * 프로젝트 규약상 CustomRepository 는 SELECT 만 담당한다. CUD 는 [TstDocRepository] 를 쓴다.
 * 모든 조회는 use_yn = true 만 대상으로 한다(소프트 삭제 필터를 호출측에 노출하지 않는다).
 */
interface TstDocCustomRepository {

    /**
     * 의뢰 단위 문서 목록.
     *
     * @param tstCd null 이면 해당 의뢰의 모든 문서(의뢰 단위 + 아이템 단위)를 반환한다.
     *              값이 있으면 의뢰 단위 문서(tst_cd IS NULL)와 해당 검사코드 문서만 반환한다.
     */
    suspend fun findByTstReq(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String?): List<TstDocInfo>

    /**
     * 여러 의뢰의 문서를 한 번에 조회한다.
     *
     * 의뢰서조회 화면처럼 페이지 단위로 목록을 뿌릴 때 의뢰마다 쿼리를 날리면 N+1 이 된다.
     * (의뢰일자, 의뢰번호) 쌍 목록을 받아 한 번에 가져온다.
     */
    suspend fun findByTstReqPairs(pairs: List<Pair<LocalDate, Long>>): List<TstDocInfo>

    /** 이미지/다운로드 엔드포인트에서 S3 좌표를 얻기 위해 사용한다. */
    suspend fun findById(tstDocId: String): TstDocInfo?

    /**
     * 멱등 판정용. S3 객체 좌표가 이미 등록되어 있는지 확인한다.
     *
     * DB 의 rbs_tst_doc_uk1 과 동일한 기준으로 비교해야 하므로
     * obj_ver_id 는 coalesce(obj_ver_id, '') 로 맞춘다.
     */
    suspend fun findByObjectCoordinate(bucketNm: String, objKey: String, objVerId: String?): TstDocInfo?

    /** 삭제 대상 조회. objectKeys 가 비어 있으면 해당 의뢰의 전체 문서를 반환한다. */
    suspend fun findForDelete(tstReqDt: LocalDate, tstReqNo: Long, objectKeys: List<String>): List<TstDocInfo>

    /** docSeq 자동 부여용. 해당 조합의 최대 연번을 반환하며 없으면 0 을 반환한다. */
    suspend fun findMaxDocSeq(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String?, docDivCd: String): Int
}
