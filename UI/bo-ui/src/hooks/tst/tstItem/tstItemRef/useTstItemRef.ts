import {
  TestItemListResponse,
  TestItemRefDetailResponse,
  TestItemRefItemResponse,
} from '@/core/dto/tst/tstItem.dto'
import { TestReferenceResponse } from '@/core/dto/tst/tstReference.dto'
import tstItemService from '@/core/services/tst/tstItem.service'
import tstReferenceService from '@/core/services/tst/tstReference.service'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { DialogType } from '@enums/shared/common.enums'
import useApi from '@hooks/shared/api/useApi'
import useDialog from '@hooks/shared/useDialog'
import { useSearchForm } from '@hooks/shared/useSearchForm'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import { useFormik } from 'formik'
import { isEqual } from 'lodash'
import { ColumnProps } from 'primereact/column'
import * as Yup from 'yup'
import { useCallback, useEffect, useMemo, useState } from 'react'

interface TabTestReferenceProps {
  selectedItem: TestItemListResponse | null
}

type refCdOption = TestReferenceResponse & {
  label: string
  value: string
}

const initalRefCdSearchValues = {
  refCateCd: '',
}

const initalRefDisplayValues = {
  refCd: '',
  refType: '',
  refSize: '',
}

const initialValues = {
  refItemId: '',
  refCateCd: '',
  tstCd: '',
  refCd: '',
  refNm: '',
  refType: '',
  refSize: undefined,
  sortOrder: undefined,
  estlYn: false,
}

const validationSchema = Yup.object({
  tstCd: Yup.string()
    .required('검사코드는 필수입니다')
    .max(50, '검사코드는 최대 50자까지 입력 가능합니다'),
  refCd: Yup.string()
    .required('참조코드는 필수입니다')
    .max(50, '참조코드는 최대 50자까지 입력 가능합니다'),
  estlYn: Yup.string().required('필수여부는 필수입니다'),
  sortOrder: Yup.string()
    .nullable()
    .matches(/^[\d\s]*$/, '정렬순서는 숫자만 입력 가능합니다'),
})

