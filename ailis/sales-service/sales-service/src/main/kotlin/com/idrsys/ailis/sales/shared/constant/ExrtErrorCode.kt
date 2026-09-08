package com.idrsys.ailis.sales.shared.constant

object ExrtErrorCode {
    const val UK_DUPLICATE_CODE = "EXRT_UK_DUPLICATE"
    const val UK_DUPLICATE_MESSAGE = "동일한 기준일자/통화코드의 환율이 이미 등록되어 있습니다."

    const val NOT_FOUND_CODE = "EXRT_NOT_FOUND"
    const val NOT_FOUND_MESSAGE = "환율 정보를 찾을 수 없습니다."

    const val IN_USE_CODE = "EXRT_IN_USE"
    const val IN_USE_MESSAGE = "청구에 사용 중인 환율은 삭제할 수 없습니다."
}
