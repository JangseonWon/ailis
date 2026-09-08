import {TestCodeMappingResponse, TestCodeMappingSearchParam,} from '@/core/dto/customer/testCodeMapping.dto'
import customerService from '@/core/services/customer/customer.service'
import testCodeMappingService from '@/core/services/customer/testCodeMapping.service'
import {DialogType} from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import {usePageDraft} from '@hooks/shared/usePageDraft'
import {usePageManagement} from '@hooks/shared/usePageManagement'
import {useSearchForm} from '@hooks/shared/useSearchForm'
import { handleIdNmAutoCompleteChange } from '@/hooks/shared/autoCompleteFieldHandlers'
import dayjs from 'dayjs'
import {ColumnProps} from 'primereact/column'
import {useCallback, useEffect, useRef, useState} from 'react'

const initialSearchValues: TestCodeMappingSearchParam = {
  custCd: '',
  custCdNm: '',
  custTstCd: '',
  custTstNm: '',
  tstCd: '',
  tstNm: '',
}

export const useTestCode = () => {
  const { pageTitle } = usePageManagement('고객검사코드 맵핑')
  const TestCodeDetailDlg = useDialog(DialogType.TestCodeDetailDlg)
  const TestCodeUploadDlg = useDialog(DialogType.TestCodeUploadDlg)
  const { openAlert, openConfirm } = useDialog(DialogType.CustomDlg)
  const [custCdNmDisplay, setCustCdNmDisplay] = useState('')
  const [selection, setSelection] = useState<TestCodeMappingResponse | null>(null)
  const [refreshKey, setRefreshKey] = useState<(() => void) | null>(null)
  const isDraftReadyRef = useRef(false)

  const {
    values,
    handleChange: formikHandleChange,
    submitForm: formikSubmitForm,
    searchParam,
    setValues,
    formik,
    setSearchParams,
  } = useSearchForm(initialSearchValues, () => {})

  const { getDraft, saveDraft } = usePageDraft<{
    values: TestCodeMappingSearchParam
    searchParam: TestCodeMappingSearchParam
    custCdNmDisplay: string
  }>({ version: 1 })

  useEffect(() => {
    const draft = getDraft()
    if (draft) {
      setValues(draft.values)
      setSearchParams(draft.searchParam)
      setCustCdNmDisplay(draft.custCdNmDisplay)
    }
    isDraftReadyRef.current = true
  }, [])

  useEffect(() => {
    if (!isDraftReadyRef.current) return
    saveDraft({ values, searchParam, custCdNmDisplay })
  }, [values, searchParam, custCdNmDisplay])

  const refreshTable = useCallback(() => {
    if (refreshKey) {
      refreshKey()
    }
  }, [refreshKey]);

  const handleRefreshReady = useCallback(
    (mutate: () => void) => {
      setRefreshKey(() => mutate)
    },
    [setRefreshKey]
  )

  const formatDateTime = (value: string): string => {
    if (!value) return ''
    return value.substring(0, 10)
  }

  const handleExcelDownload = useCallback(async () => {
    const response =
      await testCodeMappingService.getTestCodeMappingExcel(searchParam)
    const url = window.URL.createObjectURL(response.data)
    const a = document.createElement('a')
    a.href = url
    a.download = `고객검사코드매핑_${dayjs().format('YYYYMMDD')}_${searchParam.custCd}.xlsx`
    document.body.appendChild(a)
    a.click()
    a.remove()
    window.URL.revokeObjectURL(url)
  }, [searchParam])

  const testCodeMappingColumn: ColumnProps[] = [
    {
      field: 'custCd',
    },
    {
      field: 'custNm',
    },
    {
      field: 'custTstCd',
    },
    {
      field: 'custSubTstCd',
    },
    {
      field: 'custTstNm',
      style: { width: '450px' },
      bodyStyle: { textAlign: 'left' },
    },
    {
      field: 'tstCd',
    },
    {
      field: 'tstNm',
      style: { width: '450px' },
      bodyStyle: { textAlign: 'left' },
    },
    {
      field: 'createDtime',
      body: (rowData: any) => formatDateTime(rowData.createDtime),
    },
    {
      field: 'creator',
    },
    {
      field: 'updateDtime',
      body: (rowData: any) => formatDateTime(rowData.updateDtime),
    },
    {
      field: 'updater',
    },
  ]

  const handleInitializeSearch = () => {
    setValues(initialSearchValues)
    setSearchParams(initialSearchValues)
    setCustCdNmDisplay('')
  }

  const handleSearch = useCallback(async () => {
    const apiValues: TestCodeMappingSearchParam = {
      ...values,
      custCd: values.custCd || undefined,
      custCdNm: values.custCdNm || undefined,
      custTstCd: values.custTstCd || undefined,
      custTstNm: values.custTstNm || undefined,
      tstCd: values.tstCd || undefined,
      tstNm: values.tstNm || undefined,
    }
    setSearchParams(apiValues)
  }, [values, setSearchParams])

  const custCdNmAutoCompleteHandleChange = useCallback(
    (e: { value: string; selectedItem?: any }) => {
      handleIdNmAutoCompleteChange(e, {
        setDisplay: setCustCdNmDisplay,
        setFieldValue: formik.setFieldValue,
        idField: 'custCd',
        nmField: 'custNm',
        keywordField: 'custCdNm',
      })
    },
    [formik]
  )

  const handleEdit = () => {
    if (!selection) {
      openAlert('알림', '수정할 항목을 선택해주세요.')
      return
    }
    TestCodeDetailDlg.openDialog({
      dialogKind: 'modify',
      data: selection,
      actions: { refresh: refreshTable }
    })
  }

  const handleDelete = () => {
    if (!selection) {
      openAlert('알림', '삭제할 항목을 선택해주세요.')
      return
    }
    openConfirm('삭제 확인', '선택한 항목을 삭제하시겠습니까?', async () => {
      await testCodeMappingService.deleteTestCodeMapping(selection.custTstCdMpgId)
      refreshTable()
      setSelection(null)
      }
    )
  }

  return {
    pageTitle,
    TestCodeDetailDlg,
    TestCodeUploadDlg,
    custCdNmDisplay,
    customerService,
    testCodeMappingService,
    custCdNmAutoCompleteHandleChange,
    testCodeMappingColumn,
    handleInitializeSearch,
    submitForm: handleSearch,
    searchParam,
    handleExcelDownload,
    selection,
    handleEdit,
    handleDelete,
    setSelection,
    handleRefreshReady,
    refreshTable,
    values,
    handleChange: formikHandleChange,
  }
}
