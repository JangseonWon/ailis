import dayjs from 'dayjs'
import { useCallback, useEffect, useState } from 'react'
import { useTranslation } from 'react-i18next'
import type { TestRequestPatientResponse, TestRequestSearchParam } from '@/core/dto/testRequest.dto'
import testRequestService from '@/core/services/testRequest.service'
import { useApi } from '@/hooks/shared/api/useApi'
import useDialog from '@/hooks/shared/useDialog'
import { DialogType } from '@/core/enums/common.enums'
import { useAuthStore } from '@/store/useAuthStore'

type FormValues = {
  tstReqNo: string
  startTstReqDt: string
  endTstReqDt: string
  patNm: string
  tstReqStatCd: string
}

const getInitialValues = (): FormValues => ({
  tstReqNo: '',
  startTstReqDt: dayjs().subtract(7, 'day').format('YYYY-MM-DD'),
  endTstReqDt: dayjs().format('YYYY-MM-DD'),
  patNm: '',
  tstReqStatCd: '',
})

const useTestRequestKo = () => {
  const { t } = useTranslation('page/TestRequest')
  const { openAlert, openConfirm } = useDialog(DialogType.CustomDlg)
  const user = useAuthStore((state) => state.user)
  const [values, setValues] = useState<FormValues>(getInitialValues())
  const [dataList, setDataList] = useState<TestRequestPatientResponse[]>([])
  const [selectedPatients, setSelectedPatients] = useState<TestRequestPatientResponse[]>([])

  const { callApi } = useApi<TestRequestSearchParam, any>({
    api: (params) => testRequestService.getPatientList(params),
    onSuccess: (data) => {
      setDataList(Array.isArray(data) ? data : (data?.content ?? []))
    },
  })

  const search = useCallback(
    (params: FormValues) => {
      if (!user) return
      const tstReqNo = params.tstReqNo ? Number(params.tstReqNo) : null
      callApi({
        directAcctCd: user.custCd,
        startTstReqNo: tstReqNo,
        endTstReqNo: tstReqNo,
        startTstReqDt: params.startTstReqDt || undefined,
        endTstReqDt: params.endTstReqDt || undefined,
        patNm: params.patNm || undefined,
        tstReqStatCd: params.tstReqStatCd || undefined,
      })
    },
    // eslint-disable-next-line react-hooks/exhaustive-deps
    [user],
  )

  useEffect(() => {
    search(getInitialValues())
  }, [search])

  const handleSubmit = useCallback(() => search(values), [search, values])

  const handleDelete = useCallback(() => {
    if (selectedPatients.length === 0) return
    openConfirm(
      t('btn.delete'),
      t('msg.deleteConfirm', { count: selectedPatients.length }),
      async () => {
        try {
          await testRequestService.deleteTstRequests(selectedPatients.map((p) => p.patientId))
          setSelectedPatients([])
          search(values)
        } catch (e: any) {
          const detail = e?.response?.data?.detail
          openAlert(t('msg.deleteError'), detail ?? t('msg.deleteErrorDefault'))
        }
      },
    )
  }, [selectedPatients, search, values, openConfirm, openAlert])

  const handleReset = useCallback(() => {
    const initial = getInitialValues()
    setValues(initial)
    search(initial)
  }, [search])

  const handleChange = (e: any) => {
    const name: string = e.target?.name ?? e.name
    const value = e.target?.value ?? e.value
    if (value instanceof Date) {
      setValues((prev) => ({ ...prev, [name]: dayjs(value).format('YYYY-MM-DD') }))
    } else {
      setValues((prev) => ({ ...prev, [name]: value ?? '' }))
    }
  }

  return {
    values,
    dataList,
    selectedPatients,
    setSelectedPatients,
    handleChange,
    handleSubmit,
    handleReset,
    handleDelete,
  }
}

export default useTestRequestKo
