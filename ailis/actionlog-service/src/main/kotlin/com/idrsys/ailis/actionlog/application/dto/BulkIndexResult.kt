package com.idrsys.ailis.actionlog.application.dto

/**
 * ES bulk 색인 결과.
 *
 * 계정이 append-only라 create만 쓸 수 있어서, 결과를 세 가지로 나눈다.
 * 이미 존재함(409)은 재전달로 같은 문서를 다시 넣으려 한 경우라 실패가 아니라 성공으로 취급한다.
 */
data class BulkIndexResult(
    val succeeded: Int,
    val alreadyExists: Int,
    val failures: List<Failure>,
) {
    data class Failure(
        val documentId: String,
        val status: Int,
        val reason: String?,
    )
}
