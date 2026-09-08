import { FormBtn } from '@/components'
import { AttachedFile } from '@/core/dto/shared/attachFile.dto'
import { SpecimenContainerDto } from '@/core/dto/tst/tstContainer.dto'
import attachFileService from '@/core/services/shared/attachFile.service'
import tstContainerService from '@/core/services/tst/tstContainer.service'
import { DataTableTopBtn } from '@components/shared/datatable/DataTableTopBtns'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { DialogType } from '@enums/shared/common.enums'
import useApi from '@hooks/shared/api/useApi'
import useDialog from '@hooks/shared/useDialog'
import { usePageDraft } from '@hooks/shared/usePageDraft'
import { useSearchForm } from '@hooks/shared/useSearchForm'
import { getMessages } from '@utils/shared/common.utils'
import { useFormik } from 'formik'
import { ColumnProps } from 'primereact/column'
import * as Yup from 'yup'
import { useCallback, useEffect, useMemo, useRef, useState } from 'react'

// Validation Schema
const validationSchema = Yup.object({
  spcmCntnCd: Yup.string()
    .required('용기코드는 필수입니다')
    .max(50, '용기코드는 최대 50자까지 입력 가능합니다'),
  cntnNm: Yup.string()
    .required('용기명은 필수입니다')
    .max(100, '용기명은 최대 100자까지 입력 가능합니다'),
  cntnEngNm: Yup.string()
    .required('용기명(영문)은 필수입니다')
    .max(100, '용기명(영문)은 최대 100자까지 입력 가능합니다')
    .matches(/^[\x20-\x7E]*$/, '영문, 숫자, 특수문자만 입력 가능합니다'),
  cntnFileId: Yup.string()
    .nullable()
    .max(50, '파일 아이디는 최대 50자까지 입력 가능합니다'),
})

// form 초깃값
const initialValues: SpecimenContainerDto = {
  spcmCntnCd: '',
  cntnNm: '',
  cntnEngNm: '',
  cntnFileId: '',
}

/**
 * 검체 용기 페이지 비즈니스 로직
 * - 용기 목록 조회, 검색
 * - 용기 등록, 수정, 삭제
 * - 선택된 검체 상태 관리
 * - Formik 폼 관리
 */
