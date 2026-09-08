import { AttachedFile } from '@/core/dto/shared/attachFile.dto'
import {
  TestDocumentReq,
  TestDocumentRes,
} from '@/core/dto/tst/testDocument.dto'
import attachFileService from '@/core/services/shared/attachFile.service'
import testDocumentService from '@/core/services/tst/testDocument.service'
import { DialogType } from '@enums/shared/common.enums'
import useApi from '@hooks/shared/api/useApi'
import useDialog from '@hooks/shared/useDialog'
import { useFileUpload } from '@hooks/shared/useFileUpload'
import { usePageDraft } from '@hooks/shared/usePageDraft'
import { useSearchForm } from '@hooks/shared/useSearchForm'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import { getMessages } from '@utils/shared/common.utils'
import { useFormik } from 'formik'
import { ColumnProps } from 'primereact/column'
import * as Yup from 'yup'
import { useCallback, useEffect, useMemo, useRef, useState } from 'react'

const validationSchema = Yup.object({
  docCd: Yup.string().required('서류코드는 필수입니다'),
  docDivCd: Yup.string().required('서류구분은 필수입니다.'),
})

const initialSearchValues: {
  docDivCd: string | undefined
  keyword: string | undefined
} = {
  docDivCd: undefined,
  keyword: undefined,
}

const initialValues: TestDocumentReq = {
  docCd: '',
  docDivCd: '',
  docNm: '',
  docEngNm: '',
  docFileId: '',
  docEngFileId: '',
}

