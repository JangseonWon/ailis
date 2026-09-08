// ID - RECP_LIST
import { TstItemListResponse } from '@/core/dto/tst/testRequest.dto'
import { WorkListItemDetailResponse } from '@/core/dto/tst/workList.dto'
import barcodeService from '@/core/services/tst/barcode.service'
import testRequestService from '@/core/services/tst/testRequest.service'
import workListService from '@/core/services/tst/workList.service'
import {
  ApiDataTable,
  Form,
  FormAutoInput,
  FormDate,
  FormField,
  FormInput,
  FormMultiSelect,
  FormRow,
  FormSelect,
  PageContent,
  PageTitle,
  SearchFormBtns,
  StateToggleBtn,
} from '@components/index'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { useBarcodeSerial } from '@hooks/tst/useBarcodeSerial'
import { useTestRequestManagement } from '@hooks/tst/useTestRequestManagement'
import { usePageHistoryStore } from '@store/usePageHistoryStore'
import {
  TwDivLine,
  TwGridBox,
  TwPgContentInner,
  TwSearchConditionToggleWrap,
} from '@utils/tw-list-guide'
import dayjs from 'dayjs'
import { ColumnProps } from 'primereact/column'
import { MultiSelect } from 'primereact/multiselect'
import { useCallback, useEffect, useMemo, useState } from 'react'
import { useLocation, useNavigate } from 'react-router-dom'

