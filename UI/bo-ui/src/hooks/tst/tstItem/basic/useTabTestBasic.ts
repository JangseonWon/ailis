import {
  TestItemListResponse,
  TestItemRegisterRequest,
  TestItemResponse,
  TestItemUpdateRequest,
} from '@/core/dto/tst/tstItem.dto'
import tstItemService from '@/core/services/tst/tstItem.service'
import { DataTableTopBtn } from '@components/shared/datatable/DataTableTopBtns'
import { DialogType } from '@enums/shared/common.enums'
import useApi from '@hooks/shared/api/useApi'
import useDialog from '@hooks/shared/useDialog'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import { useMediumCateTstCd } from '@hooks/tst/testCate/useTstCate'
import { getMessages, isEmptyValue } from '@utils/shared/common.utils'
import dayjs from 'dayjs'
import { useFormik } from 'formik'
import * as Yup from 'yup'
import React, { useCallback, useEffect, useMemo, useState } from 'react'

const initialFormValues: TestItemResponse = {
  tstCd: '',
  tstLargeCateCd: '',
  tstMediumCateCd: '',
  startDt: '',
  endDt: '',
  useYn: false,
  reqPossYn: false,
  webKorYn: false,
  webEngYn: false,
  tstNm: '',
  tstAbbrNm: '',
  tstEngNm: '',
  tstEngAbbrNm: '',
  tstIntNm: undefined,
  rstTypeShortYn: false,
  rstTypeLongYn: false,
  rstTypeFileYn: false,
  rstTypeUrlYn: false,
  diseaseCd: undefined,
  tstMethodCd: undefined,
  refVal: undefined,
  engRefVal: undefined,
  clncSgnf: undefined,
  engClncSgnf: undefined,
  tstDesc: undefined,
  tstEngDesc: undefined,
  tstDayweek: undefined,
  tstTatday: undefined,
  insuApplyCd: undefined,
  insuCd: undefined,
  insuCateNo: undefined,
  tstSubYn: false,
  creator: '',
  createDtime: '',
  updater: '',
  updateDtime: '',
}

const validationSchema = Yup.object({
  tstCd: Yup.string().required('검사코드는 필수입니다.'),
  startDt: Yup.string().required('시작일은 필수입니다.'),
  endDt: Yup.string().required('종료일은 필수입니다.'),
  tstMediumCateCd: Yup.string().required('검사분류는 필수입니다.'),
  tstNm: Yup.string().required('검사명(한글)은 필수입니다.'),
  tstEngNm: Yup.string().required('검사명(영문)은 필수입니다.'),
  tstAbbrNm: Yup.string().required('약어(한글)은 필수입니다.'),
  tstEngAbbrNm: Yup.string().required('약어(영문)은 필수입니다.'),
  // tstDayweek: Yup.string()
  //   .test('at-least-one-Y', '검사일은 최소 1개 이상 선택해야 합니다.',
  //       value => !!value && value.includes('Y'))
  //   .required('검사일은 필수입니다.'),
})

interface UseTabTestBasicProps {
  selectedItem: TestItemListResponse | null
  activeIndex: number
  setRefreshKey: React.Dispatch<React.SetStateAction<number>>
  copySourceTstCd: string | null
  clearCopySource: () => void
  onItemUpdated?: (item: TestItemResponse) => void
}

