import { FormBtn } from '@/components'
import { EditorColumnProps } from '@/core/dto/shared/shared.dto'
import {
  SpecimenRegisterCommand,
  SpecimenResponse,
  SpecimenUpdateCommand,
} from '@/core/dto/tst/specimen.dto'
import specimenService from '@/core/services/tst/specimen.service'
import { DataTableTopBtn } from '@components/shared/datatable/DataTableTopBtns'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { DialogType } from '@enums/shared/common.enums'
import useApi from '@hooks/shared/api/useApi'
import useDialog from '@hooks/shared/useDialog'
import { useSearchForm } from '@hooks/shared/useSearchForm'
import useSystemCodeStore from '@store/useSystemCodeStore'
import { getMessages } from '@utils/shared/common.utils'
import { useFormik } from 'formik'
import * as Yup from 'yup'
import { useCallback, useEffect, useMemo, useRef, useState } from 'react'
import { usePageDraft } from '@hooks/shared/usePageDraft'

// Validation Schema
const validationSchema = Yup.object({
  spcmCd: Yup.string()
    .required('검체코드는 필수입니다')
    .max(50, '검체코드는 최대 50자까지 입력 가능합니다'),
  spcmCateCd: Yup.string()
    .nullable()
    .max(50, '분류코드는 최대 50자까지 입력 가능합니다'),
  spcmNm: Yup.string()
    .required('검체명(한글)은 필수입니다')
    .max(100, '검체명(한글)은 최대 100자까지 입력 가능합니다'),
  spcmAbbrNm: Yup.string()
    .nullable()
    .max(50, '검체약어명은 최대 50자까지 입력 가능합니다'),
  spcmEngNm: Yup.string()
    .required('검체명(영문)은 필수입니다')
    .max(100, '검체명(영문)은 최대 100자까지 입력 가능합니다')
    .matches(/^[\x20-\x7E]*$/, '영문, 숫자, 특수문자만 입력 가능합니다'),
  spcmEngAbbrNm: Yup.string()
    .nullable()
    .max(100, '검체영문약어명은 최대 100자까지 입력 가능합니다')
    .matches(/^[\x20-\x7E]*$/, '영문, 숫자, 특수문자만 입력 가능합니다'),
})

// Formik 초기값
const initialValues: SpecimenRegisterCommand = {
  spcmCd: '',
  spcmCateCd: null,
  useYn: true,
  spcmNm: '',
  spcmAbbrNm: null,
  spcmEngNm: '',
  spcmEngAbbrNm: null,
}

/**
 * 검체 관리 페이지 비즈니스 로직 관리
 * - 검체 목록 조회, 검색
 * - 검체 등록, 수정, 삭제
 * - 선택된 검체 상태 관리
 * - Formik 폼 관리
 */
