import {
  TestItemEssentialDocDetailResponse,
  TestItemListResponse,
} from '@/core/dto/tst/tstItem.dto'
import attachFileService from '@/core/services/shared/attachFile.service'
import testDocumentService from '@/core/services/tst/testDocument.service'
import tstItemService from '@/core/services/tst/tstItem.service'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { DialogType } from '@enums/shared/common.enums'
import useApi from '@hooks/shared/api/useApi'
import useDialog from '@hooks/shared/useDialog'
import { useSearchForm } from '@hooks/shared/useSearchForm'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import { useFormik } from 'formik'
import { ColumnProps } from 'primereact/column'
import * as Yup from 'yup'
import { useCallback, useEffect, useMemo, useState } from 'react'

interface TabTestReferenceProps {
  selectedItem: TestItemListResponse | null
}

const initialValues = {
  itemEstlDocId: '',
  tstCd: '',
  docCd: '',
  docDivCd: '',
  docNm: '',
  docEngNm: '',
  docFileId: '',
  docEngFileId: '',
}

type SelectOption = {
  value: string
  label: string
  docEngNm: string
  docFileId: string
  docEngFileId: string
}

const initialReqDisplay = {
  docDivCd: '',
  docCd: '',
  docNm: '',
  docEngNm: '',
  docFileId: '',
  docEngFileId: '',
}

const validationSchema = Yup.object({
  docCd: Yup.string().required('서류코드는 필수입니다'),
})

const initialFileNm = {
  docFileNm: '',
  docEngFileNm: '',
}