export const useTstItemRef = (selectedItem: TabTestReferenceProps) => {
  const { useCodeOptions, getSystemCodeName } = useSystemCode([
    'REF_CATE',
    'TA',
  ])
  const refCateOptions = useCodeOptions('REF_CATE')
  const [refDisplay, setRefDisplay] = useState(initalRefDisplayValues)
  const [saveType, setSaveType] = useState<'new' | 'edit'>('new')
  const [selectedSpe, setSelectedSpe] =
    useState<TestItemRefItemResponse | null>(null)
  const [refCdOptions, setRefCdOptions] = useState<refCdOption[]>([])
  const emptyMessage = useMemo(() => customEmptyMessageThin(), [])
  const { openAlert, openConfirm } = useDialog(DialogType.CustomDlg)
  const tstCd = selectedItem?.selectedItem?.tstCd

  const refCategoryOptions = useMemo(() => {
    return [{ label: '전체', value: '' }, ...refCateOptions]
  }, [refCateOptions])

  const initialSearchValues = {
    tstCd: selectedItem.selectedItem?.tstCd ?? '',
  }

  useEffect(() => {
    if (searchParam.tstCd != selectedItem?.selectedItem?.tstCd) {
      setSearchParams({
        ...searchParam,
        tstCd: selectedItem?.selectedItem?.tstCd ?? '',
      })
    }
  }, [selectedItem])

  const { searchParam, setSearchParams } = useSearchForm(
    initialSearchValues,
    submitValues => {
      setSearchParams(submitValues)
      setValues(initialValues)
      setSaveType('new')
    }
  )

  const {
    searchParam: refCdSearchParam,
    setSearchParams: setRefCdSearchParams,
  } = useSearchForm(initalRefCdSearchValues, submitValues => {
    setRefCdSearchParams(submitValues)
  })

  const {
    values: formikValues,
    setValues,
    handleChange: formikHandleChange,
    submitForm,
    setFieldValue,
    resetForm,
  } = useFormik<TestItemRefDetailResponse>({
    initialValues,
    onSubmit: async submitValues => {
      const validate = {
        refItemId: submitValues.refItemId,
        tstCd: searchParam.tstCd,
        refCd: refDisplay.refCd,
        estlYn: submitValues.estlYn,
        sortOrder: submitValues.sortOrder,
      }

      if (isDirtyByServer) {
        openAlert('오류', '변경된 내용이 없습니다.')
        return
      }

      try {
        await validationSchema.validate(validate, { abortEarly: false })
      } catch (error) {
        if (error instanceof Yup.ValidationError) {
          // 모든 에러 메시지를 줄바꿈으로 연결
          openAlert(
            '입력값 검증 오류',
            error.errors.map(msg => `• ${msg}`).join('\n')
          )
          return
        }
      }

      if (saveType === 'new') {
        await registerRefItem({
          tstCd: searchParam.tstCd,
          refCd: refDisplay.refCd,
          estlYn: submitValues.estlYn,
          sortOrder: Number(submitValues.sortOrder),
        })
      } else {
        await updateRefItem({
          refItemId: submitValues.refItemId,
          estlYn: submitValues.estlYn,
          sortOrder: Number(submitValues.sortOrder),
        })
      }
    },
  })

  const isDirtyByServer = useMemo(() => {
    if (!selectedSpe) return false

    const current = {
      estlYn: formikValues.estlYn ?? '',
      sortOrder: formikValues.sortOrder ?? 0,
    }

    return isEqual(current, {
      estlYn: selectedSpe.estlYn ?? '',
      sortOrder: selectedSpe.sortOrder ?? 0,
    })
  }, [formikValues, selectedSpe])

  const { callApi: getRefCd } = useApi({
    api: tstReferenceService.getAllReferences,
    onSuccess: (res: TestReferenceResponse[]) => {
      const mapped = res.map(item => ({
        ...item,
        label: `${item.refCd} - ${item.refNm}`,
        value: item.refCd,
      }))
      setRefCdOptions(mapped)
    },
  })

  useEffect(() => {
    if (!refCdSearchParam.refCateCd) {
      setRefCdOptions([])
    }
    getRefCd({ refCateCd: refCdSearchParam.refCateCd })
  }, [refCdSearchParam])

  const { callApi: getRefItemDetail } = useApi({
    api: tstItemService.getRefItem,
    onSuccess: res => {
      setValues(res)
      setRefCdSearchParams({ refCateCd: res.refCateCd })
      setRefDisplay({ ...refDisplay, refCd: res.refCd })
    },
    onError: err => {
      console.error(err)
      openAlert(
        '오류',
        `검체 참조 항목 상세 정보를 불러오는데 실패했습니다.\n${err}`
      )
    },
  })

  const { callApi: registerRefItem } = useApi({
    api: tstItemService.registerRefItem,
    onSuccess: () => {
      openAlert('등록 완료', '참조 항목을 등록했습니다.')
      setValues(initialValues)
      setSearchParams({ ...searchParam })
      setRefCdSearchParams(initalRefCdSearchValues)
      setRefDisplay(initalRefDisplayValues)
    },
    onError: err => {
      console.error(err)
      openAlert('오류', `참조 항목 등록을 실패했습니다.\n${err}`)
    },
  })

  const { callApi: updateRefItem } = useApi({
    api: (params: { refItemId: string; estlYn: boolean; sortOrder: number }) =>
      tstItemService.updateRefItem(params.refItemId, {
        estlYn: params.estlYn,
        sortOrder: params.sortOrder,
      }),
    onSuccess: () => {
      openAlert('수정 완료', '참조 항목을 수정했습니다.')
      setSearchParams({ ...searchParam })
      setSaveType('new')
      setSelectedSpe(null)
      setValues(initialValues)
      setRefCdSearchParams(initalRefCdSearchValues)
      setRefDisplay(initalRefDisplayValues)
    },
    onError: err => {
      console.error(err)
      openAlert('오류', `참조 항목 수정을 실패했습니다.\n${err}`)
    },
  })

  const { callApi: deleteRefItem } = useApi({
    api: tstItemService.deleteRefItem,
    onSuccess: () => {
      openAlert('성공', '참조 항목을 삭제했습니다.')
      setValues(initialValues)
      setSearchParams({ ...searchParam })
      setRefCdSearchParams(initalRefCdSearchValues)
      setRefDisplay(initalRefDisplayValues)
    },
    onError: err => {
      console.error(err)
      openAlert('오류', `참조 항목 삭제를 실패했습니다.\n${err}`)
    },
  })

  const handleAddRefItem = useCallback(() => {
    setSaveType('new')
    setSelectedSpe(null)
    setValues(initialValues)
    setRefCdSearchParams(initalRefCdSearchValues)
    setRefDisplay(initalRefDisplayValues)
  }, [])

  const handleDeleteRefItem = useCallback(async () => {
    if (!formikValues.refItemId) {
      openAlert('오류', '삭제하실 참조 항목을 선택해 주십시오.')
      return
    }

    openConfirm(
      '참조 항목 삭제',
      '선택하신 참조 항목을 삭제하시겠습니까?',
      async () => {
        await deleteRefItem(formikValues.refItemId)
      }
    )
  }, [formikValues])

  const handleSeclectedRow = useCallback(
    async (selected: any) => {
      setSaveType('edit')
      setRefDisplay({
        ...refDisplay,
        refType: selected.data.refType,
        refSize: selected.data.refSize,
      })
      setRefCdSearchParams({ ...refCdSearchParam, refCateCd: '' })
      await getRefItemDetail(selected.data.refItemId)
    },
    [selectedSpe, saveType]
  )

  const dtColumns: ColumnProps[] = useMemo(
    () => [
      {
        header: '참조코드',
        field: 'refCd',
        style: { width: '100px' },
      },
      {
        header: '분류',
        field: 'refCateCd',
        style: { width: '130px' },
        body: row => getSystemCodeName('REF_CATE', row.refCateCd),
      },
      {
        header: '순서',
        field: 'sortOrder',
        style: { width: '80px' },
      },
      {
        header: '참조항목명',
        field: 'refNm',
        style: { textAlign: 'left' },
      },
      {
        header: '필수',
        field: 'estlYn',
        style: { width: '80px' },
        body: row => (row.estlYn == true ? 'Y' : 'N'),
      },
    ],
    []
  )

  useEffect(() => {
    if (!tstCd || !selectedItem.selectedItem) return

    // 1. 저장 모드 초기화
    setSaveType('new')
    setSelectedSpe(null)

    // 2. Formik 초기화 (tstCd 포함)
    resetForm({
      values: {
        ...initialValues,
        tstCd: selectedItem.selectedItem.tstCd,
      },
    })

    // 3. 검색 조건 초기화
    setSearchParams({
      ...searchParam,
      tstCd: selectedItem.selectedItem.tstCd,
    })

    // 4. 참조 코드 관련 상태 초기화
    setRefCdSearchParams(initalRefCdSearchValues)
    setRefDisplay(initalRefDisplayValues)
  }, [tstCd])
  return {
    formikValues,
    dtColumns,
    searchParam,
    setSearchParams,
    refCategoryOptions,
    selectedSpe,
    setSelectedSpe,
    handleSeclectedRow,
    formikHandleChange,
    getSystemCodeName,
    refDisplay,
    saveType,
    handleAddRefItem,
    handleDeleteRefItem,
    submitForm,
    setFieldValue,
    refCdSearchParam,
    setRefCdSearchParams,
    refCdOptions,
    setRefDisplay,
    emptyMessage,
  }
}
