package com.idrsys.ailis.base.application.dto.request.bzval



data class BzValSearchParam(
    val keyword: String? = null,
    val cateCd: String? = null,
    val searchType: SearchType = SearchType.ALL,
    val useYn: Boolean? = true
) {
    enum class SearchType {
        ALL,         // 전체 검색 (bz_val_id, item_val01~10)
        BZ_VAL_ID,   // 업무기준데이터 ID
        ITEM_VAL,    // 항목값 (item_val01~10)
        CATE_CD      // 분류코드
    }
}
