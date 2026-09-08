import { TestItemListResponse, TestItemSubRegisterRequest, TestItemSubResponse, TestItemSubUpdateRequest } from '@/core/dto/tst/tstItem.dto';
import tstItemService from '@/core/services/tst/tstItem.service';
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate';
import { DialogType } from '@enums/shared/common.enums';
import useApi from '@hooks/shared/api/useApi';
import useDialog from '@hooks/shared/useDialog';
import dayjs from 'dayjs';
import { useFormik } from 'formik';
import { ColumnProps } from 'primereact/column';
import { FormTarget } from 'primereact/ts-helpers';
import * as Yup from 'yup';
import { useCallback, useEffect, useMemo, useState } from 'react';


interface UseTabTestCodeProps {
  selectedItem: TestItemListResponse | null
  activeIndex: number
}


const initialFormValues: TestItemSubRegisterRequest = {
  tstCd: '',
  tstSubCd: '',
  startDt: '',
  endDt: '',
  useYn: true,
  tstSubNm: '',
  tstSubAbbrNm: '',
  tstSubEngNm: '',
  tstSubEngAbbrNm: '',
  tstSubIntNm: undefined,
  rstTypeShortYn: false,
  rstTypeLongYn: false,
  rstTypeFileYn: false,
  rstTypeUrlYn: false,
  refVal: undefined,
  engRefVal: undefined,
}

const notEmpty = (msg: string) =>
  Yup.string()
    .transform(v => (typeof v === 'string' ? v.trimStart() : v))
    .transform(v => (v === '' ? undefined : v))
    .required(msg)

const validationSchema = Yup.object({
  tstSubCd: notEmpty('부속코드는 필수입니다.').matches(
    /^[^ㄱ-ㅎㅏ-ㅣ가-힣]*$/,
    '부속코드에 한글을 입력할 수 없습니다.'
  ),
  startDt: notEmpty('시작일은 필수입니다.'),
  tstSubNm: notEmpty('부속코드명은 필수입니다.'),
  tstSubAbbrNm: notEmpty('약어는 필수입니다.'),
  tstSubEngNm: notEmpty('부속코드명(영문)은 필수입니다.').matches(
    /^[^ㄱ-ㅎㅏ-ㅣ가-힣]*$/,
    '부속코드명(영문)에 한글을 입력할 수 없습니다.'
  ),
  tstSubEngAbbrNm: notEmpty('약어(영문)는 필수입니다.').matches(
    /^[^ㄱ-ㅎㅏ-ㅣ가-힣]*$/,
    '약어(영문)에 한글을 입력할 수 없습니다.'
  ),
})

