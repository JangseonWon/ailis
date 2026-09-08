import {
  TestReferenceRegisterRequest,
  TestReferenceResponse,
  TestReferenceSearchParam,
  TestReferenceUpdateRequest,
} from '@/core/dto/tst/tstReference.dto'
import tstReferenceService from '@/core/services/tst/tstReference.service'
import { FormBtn } from '@components/shared/button/FormBtns'
import { DialogType } from '@enums/shared/common.enums'
import useApi from '@hooks/shared/api/useApi'
import useDialog from '@hooks/shared/useDialog'
import { useSearchForm } from '@hooks/shared/useSearchForm'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import { getMessages } from '@utils/shared/common.utils'
import { ColumnProps } from 'primereact/column'
import * as Yup from 'yup'
import { useCallback, useEffect, useMemo, useRef, useState } from 'react'
import { usePageDraft } from '@hooks/shared/usePageDraft'

const initialSearchValues: TestReferenceSearchParam = {
  refCateCd: '',
}

// DB 제약 조건 기반 Validation Schema
const validationSchema = Yup.object().shape({
  refCd: Yup.string()
    .required('참조코드는 필수 입력 항목입니다.')
    .max(50, '참조코드는 최대 50자까지 입력 가능합니다.'),

  refCateCd: Yup.string()
    .required('참조분류는 필수 선택 항목입니다.')
    .max(50, '참조분류 코드는 최대 50자까지 입력 가능합니다.'),

  refNm: Yup.string()
    .required('참조명은 필수 입력 항목입니다.')
    .max(100, '참조명은 최대 100자까지 입력 가능합니다.'),

  refAbbrNm: Yup.string()
    .nullable()
    .max(50, '참조명 약어는 최대 50자까지 입력 가능합니다.'),

  refEngNm: Yup.string()
    .required('참조명(영문)은 필수 입력 항목입니다.')
    .max(100, '참조명(영문)은 최대 100자까지 입력 가능합니다.')
    .test(
      'ascii-only',
      '참조약어(영문)는 ASCII 문자만 입력 가능합니다 [\\x20-\\x7E]',
      value => {
        if (!value) return true
        return /^[\x20-\x7E]*$/.test(value)
      }
    ),

  refEngAbbrNm: Yup.string()
    .nullable()
    .max(50, '참조약어(영문)는 최대 50자까지 입력 가능합니다.')
    .test(
      'ascii-only',
      '참조약어(영문)는 ASCII 문자만 입력 가능합니다 [\\x20-\\x7E]',
      value => {
        if (!value) return true
        return /^[\x20-\x7E]*$/.test(value)
      }
    ),

  sortOrder: Yup.number()
    .required('정렬순서는 필수 입력 항목입니다.')
    .integer('정렬순서는 정수여야 합니다.')
    .typeError('정렬순서는 숫자만 입력 가능합니다.'),

  refType: Yup.string()
    .required('입력형태는 필수 선택 항목입니다.')
    .max(50, '입력형태는 최대 50자까지 입력 가능합니다.'),

  refSize: Yup.number()
    .nullable()
    .integer('입력길이는 정수여야 합니다.')
    .typeError('입력길이는 숫자만 입력 가능합니다.'),

  refMinVal: Yup.number()
    .nullable()
    .integer('최소값은 정수여야 합니다.')
    .typeError('최소값은 숫자만 입력 가능합니다.')
    .test(
      'min-max-validation',
      '최소값은 최대값 이하이어야 합니다.',
      function (value) {
        const { refMaxVal } = this.parent
        // 둘 다 값이 있을 때만 검증
        if (value != null && refMaxVal != null) {
          return value <= refMaxVal
        }
        return true
      }
    ),

  refMaxVal: Yup.number()
    .nullable()
    .integer('최대값은 정수여야 합니다.')
    .typeError('최대값은 숫자만 입력 가능합니다.')
    .test(
      'max-min-validation',
      '최대값은 최소값 이상이어야 합니다.',
      function (value) {
        const { refMinVal } = this.parent
        // 둘 다 값이 있을 때만 검증
        if (value != null && refMinVal != null) {
          return value >= refMinVal
        }
        return true
      }
    ),

  dataFormat: Yup.string()
    .nullable()
    .max(100, '포맷은 최대 100자까지 입력 가능합니다.'),

  dftData: Yup.string()
    .nullable()
    .max(1000, '기본값은 최대 1000자까지 입력 가능합니다.'),

  dftEngData: Yup.string()
    .nullable()
    .max(1000, '기본값(영문)은 최대 1000자까지 입력 가능합니다.')
    .test(
      'ascii-only',
      '기본값(영문)은 ASCII 문자만 입력 가능합니다 [\\x09-\\x0D, \\x20-\\x7E]',
      value => {
        if (!value) return true
        // 탭(\x09), 줄바꿈(\x0A), 캐리지리턴(\x0D) + 출력 가능 ASCII 허용
        return /^[\x09-\x0D\x20-\x7E]*$/.test(value)
      }
    ),
})