export const useTstItemDoc = (selectedItem: TabTestReferenceProps) => {
  const { getSystemCodeName, useCodeOptions } = useSystemCode(['TST_REQ_DOC'])
  const docDivOptions = useCodeOptions('TST_REQ_DOC')
  const [selectedSpe, setSelectedSpe] =
    useState<TestItemEssentialDocDetailResponse | null>(null)
  const [saveType, setSaveType] = useState<'new' | 'edit'>('new')
  const [refreshKey, setRefreshKey] = useState(0)
  const [reqDocOptions, setReqDocOptions] = useState<SelectOption[]>([])
  const [reqDisplay, setReqDisplay] = useState(initialReqDisplay)
  const initialSearchValues = {
    tstCd: selectedItem.selectedItem?.tstCd ?? '',
  }
  const emptyMessage = useMemo(() => customEmptyMessageThin(), [])
  const { openAlert, openConfirm } = useDialog(DialogType.CustomDlg)
  const [fileNm, setFileNm] = useState(initialFileNm)

  const { searchParam, setSearchParams } = useSearchForm(
    initialSearchValues,
    submitValues => {
      setSearchParams(submitValues)
      setValues(initialValues)
      setSaveType('new')
    }
  )

  useEffect(() => {
    if (searchParam.tstCd != selectedItem?.selectedItem?.tstCd) {
      setSearchParams({
        ...searchParam,
        tstCd: selectedItem?.selectedItem?.tstCd ?? '',
      })
    }
  }, [selectedItem?.selectedItem?.tstCd])

  useEffect(() => {
    if (!reqDisplay.docDivCd) return

    getReqDocOptions({ docDivCd: reqDisplay.docDivCd })
  }, [reqDisplay.docDivCd])

  const mergedSearchParam = useMemo(() => {
    return {
      ...searchParam,
      _refreshKey: refreshKey, // ApiDataTable 재조회 트리거
    }
  }, [searchParam, refreshKey])

  const {
    values: formikValues,
    setValues,
    handleChange: formikHandleChange,
    submitForm,
    resetForm,
  } = useFormik<TestItemEssentialDocDetailResponse>({
    initialValues,
    onSubmit: async submitValues => {
      try {
        await validationSchema.validate(reqDisplay, { abortEarly: false })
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

      const payload = {
        ...submitValues,
        tstCd: searchParam.tstCd,
        docCd: reqDisplay.docCd,
      }

      if (saveType === 'new') {
        await registerEssDoc(payload)
      }
    },
  })
  useEffect(() => {
    if (!selectedItem?.selectedItem) return

    // 1. 모드 초기화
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

    // 4. 화면 표시용 상태 초기화
    setReqDisplay(initialReqDisplay)
    setFileNm(initialFileNm)

    // 5. 테이블 재조회 트리거 초기화
    setRefreshKey(prev => prev + 1)
  }, [selectedItem?.selectedItem?.tstCd])

  // 필수 서류 코드, 서류명, 영문명 조회
  const { callApi: getReqDocOptions } = useApi({
    api: testDocumentService.getTestDocumnets,
    onSuccess: res => {
      const options = res.map(item => ({
        value: item.docCd,
        label: item.docNm ?? '',
        docEngNm: item.docEngNm ?? '',
        docFileId: item.docFileId ?? '',
        docEngFileId: item.docEngFileId ?? '',
      }))

      setReqDocOptions(options)
    },
    onError: err => {
      console.error(err)
      openAlert('오류', `필수 서류 목록 조회를 실패했습니다.\n${err}`)
    },
  })

  // 필수 서류 등록
  const { callApi: registerEssDoc } = useApi({
    api: tstItemService.registerEssentialDoc,
    onSuccess: () => {
      openAlert('등록 완료', '필수 서류를 등록했습니다.')
      setValues(initialValues)
      setFileNm(initialFileNm)
      setSelectedSpe(null)
      setReqDisplay(initialReqDisplay)
      setRefreshKey(prev => prev + 1)
    },
    onError: err => {
      console.error(err)
      openAlert('오류', `필수 서류 등록을 실패했습니다.\n${err}`)
    },
  })

  // 필수 서류 상세 조회
  const { callApi: getReqDocDetail } = useApi({
    api: tstItemService.getEssentialDoc,
    onSuccess: async res => {
      await setValues(res)

      setFileNm({
        docFileNm: await getFileNmById(res.docFileId),
        docEngFileNm: await getFileNmById(res.docEngFileId),
      })

      setReqDisplay({
        docDivCd: res.docDivCd,
        docCd: res.docCd,
        docNm: res.docNm,
        docEngNm: res.docEngNm,
        docFileId: res.docFileId,
        docEngFileId: res.docEngFileId,
      })
    },
    onError: err => {
      console.error(err)
      openAlert(
        '오류',
        `필수 서류 상세 정보를 불러오는데 실패했습니다.\n${err}`
      )
    },
  })

  const getFileNmById = async (fileId?: string): Promise<string> => {
    if (!fileId) return ''

    if (!fileId.includes('/')) {
      try {
        const response = await attachFileService.getFilesByGroupId(fileId)

        return response.data[0].orgFileName
      } catch (error) {
        console.error('파일 로드 실패:', error)
      }
    } else {
      return fileId
    }

    return fileId
  }

  // 필수 서류 삭제
  const { callApi: deleteReqDoc } = useApi({
    api: tstItemService.deleteEssentialDoc,
    onSuccess: () => {
      openAlert('삭제 완료', '참조 항목을 삭제했습니다.')
      setValues(initialValues)
      setReqDisplay(initialReqDisplay)
      setRefreshKey(prevState => prevState + 1)
      setSaveType('new')
      setFileNm(initialFileNm)
    },
    onError: err => {
      console.error(err)
      openAlert('오류', `참조 항목 삭제를 실패했습니다.\n${err}`)
    },
  })

  // 신규 등록 버튼 클릭
  const handleAddEssDoc = useCallback(() => {
    setSaveType('new')
    setSelectedSpe(null)
    setValues(initialValues)
    setReqDisplay(initialReqDisplay)
    setFileNm(initialFileNm)
  }, [])

  // 삭제 버튼 클릭
  const handleDeleteReqDoc = useCallback(async () => {
    if (!formikValues.itemEstlDocId) {
      openAlert('오류', `삭제하실 필수 서류를 선택해 주십시오.`)
      return
    }

    openConfirm(
      '필수 서류 삭제',
      '선택하신 필수 서류를 삭제하시겠습니까?',
      async () => {
        await deleteReqDoc(formikValues.itemEstlDocId)
      }
    )
  }, [formikValues])

  // row 클릭
  const handleSeclectedRow = useCallback(
    async (selected: any) => {
      setSaveType('edit')
      await getReqDocDetail(selected.data.itemEstlDocId)
    },
    [selectedSpe, saveType]
  )

  const dtColumns: ColumnProps[] = useMemo(
    () => [
      {
        header: '서류코드',
        field: 'docCd',
        style: { width: '80px' },
      },
      {
        header: '구분',
        field: 'docDivCd',
        style: { width: '100px' },
        body: row => getSystemCodeName('TST_REQ_DOC', row.docDivCd),
      },
      {
        header: '서류명',
        field: 'docNm',
        style: { textAlign: 'left' },
      },
    ],
    []
  )

  return {
    dtColumns,
    mergedSearchParam,
    handleAddEssDoc,
    formikValues,
    formikHandleChange,
    getSystemCodeName,
    submitForm,
    selectedSpe,
    setSelectedSpe,
    reqDocOptions,
    reqDisplay,
    setReqDisplay,
    handleSeclectedRow,
    handleDeleteReqDoc,
    saveType,
    getFileNmById,
    emptyMessage,
    fileNm,
    setFileNm,
    docDivOptions,
  }
}
