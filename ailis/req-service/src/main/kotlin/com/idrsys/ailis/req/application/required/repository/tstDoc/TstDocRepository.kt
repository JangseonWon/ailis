package com.idrsys.ailis.req.application.required.repository.tstDoc

import com.idrsys.ailis.req.domain.model.TstDoc

/**
 * 검사의뢰 제출서류 CUD 전용 포트.
 *
 * UPDATE 성격의 연산은 만들지 않는다. LIMS 매핑은 "추가" 아니면 "삭제"뿐이므로
 * 문서 내용이 바뀌면 삭제 후 재등록으로 표현된다.
 */
interface TstDocRepository {

    /** 신규 매핑 1건 저장. 중복은 rbs_tst_doc_uk1 이 막으므로 호출 전에 멱등 확인을 해야 한다. */
    suspend fun insert(tstDoc: TstDoc): TstDoc

    /**
     * 소프트 삭제(use_yn = false).
     *
     * 물리 삭제하지 않는 이유는 감사 추적이다. S3 객체는 LIMS 소유이므로 건드리지 않는다.
     *
     * @return 실제로 갱신된 행 수
     */
    suspend fun softDeleteByIds(tstDocIds: List<String>, updater: String): Int
}
