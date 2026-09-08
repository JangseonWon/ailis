import {
  TabTestChargeDtoReq,
  TabTestChargeDtoRes,
} from '@/core/dto/tst/tabTestCharge.dto'
import { TestReferenceGroupRes } from '@/core/dto/tst/testReferenceGroup.dto'
import { TestItemListResponse, TestItemResponse } from '@/core/dto/tst/tstItem.dto'
import tabTestChargeService from '@/core/services/tst/tabTestCahrge.service'
import { DialogType } from '@enums/shared/common.enums'
import useApi from '@hooks/shared/api/useApi'
import useDialog from '@hooks/shared/useDialog'
import dayjs from 'dayjs'
import { useFormik } from 'formik'
import { ColumnProps } from 'primereact/column'
import * as Yup from 'yup'
import { useCallback, useEffect, useMemo, useState } from 'react'

const validationSchema = Yup.object().shape({
  applyStartDt: Yup.string().required('수가 시작일은 필수입니다.'),
  applyEndDt: Yup.string().required('수가 종료일은 필수입니다.'),
  supval: Yup.string().required('공급액은 필수입니다.'),
  insurePrice: Yup.string().required('보험수가는 필수입니다.'),
  addtax: Yup.string().required('부가세는 필수입니다.'),
  qladCharge: Yup.string().required('질가산료는 필수입니다.'),
  stndPrice: Yup.string().required('기준수가는 필수입니다.'),
  lowestCharge: Yup.string().required('최저수가는 필수입니다.'),
  relatValueQladPoint:
    Yup.string().required('상대가치 질가산점수는 필수입니다.'),
  totalQladCharge: Yup.string().required('질가산료 합은 필수입니다.'),
})

const initialValues: TabTestChargeDtoReq = {
  tstCd: '',
  applyStartDt: new Date(),
  applyEndDt: new Date(),
  insuCd: '',
  insuCateNo: '',
  relatValuePoint: 0,
  insurePrice: 0,
  qladCharge: 0,
  stndPrice: 0,
  lowestCharge: 0,
  qladCd: '',
  relatValueQladPoint: 0,
  outputInsuCd: '',
  totalQladCharge: 0,
  supval: 0,
  addtax: 0,
}

interface UseTabTestChargeProps {
  selectedItem: TestItemListResponse | null
  activeIndex: number
}

