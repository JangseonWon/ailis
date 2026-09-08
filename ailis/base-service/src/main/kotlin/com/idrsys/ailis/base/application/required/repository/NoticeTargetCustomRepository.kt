package com.idrsys.ailis.base.application.required.repository

import com.idrsys.ailis.base.domain.model.NoticeTarget
import kotlinx.coroutines.flow.Flow

interface NoticeTargetCustomRepository {

    suspend fun save(noticeTarget: NoticeTarget): NoticeTarget

    fun findByNotiId(notiId: Long): Flow<NoticeTarget>

    suspend fun deleteByNotiId(notiId: Long)
}
