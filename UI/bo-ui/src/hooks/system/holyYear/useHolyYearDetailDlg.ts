import holyYearService from '@/core/services/system/holyYear.service'
import { DialogType } from '@enums/shared/common.enums'
import useApi from '@hooks/shared/api/useApi'
import useDialog from '@hooks/shared/useDialog'
import { DialogKind } from '@store/useGlobalStore'
import dayjs from 'dayjs'
import { useFormik } from 'formik'
import * as Yup from 'yup'
import { useEffect, useMemo } from 'react'

type HolyYearFormValues = {
  holyId?: number
  holyNm: string
  holyDt: string
  applyYear: string
  useYn: boolean
}

const initialValues: HolyYearFormValues = {
  holyNm: '',
  holyDt: '',
  applyYear: '',
  useYn: true,
}

const validationSchema = Yup.object().shape({
  holyNm: Yup.string().required('공휴일명은 필수입니다.'),
  holyDt: Yup.string().required('공휴일일자는 필수입니다.'),
})

interface UseHolyYearDetailDlgProps {
  dialogKind: DialogKind
  dialogData?: any
  isDialogShow: boolean
  onSuccess: () => void
}

export const useHolyYearDetailDlg = ({
  dialogKind,
  dialogData,
  isDialogShow,
  onSuccess,
}: UseHolyYearDetailDlgProps) => {
  const { openAlert, openConfirm } = useDialog(DialogType.CustomDlg)

  const { callApi: registerHolyYear } = useApi({
    api: (data: HolyYearRegisterCommand) => holyYearService.register(data),
    onSuccess: () => {
      openAlert('성공', '공휴일이 등록되었습니다.')
      dialogData?.refreshHolyYear?.()
      onSuccess()
    },
  })

  const { callApi: updateHolyYear } = useApi({
    api: (params: { holyId: number; data: HolyYearUpdateCommand }) =>
      holyYearService.update(params.holyId, params.data),
    onSuccess: () => {
      openAlert('성공', '공휴일이 수정되었습니다.')
      dialogData?.refreshHolyYear?.()
      onSuccess()
    },
  })

  const { callApi: deleteHolyYear } = useApi({
    api: (holyId: number) => holyYearService.delete(holyId),
    onSuccess: () => {
      openAlert('성공', '공휴일이 삭제되었습니다.')
      dialogData?.refreshHolyYear?.()
      onSuccess()
    },
  })

  const useYnOptions = useMemo(
    () => [
      { label: '사용', value: true },
      { label: '미사용', value: false },
    ],
    []
  )

  const handleSubmit = (values: HolyYearFormValues) => {
    const applyYear = values.holyDt
      ? dayjs(values.holyDt).format('YYYY')
      : values.applyYear

    if (dialogKind === 'create') {
      registerHolyYear({
        holyNm: values.holyNm,
        holyDt: values.holyDt,
        applyYear,
        useYn: values.useYn,
      })
    } else if (values.holyId) {
      updateHolyYear({
        holyId: values.holyId,
        data: {
          holyNm: values.holyNm,
          holyDt: values.holyDt,
          applyYear,
          useYn: values.useYn,
        },
      })
    }
  }

  const formik = useFormik<HolyYearFormValues>({
    initialValues,
    validationSchema,
    onSubmit: handleSubmit,
  })

  const handleDelete = async () => {
    if (!formik.values.holyId) return
    const holyId = formik.values.holyId
    await openConfirm('삭제', '이 공휴일을 삭제하시겠습니까?', () =>
      deleteHolyYear(holyId)
    )
  }

  useEffect(() => {
    if (!isDialogShow) return
    if (dialogKind === 'modify' && dialogData) {
      formik.setValues({
        holyId: dialogData.holyId,
        holyNm: dialogData.holyNm ?? '',
        holyDt: dialogData.holyDt ?? '',
        applyYear: dialogData.applyYear ?? '',
        useYn: dialogData.useYn ?? true,
      })
    } else {
      formik.setValues({
        ...initialValues,
        holyDt: dialogData?.holyDt ?? '',
        applyYear: dialogData?.applyYear ?? '',
      })
    }
  }, [isDialogShow, dialogKind, dialogData])

  return {
    formik,
    useYnOptions,
    handleDelete,
  }
}
