import {
  BatchJobDetailResponse,
  BatchJobRegisterCommand,
  BatchJobUpdateCommand,
  BatchTypeCd,
} from '@/core/dto/system/batch.dto'
import batchService from '@/core/services/system/batch.service'
import { DialogType } from '@enums/shared/common.enums'
import useApi from '@hooks/shared/api/useApi'
import useDialog from '@hooks/shared/useDialog'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import { DialogKind } from '@store/useGlobalStore'
import { useFormik } from 'formik'
import * as Yup from 'yup'
import { useEffect, useMemo } from 'react'

const validationSchema = Yup.object().shape({
  batchJobNm: Yup.string().required('배치작업명은 필수입니다.'),
  jobId: Yup.string().required('작업 ID는 필수입니다.'),
  useYn: Yup.boolean().required('사용여부는 필수입니다.'),
  dupRunYn: Yup.boolean().required('중복실행여부는 필수입니다.'),
  batchTypeCd: Yup.string().required('배치유형은 필수입니다.'),
  picId: Yup.string().required('담당자는 필수입니다.'),
})

const initialValuesBase: Omit<BatchJobRegisterCommand, 'batchTypeCd'> = {
  batchJobNm: '',
  batchJobDesc: undefined,
  jobId: '',
  runSche: undefined,
  picId: undefined,
  dupRunYn: false,
  useYn: true,
}

interface UseBatchDetailDlgProps {
  dialogKind: DialogKind
  dialogData?: { batchJobId?: string }
  isDialogShow: boolean
  onSuccess: () => void
}

export const useBatchDetailDlg = ({
  dialogKind,
  dialogData,
  isDialogShow,
  onSuccess,
}: UseBatchDetailDlgProps) => {
  const { openAlert } = useDialog(DialogType.CustomDlg)
  const { useCodeOptions } = useSystemCode(['BT'])
  const bdOptions = useCodeOptions('BT')

  const initialValues = useMemo(() => {
    return {
      ...initialValuesBase,
      batchTypeCd: (bdOptions[0]?.value || '') as BatchTypeCd,
    }
  }, [bdOptions])

  const { callApi: getBatchJobDetailApi } = useApi({
    api: (batchJobId: string) => batchService.getBatchJobDetail(batchJobId),
    onSuccess: (data: BatchJobDetailResponse) => {
      formik.setValues({
        ...initialValues,
        ...data,
        dupRunYn: data.dupRunYn ?? false,
        useYn: data.useYn ?? true,
      })
    },
    onError: err => {
      openAlert(
        '오류',
        `배치작업 상세 정보를 가져오는데 실패했습니다: ${
          err.response?.data.message || err.message
        }`
      )
    },
  })

  const { callApi: createBatchJobApi } = useApi({
    api: batchService.registerBatchJob,
    onSuccess: () => {
      openAlert('성공', '배치작업이 등록되었습니다.')
      onSuccess()
    },
    onError: err => {
      openAlert(
        '오류',
        `배치작업 등록에 실패했습니다: ${
          err.response?.data.message || err.message
        }`
      )
    },
  })

  const { callApi: updateBatchJobApi } = useApi({
    api: (data: BatchJobUpdateCommand) =>
      batchService.updateBatchJob(data.batchJobId, data),
    onSuccess: () => {
      openAlert('성공', '배치작업이 수정되었습니다.')
      onSuccess()
    },
    onError: err => {
      openAlert(
        '오류',
        `배치작업 수정에 실패했습니다: ${
          err.response?.data.message || err.message
        }`
      )
    },
  })

  const useYnOptions = useMemo(
    () => [
      { label: '사용', value: true },
      { label: '미사용', value: false },
    ],
    []
  )

  const dupRunYnOptions = useMemo(
    () => [
      { label: '허용', value: true },
      { label: '차단', value: false },
    ],
    []
  )

  const handleSubmit = (values: BatchJobRegisterCommand) => {
    if (dialogKind === 'create') {
      createBatchJobApi({ ...values, bzDivCd: undefined, useYn: true })
    } else if (dialogKind === 'modify' && dialogData?.batchJobId) {
      updateBatchJobApi({ ...values, bzDivCd: undefined, batchJobId: dialogData.batchJobId })
    }
  }

  const formik = useFormik<BatchJobRegisterCommand>({
    initialValues,
    validationSchema,
    onSubmit: handleSubmit,
  })

  useEffect(() => {
    if (isDialogShow) {
      if (dialogKind === 'modify' && dialogData?.batchJobId) {
        getBatchJobDetailApi(dialogData.batchJobId)
      } else {
        formik.resetForm({ values: initialValues })
        formik.setFieldValue('useYn', true)
      }
    }
  }, [isDialogShow, dialogKind, dialogData?.batchJobId])

  return {
    formik,
    useYnOptions,
    dupRunYnOptions,
    bdOptions,
  }
}