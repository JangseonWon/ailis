package com.idrsys.ailis.fobase.application.service

import com.idrsys.ailis.fobase.application.dto.request.notification.NotificationSearchParam
import com.idrsys.ailis.fobase.application.dto.response.NotificationResponse
import com.idrsys.ailis.fobase.application.dto.response.NotificationSummaryResponse
import com.idrsys.ailis.fobase.application.required.repository.NotificationCustomRepository
import com.idrsys.ailis.fobase.application.usecase.NotificationUseCase
import com.idrsys.ailis.fobase.domain.model.Notification
import com.idrsys.ailis.fobase.shared.constant.NoticeTargetCode
import com.idrsys.ailis.fobase.shared.exception.NotFoundException
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toList
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class NotificationService(
    private val notificationRepository: NotificationCustomRepository,
) : NotificationUseCase {

    override suspend fun search(
        searchParam: NotificationSearchParam,
        frgnAcctYn: Boolean,
        isLoggedIn: Boolean,
        pageable: Pageable
    ): Page<NotificationResponse> {
        val notiTargetCds = NoticeTargetCode.resolve(frgnAcctYn, isLoggedIn)
        val total = notificationRepository.count(searchParam, notiTargetCds)
        val content = notificationRepository.findAll(searchParam, notiTargetCds, pageable)
            .map { it.toResponse() }
            .toList()
        return PageImpl(content, pageable, total)
    }

    override suspend fun popups(frgnAcctYn: Boolean, isLoggedIn: Boolean): List<NotificationResponse> {
        val notiTargetCds = NoticeTargetCode.resolve(frgnAcctYn, isLoggedIn)
        return notificationRepository.findPopups(notiTargetCds).map { it.toResponse() }
    }

    @Transactional
    override suspend fun getById(notiId: Long, frgnAcctYn: Boolean, isLoggedIn: Boolean): NotificationResponse {
        val notiTargetCds = NoticeTargetCode.resolve(frgnAcctYn, isLoggedIn)
        val notification = notificationRepository.findById(notiId, notiTargetCds)
            ?: throw NotFoundException("공지사항을 찾을 수 없습니다: $notiId")
        notificationRepository.incrementReadCnt(notiId)
        return notification.toResponse().copy(readCnt = (notification.readCnt ?: 0) + 1)
    }

    override suspend fun getPrev(notiId: Long, frgnAcctYn: Boolean, isLoggedIn: Boolean): NotificationSummaryResponse? {
        val notiTargetCds = NoticeTargetCode.resolve(frgnAcctYn, isLoggedIn)
        return notificationRepository.findPrevById(notiId, notiTargetCds)?.toSummaryResponse()
    }

    override suspend fun getNext(notiId: Long, frgnAcctYn: Boolean, isLoggedIn: Boolean): NotificationSummaryResponse? {
        val notiTargetCds = NoticeTargetCode.resolve(frgnAcctYn, isLoggedIn)
        return notificationRepository.findNextById(notiId, notiTargetCds)?.toSummaryResponse()
    }

    private fun Notification.toResponse() = NotificationResponse(
        notiId = notiId!!,
        notiTypeCd = notiTypeCd,
        notiTitle = notiTitle,
        notiCont = notiCont,
        putupYn = putupYn,
        popNotiYn = popNotiYn,
        readCnt = readCnt,
        rprsImgFileGrupId = rprsImgFileGrupId,
        notiAtchFileGrupId = notiAtchFileGrupId,
        creator = creator,
        createDtime = createDtime,
        creatorNm = creatorNm,
        deptNm = deptNm,
    )

    private fun Notification.toSummaryResponse() = NotificationSummaryResponse(
        notiId = notiId!!,
        notiTitle = notiTitle,
    )
}