export const useTestDocumentManagement = () => {
  const isDraftReadyRef = useRef(false)
  const { getDraft, saveDraft } = usePageDraft<{
    values: typeof initialSearchValues
    searchParam: typeof initialSearchValues
  }>({ version: 2 })

  const { useCodeOptions, getSystemCodeName } = useSystemCode(['TST_REQ_DOC'])
  const testDocumentOptions = useCodeOptions('TST_REQ_DOC')
  const [refreshKey, setRefreshKey] = useState<number>(0)
  const [saveType, setSaveType] = useState<'new' | 'edit'>('new')
  const [selectedDoc, setSelectedDoc] = useState<TestDocumentRes | null>(null)
  const [isFileChanged, setIsFileChanged] = useState(false)
  const [isEngFileChanged, setIsEngFileChanged] = useState(false)
  const [uploadFiles, setUploadFiles] = useState<File | null>(null)
  const [uploadEngFiles, setUploadEngFiles] = useState<File | null>(null)
  const [detailFiles, setDetailFiles] = useState<AttachedFile[]>([])
  const [detailEngFiles, setDetailEngFiles] = useState<AttachedFile[]>([])

  const { openAlert, openConfirm } = useDialog(DialogType.CustomDlg)
  const { fileUpload, saveAttachedFile } = useFileUpload()

  const resetState = () => {
    setRefreshKey(prev => prev + 1)
    setSelectedDoc(null)
    formik.resetForm({ values: initialValues })
    setUploadFiles(null)
    setUploadEngFiles(null)
    setDetailFiles([])
    setDetailEngFiles([])
    setSaveType('new')
    setIsFileChanged(false)
  }

  const { callApi: getTestDocumentDetail } = useApi({
    api: testDocumentService.getTestDocumentDetail,
    onSuccess: async res => {
      formik.resetForm({ values: res })

      if (res.docFileId) {
        try {
          const response = await attachFileService.getFilesByGroupId(
            res.docFileId
          )
          setDetailFiles(response.data ?? [])
        } catch (error) {
          console.error('이미지 파일 로드 실패:', error)
          setDetailFiles([])
        }
      } else {
        setDetailFiles([])
      }

      if (res.docEngFileId) {
        try {
          const response = await attachFileService.getFilesByGroupId(
            res.docEngFileId
          )
          setDetailEngFiles(response.data ?? [])
        } catch (error) {
          console.error('이미지 파일 로드 실패:', error)
          setDetailEngFiles([])
        }
      } else {
        setDetailEngFiles([])
      }
    },
    onError: err => {
      openAlert('오류', '검사의뢰 서류를 불러오는 중 오류가 발생했습니다.')
      console.error('검사의뢰 서류를 불러오는데 실패했습니다. ', err)
    },
  })

  const { callApi: registerTestDocument } = useApi({
    api: testDocumentService.registerTestDocument,
    onSuccess: () => {
      openAlert('등록 완료', '검사 참조그룹을 등록했습니다.')
      resetState()
    },
    onError: err => {
      openAlert(
        '오류',
        `검사의뢰 서류를 추가 중 오류가 발생했습니다.\n${getMessages(err) || '알 수 없는 오류'}`
      )
      console.error('검사의뢰 서류 추가 오류. ', err)
    },
  })

  const { callApi: updateTestDocument } = useApi({
    api: testDocumentService.updateTestDocument,
    onSuccess: () => {
      openAlert('수정 완료', '검사의뢰 서류를 수정했습니다.')
      resetState()
    },
    onError: err => {
      openAlert('오류', '검사의뢰 서류를 수정 중 오류가 발생했습니다.')
      console.error('검사의뢰 서류 수정 오류. ', err)
    },
  })

  const { callApi: deleteTestDocument } = useApi({
    api: testDocumentService.deleteTestDocument,
    onSuccess: () => {
      openAlert('삭제 완료', '검사의뢰 서류를 삭제했습니다.')
      resetState()
    },
    onError: err => {
      openAlert('오류', '검사의뢰 서류를 삭제 중 오류가 발생했습니다.')
      console.error('검사의뢰 서류 삭제 오류. ', err)
    },
  })

  const {
    values: searchValues,
    handleChange: searchHandleChange,
    handleReset,
    searchParam,
    setSearchParams,
    setValues: setSearchValues,
    submitForm,
  } = useSearchForm(initialSearchValues, submitValues => {
    setSearchParams(submitValues)
  })

  // eslint-disable-next-line react-hooks/exhaustive-deps
  useEffect(() => {
    const draft = getDraft()
    if (draft) {
      setSearchValues(draft.values)
      setSearchParams(draft.searchParam)
    }
    isDraftReadyRef.current = true
  }, [])

  useEffect(() => {
    if (!isDraftReadyRef.current) return
    saveDraft({
      values: searchValues,
      searchParam,
    })
  }, [searchValues, searchParam, saveDraft])

  const formik = useFormik<TestDocumentReq>({
    initialValues,
    onSubmit: async submitValues => {
      // 1. 변경사항 체크 (수정 모드일 때 변경된 게 없으면 중단)
      if (selectedDoc && !formik.dirty && !isFileChanged && !isEngFileChanged) {
        openAlert('오류', '변경된 내용이 없습니다.')
        return
      }

      try {
        // 2. 입력값 검증 (Yup Validation)
        try {
          await validationSchema.validate(formik.values, { abortEarly: false })
        } catch (error) {
          if (error instanceof Yup.ValidationError) {
            const errorMessages = error.errors.map(msg => `• ${msg}`).join('\n')
            openAlert('입력값 검증 오류', errorMessages)
            return
          }
        }

        let docFileId = submitValues.docFileId || ''
        let docEngFileId = submitValues.docEngFileId || ''

        // --- [한글 파일 처리 로직] ---
        if (isFileChanged) {
          /** (1) 기존 파일 삭제 (수정 시 파일이 교체되는 경우) */
          if (
            saveType === 'edit' &&
            docFileId.length > 0 &&
            submitValues.docFileId
          ) {
            await attachFileService.deleteAttachedFile(docFileId)
            docFileId = ''
          }

          /** (2) 신규 파일 업로드 */
          if (uploadFiles) {
            const result = await fileUpload(uploadFiles, 'TST_CONTENT')

            const saveRes = await saveAttachedFile(
              uploadFiles,
              result.data.realFileName,
              'TST_CONTENT',
              docFileId,
              result.data.filePath,
              result.data.fileExtension
            )

            docFileId = saveRes.data.attachedFileGroupId
          }
        }

        // --- [영문 파일 처리 로직] ---
        if (isEngFileChanged) {
          /** (1) 기존 파일 삭제 */
          if (
            saveType === 'edit' &&
            docEngFileId.length > 0 &&
            submitValues.docEngFileId
          ) {
            await attachFileService.deleteAttachedFile(docEngFileId)
            docEngFileId = ''
          }

          /** (2) 신규 파일 업로드 */
          if (uploadEngFiles) {
            const engResult = await fileUpload(uploadEngFiles, 'TST_CONTENT')

            const saveEngRes = await saveAttachedFile(
              uploadEngFiles,
              engResult.data.realFileName,
              'TST_CONTENT',
              docEngFileId,
              engResult.data.filePath,
              engResult.data.fileExtension
            )
            docEngFileId = saveEngRes.data.attachedFileGroupId
          }
        }

        // 3. 최종 데이터 병합 및 서버 저장
        const submitData = {
          ...submitValues,
          docFileId: docFileId || '',
          docEngFileId: docEngFileId || '',
        }

        if (saveType === 'new') {
          await registerTestDocument(submitData)
        } else {
          await updateTestDocument(submitData)
        }

        formik.resetForm({ values: initialValues })
        setSaveType('new')
        refreshTable()
      } catch (err) {
        console.error('Submit Error:', err)
        openAlert('오류', `문서 저장 중 오류가 발생했습니다.\n${String(err)}`)
      }
    },
  })

  const refreshTable = useCallback(() => {
    setRefreshKey(prev => prev + 1)
  }, [])

  const apiParams = useMemo(() => {
    const params: { docDivCd?: string; keyword?: string; _refreshKey: number } =
      { _refreshKey: refreshKey }
    if (searchParam.docDivCd) params.docDivCd = searchParam.docDivCd
    if (searchParam.keyword) params.keyword = searchParam.keyword
    return params
  }, [searchParam, refreshKey])

  const handleResetWithState = () => {
    handleReset()
    resetState()
  }

  const handleSearch = useCallback(async () => {
    resetState()
    await submitForm()
  }, [formik])

  const handleSelectedRow = useCallback(
    async (selected: any) => {
      if (!selected?.value) {
        resetState()
        return
      }
      setSaveType('edit')
      setIsFileChanged(false)
      setSelectedDoc(selected.value)

      const docCd = selected.value.docCd
      await getTestDocumentDetail(docCd)
    },
    [getTestDocumentDetail]
  )

  const handleRegister = useCallback(() => {
    resetState()
    formik.resetForm({ values: initialValues })
  }, [saveType])

  const handleDelete = useCallback(() => {
    const reset = () => {
      setSaveType('new')
      formik.resetForm({ values: initialValues })
      refreshTable()
    }

    openConfirm(
      '삭제 확인',
      '선택하신 검사의뢰 서류를 삭제하시겠습니다?',
      async () => {
        if (!formik.values.docCd) {
          openAlert('오류 ', '삭제하실 검사의뢰 서류를 선택해 주십시오.')
          return
        }

        await deleteTestDocument(formik.values.docCd)

        reset()
      },
      () => reset()
    )
  }, [formik.values, saveType])

  const dtColumns: ColumnProps[] = useMemo(
    () => [
      {
        header: '코드',
        field: 'docCd',
        style: { maxWidth: '80px' },
        bodyStyle: { maxWidth: '80px' },
      },
      {
        header: '구분',
        field: 'docDivCd',
        style: { maxWidth: '100px' },
        bodyStyle: { maxWidth: '100px' },
        body: (rowData: TestDocumentRes) =>
          getSystemCodeName('TST_REQ_DOC', rowData.docDivCd),
      },
      {
        header: '한글명',
        field: 'docNm',
        style: { maxWidth: '170px' },
        bodyStyle: { textAlign: 'left', maxWidth: '170px' },
      },
      {
        header: '영문명',
        field: 'docEngNm',
        style: { maxWidth: '170px' },
        bodyStyle: { textAlign: 'left', maxWidth: '170px' },
      },
      {
        header: '한글파일',
        field: 'docFileYn',
        style: { maxWidth: '50px', textAlign: 'center' },
        bodyStyle: { maxWidth: '50px' },
        body: (rowData: TestDocumentRes) => (rowData.docFileId ? 'Y' : 'N'),
      },
      {
        header: '영문파일',
        field: 'docEngFileYn',
        style: { maxWidth: '50px', textAlign: 'center' },
        bodyStyle: { maxWidth: '50px' },
        body: (rowData: TestDocumentRes) => (rowData.docEngFileId ? 'Y' : 'N'),
      },
    ],
    [getSystemCodeName]
  )

  useEffect(() => {
    // 신규 생성 모드일 때는 파일 그룹 초기화 (이전 데이터 제거)
    if (saveType === 'new') {
      setIsFileChanged(false)
      setIsEngFileChanged(false)
    }

    // 컴포넌트 언마운트 시 파일 그룹 정리
    return () => {
      setIsFileChanged(false)
      setIsEngFileChanged(false)
    }
  }, [saveType])

  useEffect(() => {
    if (searchParam.docDivCd === undefined) return

    // 1. 신규 모드로 전환
    setSaveType('new')
    setSelectedDoc(null)
    setIsFileChanged(false)

    // 2. Formik 완전 초기화
    formik.resetForm({ values: initialValues })
  }, [searchParam.docDivCd])

  return {
    saveType,
    setIsFileChanged,
    setIsEngFileChanged,
    detailFiles,
    setDetailFiles,
    detailEngFiles,
    setDetailEngFiles,
    setUploadFiles,
    setUploadEngFiles,
    testDocumentOptions,
    dtColumns,
    searchValues,
    searchHandleChange,
    formik,
    searchSubmitForm: handleSearch,
    submitForm: formik.submitForm,
    handleResetWithState,
    apiParams,
    selectedDoc,
    setSelectedDoc,
    handleSelectedRow,
    handleRegister,
    handleDelete,
  }
}