export const useTabTestBasic = ({
  selectedItem,
  activeIndex,
  setRefreshKey,
  copySourceTstCd,
  clearCopySource,
  onItemUpdated,
}: UseTabTestBasicProps) => {
  const { getSystemCodeName, useCodeOptions } = useSystemCode([
    'TC',
    'INSU_APPLY',
    'TM',
  ])
  const [formData, setFormData] = useState<TestItemResponse | null>(null)
  const [tstMethodCdDisplayName, setTstMethodCdDisplayName] =
    useState<string>('')
  const [isCreateMode, setIsCreateMode] = useState<boolean>(true)

  const { openConfirm, openAlert } = useDialog(DialogType.CustomDlg)

  // 수정사유 다이얼로그
  const { openDialog: openUpdateReasonDialog } = useDialog(
    DialogType.CustomerUpdateReasonDlg
  )
  // 커스텀 다이얼로그
  const { openDialog: openCustomDialog } = useDialog(DialogType.CustomDlg)

  // 변경이력 조회 다이얼로그
  const { openDialog: openTestItemHistoryDialog } = useDialog(
    DialogType.TestItemHistoryDlg
  )

  // ===== 검사분류 selectBox options 조회 =====
  const largeCateOptions = useCodeOptions('TC') // 대분류
  const [selectedLargeCd, setSelectedLargeCd] = useState<string>('') // 선택된 대분류 저장
  const { mediumCateTstCdList } = useMediumCateTstCd(
    // 선택된 대분류에 따른 중분류 저장
    selectedLargeCd,
    true
  )
  const mediumCateOptions = useMemo(
    () => [
      ...(mediumCateTstCdList ?? []).map(item => ({
        label: item.cateNm,
        value: item.tstMediumCateCd,
      })),
    ],
    [mediumCateTstCdList]
  )

  const insuApplyCdOptions = useCodeOptions('INSU_APPLY') // 급여구분코드

  // ===== checkbox 데이터 설정 =====
  // 기본정보
  const [tstCdBasicInfoArray, setTstCdBasicInfoArray] = useState<string[]>([])
  const tstCdBasicInfoOptions = useMemo(
    () => [
      { val: 'useYn', txt: '사용여부' },
      { val: 'reqPossYn', txt: '의뢰가능여부' },
      { val: 'webKorYn', txt: '편람적용(한글)' },
      { val: 'webEngYn', txt: '편람적용(영문)' },
      { val: 'tstSubYn', txt: '부속코드 여부' },
    ],
    []
  )

  // 결과전달 형태
  const [rstTypeArray, setRstTypeArray] = useState<string[]>([])
  const rstTypeOptions = useMemo(
    () => [
      { val: 'rstTypeShortYn', txt: '단문' },
      { val: 'rstTypeLongYn', txt: '장문' },
      { val: 'rstTypeFileYn', txt: '파일' },
      { val: 'rstTypeUrlYn', txt: 'URL' },
    ],
    []
  )

  // 검사일
  const [tstDayweekArray, setTstDayweekArray] = useState<string[]>([])
  const tstDayweekOptions = useMemo(
    () => [
      { val: '0', txt: '월' },
      { val: '1', txt: '화' },
      { val: '2', txt: '수' },
      { val: '3', txt: '목' },
      { val: '4', txt: '금' },
      { val: '5', txt: '토' },
      { val: '6', txt: '일' },
    ],
    []
  )

  // ===== API 호출 =====
  // 검사종목 기본정보 조회
  const { callApi: getTestItem } = useApi<string, TestItemResponse>({
    api: tstItemService.getTestItem,
    onError: error => {
      console.error('조회 실패:', getMessages(error))
      openAlert(
        '오류',
        `검사종목 기본정보 조회에 실패했습니다.\n${getMessages(error) || '알 수 없는 오류'}`
      )
    },
  })

  // 검사종목 기본정보 등록
  const { callApi: registerItem } = useApi<
    TestItemRegisterRequest,
    TestItemResponse
  >({
    api: tstItemService.registerItem,
    onSuccess: () => {
      openAlert('등록 성공', '검사종목 기본정보가 등록되었습니다.')
      setRefreshKey(prev => prev + 1)
      setIsCreateMode(false)
    },
    onError: error => {
      console.error('등록 실패:', getMessages(error))
      openAlert(
        '오류',
        `검사종목 기본정보 등록에 실패했습니다.\n${getMessages(error) || '알 수 없는 오류'}`
      )
    },
  })

  // 검사종목 기본정보 수정
  const { callApi: updateItem } = useApi<
    { tstCd: string; data: TestItemUpdateRequest },
    TestItemResponse
  >({
    api: tstItemService.updateItem,
    onSuccess: () => {
      openAlert('수정 성공', '검사종목 기존정보가 수정되었습니다.')
      setRefreshKey(prev => prev + 1)
    },
    onError: error => {
      console.error('수정 실패:', getMessages(error))
      openAlert(
        '오류',
        `검사종목 기본정보 수정에 실패했습니다.\n${getMessages(error) || '알 수 없는 오류'}`
      )
    },
  })

  // ===== 데이터 저장 =====
  // Formik 설정
  const formik = useFormik<TestItemResponse>({
    initialValues: useMemo(() => {
      return formData
        ? {
            ...initialFormValues,
            ...formData,
          }
        : initialFormValues
    }, [formData]),
    enableReinitialize: true,
    validationSchema,
    onSubmit: async values => {
      // 날짜 체크
      const today = dayjs().startOf('day')
      const startDt = dayjs(values.startDt).startOf('day')
      if (isCreateMode && startDt.isBefore(today)) {
        openAlert('오류', '시작일은 과거일 수 없습니다.')
        return
      }
      const endDt = dayjs(values.endDt).startOf('day')
      if (endDt.isBefore(startDt)) {
        openAlert('오류', '종료일은 시작일보다 과거일 수 없습니다.')
        return
      }

      const startDtString = startDt.format('YYYY-MM-DD')
      const endDtString = endDt.format('YYYY-MM-DD')

      const submitValues = {
        ...values,
        startDt: startDtString,
        endDt: endDtString,
        useYn: tstCdBasicInfoArray.includes('useYn'),
        reqPossYn: tstCdBasicInfoArray.includes('reqPossYn'),
        webKorYn: tstCdBasicInfoArray.includes('webKorYn'),
        webEngYn: tstCdBasicInfoArray.includes('webEngYn'),
        tstSubYn: tstCdBasicInfoArray.includes('tstSubYn'),
        rstTypeShortYn: rstTypeArray.includes('rstTypeShortYn'),
        rstTypeLongYn: rstTypeArray.includes('rstTypeLongYn'),
        rstTypeFileYn: rstTypeArray.includes('rstTypeFileYn'),
        rstTypeUrlYn: rstTypeArray.includes('rstTypeUrlYn'),
      }

      const cleanedValues = Object.fromEntries(
        Object.entries(submitValues).map(([key, value]) => {
          const val = typeof value === 'string' ? value.trim() : value
          return [key, isEmptyValue(val) ? undefined : val]
        })
      )

      if (isCreateMode) {
        const requestBody = { ...cleanedValues } as TestItemRegisterRequest
        const result = await registerItem(requestBody)
        if (!result) return
        setFormData(values)
      } else {
        if (!formik.dirty) {
          openCustomDialog({
            data: {
              header: '오류',
              content: '변경된 내용이 없습니다.',
              footer: {
                close: {
                  txt: '확인',
                },
              },
            },
          })
          return
        }

        openConfirm(
          '검사종목 기본정보 수정',
          '수정사유를 등록하시겠습니까?',
          async () => {
            openUpdateReasonDialog({
              data: {
                header: '검사종목 기본정보 수정',
                onConfirm: async (reason: string) => {
                  const requestBody = {
                    ...cleanedValues,
                    updateReason: reason,
                  } as TestItemUpdateRequest
                  const result = await updateItem({ tstCd: values.tstCd, data: requestBody })
                  if (!result) return
                  setFormData(values)
                  if (onItemUpdated) {
                    const updated = await getTestItem(values.tstCd)
                    onItemUpdated(updated)
                  }
                },
              },
            })
          },
          async () => {
            const requestBody = { ...cleanedValues } as TestItemUpdateRequest
            const result = await updateItem({ tstCd: values.tstCd, data: requestBody })
            if (!result) return
            setFormData(values)
            if (onItemUpdated) {
              const updated = await getTestItem(values.tstCd)
              onItemUpdated(updated)
            }
          }
        )
      }
    },
  })

  // 저장 버튼
  const handleSaveNewTestItem = useCallback(() => {
    formik.handleSubmit()
  }, [formik])

  // 변경이력 조회 버튼
  const handleSelectHistory = useCallback(() => {
    if (!!formData?.tstCd) {
      openTestItemHistoryDialog({
        data: {
          header: `[${formData.tstCd} - ${formData.tstNm}] 변경이력`,
          tstCd: formData.tstCd,
        },
      })
    } else {
      openAlert('오류', '조회하려는 대상 검사종목을 선택해주세요.')
    }
  }, [formData])

  useEffect(() => {
    if (activeIndex === 0) {
      if (!!selectedItem?.tstCd) {
        // 편집 모드
        getTestItem(selectedItem.tstCd).then((res: TestItemResponse) => {
          setIsCreateMode(false)
          setSelectedLargeCd(res.tstLargeCateCd)
          setFormData(res)
          if (res.tstMethodCd) {
            setTstMethodCdDisplayName(getSystemCodeName('TM', res.tstMethodCd))
          }

          const array = []
          if (res.useYn) array.push('useYn')
          if (res.reqPossYn) array.push('reqPossYn')
          if (res.webKorYn) array.push('webKorYn')
          if (res.webEngYn) array.push('webEngYn')
          if (res.tstSubYn) array.push('tstSubYn')
          setTstCdBasicInfoArray(array)

          // 결과전달 형태
          const array2 = []
          if (res.rstTypeShortYn) array2.push('rstTypeShortYn')
          if (res.rstTypeLongYn) array2.push('rstTypeLongYn')
          if (res.rstTypeFileYn) array2.push('rstTypeFileYn')
          if (res.rstTypeUrlYn) array2.push('rstTypeUrlYn')
          setRstTypeArray(array2)

          // 검사일
          const array3: string[] = []
          if (res.tstDayweek) {
            const valueArray = res.tstDayweek.split('')
            valueArray.forEach((val, idx) => {
              if (val === 'Y') array3.push(idx.toString())
            })
          }
          setTstDayweekArray(array3)
        })
      } else if (copySourceTstCd) {
        // 복사 모드
        getTestItem(copySourceTstCd).then((res: TestItemResponse) => {
          setIsCreateMode(true)
          setSelectedLargeCd(res.tstLargeCateCd)
          setFormData({
            ...res,
            tstCd: '',
            creator: '',
            createDtime: '',
            updater: '',
            updateDtime: '',
          })
          if (res.tstMethodCd) {
            setTstMethodCdDisplayName(getSystemCodeName('TM', res.tstMethodCd))
          }

          const array = []
          if (res.useYn) array.push('useYn')
          if (res.reqPossYn) array.push('reqPossYn')
          if (res.webKorYn) array.push('webKorYn')
          if (res.webEngYn) array.push('webEngYn')
          if (res.tstSubYn) array.push('tstSubYn')
          setTstCdBasicInfoArray(array)

          // 결과전달 형태
          const array2 = []
          if (res.rstTypeShortYn) array2.push('rstTypeShortYn')
          if (res.rstTypeLongYn) array2.push('rstTypeLongYn')
          if (res.rstTypeFileYn) array2.push('rstTypeFileYn')
          if (res.rstTypeUrlYn) array2.push('rstTypeUrlYn')
          setRstTypeArray(array2)

          // 검사일
          const array3: string[] = []
          if (res.tstDayweek) {
            const valueArray = res.tstDayweek.split('')
            valueArray.forEach((val, idx) => {
              if (val === 'Y') array3.push(idx.toString())
            })
          }
          setTstDayweekArray(array3)
        })
      } else {
        // 신규 모드
        setIsCreateMode(true)
        setFormData(initialFormValues)
        setTstMethodCdDisplayName('')
        setTstCdBasicInfoArray([])
        setRstTypeArray([])
        setTstDayweekArray([])
      }
    }
  }, [selectedItem, copySourceTstCd])

  // ===== form data 변경 커스텀 이벤트 =====
  // 대분류
  const handleTstLargeCateCdChange = useCallback(
    (e: any) => {
      const tstLargeCateCd = !!e.value ? e.value : undefined
      formik.setFieldValue('tstLargeCateCd', tstLargeCateCd)
      formik.setFieldValue('tstMediumCateCd', undefined) // 대분류 바뀌면 중분류 초기화
      setSelectedLargeCd(tstLargeCateCd)
    },
    [formik, setSelectedLargeCd]
  )

  // 검사소요일
  const handleTstTatdayChange = useCallback(
    (e: any) => {
      const tstTatday = !!e.target.value ? Number(e.target.value) : 0
      formik.setFieldValue('tstTatday', tstTatday)
    },
    [formik]
  )

  // 기본정보 체크박스
  const handleBasicInfoCheckBoxChange = useCallback(
    (e: any) => {
      const checked = e.originalEvent.checked
      const targetValue = e.originalEvent.target.value.val
      const array = checked
        ? [...tstCdBasicInfoArray, targetValue]
        : tstCdBasicInfoArray.filter(item => targetValue !== item)
      setTstCdBasicInfoArray(array)
      formik.setFieldValue(targetValue, checked)
    },
    [tstCdBasicInfoArray, setTstCdBasicInfoArray, formik]
  )

  // 결과전달 형태 체크박스
  const handleRstTypeCheckBoxChange = useCallback(
    (e: any) => {
      const checked = e.originalEvent.checked
      const targetValue = e.originalEvent.target.value.val
      const array = checked
        ? [...rstTypeArray, targetValue]
        : rstTypeArray.filter(item => targetValue !== item)
      setRstTypeArray(array)
      formik.setFieldValue(targetValue, checked)
    },
    [rstTypeArray, setRstTypeArray, formik]
  )

  // 검사일 체크박스
  const handleTstDayweekCheckBoxChange = useCallback(
    (e: any) => {
      const checked = e.originalEvent.checked
      const targetValue = e.originalEvent.target.value.val
      const array = checked
        ? [...tstDayweekArray, targetValue]
        : tstDayweekArray.filter(item => targetValue !== item)
      setTstDayweekArray(array)
    },
    [tstDayweekArray, setTstDayweekArray]
  )

  useEffect(() => {
    if (formik) {
      const value = 'NNNNNNN'
      const valueArray = value.split('')
      tstDayweekArray.forEach(idx => {
        const n = Number(idx)
        if (n >= 0 && n < valueArray.length) {
          valueArray[n] = 'Y'
        }
      })
      formik.setFieldValue('tstDayweek', valueArray.join(''))
    }
  }, [tstDayweekArray])

  // 검사방법
  const handleTstMethodCdChange = useCallback(
    (e: any) => {
      const selected = e.selectedItem
      if (selected) {
        setTstMethodCdDisplayName(selected.cdNm)
        formik.setFieldValue('tstMethodCd', selected.cd)
      } else {
        setTstMethodCdDisplayName(e.value)
      }
    },
    [formik, setTstMethodCdDisplayName]
  )

  // ===== 버튼 =====
  const formBtns: DataTableTopBtn[] = useMemo(
    () => [
      {
        key: 'add',
        txt: '변경이력 조회',
        action: handleSelectHistory,
        authorities: ['AU_BOM'],
      },
      { key: 'save', action: handleSaveNewTestItem, authorities: ['AU_BOM'] },
    ],
    [handleSaveNewTestItem, handleSelectHistory]
  )

  return {
    formBtns,
    formik,
    largeCateOptions,
    mediumCateOptions,
    handleTstLargeCateCdChange,
    insuApplyCdOptions,
    handleTstTatdayChange,
    tstCdBasicInfoArray,
    tstCdBasicInfoOptions,
    handleBasicInfoCheckBoxChange,
    rstTypeArray,
    rstTypeOptions,
    handleRstTypeCheckBoxChange,
    tstDayweekArray,
    tstDayweekOptions,
    handleTstDayweekCheckBoxChange,
    tstMethodCdDisplayName,
    handleTstMethodCdChange,
    isCreateMode,
  }
}
