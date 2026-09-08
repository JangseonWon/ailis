import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import type { Notice } from '@/core/dto/notice.dto'
import noticeService from '@/core/services/notice.service'
import { dismissNotices, isNoticeDismissed } from '@/utils/noticePopup.util'
import NoticePopupCarousel from './NoticePopupCarousel'

const FLAG_KEY = 'showMemberNoticePopup'

// 로그인 성공 직후(Login.tsx)가 아니라, 메인 화면(LayoutDefault)에 도착한 뒤 공지 팝업을 띄운다.
// Login.tsx가 로그인 성공 시 FLAG_KEY만 세션스토리지에 남겨두고, 여기서 그 플래그를 소비해 1회만 조회한다.
export default function MemberNoticePopup() {
  const navigate = useNavigate()
  const [notices, setNotices] = useState<Notice[]>([])
  const [visible, setVisible] = useState(false)

  useEffect(() => {
    if (!sessionStorage.getItem(FLAG_KEY)) return
    sessionStorage.removeItem(FLAG_KEY)

    noticeService
      .getPopupNotices()
      .then(({ data }) => {
        const visibleNotices = data.filter((n) => !isNoticeDismissed(n.notiId))
        if (visibleNotices.length > 0) {
          setNotices(visibleNotices)
          setVisible(true)
        }
      })
      .catch(() => {})
  }, [])

  const handleClose = (dontShowAgain: boolean) => {
    if (dontShowAgain) dismissNotices(notices.map((n) => n.notiId))
    setVisible(false)
  }

  const handleSelectNotice = (notiId: number) => {
    setVisible(false)
    navigate('/NoticeDetail', { state: { notiId } })
  }

  return (
    <NoticePopupCarousel
      notices={notices}
      visible={visible}
      onClose={handleClose}
      onSelectNotice={handleSelectNotice}
    />
  )
}
