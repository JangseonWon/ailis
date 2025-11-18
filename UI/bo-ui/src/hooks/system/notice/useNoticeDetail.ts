import { useEffect, useMemo } from 'react'
import { useFormik } from 'formik'
import { useNavigate, useParams } from 'react-router-dom'
import * as Yup from 'yup'
import {
  NoticeRegisterCommand,
  NoticeUpdateCommand,
} from '@/core/dto/system/notice.dto'
import noticeService from '@/core/services/system/notice.service'
import useApi from '@hooks/shared/api/useApi'

const validationSchema = Yup.object().shape({
  notiTypeCd: Yup.string().required('공지유형은 필수입니다.'),
  notiTitle: Yup.string().required('제목은 필수입니다.'),
  notiCont: Yup.string().required('내용은 필수입니다.'),
  putupYn: Yup.boolean().required('게시여부는 필수입니다.'),
})

const initialValues: NoticeRegisterCommand = {
  notiTypeCd: '',
  notiTitle: '',
  notiCont: '',
  putupYn: false,
  popNotiYn: false,
  topPutupStartDt: undefined,
  topPutupEndDt: undefined,
  rprsImgFileGrupNo: undefined,
  notiAtchFileGrupNo: undefined,
}

export const useNoticeDetail = () => {
  const { notiId } = useParams<{ notiId: string }>()
  const navigate = useNavigate()
  const isEditMode = useMemo(() => !!notiId, [notiId])

  const { callApi: getNoticeDetailApi } = useApi({
    api: noticeService.getNoticeDetail,
    onSuccess: data => {
      formik.setValues(data)
    },
  })

  const { callApi: registerNoticeApi } = useApi({
    api: noticeService.registerNotice,
    onSuccess: () => {
      alert('공지사항이 등록되었습니다.')
      navigate('/system/Notice')
    },
  })

  const { callApi: updateNoticeApi } = useApi({
    api: (params: { notiId: number; data: NoticeUpdateCommand }) =>
      noticeService.updateNotice(params.notiId, params.data),
    onSuccess: () => {
      alert('공지사항이 수정되었습니다.')
      navigate(`/system/NoticeView/${notiId}`)
    },
  })

  const handleSubmit = (values: NoticeRegisterCommand) => {
    if (isEditMode && notiId) {
      updateNoticeApi({ notiId: parseInt(notiId), data: values })
    } else {
      registerNoticeApi(values)
    }
  }

  const formik = useFormik<NoticeRegisterCommand>({
    initialValues,
    validationSchema,
    onSubmit: handleSubmit,
    enableReinitialize: true,
  })

  useEffect(() => {
    if (notiId) {
      getNoticeDetailApi(parseInt(notiId))
    }
  }, [notiId])

  return {
    formik,
    isEditMode,
  }
}
