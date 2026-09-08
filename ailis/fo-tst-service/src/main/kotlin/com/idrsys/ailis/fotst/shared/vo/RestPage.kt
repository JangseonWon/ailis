package com.idrsys.ailis.fotst.shared.vo

import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable

data class RestPage<T>(
    val content: List<T>,
    val totalElements: Long,
    val totalPages: Int,
    val size: Int,
    val number: Int,
    val first: Boolean,
    val last: Boolean,
    val empty: Boolean,
    val numberOfElements: Int,
) {
    fun toPageImpl(pageable: Pageable): PageImpl<T> = PageImpl(content, pageable, totalElements)
}