function Page() {
  const pageTitle = '검사의뢰 조회'
  const { pathname } = useLocation()
  const { pageHistoryUpdate } = usePageHistoryStore()
  const navigate = useNavigate()

  // 검색 관리 훅
  const {
    searchParam,
    values,
    handleChange,
    submitForm,
    handleInitializeSearch,
    creatorIdNmDisplay,
    creatorIdNmAutoCompleteHandleChange,
    empUserIdNmDisplay,
    empUserIdNmAutoCompleteHandleChange,
    directCdNmDisplay,
    directCdNmAutoCompleteHandleChange,
    custCdNmDisplay,
    custCdNmAutoCompleteHandleChange,
    salesOfficeOptions,
    isSingleOffice,
    tstDeptOptions,
    tstReqDivOptions,
    salsTeamOptions,
    handleExcelDownload,
    getVisibleSearchParam,
    tstCdDisplay,
    tstCdAutoCompleteHandleChange,
    wrklstOptions,
    handleWrklstCdsChange,
    handleDeptCdsChange,
  } = useTestRequestManagement()

  const [isAccrdToggle, setIsAccrdToggle] = useState(false)
  const [submittedIsAccrdToggle, setSubmittedIsAccrdToggle] = useState(false)

  // 체크박스 선택 상태
  const [checkboxSelection, setCheckboxSelection] = useState<
    TstItemListResponse[]
  >([])

  const { openAlert, openConfirm } = useDialog(DialogType.CustomDlg)
  const { openDialog: openTestDetailDlg } = useDialog(DialogType.TestDetailDlg)
  const { openDialog: openBarcodeDlg } = useDialog(DialogType.BarcodePrintDlg)
  const { openDialog: openSmsDlg } = useDialog(DialogType.SmsSendDlg)

  const { isConnected, isPrinting, sendBase64 } = useBarcodeSerial()
  const [dailyBarcodeDate, setDailyBarcodeDate] = useState<string>(
    dayjs().format('YYYY-MM-DD')
  )
  const [dailyStartReqNo, setDailyStartReqNo] = useState<string>('')
  const [dailyEndReqNo, setDailyEndReqNo] = useState<string>('')
  const [printProgress, setPrintProgress] = useState<{
    printed: number
    total: number
  } | null>(null)
  const [sidebarItems, setSidebarItems] = useState<
    WorkListItemDetailResponse[]
  >([])
  const [selectedSidebarTstCds, setSelectedSidebarTstCds] = useState<string[]>(
    []
  )

  const BATCH_SIZE = 100

  const handleDailyBarcodePrint = async () => {
    if (!isConnected) {
      openBarcodeDlg({ data: { selectedPatients: [] } })
      return
    }
    try {
      const startNo = dailyStartReqNo ? Number(dailyStartReqNo) : null
      const endNo = dailyEndReqNo ? Number(dailyEndReqNo) : null
      const countRes = await barcodeService.getDailyCount(
        dailyBarcodeDate,
        startNo,
        endNo
      )
      const count = countRes.data.count
      if (count === 0) {
        openAlert('알림', '해당 조건의 출력 데이터가 없습니다.')
        return
      }
      const confirmed = await openConfirm(
        '일별 바코드 출력',
        `${count}건을 출력하시겠습니까?`
      )
      if (!confirmed) return

      const xOffset = Number(localStorage.getItem('barcode_x_offset') ?? 0)
      const yOffset = Number(localStorage.getItem('barcode_y_offset') ?? 0)
      let totalPrinted = 0

      for (let offset = 0; offset < count; offset += BATCH_SIZE) {
        const barcodeRes = await barcodeService.generateDaily({
          tstReqDt: dailyBarcodeDate,
          startTstReqNo: startNo,
          endTstReqNo: endNo,
          xOffset,
          yOffset,
          offset,
          limit: BATCH_SIZE,
        })
        await sendBase64(barcodeRes.data.payload, printed => {
          setPrintProgress({ printed: totalPrinted + printed, total: count })
        })
        totalPrinted += Math.min(BATCH_SIZE, count - offset)
      }
      setPrintProgress(null)
    } catch {
      setPrintProgress(null)
      openAlert('오류', '바코드 출력 중 오류가 발생했습니다.')
    }
  }

  useEffect(() => {
    pageHistoryUpdate({ pageTitle, pathname })
  }, [pathname])

  const handleSubmitSearch = useCallback(async () => {
    setCheckboxSelection([])
    submitForm(isAccrdToggle)
    setSubmittedIsAccrdToggle(isAccrdToggle)
  }, [isAccrdToggle, submitForm])

  const handleDownloadExcel = useCallback(() => {
    handleExcelDownload(isAccrdToggle)
  }, [handleExcelDownload, isAccrdToggle])

  const handleToggleAccrd = useCallback((nextValue?: boolean) => {
    setIsAccrdToggle(prev =>
      typeof nextValue === 'boolean' ? nextValue : !prev
    )
  }, [])

  const visibleSearchParam = useMemo(
    () => getVisibleSearchParam(searchParam, submittedIsAccrdToggle),
    [getVisibleSearchParam, submittedIsAccrdToggle, searchParam]
  )

  useEffect(() => {
    const wrklstCds = isAccrdToggle ? (searchParam?.wrklstCds ?? []) : []
    setSelectedSidebarTstCds([])
    if (wrklstCds.length === 0) {
      setSidebarItems([])
      return
    }
    workListService
      .getWorkListItemsByCds(wrklstCds)
      .then(res => {
        const seen = new Set<string>()
        const items: WorkListItemDetailResponse[] = []
        res.data.forEach(item => {
          if (!seen.has(item.tstCd)) {
            seen.add(item.tstCd)
            items.push(item)
          }
        })
        setSidebarItems(items)
      })
      .catch(() => setSidebarItems([]))
  }, [isAccrdToggle, searchParam])

  const toggleSidebarItem = (tstCd: string) => {
    setSelectedSidebarTstCds(prev =>
      prev.includes(tstCd) ? prev.filter(c => c !== tstCd) : [...prev, tstCd]
    )
  }

  const mainGridParams = useMemo(
    () =>
      submittedIsAccrdToggle && selectedSidebarTstCds.length > 0
        ? { ...visibleSearchParam, tstCds: selectedSidebarTstCds }
        : visibleSearchParam,
    [submittedIsAccrdToggle, selectedSidebarTstCds, visibleSearchParam]
  )

  const fmtDate = (val: string | null | undefined) => val ?? ''
  const fmtDatetime = (val: string | null | undefined) => {
    if (!val) return ''
    const d = new Date(val)
    const p = (n: number) => String(n).padStart(2, '0')
    return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())} ${p(d.getHours())}:${p(d.getMinutes())}:${p(d.getSeconds())}`
  }

  const dtColumns: ColumnProps[] = [
    {
      header: '상태',
      field: 'reqStatNm',
      style: { width: '80px' },
      body: (rowData: TstItemListResponse) =>
        rowData.reqStatNm ?? rowData.reqStatCd ?? '',
    },
    {
      header: '구분',
      field: 'reqDivCd',
      style: { width: '80px' },
      sortable: true,
    },
    {
      header: '의뢰일자',
      field: 'tstReqDt',
      style: { width: '100px' },
      body: (rowData: TstItemListResponse) => fmtDate(rowData.tstReqDt),
      sortable: true,
    },
    {
      header: '의뢰번호',
      field: 'tstReqNo',
      style: { width: '80px' },
      sortable: true,
    },
    {
      header: '타기관등록번호',
      field: 'genomeRegNo',
      style: { width: '130px' },
    },
    {
      header: '거래처코드',
      field: 'directAcctCd',
      style: { width: '100px' },
      sortable: true,
    },
    {
      header: '거래처명',
      field: 'directAcctNm',
      style: { width: '120px' },
    },
    {
      header: '재수탁거래처',
      field: 'custNm',
      style: { width: '120px' },
    },
    {
      header: '수진자명',
      field: 'patNm',
      style: { width: '90px' },
      sortable: true,
    },
    {
      header: '나이',
      field: 'patAge',
      style: { width: '60px' },
      sortable: true,
    },
    {
      header: '성별',
      field: 'patGenderCd',
      style: { width: '60px' },
      sortable: true,
    },
    {
      header: '생년월일',
      field: 'patBday',
      style: { width: '100px' },
      body: (rowData: TstItemListResponse) => fmtDate(rowData.patBday),
      sortable: true,
    },
    {
      header: '차트번호',
      field: 'hospChartNo',
      style: { width: '100px' },
      sortable: true,
    },
    {
      header: '검사코드',
      field: 'tstCd',
      style: { width: '90px' },
      sortable: true,
    },
    {
      header: '검사항목명',
      field: 'tstNm',
      sortable: true,
    },
    {
      header: '검체명',
      field: 'spcmNm',
      style: { width: '100px' },
      sortable: true,
    },
    {
      header: '기타메모',
      field: 'memo',
      style: { width: '120px' },
      sortable: true,
    },
    {
      header: '결과보고예정일',
      field: 'tstTatDt',
      style: { width: '120px' },
      body: (rowData: TstItemListResponse) => fmtDate(rowData.tstTatDt),
      sortable: true,
    },
    {
      header: '지놈예정일',
      field: 'limsTatDt',
      style: { width: '110px' },
      body: (rowData: TstItemListResponse) => fmtDate(rowData.limsTatDt),
      sortable: true,
    },
    {
      header: '등록자',
      field: 'creator',
      style: { width: '80px' },
      sortable: true,
    },
    {
      header: '등록일시',
      field: 'createDtime',
      style: { width: '150px' },
      sortable: true,
      body: (rowData: TstItemListResponse) => fmtDatetime(rowData.createDtime),
    },
    {
      header: '동의서',
      field: 'agmtRegYn',
      style: { width: '70px' },
      body: (rowData: TstItemListResponse) => (rowData.agmtRegYn ? 'Y' : 'N'),
      sortable: true,
    },
    {
      header: '의뢰서',
      field: 'reqRegYn',
      style: { width: '70px' },
      body: (rowData: TstItemListResponse) => (rowData.reqRegYn ? 'Y' : 'N'),
      sortable: true,
    },
    {
      header: '검사종료일',
      field: 'limsRcvDtime',
      style: { width: '150px' },
      body: (rowData: TstItemListResponse) => fmtDatetime(rowData.limsRcvDtime),
    },
    {
      header: '운송사',
      field: 'awbComNm',
      style: { width: '100px' },
    },
    {
      header: '운송번호',
      field: 'awbNo',
      style: { width: '120px' },
      sortable: true,
    },
  ]

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent className='[zoom:0.92]' type='list'>
        <TwPgContentInner>
          {/* SearchForm s */}
          <Form>
            <FormRow rowType='half'>
              <FormField label='의뢰일자'>
                <FormDate
                  name='startTstReqDt'
                  value={
                    values.startTstReqDt ? new Date(values.startTstReqDt) : null
                  }
                  onChange={handleChange}
                />
                ~
                <FormDate
                  name='endTstReqDt'
                  value={
                    values.endTstReqDt ? new Date(values.endTstReqDt) : null
                  }
                  onChange={handleChange}
                />
              </FormField>
              <FormField label='의뢰번호'>
                <FormInput
                  name='startTstReqNo'
                  value={
                    values.startTstReqNo === null
                      ? ''
                      : String(values.startTstReqNo)
                  }
                  onChange={handleChange}
                  type='number'
                />
                ~
                <FormInput
                  name='endTstReqNo'
                  value={
                    values.endTstReqNo === null
                      ? ''
                      : String(values.endTstReqNo)
                  }
                  onChange={handleChange}
                  type='number'
                />
              </FormField>
            </FormRow>
            <FormRow rowType='quarter'>
              <FormField label='거래처코드'>
                <FormAutoInput
                  name='directAcctCdNm'
                  value={directCdNmDisplay}
                  onChange={directCdNmAutoCompleteHandleChange}
                  apiService={
                    testRequestService.getDirectAcctCdNmAutoCompleteList
                  }
                  searchParamKey='directAcctCdNm'
                  displayField='directAcctNm'
                  itemTemplate={item =>
                    `${item.directAcctCd} - ${item.directAcctNm}`
                  }
                  placeholder='거래처코드 또는 명칭 입력'
                />
              </FormField>
              <FormField label='재수탁거래처'>
                <FormAutoInput
                  name='custCdNm'
                  value={custCdNmDisplay}
                  onChange={custCdNmAutoCompleteHandleChange}
                  apiService={testRequestService.getCustCdNmAutoCompleteList}
                  searchParamKey='custCdNm'
                  displayField='custNm'
                  itemTemplate={item => `${item.custCd} - ${item.custNm}`}
                  placeholder='재수탁거래처 코드 또는 명칭 입력'
                />
              </FormField>
              <FormField label='수진자명'>
                <FormInput
                  name='patNm'
                  value={values.patNm || ''}
                  onChange={handleChange}
                  placeholder='수진자명 입력'
                />
              </FormField>
              <FormField label='영업소'>
                <MultiSelect
                  className='w-full'
                  display='comma'
                  filter
                  options={salesOfficeOptions}
                  optionLabel='label'
                  optionValue='value'
                  placeholder='영업소 선택'
                  value={values.deptCds}
                  disabled={isSingleOffice}
                  onChange={e => handleDeptCdsChange(e.value)}
                />
              </FormField>
            </FormRow>
            {isAccrdToggle && (
              <FormRow rowType='quarter'>
                <FormField label='영업팀'>
                  <FormSelect
                    name='salsTeamCd'
                    value={values.salsTeamCd || ''}
                    onChange={handleChange}
                    options={salsTeamOptions}
                    optionLabel='label'
                    optionValue='value'
                  />
                </FormField>
                <FormField label='영업담당자'>
                  <FormAutoInput
                    name='empUserIdNm'
                    value={empUserIdNmDisplay}
                    onChange={empUserIdNmAutoCompleteHandleChange}
                    apiService={testRequestService.getSalsPicAutoCompleteList}
                    searchParamKey='empUserIdNm'
                    displayField='empUserNm'
                    itemTemplate={item =>
                      `${item.empUserId} - ${item.empUserNm}`
                    }
                    placeholder='영업담당자 검색'
                  />
                </FormField>
                <FormField label='등록자'>
                  <FormAutoInput
                    name='creatorIdNm'
                    value={creatorIdNmDisplay}
                    onChange={creatorIdNmAutoCompleteHandleChange}
                    apiService={testRequestService.getCreatorAutoCompleteList}
                    searchParamKey='userIdNm'
                    displayField='userNm'
                    itemTemplate={item => `${item.userId} - ${item.userNm}`}
                    placeholder='등록자 검색'
                  />
                </FormField>
                <FormField label='차트번호'>
                  <FormInput
                    name='hospChartNo'
                    value={values.hospChartNo || ''}
                    onChange={handleChange}
                    placeholder='차트번호 입력'
                  />
                </FormField>
                <FormField label='검사부서'>
                  <FormSelect
                    name='tstDeptCd'
                    value={values.tstDeptCd || ''}
                    onChange={handleChange}
                    options={tstDeptOptions}
                    optionLabel='label'
                    optionValue='value'
                  />
                </FormField>
                <FormField label='의뢰구분'>
                  <FormSelect
                    name='reqDivCd'
                    value={values.reqDivCd || ''}
                    onChange={handleChange}
                    options={tstReqDivOptions}
                    optionLabel='label'
                    optionValue='value'
                  />
                </FormField>
                <FormField label='워크코드'>
                  <FormMultiSelect
                    filterBy='label,name'
                    itemTemplate={item =>
                      `${item.value}${item.name ? ` - ${item.name}` : ''}`
                    }
                    options={wrklstOptions}
                    placeholder='워크코드 선택'
                    value={values.wrklstCds}
                    onChange={e => handleWrklstCdsChange(e.value)}
                  />
                </FormField>
                <FormField label='검사코드'>
                  <FormAutoInput
                    name='tstCd'
                    value={tstCdDisplay}
                    onChange={tstCdAutoCompleteHandleChange}
                    apiService={testRequestService.getTstCdAutoCompleteList}
                    searchParamKey='keyword'
                    displayField='tstNm'
                    itemTemplate={item => `${item.tstCd} - ${item.tstNm}`}
                    placeholder='검사코드 또는 검사명 입력'
                  />
                </FormField>
                <FormField label='타기관등록번호'>
                  <FormInput
                    id='genomeRegNo'
                    name='genomeRegNo'
                    onChange={handleChange}
                    placeholder='YYYYMMDD-XXX-XXXX'
                    value={values.genomeRegNo ?? ''}
                  />
                </FormField>
              </FormRow>
            )}
          </Form>

          <SearchFormBtns
            initialize={handleInitializeSearch}
            submitForm={handleSubmitSearch}
          />

          <TwSearchConditionToggleWrap>
            <StateToggleBtn
              handleClick={handleToggleAccrd}
              isAccrdToggle={isAccrdToggle}
            />
          </TwSearchConditionToggleWrap>
          {/* SearchForm e */}
        </TwPgContentInner>

        <TwDivLine />

        <TwPgContentInner>
          <div className='mb-1 flex items-center justify-end gap-2'>
            <div className='w-52'>
              <FormDate
                name='dailyBarcodeDate'
                value={dailyBarcodeDate ? new Date(dailyBarcodeDate) : null}
                onChange={e => {
                  const v = e.target.value
                  if (v instanceof Date)
                    setDailyBarcodeDate(dayjs(v).format('YYYY-MM-DD'))
                }}
              />
            </div>
            <span className='text-sm text-gray-500'>의뢰번호</span>
            <input
              className='w-24 rounded border border-gray-300 px-2 py-1.5 text-sm'
              min={0}
              placeholder='시작'
              type='number'
              value={dailyStartReqNo}
              onChange={e => setDailyStartReqNo(e.target.value)}
            />
            ~
            <input
              className='w-24 rounded border border-gray-300 px-2 py-1.5 text-sm'
              min={0}
              placeholder='종료'
              type='number'
              value={dailyEndReqNo}
              onChange={e => setDailyEndReqNo(e.target.value)}
            />
            <button
              className='rounded border border-gray-300 bg-white px-3 py-1.5 text-sm text-gray-700 hover:bg-gray-50 disabled:opacity-50'
              disabled={isPrinting}
              type='button'
              onClick={handleDailyBarcodePrint}
            >
              일별출력
            </button>
            {printProgress && (
              <span className='text-sm text-gray-600'>
                {printProgress.printed} / {printProgress.total} 출력 중...
              </span>
            )}
          </div>
          <div className='flex gap-2'>
            {sidebarItems.length > 0 && (
              <div className='flex max-h-[680px] w-72 shrink-0 flex-col overflow-hidden rounded border border-gray-200 bg-white'>
                <div className='border-b border-gray-200 bg-gray-50 px-2 py-1.5 text-sm font-bold text-gray-600'>
                  검사항목필터
                </div>
                <div className='overflow-y-auto'>
                  {sidebarItems.map(item => (
                    <label
                      key={item.tstCd}
                      className={`flex cursor-pointer items-center gap-1.5 px-2 py-1.5 text-base hover:bg-gray-100 ${
                        selectedSidebarTstCds.includes(item.tstCd)
                          ? 'bg-blue-50 font-bold'
                          : 'font-normal'
                      }`}
                    >
                      <input
                        checked={selectedSidebarTstCds.includes(item.tstCd)}
                        className='shrink-0'
                        type='checkbox'
                        onChange={() => toggleSidebarItem(item.tstCd)}
                      />
                      {item.tstNm ?? item.tstCd}
                    </label>
                  ))}
                </div>
              </div>
            )}
            <TwGridBox className='flex-1'>
              <ApiDataTable
                api={testRequestService.getTstItemListPage}
                params={mainGridParams}
                columns={dtColumns}
                emptyMessage={customEmptyMessageThin()}
                selection={checkboxSelection}
                selectionMode='multiple'
                topBtns={[
                  {
                    key: 'add',
                    txt: '시검',
                    authorities: ['AU_NCR'],
                    action: () => {
                      if (checkboxSelection.length === 0) {
                        openAlert('알림', '목록에서 1건을 선택해주세요.')
                        return
                      }
                      if (checkboxSelection.length > 1) {
                        openAlert('알림', '1건만 선택해주세요.')
                        return
                      }
                      const selected = checkboxSelection[0]
                      openTestDetailDlg({
                        data: {
                          mode: 'direct',
                          selectedRow: selected,
                        },
                        actions: { refresh: handleSubmitSearch },
                      })
                    },
                  },
                  {
                    key: 'add',
                    txt: '재검',
                    authorities: ['AU_RETST'],
                    action: async () => {
                      if (checkboxSelection.length === 0) {
                        openAlert('알림', '목록에서 1건 이상을 선택해주세요.')
                        return
                      }
                      const confirmed = await openConfirm(
                        '재검',
                        `선택한 ${checkboxSelection.length}건을 재검 처리하시겠습니까?`
                      )
                      if (!confirmed) return
                      try {
                        const tstItemIds = checkboxSelection.map(
                          r => r.tstItemId
                        )
                        const res =
                          await testRequestService.bulkUpdateRetstStatus(
                            tstItemIds
                          )
                        const { processedCount, skippedTstCds } = res.data
                        if (skippedTstCds.length > 0) {
                          openAlert(
                            '재검 처리 완료',
                            `${processedCount}건 재검 처리되었습니다.\n마감 또는 취소 상태로 처리되지 않은 검사코드: ${skippedTstCds.join(', ')}`
                          )
                        } else {
                          openAlert(
                            '재검 처리 완료',
                            `${processedCount}건 재검 처리되었습니다.`
                          )
                        }
                        handleSubmitSearch()
                      } catch {
                        openAlert('오류', '재검 처리 중 오류가 발생했습니다.')
                      }
                    },
                  },
                  {
                    key: 'add',
                    txt: '의뢰복사',
                    authorities: ['AU_RQCP'],
                    action: () => {
                      if (checkboxSelection.length === 0) {
                        openAlert('알림', '수진자 목록에서 1건을 선택해주세요.')
                        return
                      }
                      const uniqueRequests = new Set(
                        checkboxSelection.map(
                          r => `${r.tstReqDt}_${r.tstReqNo}`
                        )
                      )
                      if (uniqueRequests.size > 1) {
                        openAlert('알림', '동일한 의뢰건만 선택해주세요.')
                        return
                      }
                      const selected = checkboxSelection[0]
                      navigate('/test/TestRequest', {
                        state: {
                          copySource: {
                            tstReqDt: selected.tstReqDt,
                            tstReqNo: selected.tstReqNo,
                            deptCd: searchParam?.deptCd,
                            startTstReqDt: searchParam?.startTstReqDt,
                            endTstReqDt: searchParam?.endTstReqDt,
                          },
                        },
                      })
                    },
                  },
                  {
                    key: 'excel',
                    txt: '다운로드',
                    authorities: ['AU_RQS'],
                    action: handleDownloadExcel,
                  },
                  {
                    key: 'save',
                    txt: '바코드',
                    authorities: ['AU_RQR'],
                    action: () =>
                      openBarcodeDlg({
                        data: { selectedPatients: checkboxSelection },
                      }),
                  },
                  {
                    key: 'save',
                    txt: 'SMS 발송',
                    action: async () => {
                      if (checkboxSelection.length === 0) {
                        openAlert('알림', '수진자를 선택해주세요.')
                        return
                      }
                      const applyDefaultTemplate = await openConfirm(
                        '알림',
                        '기본 문구를 출력하시겠습니까?'
                      )
                      openSmsDlg({
                        data: {
                          selectedPatients: checkboxSelection,
                          applyDefaultTemplate,
                        },
                      })
                    },
                  },
                ]}
                isPaginator
                rows={15}
                serverSideSort
                onSelectionChange={e => setCheckboxSelection(e.value)}
                dataKey='tstItemId'
                scrollable={false}
              />
            </TwGridBox>
          </div>

          {/* 의뢰지/동의서 및 검사항목 상세 패널 — 추후 필요시 복원
          <TwGridBox className="flex flex-col h-full">
            <TwGridBox className='flex-[7]'>
              <ApiDataTable
                apiData={testItemData}
                columns={dtColumns2}
                dataKey='tstCd'
                emptyMessage={customEmptyMessageThin()}
                title='검사항목'
                isHideTotal
                scrollable
              />
            </TwGridBox>
            <TwGridBox className='flex-[3]'>
              ...의뢰지/동의서...
            </TwGridBox>
          </TwGridBox>
          */}
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
