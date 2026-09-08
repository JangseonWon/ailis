import { NoticeDetailResponse } from '@/core/dto/system/notice.dto'
import noticeService from '@/core/services/system/notice.service'
import { DialogType } from '@enums/shared/common.enums'
import useApi from '@/hooks/shared/api/useApi'
import useDialog from '@/hooks/shared/useDialog'
import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'

export const useNoticeView = () => {
  const { openAlert, openConfirm } = useDialog(DialogType.CustomDlg)
  const { notiId } = useParams<{ notiId: string }>()
  const navigate = useNavigate()
  const [notice, setNotice] = useState<NoticeDetailResponse | null>(null)

  const { callApi: getNoticeDetailApi } = useApi({
    api: noticeService.getNoticeDetail,
    onSuccess: data => {
      setNotice(data)
    },
  })

  const { callApi: deleteNoticeApi } = useApi({
    api: noticeService.deleteNotice,
    onSuccess: () => {
      openAlert('성공', '공지사항이 삭제되었습니다.')
      navigate('/system/Notice')
    },
  })

  const handleDelete = () => {
    openConfirm('확인', '정말로 이 공지사항을 삭제하시겠습니까?', async () => {
      if (notiId) {
        deleteNoticeApi(parseInt(notiId))
      }
    })
  }

  const handleEdit = () => {
    navigate(`/system/NoticeDetail/${notiId}`)
  }

  useEffect(() => {
    if (notiId) {
      getNoticeDetailApi(parseInt(notiId))
    }
  }, [notiId])

  return {
    notice,
    handleDelete,
    handleEdit,
  }
}