export const useSpecimen = () => {
  const isDraftReadyRef = useRef(false)
  const { getDraft, saveDraft } = usePageDraft<{
    values: { spcmNm: string; spcmCateCd: string }
    searchParam: { spcmNm: string; spcmCateCd: string }
  }>({ version: 1 })

  // ===== 상태 관리 =====
  const [selectedSpecimen, setSelectedSpecimen] =
    useState<SpecimenResponse | null>(null)
  const [refreshKey, setRefreshKey] = useState(0)
  const { openDialog } = useDialog(DialogType.CustomDlg)
  const [isNew, setIsNew] = useState<boolean>(true)

  // ===== 검색 폼 관리 (useSearchForm 사용) =====
  const searchForm = useSearchForm(
    {
      spcmNm: '',
      spcmCateCd: '',
    },
    () => {
      // 검색 버튼 클릭 시 실행
      setRefreshKey(prev => prev + 1)
    }
  )

  // eslint-disable-next-line react-hooks/exhaustive-deps
  useEffect(() => {
    const draft = getDraft()
    if (draft) {
      searchForm.setValues(draft.values)
      searchForm.setSearchParams(draft.searchParam)
    }
    isDraftReadyRef.current = true
  }, [])

  useEffect(() => {
    if (!isDraftReadyRef.current) return
    saveDraft({
      values: searchForm.values,
      searchParam: searchForm.searchParam,
    })
  }, [searchForm.values, searchForm.searchParam, saveDraft])

  // ===== 시스템 코드 =====
  const { getSystemCodes, makeCodeOptions, systemCodes } = useSystemCodeStore()

  // SPCM_CATE (검체분류) 시스템 코드 로드
  useEffect(() => {
    getSystemCodes(['SPCM_CATE'])
  }, [])

  // 입력용 옵션 (기본)
  const spcmCateOptions = useMemo(
    () => makeCodeOptions('SPCM_CATE'),
    [systemCodes, makeCodeOptions]
  )

  // 검색용 옵션 ('전체' 포함)
  const searchSpcmCateOptions = useMemo(
    () => [{ label: '전체', value: '' }, ...makeCodeOptions('SPCM_CATE')],
    [systemCodes, makeCodeOptions]
  )

  // ===== API 호출 =====
  // 검체 등록
  const { callApi: registerSpecimen } = useApi<
    SpecimenRegisterCommand,
    SpecimenResponse
  >({
    api: specimenService.registerSpecimen,
    onSuccess: () => {
      openDialog({
        data: {
          header: '성공',
          content: '검체가 등록되었습니다.',
          footer: {
            close: {
              txt: '확인',
            },
          },
        },
      })
      setRefreshKey(prev => prev + 1)
      formik.resetForm()
      setSelectedSpecimen(null)
      setIsNew(true)
    },
    onError: error => {
      console.error('등록 실패:', getMessages(error))
      openDialog({
        data: {
          header: '오류',
          content: `검체 등록에 실패했습니다.\n${getMessages(error) || '알 수 없는 오류'}`,
          footer: {
            close: {
              txt: '확인',
            },
          },
        },
      })
    },
  })

  // 검체 수정
  const { callApi: updateSpecimenApi } = useApi<
    { spcmCd: string; data: SpecimenUpdateCommand },
    SpecimenResponse
  >({
    api: specimenService.updateSpecimen,
    onSuccess: () => {
      openDialog({
        data: {
          header: '성공',
          content: '검체가 수정되었습니다.',
          footer: {
            close: {
              txt: '확인',
            },
          },
        },
      })
      setRefreshKey(prev => prev + 1)
      formik.resetForm()
      setSelectedSpecimen(null)
      setIsNew(true)
    },
    onError: error => {
      console.error('수정 실패:', getMessages(error))
      openDialog({
        data: {
          header: '오류',
          content: `검체 수정에 실패했습니다.\n${getMessages(error) || '알 수 없는 오류'}`,
          footer: {
            close: {
              txt: '확인',
            },
          },
        },
      })
    },
  })

  // 검체 삭제
  const { callApi: deleteSpecimen } = useApi<string, void>({
    api: specimenService.deleteSpecimen,
    onSuccess: () => {
      openDialog({
        data: {
          header: '성공',
          content: '검체가 삭제되었습니다.',
          footer: {
            close: {
              txt: '확인',
            },
          },
        },
      })
      setRefreshKey(prev => prev + 1)
      setSelectedSpecimen(null)
    },
    onError: error => {
      console.error('삭제 실패:', getMessages(error))
      openDialog({
        data: {
          header: '오류',
          content: `검체 삭제에 실패했습니다.\n${getMessages(error) || '알 수 없는 오류'}`,
          footer: {
            close: {
              txt: '확인',
            },
          },
        },
      })
    },
  })

  // ===== 이벤트 핸들러 =====
  // 검색 핸들러 - useSearchForm의 submitForm 사용
  const handleSearch = searchForm.submitForm

  // 검색 초기화 - useSearchForm의 handleReset 사용
  const handleReset = useCallback(() => {
    searchForm.handleReset()
    setRefreshKey(prev => prev + 1)
  }, [searchForm])

  // 검체 등록 핸들러
  const handleCreate = useCallback(
    (data: SpecimenRegisterCommand) => {
      return registerSpecimen(data)
    },
    [registerSpecimen]
  )

  // 검체 수정 핸들러
  const handleUpdate = useCallback(
    (data: SpecimenUpdateCommand) => {
      if (!selectedSpecimen) {
        openDialog({
          data: {
            header: '오류',
            content: '수정할 검체를 선택해주세요.',
            footer: {
              close: {
                txt: '확인',
              },
            },
          },
        })
        return
      }
      updateSpecimenApi({ spcmCd: selectedSpecimen.spcmCd, data: data })
    },
    [selectedSpecimen, updateSpecimenApi, openDialog]
  )

  // ===== Formik 설정 =====
  const formik = useFormik({
    initialValues,
    validationSchema,
    enableReinitialize: true,
    onSubmit: values => {
      // 수정 모드일 때 변경사항 체크
      if (selectedSpecimen && !formik.dirty) {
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

      if (selectedSpecimen) {
        // 수정 모드
        const { spcmCd, ...updateData } = values
        handleUpdate(updateData as SpecimenUpdateCommand)
      } else {
        // 등록 모드
        handleCreate(values)
      }
    },
  })

  // 선택된 검체 변경 시 폼 업데이트
  useEffect(() => {
    if (selectedSpecimen) {
      formik.resetForm({ values: selectedSpecimen })
    } else {
      setIsNew(true)
      formik.resetForm({ values: initialValues })
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [selectedSpecimen])

  // ===== Formik 필드 onChange 핸들러 (null 처리용) =====
  const handleNullableFieldChange = useCallback(
    (fieldName: string) => (e: React.ChangeEvent<HTMLInputElement>) => {
      formik.setFieldValue(fieldName, e.target.value || null)
    },
    [formik]
  )

  const handleSelectChange = useCallback(
    (fieldName: string) => (e: { value: any }) => {
      formik.setFieldValue(fieldName, e.value || null)
    },
    [formik]
  )

  // 검체 삭제 핸들러
  const handleDelete = useCallback(() => {
    if (!selectedSpecimen) {
      openDialog({
        data: {
          header: '오류',
          content: '삭제할 검체를 선택해주세요.',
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
        header: '확인',
        content: `검체 "${selectedSpecimen.spcmNm}"를 삭제하시겠습니까?`,
        footer: {
          confirm: {
            txt: '삭제',
          },
          close: {
            txt: '취소',
          },
        },
      },
      actions: {
        confirm: () => {
          deleteSpecimen(selectedSpecimen.spcmCd)
        },
      },
    })
  }, [selectedSpecimen, openDialog, deleteSpecimen])

  // 신규 버튼 핸들러
  const handleNew = useCallback(() => {
    setSelectedSpecimen(null)
    setIsNew(true)
  }, [])

  const handleSelectionChange = useCallback((e: any) => {
    setSelectedSpecimen(e.value)
    setIsNew(false)
  }, [])

  // ===== DataTable 컬럼 정의 =====
  const dtColumns: EditorColumnProps[] = useMemo(
    () => [
      {
        header: '코드',
        field: 'spcmCd',
        style: { width: '100px' },
      },
      {
        header: '분류',
        field: 'spcmCateCd',
        style: { width: '100px' },
        body: (rowData: SpecimenResponse) => {
          const option = spcmCateOptions.find(
            opt => opt.value === rowData.spcmCateCd
          )
          return option ? option.label : rowData.spcmCateCd
        },
      },
      {
        header: '검체명',
        field: 'spcmNm',
        style: { width: '150px' },
        bodyStyle: { textAlign: 'left' },
      },
      {
        header: '검체명(영문)',
        field: 'spcmEngNm',
        style: { width: '150px' },
        bodyStyle: { textAlign: 'left' },
      },
    ],
    [spcmCateOptions]
  )

  // API 검색 파라미터 병합 (useSearchForm의 searchParam 사용)
  const mergedSearchParam = useMemo(() => {
    const params: any = {
      _refreshKey: refreshKey,
    }

    // 빈 값이 아닌 경우만 추가
    if (searchForm.searchParam.spcmNm) {
      params.spcmNm = searchForm.searchParam.spcmNm
    }
    if (searchForm.searchParam.spcmCateCd) {
      params.spcmCateCd = searchForm.searchParam.spcmCateCd
    }

    return params
  }, [searchForm.searchParam, refreshKey])

  // 그리드 빈 메시지
  const gridEmptyMessage = useCallback(() => customEmptyMessageThin(), [])

  const topBtns: DataTableTopBtn[] = useMemo(
    () => [
      { key: 'add', action: handleNew, authorities: ['AU_BOM'] },
      { key: 'del', action: handleDelete, authorities: ['AU_BOM'] },
    ],
    [handleNew, handleDelete]
  )

  const formBtns: FormBtn[] = useMemo(
    () => [
      {
        key: 'save',
        action: formik.handleSubmit,
        authorities: ['AU_BOM'],
      },
    ],
    []
  )
  useEffect(() => {
    // 초기 렌더링 방어
    if (
      searchForm.searchParam.spcmNm &&
      searchForm.searchParam.spcmCateCd === undefined
    )
      return

    // 1. 선택 해제
    setSelectedSpecimen(null)

    // 2. Formik 완전 초기화
    formik.resetForm({ values: initialValues })
  }, [searchForm.searchParam.spcmNm, searchForm.searchParam.spcmCateCd])

  return {
    // 상태
    selectedSpecimen,
    setSelectedSpecimen,
    isNew,

    // 검색 폼 (useSearchForm)
    searchForm,

    // 상세 폼 (Formik)
    formik,

    // 시스템 코드
    spcmCateOptions,

    // 검색 파라미터
    mergedSearchParam,
    searchSpcmCateOptions,

    // UI 요소
    dtColumns,
    topBtns,
    formBtns,
    gridEmptyMessage,

    // 이벤트 핸들러
    handleSearch,
    handleReset,
    handleCreate,
    handleUpdate,
    handleDelete,
    handleNew,
    handleSelectionChange,
    handleNullableFieldChange,
    handleSelectChange,
  }
}