export const useTabTestCharge = ({
  selectedItem,
  activeIndex,
}: UseTabTestChargeProps) => {
  const [apiData, setApiData] = useState<TabTestChargeDtoRes[] | []>([])
  const [saveType, setSaveType] = useState<'new' | 'edit'>('new')
  const [refreshKey, setRefreshKey] = useState<number>(0)
  const [selectedRow, setSelectedRow] = useState<TestReferenceGroupRes | null>(
    null
  )
  const { openAlert } = useDialog(DialogType.CustomDlg)

  const { callApi: registerCharge } = useApi({
    api: tabTestChargeService.registerCharge,
    onSuccess: res => {
      openAlert('등록 완료', '기준수가를 등록했습니다.')
    },
    onError: err => {
      openAlert('오류', '기준수가 등록 중 오류가 발생했습니다.')
      console.error('기준수가 등록 중 오류가 발생했습니다.', err)
    },
  })

  const { callApi: getChargesByTest } = useApi({
    api: tabTestChargeService.getChargesByTest,
    onSuccess: res => {
      setApiData(res)
    },
  })

  const { callApi: getCharge } = useApi({
    api: tabTestChargeService.getCharge,
    onSuccess: res => {
      formik.setValues(res)
    },
  })

  const formik = useFormik({
    initialValues,
    onSubmit: async submitValues => {
      if (saveType !== 'new') {
        openAlert('오류', '먼저 신규등록 버튼을 눌러주십시오.')
        return
      }

      const startDt = dayjs(submitValues.applyStartDt).startOf('day')
      const endDt = dayjs(submitValues.applyEndDt).startOf('day')
      if (endDt.isBefore(startDt)) {
        openAlert('오류', '종료일은 시작일보다 과거일 수 없습니다.')
        return
      }

      try {
        try {
          await validationSchema.validate(formik.values, { abortEarly: false })
        } catch (error) {
          if (error instanceof Yup.ValidationError) {
            // 모든 에러 메시지를 줄바꿈으로 연결
            const errorMessages = error.errors.map(msg => `• ${msg}`).join('\n')

            openAlert('입력값 검증 오류', errorMessages)
            return
          }
          openAlert('오류', '입력값 검증 중 오류가 발생했습니다.')
          return
        }

        const overlappedItems = apiData.filter(item => {
          const itemStart = dayjs(item.applyStartDt).startOf('day')
          const itemEnd = dayjs(item.applyEndDt).startOf('day')

          return (
            (itemStart.isBefore(endDt) || itemStart.isSame(endDt)) &&
            (itemEnd.isAfter(startDt) || itemEnd.isSame(startDt))
          )
        })

        if (overlappedItems.length >= 1) {
          console.error(
            '⚠ 날짜가 겹치는 데이터가 존재합니다:',
            overlappedItems
          )
          openAlert('오류', '날짜가 겹치는 데이터가 존재합니다.')
          return
        }

        const submitData = {
          ...submitValues,
          tstCd: selectedItem?.tstCd ? selectedItem.tstCd : '',
        }

        await registerCharge(submitData)

        await formik.setValues(initialValues)
        setSelectedRow(null)
        refreshTable()
      } catch (err) {
        console.error('error', err)
      }
    },
  })

  const refreshTable = useCallback(() => {
    setRefreshKey(prev => prev + 1)
  }, [])

  const apiParams = useMemo(() => {
    const params: any = {
      _refreshKey: refreshKey,
    }

    // 빈 값이 아닌 경우만 추가
    if (selectedItem?.tstCd) {
      params.tstCd = selectedItem.tstCd
    }

    return params
  }, [selectedItem?.tstCd, refreshKey])

  const handleSelectedRow = useCallback(
    async (selected: any) => {
      const stndChargeId = selected.data.stndChargeId
      setSaveType('edit')

      await getCharge(stndChargeId)
    },
    [selectedRow, saveType]
  )

  const handleRegister = () => {
    formik.setValues(initialValues)
    setSaveType('new')
  }

  const dtColumns: ColumnProps[] = useMemo(
    () => [
      {
        header: '시작일',
        field: 'applyStartDt',
      },
      {
        header: '종료일',
        field: 'applyEndDt',
      },
      {
        header: '보험가',
        field: 'insurePrice',
        body: (rowData: TabTestChargeDtoRes) =>
          rowData.insurePrice?.toLocaleString(),
        bodyStyle: { textAlign: 'right' },
      },
      {
        header: '기준가',
        field: 'stndCharge',
        body: (rowData: TabTestChargeDtoRes) =>
          rowData.stndPrice?.toLocaleString(),
        bodyStyle: { textAlign: 'right' },
      },
      {
        header: '최저가',
        field: 'lowestCharge',
        body: (rowData: TabTestChargeDtoRes) =>
          rowData.lowestCharge?.toLocaleString(),
        bodyStyle: { textAlign: 'right' },
      },
      {
        header: '공급액',
        field: 'supval',
        body: (rowData: TabTestChargeDtoRes) =>
          rowData.supval?.toLocaleString(),
        bodyStyle: { textAlign: 'right' },
      },
      {
        header: '부가세',
        field: 'addtax',
        body: (rowData: TabTestChargeDtoRes) =>
          rowData.addtax?.toLocaleString(),
        bodyStyle: { textAlign: 'right' },
      },
    ],
    []
  )

  useEffect(() => {
    if (activeIndex === 1) {
      if (!!selectedItem?.tstCd) {
        getChargesByTest(apiParams)
      } else {
        setApiData([])
      }
    }
  }, [selectedItem, refreshKey])

  useEffect(() => {
    // selectedItem 변경 시 오른쪽 폼 초기화
    setSelectedRow(null)
    setSaveType('new')
    formik.resetForm({ values: initialValues })
  }, [selectedItem])

  return {
    dtColumns,
    apiParams,
    formik,
    submitForm: formik.submitForm,
    apiData,
    selectedRow,
    setSelectedRow,
    saveType,
    handleSelectedRow,
    handleRegister,
  }
}