export const useTstReference = () => {
  const isDraftReadyRef = useRef(false)
  const { getDraft, saveDraft } = usePageDraft<{
    values: TestReferenceSearchParam
    searchParam: TestReferenceSearchParam
  }>({ version: 1 })

  const { useCodeOptions, getSystemCodeName } = useSystemCode([
    'TA',
    'REF_CATE',
  ])

  // CustomDlg 다이얼로그 훅
  const { openDialog, openConfirm } = useDialog(DialogType.CustomDlg)

  const [selectedRow, setSelectedRow] = useState<TestReferenceResponse | null>(
    null
  )
  const [refreshKey, setRefreshKey] = useState<number>(0)
  const [formData, setFormData] = useState<Partial<TestReferenceResponse>>({})
  const [originalData, setOriginalData] = useState<
    Partial<TestReferenceResponse>
  >({}) // 원본 데이터 저장
  const [isCreateMode, setIsCreateMode] = useState<boolean>(true) // 신규등록 플래그
  const [isPaginated, setIsPaginated] = useState<boolean>(false)

  // 검색 폼 관리
  const { searchParam, values, handleChange, submitForm, setValues, setSearchParams } =
    useSearchForm(initialSearchValues, () => {
      refreshTable()
      setSelectedRow(null)
      setFormData({})
      setIsCreateMode(false)
    })

  // eslint-disable-next-line react-hooks/exhaustive-deps
  useEffect(() => {
    const draft = getDraft()
    if (draft) {
      setValues(draft.values)
      setSearchParams(draft.searchParam)
    }
    isDraftReadyRef.current = true
  }, [])

  useEffect(() => {
    if (!isDraftReadyRef.current) return
    saveDraft({ values, searchParam })
  }, [values, searchParam, saveDraft])

  // 테이블 새로고침
  const refreshTable = useCallback(() => {
    setRefreshKey(prev => prev + 1)
  }, [])

  // ApiDataTable params (useMemo로 메모이제이션)
  const apiParams = useMemo(
    () => ({
      ...searchParam,
      _refreshKey: refreshKey,
    }),
    [searchParam, refreshKey]
  )

  // ==================== API Calls ====================

  // 상세 조회 API
  const { callApi: getReference } = useApi({
    api: tstReferenceService.getReference,
    onSuccess: data => {
      setFormData(data)
      setOriginalData(data) // 원본 데이터 저장
      setIsCreateMode(false)
    },
    onError: error => {
      console.error('상세 조회 실패:', error)
      openDialog({
        data: {
          header: '오류',
          content: '상세 조회에 실패했습니다.',
          footer: {
            close: {
              txt: '확인',
            },
          },
        },
      })
    },
  })

  // 등록 API
  const { callApi: createReference } = useApi({
    api: tstReferenceService.registerReference,
    onSuccess: () => {
      openDialog({
        data: {
          header: '등록 완료',
          content: '검사 항목이 등록되었습니다.',
          footer: {
            close: {
              txt: '확인',
            },
          },
        },
      })
      refreshTable()
      setFormData({})
      setOriginalData({})
      setSelectedRow(null)
      setIsCreateMode(false)
    },
    onError: error => {
      console.error('등록 실패:', getMessages(error))
      openDialog({
        data: {
          header: '오류',
          content: `검사 항목에 실패했습니다.\n${getMessages(error) || '알 수 없는 오류'}`,
          footer: {
            close: {
              txt: '확인',
            },
          },
        },
      })
    },
  })

  // 수정 API
  const { callApi: updateReference } = useApi({
    api: (params: { refCd: string; data: TestReferenceUpdateRequest }) =>
      tstReferenceService.updateReference(params),
    onSuccess: () => {
      openDialog({
        data: {
          header: '수정 완료',
          content: '검사 항목이 수정되었습니다.',
          footer: {
            close: {
              txt: '확인',
            },
          },
        },
      })
      refreshTable()
      setFormData({})
      setOriginalData({})
      setSelectedRow(null)
      setIsCreateMode(false)
    },
  })

  // 삭제 API
  const { callApi: deleteReference } = useApi({
    api: tstReferenceService.deleteReference,
    onSuccess: () => {
      openDialog({
        data: {
          header: '삭제 완료',
          content: '검사 항목이 삭제되었습니다.',
          footer: {
            close: {
              txt: '확인',
            },
          },
        },
      })
      refreshTable()
      setFormData({})
      setOriginalData({})
      setSelectedRow(null)
      setIsCreateMode(false)
    },
  })

  // ==================== Event Handlers ====================

  // 테이블 행 선택 - 상세 조회 API 호출
  const handleRowSelect = useCallback(
    (e: any) => {
      const selected = e.value as TestReferenceResponse

      // 선택된 row 상태 업데이트 (selection 표시용)
      setSelectedRow(selected)

      if (selected && selected.refCd) {
        // 신규등록 모드였다면 해제
        if (isCreateMode) {
          setIsCreateMode(false)
        }
        // 상세 조회 API 호출
        getReference(selected.refCd)
      }
    },
    [isCreateMode, getReference]
  )

  // 신규 버튼
  const handleNew = useCallback(() => {
    setIsCreateMode(true) // 신규등록 플래그 활성화
    setSelectedRow(null)
    setFormData({
      refCateCd: values.refCateCd || '',
      useYn: true,
      refNm: '',
      refAbbrNm: '',
      refEngNm: '',
      refEngAbbrNm: '',
      sortOrder: 0,
      refType: '',
      refSize: 0,
      rangeChkYn: false,
      refMinVal: 0,
      refMaxVal: 0,
      dataFormat: '',
      dftData: '',
      dftEngData: '',
    })
  }, [values.refCateCd])

  // 삭제 버튼
  const handleDelete = useCallback(async () => {
    if (!selectedRow) {
      openDialog({
        data: {
          header: '알림',
          content: '삭제할 항목을 선택해주세요.',
          footer: {
            close: {
              txt: '확인',
            },
          },
        },
      })
      return
    }

    if (await openConfirm('삭제 확인', '선택한 항목을 삭제하시겠습니까?')) {
      deleteReference(selectedRow.refCd)
    }
  }, [selectedRow, openDialog])

  // 저장 버튼
  const handleSave = useCallback(async () => {
    const requestData = {
      refCd: formData.refCd || '',
      refCateCd: formData.refCateCd || '',
      useYn: formData.useYn ?? true,
      refNm: formData.refNm || '',
      refAbbrNm: formData.refAbbrNm || '',
      refEngNm: formData.refEngNm || '',
      refEngAbbrNm: formData.refEngAbbrNm || '',
      sortOrder: formData.sortOrder ?? 0,
      refType: formData.refType || '',
      refSize: formData.refSize ?? 0,
      rangeChkYn: formData.rangeChkYn ?? false,
      refMinVal: formData.refMinVal ?? 0,
      refMaxVal: formData.refMaxVal ?? 0,
      dataFormat: formData.dataFormat || '',
      dftData: formData.dftData || '',
      dftEngData: formData.dftEngData || '',
    }

    // Yup Validation 실행
    try {
      await validationSchema.validate(requestData, { abortEarly: false })
    } catch (error) {
      if (error instanceof Yup.ValidationError) {
        // 모든 에러 메시지를 줄바꿈으로 연결
        const errorMessages = error.errors.map(msg => `• ${msg}`).join('\n')

        openDialog({
          data: {
            header: '입력값 검증 오류',
            content: errorMessages,
            footer: {
              close: {
                txt: '확인',
              },
            },
          },
        })
        return
      }
      openDialog({
        data: {
          header: '오류',
          content: '입력값 검증 중 오류가 발생했습니다.',
          footer: {
            close: {
              txt: '확인',
            },
          },
        },
      })
      return
    }

    // 신규등록 모드인 경우
    if (isCreateMode) {
      createReference(requestData)
    } else if (formData.refCd) {
      // 수정 모드 - 변경사항 체크
      const originalRequestData = {
        refCd: originalData.refCd || '',
        refCateCd: originalData.refCateCd || '',
        useYn: originalData.useYn ?? true,
        refNm: originalData.refNm || '',
        refAbbrNm: originalData.refAbbrNm || '',
        refEngNm: originalData.refEngNm || '',
        refEngAbbrNm: originalData.refEngAbbrNm || '',
        sortOrder: originalData.sortOrder ?? 0,
        refType: originalData.refType || '',
        refSize: originalData.refSize ?? 0,
        rangeChkYn: originalData.rangeChkYn ?? false,
        refMinVal: originalData.refMinVal ?? 0,
        refMaxVal: originalData.refMaxVal ?? 0,
        dataFormat: originalData.dataFormat || '',
        dftData: originalData.dftData || '',
        dftEngData: originalData.dftEngData || '',
      }

      // 변경사항이 있는지 비교
      if (JSON.stringify(requestData) === JSON.stringify(originalRequestData)) {
        openDialog({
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

      updateReference({
        refCd: requestData.refCd,
        data: requestData,
      })
    } else {
      openDialog({
        data: {
          header: '알림',
          content: '저장할 데이터가 없습니다.',
          footer: {
            close: {
              txt: '확인',
            },
          },
        },
      })
    }
  }, [
    formData,
    originalData,
    isCreateMode,
    createReference,
    updateReference,
    openDialog,
  ])

  // 폼 필드 변경
  const handleFormChange = useCallback(
    (field: keyof TestReferenceResponse, value: any) => {
      setFormData(prev => ({
        ...prev,
        [field]: value,
      }))
    },
    []
  )

  // 검색 필드 변경
  const handleSearchChange = useCallback(
    (e: any) => {
      handleChange(e)
    },
    [handleChange]
  )

  // 검색 초기화
  const handleSearchReset = useCallback(() => {
    setValues(initialSearchValues)
    setSelectedRow(null)
    setFormData({})
    setIsCreateMode(false)
  }, [setValues])

  // ==================== DataTable Config ====================

  const dtColumns: ColumnProps[] = useMemo(
    () => [
      {
        header: '코드',
        field: 'refCd',
        style: { width: '100px' },
      },
      {
        header: '분류',
        field: 'refCateCd',
        style: { width: '100px' },
        body: (rowData: TestReferenceResponse) =>
          getSystemCodeName('REF_CATE', rowData.refCateCd ?? ''),
      },
      {
        header: '순서',
        field: 'sortOrder',
        style: { width: '80px' },
      },
      {
        header: '참조명',
        field: 'refNm',
        bodyStyle: { textAlign: 'left' },
      },
      {
        header: '참조명 약어',
        field: 'refAbbrNm',
        bodyStyle: { textAlign: 'left' },
      },
      {
        header: '참조명(영문)',
        field: 'refEngNm',
        bodyStyle: { textAlign: 'left' },
      },
      {
        header: '참조명 약어(영문)',
        field: 'refEngAbbrNm',
        bodyStyle: { textAlign: 'left' },
      },
      {
        header: '입력타입',
        field: 'refType',
        style: { width: '100px' },
        body: (rowData: TestReferenceResponse) =>
          getSystemCodeName('TA', rowData.refType ?? ''),
      },
      {
        header: '크기',
        field: 'refSize',
        style: { width: '80px' },
      },
      {
        header: '범위확인',
        field: 'rangeChkYn',
        style: { width: '100px' },
        body: (rowData: TestReferenceResponse) =>
          rowData.rangeChkYn ? '사용' : '미사용',
      },
      {
        header: '최소값',
        field: 'refMinVal',
        style: { width: '100px' },
      },
      {
        header: '최대값',
        field: 'refMaxVal',
        style: { width: '100px' },
      },
      {
        header: '포맷',
        field: 'dataFormat',
        style: { width: '150px' },
      },
      {
        header: '기본값',
        field: 'dftData',
        bodyStyle: { textAlign: 'left' },
      },
    ],
    [getSystemCodeName]
  )

  const topBtns: FormBtn[] = useMemo(
    () => [
      { key: 'add', action: handleNew, authorities: ['AU_BOM'] },
      { key: 'del', action: handleDelete, authorities: ['AU_BOM'] },
    ],
    [handleNew, handleDelete]
  )

  // 참조분류 옵션
  const refCategoryOptions = useCodeOptions('REF_CATE')
  // 입력형태 옵션
  const refTypeOptions = useCodeOptions('TA')

  return {
    // 상태
    selectedRow,
    searchParam,
    values,
    formData,
    dtColumns,
    topBtns,
    apiParams, // 메모이제이션된 params 반환
    isCreateMode,
    refCategoryOptions,
    refTypeOptions,
    isPaginated,

    // 핸들러
    handleRowSelect,
    handleNew,
    handleDelete,
    handleSave,
    handleFormChange,
    handleSearchChange,
    handleSearchReset,
    submitForm,
  }
}
