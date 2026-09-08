import { ApiRequestSearchParam } from '@/core/dto/tst/apiRequests.dto'
import testCodeMappingService from '@/core/services/customer/testCodeMapping.service'
import apiRequestService from '@/core/services/tst/apiRequest.service'
import testRequestService from '@/core/services/tst/testRequest.service'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { usePageDraft } from '@hooks/shared/usePageDraft'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import { ColumnProps } from 'primereact/column'
import { useEffect, useRef, useState } from 'react'

export function useLinkRequest() {
  const { openAlert } = useDialog(DialogType.CustomDlg)
  const [isSyncing, setIsSyncing] = useState(false)
  const isDraftReadyRef = useRef(false)
  const { getDraft, saveDraft } = usePageDraft<{
    values: ApiRequestSearchParam
    searchParam: ApiRequestSearchParam | undefined
  }>({ version: 1 })

  const pageTitle = '연동의뢰조회'

  const [values, setValues] = useState<ApiRequestSearchParam>({
    startTstReqDt: null,
    endTstReqDt: null,
    custCdNm: '',
    custCd: '',
    directAcctCd: '',
    isRegistered: false,
    rgstCd: null,
  })

  const [directAcctCdNmDisplay, setDirectAcctCdNmDisplay] = useState('')

  const [searchParam, setSearchParam] = useState<
    ApiRequestSearchParam | undefined
  >(undefined)

  // eslint-disable-next-line react-hooks/exhaustive-deps
  useEffect(() => {
    const draft = getDraft()
    if (draft) {
      setValues(draft.values)
      setSearchParam(draft.searchParam)
    }
    isDraftReadyRef.current = true
  }, [])

  useEffect(() => {
    if (!isDraftReadyRef.current) return
    saveDraft({ values, searchParam })
  }, [values, searchParam, saveDraft])
  const [checkboxSelection, setCheckboxSelection] = useState<any[]>([])
  const [selectedRowId, setSelectedRowId] = useState<string | null>(null)
  const [selectedLinkRequestItem, setSelectedLinkRequestItem] = useState<
    any | null
  >(null)

  const { useCodeOptions } = useSystemCode(['RGST'])
  const rgstOptions = useCodeOptions('RGST')

  const handleChange = (
    e:
      | React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>
      | { target: { name: string; value: any } }
  ) => {
    const { name, value } = e.target
    setValues(prev => ({ ...prev, [name]: value }))
  }

  const submitForm = async () => {
    setSearchParam({ ...values })
    setCheckboxSelection([])
    setSelectedRowId(null)
    setSelectedLinkRequestItem(null)
  }

  const directCdNmAutoCompleteHandleChange = (e: {
    value: string
    selectedItem?: any
  }) => {
    if (e.selectedItem) {
      setDirectAcctCdNmDisplay(
        `${e.selectedItem.directAcctCd} - ${e.selectedItem.directAcctNm}`
      )
      setValues(prev => ({
        ...prev,
        directAcctCd: e.selectedItem.directAcctCd,
      }))
    } else {
      setDirectAcctCdNmDisplay(e.value ?? '')
      setValues(prev => ({ ...prev, directAcctCd: '' }))
    }
  }

  const handleInitialize = () => {
    setDirectAcctCdNmDisplay('')
    setValues({
      startTstReqDt: null,
      endTstReqDt: null,
      custCdNm: '',
      custCd: '',
      directAcctCd: '',
      isRegistered: false,
      rgstCd: null,
    })
    setSearchParam(undefined)
    setCheckboxSelection([])
    setSelectedRowId(null)
    setSelectedLinkRequestItem(null)
  }

  const handleRowClick = async (e: any) => {
    setSelectedRowId(e.data.apiReqStgId)
    const response = await testCodeMappingService.getTestCodeMappingList(
      e.data.custCd
    )
    setSelectedLinkRequestItem(response.data)
  }

  const handleRegisterRequest = () => {}

  const handleSyncLabsAttrCd = async () => {
    if (isSyncing) return
    setIsSyncing(true)
    try {
      const res = await apiRequestService.syncLabsTstAttrCd()
      openAlert('동기화 완료', `Labs 속성코드 동기화 완료: ${res.data.syncedCount}건`)
    } catch (e) {
      console.error('Labs 속성코드 동기화 실패', e)
      openAlert('오류', 'Labs 속성코드 동기화 중 오류가 발생했습니다.')
    } finally {
      setIsSyncing(false)
    }
  }

  const handleExcelDownload = async () => {
    const res = await apiRequestService.downloadApiRequestsExcel(searchParam ?? {})
    const blob = new Blob([res.data], {
      type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
    })
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    const today = new Date().toISOString().slice(0, 10).replace(/-/g, '')
    a.download = `연동의뢰목록_${today}.xlsx`
    a.click()
    URL.revokeObjectURL(url)
  }

  useEffect(() => {
    if (!selectedRowId) {
      setSelectedLinkRequestItem(null)
    }
  }, [selectedRowId])

  const linkRequestColumns: ColumnProps[] = [
    {
      header: '거래처코드',
      field: 'directAcctCd',
    },
    {
      header: '거래처명',
      field: 'directAcctNm',
    },
    {
      header: '재수탁거래처',
      field: 'custNm',
    },
    {
      header: '지놈검사코드',
      field: 'tstCd',
    },
    {
      header: '고객검사코드',
      field: 'custTstCd',
    },
    {
      header: '의뢰등록일자',
      field: 'tstReqDt',
    },
    {
      header: '연동현황',
      field: 'rgstCd',
      body: (rowData: any) => rowData.rgstNm ?? rowData.rgstCd,
    },
    {
      header: '의뢰번호',
      field: 'tstReqNo',
      body: rowData => {
        const val = rowData.tstReqNo
        if (val === null || val === undefined) return ''
        return typeof val === 'object' ? String(val) : val.toString()
      },
    },

    {
      header: '검체코드',
      field: 'spcmCd',
    },
    {
      header: '검체명',
      field: 'spcmNm',
    },
    {
      header: '수진자명',
      field: 'patNm',
    },
    {
      header: '차트번호',
      field: 'hospChartNo',
    },
    {
      header: '나이',
      field: 'patAge',
    },
    {
      header: '성별',
      field: 'patGenderCd',
      body: (rowData: any) => rowData.patGenderNm ?? rowData.patGenderCd,
    },
    {
      header: '진료과명',
      field: 'mediSbjtNm',
    },
    {
      header: '담당의',
      field: 'drNm',
    },
    {
      header: '병동/병실',
      field: 'sikRoom',
    },
    {
      header: '연동완료일시',
      field: 'registDtime',
      body: rowData =>
        rowData.registDtime?.replace('T', ' ').split('.')[0] ?? '',
    },
    {
      header: '연동요청일시',
      field: 'createDtime',
      body: rowData =>
        rowData.createDtime?.replace('T', ' ').split('.')[0] ?? '',
    },
  ]

  const custMatchColumns: ColumnProps[] = [
    {
      header: '검사코드',
      field: 'custTstCd',
    },
    {
      header: '검사명',
      field: 'custTstNm',
    },
    {
      header: '검사코드',
      field: 'tstCd',
    },
    {
      header: '검사명',
      field: 'tstNm',
    },
  ]

  const rowAdditionalColumns: ColumnProps[] = [
    {
      header: '검사코드',
      field: 'columns01',
    },
    {
      header: '참조코드',
      field: 'columns02',
    },
    {
      header: '참조코드명',
      field: 'columns03',
    },
    {
      header: '참조정보값',
      field: 'columns04',
    },
  ]

  return {
    pageTitle,
    linkRequestColumns,
    custMatchColumns,
    rowAdditionalColumns,
    values,
    searchParam,
    checkboxSelection,
    setCheckboxSelection,
    selectedRowId,
    selectedLinkRequestItem,
    handleChange,
    submitForm,
    handleInitialize,
    handleRowClick,
    handleRegisterRequest,
    handleExcelDownload,
    handleSyncLabsAttrCd,
    isSyncing,
    testRequestService,
    apiRequestService,
    rgstOptions,
    directAcctCdNmDisplay,
    directCdNmAutoCompleteHandleChange,
  }
}