export const useTabTestCode = ({
  selectedItem,
  activeIndex,
}: UseTabTestCodeProps) => {
  const { openAlert, openConfirm } = useDialog(DialogType.CustomDlg)
  const [refreshKey, setRefreshKey] = useState<number>(0)
  const [selectedSubItem, setSelectedSubItem] =
    useState<TestItemSubResponse | null>(null)
  const [subItems, setSubItems] = useState<TestItemSubResponse[]>([])
  const useYnFilterOptions = useMemo(
    () => [
      { val: 'Y', txt: '사용' },
      { val: 'N', txt: '미사용' },
      { val: 'ALL', txt: '전체' },
    ],
    []
  )
  const [useYnFilter, setUseYnFilter] = useState<string>('Y')

  const { callApi: fetchSubItems } = useApi<
    { tstCd: string },
    TestItemSubResponse[]
  >({ api: tstItemService.getItemSubsByTstCd })

  // selectedItem(검사종목) 변경 시 그리드 선택 및 폼 초기화
  useEffect(() => {
    setSelectedSubItem(null)
    setUseYnFilter('Y')
    formik.resetForm({
      values: { ...initialFormValues, tstCd: selectedItem?.tstCd ?? '' },
    })
  }, [selectedItem])

  // 부속코드 목록 조회 (selectedItem 또는 refreshKey 변경 시)
  useEffect(() => {
    if (!selectedItem?.tstCd) {
      setSubItems([])
      return
    }
    fetchSubItems({ tstCd: selectedItem.tstCd }).then(data => {
      setSubItems(data ?? [])
    })
  }, [selectedItem?.tstCd, refreshKey])

  // ===== API 호출 =====
  const { callApi: registerItemSub } = useApi<
    TestItemSubRegisterRequest,
    TestItemSubResponse
  >({
    api: tstItemService.registerItemSub,
    onSuccess: () => {
      openAlert('등록 완료', '부속코드가 등록되었습니다.')
      setRefreshKey(prev => prev + 1)
      setSelectedSubItem(null)
      formik.resetForm({
        values: { ...initialFormValues, tstCd: selectedItem?.tstCd ?? '' },
      })
    },
    onError: () => openAlert('오류', '부속코드 등록에 실패했습니다.'),
  })

  const { callApi: updateItemSub } = useApi<
    { itemSubId: string; data: TestItemSubUpdateRequest },
    TestItemSubResponse
  >({
    api: tstItemService.updateItemSub,
    onSuccess: () => {
      openAlert('수정 완료', '부속코드가 수정되었습니다.')
      setRefreshKey(prev => prev + 1)
      setSelectedSubItem(null)
      formik.resetForm({
        values: { ...initialFormValues, tstCd: selectedItem?.tstCd ?? '' },
      })
    },
    onError: () => openAlert('오류', '부속코드 수정에 실패했습니다.'),
  })

  // ===== Formik =====
  const formik = useFormik<TestItemSubRegisterRequest>({
    initialValues: {
      ...initialFormValues,
      tstCd: selectedItem?.tstCd ?? '',
    },
    enableReinitialize: false,
    validationSchema,
    onSubmit: async values => {
      const trimmed = Object.fromEntries(
        Object.entries(values).map(([k, v]) => [
          k,
          typeof v === 'string' ? v.trim() : v,
        ])
      ) as typeof values
      const submitValues = {
        ...trimmed,
        endDt: trimmed.endDt || '9999-12-31',
      }

      // 중복 부속코드 체크 (신규: 전체, 수정: 다른 항목)
      const isDuplicate = subItems.some(
        item =>
          item.tstSubCd === submitValues.tstSubCd &&
          item.itemSubId !== selectedSubItem?.itemSubId
      )
      if (isDuplicate) {
        openAlert('알림', '이미 존재하는 부속코드입니다.')
        return
      }

      // 날짜 체크
      if (submitValues.endDt && submitValues.endDt !== '9999-12-31') {
        const startDt = dayjs(submitValues.startDt).startOf('day')
        const endDt = dayjs(submitValues.endDt).startOf('day')
        if (endDt.isBefore(startDt)) {
          openAlert('오류', '종료일은 시작일보다 과거일 수 없습니다.')
          return
        }
      }

      if (selectedSubItem) {
        // 수정 모드
        if (!formik.dirty) {
          openAlert('알림', '변경된 내용이 없습니다.')
          return
        }
        openConfirm(
          '수정 확인',
          '부속코드를 수정하시겠습니까?',
          async () => {
            const {
              tstCd: _tstCd,
              tstSubCd: _tstSubCd,
              ...updateFields
            } = submitValues
            await updateItemSub({
              itemSubId: selectedSubItem.itemSubId,
              data: updateFields as TestItemSubUpdateRequest,
            })
          }
        )
      } else {
        // 등록 모드
        openConfirm(
          '등록 확인',
          '부속코드를 등록하시겠습니까?',
          async () => {
            await registerItemSub(submitValues)
          }
        )
      }
    },
  })

  // ===== 그리드 row 클릭 =====
  const handleRowClick = useCallback(
    (rowData: TestItemSubResponse) => {
      setSelectedSubItem(rowData)
      formik.resetForm({
        values: {
          tstCd: rowData.tstCd,
          tstSubCd: rowData.tstSubCd,
          startDt: rowData.startDt,
          endDt: rowData.endDt,
          useYn: rowData.useYn,
          tstSubNm: rowData.tstSubNm,
          tstSubAbbrNm: rowData.tstSubAbbrNm,
          tstSubEngNm: rowData.tstSubEngNm,
          tstSubEngAbbrNm: rowData.tstSubEngAbbrNm,
          tstSubIntNm: rowData.tstSubIntNm,
          rstTypeShortYn: rowData.rstTypeShortYn,
          rstTypeLongYn: rowData.rstTypeLongYn,
          rstTypeFileYn: rowData.rstTypeFileYn,
          rstTypeUrlYn: rowData.rstTypeUrlYn,
          refVal: rowData.refVal,
          engRefVal: rowData.engRefVal,
        },
      })
    },
    [formik]
  )

  // ===== 신규등록 버튼 =====
  const handleNew = useCallback(() => {
    setSelectedSubItem(null)
    formik.resetForm({
      values: { ...initialFormValues, tstCd: selectedItem?.tstCd ?? '' },
    })
  }, [selectedItem, formik])

  // ===== 취소 버튼 (폼만 초기화, 그리드 선택 유지) =====
  const handleCancel = useCallback(() => {
    if (selectedSubItem) {
      // 선택된 row 데이터로 복원
      formik.resetForm({
        values: {
          tstCd: selectedSubItem.tstCd,
          tstSubCd: selectedSubItem.tstSubCd,
          startDt: selectedSubItem.startDt,
          endDt: selectedSubItem.endDt,
          useYn: selectedSubItem.useYn,
          tstSubNm: selectedSubItem.tstSubNm,
          tstSubAbbrNm: selectedSubItem.tstSubAbbrNm,
          tstSubEngNm: selectedSubItem.tstSubEngNm,
          tstSubEngAbbrNm: selectedSubItem.tstSubEngAbbrNm,
          tstSubIntNm: selectedSubItem.tstSubIntNm,
          rstTypeShortYn: selectedSubItem.rstTypeShortYn,
          rstTypeLongYn: selectedSubItem.rstTypeLongYn,
          rstTypeFileYn: selectedSubItem.rstTypeFileYn,
          rstTypeUrlYn: selectedSubItem.rstTypeUrlYn,
          refVal: selectedSubItem.refVal,
          engRefVal: selectedSubItem.engRefVal,
        },
      })
    } else {
      formik.resetForm({
        values: { ...initialFormValues, tstCd: selectedItem?.tstCd ?? '' },
      })
    }
  }, [selectedSubItem, selectedItem, formik])

  const setPeriod = useCallback((forDateTarget:  FormTarget<Date>) => {
    const { name, value: date } = forDateTarget
    if (date) {
      const formattedDate = dayjs(date).format('YYYY-MM-DD')
      formik.setFieldValue(name, formattedDate)
    } else {
      formik.setFieldValue(name, undefined)
    }

  }, [formik])

  // ===== 필터링된 부속코드 목록 =====
  const filteredSubItems = useMemo(() => {
    if (useYnFilter === 'ALL') return subItems
    const isUse = useYnFilter === 'Y'
    return subItems.filter(item => item.useYn === isUse)
  }, [subItems, useYnFilter])

  const handleUseYnFilterChange = useCallback((val: string) => {
    setUseYnFilter(val)
  }, [])

  // ===== 그리드 컬럼 =====
  const dtColumns: ColumnProps[] = useMemo(
    () => [
      {
        header: '부속코드',
        field: 'tstSubCd',
        style: { width: '120px' },
        bodyStyle: { textAlign: 'left' },
      },
      {
        header: '시작일',
        field: 'startDt',
        style: { width: '120px' },
      },
      {
        header: '종료일',
        field: 'endDt',
        style: { width: '120px' },
      },
      {
        header: '사용여부',
        field: 'useYn',
        style: { width: '80px' },
        body: (rowData: TestItemSubResponse) =>
          rowData.useYn ? '사용' : '미사용',
      },
      {
        header: '부속코드명',
        field: 'tstSubNm',
        bodyStyle: { textAlign: 'left' },
      },
      {
        header: '약어',
        field: 'tstSubAbbrNm',
        bodyStyle: { textAlign: 'left' },
      },
      {
        header: '부속코드명(영문)',
        field: 'tstSubEngNm',
        bodyStyle: { textAlign: 'left' },
      },
      {
        header: '약어(영문)',
        field: 'tstSubEngAbbrNm',
        bodyStyle: { textAlign: 'left' },
      },
      {
        header: '부속코드명(내부)',
        field: 'tstSubIntNm',
        bodyStyle: { textAlign: 'left' },
      },
    ],
    []
  )

  // ===== emptyMessage =====
  const gridEmptyMessage = useCallback(() => customEmptyMessageThin(), [])

  // ===== rstType 체크박스 배열 (FormCheckboxGroups 연동) =====
  const rstTypeOptions = useMemo(
    () => [
      { val: 'rstTypeShortYn', txt: '단문' },
      { val: 'rstTypeLongYn', txt: '장문' },
      { val: 'rstTypeFileYn', txt: '파일' },
      { val: 'rstTypeUrlYn', txt: 'URL' },
    ],
    []
  )

  const rstTypeValue = useMemo(() => {
    const arr: string[] = []
    if (formik.values.rstTypeShortYn) arr.push('rstTypeShortYn')
    if (formik.values.rstTypeLongYn) arr.push('rstTypeLongYn')
    if (formik.values.rstTypeFileYn) arr.push('rstTypeFileYn')
    if (formik.values.rstTypeUrlYn) arr.push('rstTypeUrlYn')
    return arr
  }, [
    formik.values.rstTypeShortYn,
    formik.values.rstTypeLongYn,
    formik.values.rstTypeFileYn,
    formik.values.rstTypeUrlYn,
  ])

  const handleRstTypeChange = useCallback(
    (e: any) => {
      const checked = e.originalEvent.checked
      const targetValue = e.originalEvent.target.value.val
      formik.setFieldValue(targetValue, checked)
    },
    [formik]
  )

  return {
    formik,
    filteredSubItems,
    useYnFilter,
    useYnFilterOptions,
    handleUseYnFilterChange,
    dtColumns,
    gridEmptyMessage,
    selectedSubItem,
    handleRowClick,
    handleNew,
    handleCancel,
    rstTypeOptions,
    rstTypeValue,
    handleRstTypeChange,
    setPeriod,
  }
}