export const useSpecimenContainer = () => {
  const isDraftReadyRef = useRef(false)
  const { getDraft, saveDraft } = usePageDraft<{
    values: { cntnNm: string }
    searchParam: { cntnNm: string }
  }>({ version: 1 })

  const [selectedSpe, setSelectedSpe] = useState<SpecimenContainerDto | null>(
    null
  ) // 현재 선택된 검체용기 관리용
  const [detailFiles, setDetailFiles] = useState<AttachedFile[]>([]) // 현재 파일 관리용
  const [uploadFiles, setUploadFiles] = useState<File | null>(null) // 업로드한 파일 저장용
  const [isFileChanged, setIsFileChanged] = useState(false) // 파일 수정 확인용
  const [refreshKey, setRefreshKey] = useState(0)
  const emptyMessage = useMemo(() => customEmptyMessageThin(), [])
  const { openAlert, openConfirm } = useDialog(DialogType.CustomDlg)

  // ===== 초기화 함수 =====
  // apiDataTable, 선택된 검체용기, form input, fileInput, file 수정 상태 초기화
  const resetState = () => {
    setRefreshKey(prev => prev + 1)
    setSelectedSpe(null)
    formik.resetForm({ values: initialValues })
    setDetailFiles([])
    setUploadFiles(null)
    setIsFileChanged(false)
  }

  // ===== 검색 폼 관리 (useSearchForm 사용) =====
  const searchForm = useSearchForm(
    {
      cntnNm: '',
    },
    () => {
      resetState()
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

  // ===== API 호출 =====
  // 검체 용기 상세 조회
  const { callApi: getContainerDetail } = useApi({
    api: tstContainerService.getContainerDetail,
    onSuccess: async res => {
      setSelectedSpe(res)

      if (res.cntnFileId) {
        try {
          const response = await attachFileService.getFilesByGroupId(
            res.cntnFileId
          )
          setDetailFiles(response.data ?? [])
        } catch (err) {
          console.error(err)
          openAlert('오류', '이미지 파일 로드에 실패했습니다.')
          setDetailFiles([])
        }
      } else {
        setDetailFiles([])
      }
    },
    onError: err => {
      console.error(err)
      openAlert(
        '오류',
        `검체 용기 상세 정보를 불러오는데 실패했습니다.\n${getMessages(err) || '알 수 없는 오류'}`
      )
    },
  })

  // 검체 용기 등록
  const { callApi: registerContainer } = useApi({
    api: tstContainerService.registerContainer,
    onSuccess: () => {
      openAlert('등록 완료', '검체 용기를 등록했습니다.')
      resetState()
    },
    onError: err => {
      console.error(err)
      openAlert(
        '오류',
        `검체 용기 등록을 실패했습니다.\n${getMessages(err) || '알 수 없는 오류'}`
      )
    },
  })

  // 검체 용기 수정
  const { callApi: updateContainer } = useApi({
    api: tstContainerService.updateContainer,
    onSuccess: () => {
      openAlert('수정 완료', '검체 용기를 수정했습니다.')
      resetState()
    },
    onError: err => {
      console.error(err)
      openAlert(
        '오류',
        `검체 용기 수정을 실패했습니다.\n${getMessages(err) || '알 수 없는 오류'}`
      )
    },
  })

  // 검체 용기 삭제
  const { callApi: deleteContainer } = useApi({
    api: tstContainerService.deleteContainer,
    onSuccess: () => {
      openAlert('삭제 완료', '검체 용기를 삭제했습니다.')
      resetState()
    },
    onError: err => {
      console.error(err)
      openAlert(
        '오류',
        `검체 용기 삭제를 실패했습니다.\n${getMessages(err) || '알 수 없는 오류'}`
      )
    },
  })

  // ===== Formik 필드 onChange 핸들러 (null 처리용) =====
  // 검색 버튼 핸들러
  const handleSearch = searchForm.submitForm

  // 검색 초기화 - useSearchForm의 handleReset 사용
  const handleReset = useCallback(() => {
    resetState()
    searchForm.handleReset()
  }, [searchForm])

  const handleSelectionChange = useCallback((e: any) => {
    if (e.value === null) return // 동일 행 재클릭 시 선택 해제 방지
    if (!e?.value) {
      resetState()
      return
    }

    setIsFileChanged(false)
    formik.resetForm({ values: e.value })

    return getContainerDetail(e.value.spcmCntnCd)
  }, [])

  // 신규 버튼 핸들러
  const handleAddContainer = useCallback(() => {
    setIsFileChanged(false)
    resetState()
  }, [])

  // 검체 용기 등록 핸들러
  const handleCreate = useCallback(
    (data: SpecimenContainerDto) => {
      return registerContainer(data)
    },
    [registerContainer]
  )

  // 검체 용기 수정 핸들러
  const handleUpdate = useCallback(
    (data: SpecimenContainerDto) => {
      if (!selectedSpe) {
        openAlert('오류', '수정할 검체 용기를 선택해주세요.')
        return
      }
      return updateContainer(data)
    },
    [selectedSpe, updateContainer]
  )

  // 삭제 버튼
  const handleDelete = useCallback(async () => {
    if (!selectedSpe) {
      openAlert('오류', '삭제할 검체 용기를 선택해주세요.')
      return
    }

    openConfirm(
      '검체용기 삭제',
      '선택하신 검체 용기를 삭제하시겠습니까?',
      async () => {
        await deleteContainer(selectedSpe.spcmCntnCd)
      }
    )
  }, [selectedSpe])

  const handleSubmit = async (values: SpecimenContainerDto) => {
    if (selectedSpe && !formik.dirty && !isFileChanged) {
      openAlert('오류', '변경된 내용이 없습니다.')
      return
    }

    try {
      try {
        await validationSchema.validate(values, { abortEarly: false })
      } catch (err) {
        if (err instanceof Yup.ValidationError) {
          openAlert(
            '입력값 검증 오류',
            err.errors.map(msg => `• ${msg}`).join('\n')
          )
          return
        }
      }

      let cntnFileId = values.cntnFileId || ''

      if (isFileChanged) {
        /** (1) 기존 파일 삭제 */
        if (detailFiles.length > 0 && cntnFileId) {
          await attachFileService.deleteAttachedFile(cntnFileId)
          cntnFileId = ''
        }

        /** (2) 신규 파일 업로드 */
        if (uploadFiles) {
          // 첨부 파일 저장
          const saveAtchFileInfo = await attachFileService.uploadFile({
            file: uploadFiles,
            fileType: 'TST_CONTENT',
          })

          // attachFile DB에 저장
          const result = await attachFileService.saveAttachedFiles({
            attachedFileGroupId: values.cntnFileId ?? null,
            newFiles: [
              {
                uploadType: 'TST_CONTENT',
                filePath: saveAtchFileInfo.data.filePath,
                orgFileName: uploadFiles.name,
                realFileName: saveAtchFileInfo.data.realFileName,
                fileSize: uploadFiles.size,
                mimeType: uploadFiles.type,
                useYn: true,
                fileExtension: saveAtchFileInfo.data.fileExtension,
              },
            ],
          })

          cntnFileId = result.data.attachedFileGroupId
        }
      }

      const submitData: SpecimenContainerDto = {
        ...values,
        cntnFileId,
      }

      // Container DB에 저장
      if (selectedSpe) {
        await handleUpdate(submitData)
      } else {
        await handleCreate(submitData)
      }
    } catch (err) {
      console.error(err)
      openAlert('오류', `검체 용기 저장을 실패했습니다.\n${String(err)}`)
    }
  }

  // ===== Formik 설정 =====
  const formik = useFormik<SpecimenContainerDto>({
    initialValues,
    enableReinitialize: true,
    onSubmit: handleSubmit,
  })

  // API 검색 파라미터 병합 (useSearchForm의 searchParam 사용)
  const mergedSearchParam = useMemo(() => {
    const params: any = {
      _refreshKey: refreshKey,
    }

    // 빈 값이 아닌 경우만 추가
    if (searchForm.searchParam.cntnNm) {
      params.cntnNm = searchForm.searchParam.cntnNm
    }

    return params
  }, [searchForm.searchParam, refreshKey])

  const topBtns: DataTableTopBtn[] = useMemo(
    () => [
      { key: 'add', action: handleAddContainer, authorities: ['AU_BOM'] },
      { key: 'del', action: handleDelete, authorities: ['AU_BOM'] },
    ],
    [handleAddContainer, handleDelete]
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

  const dtColumns: ColumnProps[] = useMemo(
    () => [
      {
        header: '용기코드',
        field: 'spcmCntnCd',
        style: { width: '120px' },
      },
      {
        header: '용기명',
        field: 'cntnNm',
        style: { textAlign: 'left' },
      },
      {
        header: '용기명(영문)',
        field: 'cntnEngNm',
        style: { textAlign: 'left' },
      },
    ],
    []
  )

  return {
    formik,
    searchForm,
    handleSearch,
    handleReset,
    dtColumns,
    selectedSpe,
    topBtns,
    formBtns,
    mergedSearchParam,
    handleSelectionChange,
    emptyMessage,
    setIsFileChanged,
    detailFiles,
    setUploadFiles,
    setDetailFiles,
  }
}
