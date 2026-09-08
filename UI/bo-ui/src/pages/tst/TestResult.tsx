// ID - TST_RST_MNG
import {
  FileEmbedViewer,
  FormBtns,
  FormRadioGroups,
  FormTextarea,
} from '@/components'
import { WorkListItemDetailResponse } from '@/core/dto/tst/workList.dto'
import chargeService from '@/core/services/customer/charge.service'
import customerService from '@/core/services/customer/customer.service'
import testRequestService from '@/core/services/tst/testRequest.service'
import testResultService from '@/core/services/tst/testResult.service'
import workListService from '@/core/services/tst/workList.service'
import {
  ApiDataTable,
  Form,
  FormAutoInput,
  FormCheckboxGroups,
  FormDate,
  FormField,
  FormInput,
  FormMultiSelect,
  FormRow,
  FormSelect,
  PageContent,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
import { TestResultListResponse } from '@/core/dto/tst/testResult.dto'
import { Button } from 'primereact/button'
import { ColumnProps } from 'primereact/column'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import FormFileMultiInputTest from '@components/shared/form/FormFileMultiInputTest'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { useTestResult } from '@hooks/tst/useTestResult'
import { FileItem } from '@store/useFileStore'
import { TwDivLine, TwPgContentInner } from '@utils/tw-list-guide'
import dayjs from 'dayjs'
import { TabPanel, TabView } from 'primereact/tabview'
import React, { useEffect, useMemo, useState } from 'react'

function Page() {
  // useTestResult 훅
  const {
    pageTitle,
    selectedRow,
    checkedRow,
    setCheckedRow,
    detailFiles,
    activeTab,
    deliveryOptions,
    handleReset,
    dtColumns,
    mergedSearchParam,
    handleSelectionChange,
    isEditable,
    setIsFileChanged,
    isRprs,
    viewerFile,
    directAcctCdNmDisplay,
    custCdNmDisplay,
    tstCdNmDisplay,
    selectedDetail,
    tstDeptOptions,
    directAcctCdNmAutoCompleteHandleChange,
    custCdNmAutoCompleteHandleChange,
    tstCdNmAutoCompleteHandleChange,
    setActiveTab,
    setUploadFiles,
    setIsRprs,
    formik,
    searchForm,
    topBtns,
    handleSearch,
    handlePrint,
    handleExcelDownload,
    wrklstOptions,
    handleWrklstCdsChange,
    refreshList,
  } = useTestResult()

  const resampleOrderDlg = useDialog(DialogType.ResampleOrderDlg)

  const { openAlert } = useDialog(DialogType.CustomDlg)

  const [sidebarItems, setSidebarItems] = useState<WorkListItemDetailResponse[]>([])
  const [selectedSidebarTstCds, setSelectedSidebarTstCds] = useState<string[]>([])

  useEffect(() => {
    const wrklstCds = searchForm.searchParam?.wrklstCds ?? []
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
  }, [searchForm.searchParam])

  const mainGridParams = useMemo(
    () =>
      selectedSidebarTstCds.length > 0
        ? { ...mergedSearchParam, tstCds: selectedSidebarTstCds }
        : mergedSearchParam,
    [mergedSearchParam, selectedSidebarTstCds]
  )

  const toggleSidebarItem = (tstCd: string) => {
    setSelectedSidebarTstCds(prev =>
      prev.includes(tstCd) ? prev.filter(c => c !== tstCd) : [...prev, tstCd]
    )
  }

  /**
   * 리샘플 의뢰: 원 의뢰 행을 담아 재의뢰 팝업을 연다. 저장 성공 시 목록을 새로고침해
   * resampleOrderedYn 파생이 반영되어 버튼이 '의뢰완료'로 비활성된다.
   */
  const handleResampleOrder = (row: TestResultListResponse) => {
    resampleOrderDlg.openDialog({
      data: { ...row },
      actions: { refresh: refreshList },
    })
  }

  /**
   * 리샘플 행 전용 버튼 컬럼. JSX 가 필요해 훅(.ts)이 아니라 페이지에서 정의한다.
   * dtColumns 처럼 렌더마다 새로 만든다 (useMemo 로 감싸면 handleResampleOrder 가 stale 해진다).
   * - [리샘플 의뢰]: 리샘플 요청 행에만 표시. 이 항목으로 재의뢰가 이미 등록됐으면(resampleOrderedYn) 비활성
   * - [취소]: 상태 전환 정책 미확정으로 회색 비활성만 둔다
   * - 권한: AU_RSMP 등록 후 노출 제어 추가 예정
   */
  const resampleActionColumn: ColumnProps = {
    header: '리샘플 처리',
    field: 'resampleAction',
    style: { width: '170px', minWidth: '170px' },
    bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
    body: (rowData: TestResultListResponse) =>
      rowData.resampleYn ? (
        <div className='flex items-center gap-[6px]'>
          <Button
            label={rowData.resampleOrderedYn ? '의뢰완료' : '리샘플 의뢰'}
            size='small'
            type='button'
            outlined
            disabled={rowData.resampleOrderedYn}
            onClick={e => {
              e.stopPropagation()
              handleResampleOrder(rowData)
            }}
          />
          <Button
            label='취소'
            size='small'
            type='button'
            severity='secondary'
            outlined
            disabled
            onClick={e => e.stopPropagation()}
          />
        </div>
      ) : null,
  }

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent type='list'>
        <TwPgContentInner>
          {/* SearchForm s */}
          <Form>
            <FormRow
              dlClass='grid-cols-[85px_1fr_85px_1fr_85px_1fr_85px_1fr]'
              rowType='custom'
            >
              <FormField label='검사일자'>
                <FormDate
                  name='reqStartDt'
                  value={
                    searchForm.values.reqStartDt
                      ? new Date(searchForm.values.reqStartDt)
                      : null
                  }
                  onChange={e =>
                    searchForm.setFieldValue(
                      'reqStartDt',
                      e.value ? dayjs(e.value).format('YYYY-MM-DD') : null
                    )
                  }
                />
                ~
                <FormDate
                  name='reqEndDt'
                  value={
                    searchForm.values.reqEndDt
                      ? new Date(searchForm.values.reqEndDt)
                      : null
                  }
                  onChange={e =>
                    searchForm.setFieldValue(
                      'reqEndDt',
                      e.value ? dayjs(e.value).format('YYYY-MM-DD') : null
                    )
                  }
                />
              </FormField>
              <FormField label='보고일'>
                <FormDate
                  name='reportDt'
                  value={
                    searchForm.values.reportDt
                      ? new Date(searchForm.values.reportDt)
                      : null
                  }
                  onChange={e =>
                    searchForm.setFieldValue(
                      'reportDt',
                      e.value ? dayjs(e.value).format('YYYY-MM-DD') : null
                    )
                  }
                />
              </FormField>
              <FormField label='거래처'>
                <FormAutoInput
                  apiService={customerService.getDirectAcctCdNmAutoCompleteList}
                  displayField='directAcctCd'
                  itemTemplate={item =>
                    `${item.directAcctCd} - ${item.directAcctNm}`
                  }
                  name='directAcctCd'
                  placeholder='거래처 검색'
                  searchParamKey='directAcctCdNm'
                  value={directAcctCdNmDisplay}
                  onChange={directAcctCdNmAutoCompleteHandleChange}
                />
              </FormField>
              <FormField label='재수탁거래처'>
                <FormAutoInput
                  apiService={customerService.getCustCdNmAutoCompleteList}
                  displayField='custCd'
                  itemTemplate={item => `${item.custCd} - ${item.custNm}`}
                  name='custCd'
                  placeholder='재수탁거래처'
                  searchParamKey='custCdNm'
                  value={custCdNmDisplay}
                  onChange={custCdNmAutoCompleteHandleChange}
                />
              </FormField>
              <FormField label='의뢰#'>
                <FormInput
                  name='reqNoFrom'
                  type='number'
                  value={searchForm.values.reqNoFrom?.toString() ?? ''}
                  onChange={e =>
                    searchForm.setFieldValue(
                      'reqNoFrom',
                      e.target.value ? Number(e.target.value) : null
                    )
                  }
                />
                ~
                <FormInput
                  name='reqNoTo'
                  type='number'
                  value={searchForm.values.reqNoTo?.toString() ?? ''}
                  onChange={e =>
                    searchForm.setFieldValue(
                      'reqNoTo',
                      e.target.value ? Number(e.target.value) : null
                    )
                  }
                />
              </FormField>
              <FormField label='검사종목'>
                <FormAutoInput
                  apiService={chargeService.getTstCdAutoCompleteList}
                  displayField='tstNm'
                  itemTemplate={item => `${item.tstCd} - ${item.tstNm}`}
                  name='tstCd'
                  placeholder='검사종목 검색'
                  searchParamKey='keyword'
                  value={tstCdNmDisplay}
                  onChange={tstCdNmAutoCompleteHandleChange}
                />
              </FormField>
              <FormField label='검사부서'>
                <FormSelect
                  name='deptCd'
                  value={searchForm.values.deptCd || ''}
                  onChange={searchForm.handleChange}
                  options={tstDeptOptions}
                  optionLabel='label'
                  optionValue='value'
                />
              </FormField>
              <FormField label='수진자명'>
                <FormInput
                  name='patNm'
                  value={searchForm.values.patNm || ''}
                  onChange={e =>
                    searchForm.setFieldValue('patNm', e.target.value || null)
                  }
                />
              </FormField>
              <FormField label='차트번호'>
                <FormInput
                  name='hospChartNo'
                  value={searchForm.values.hospChartNo || ''}
                  onChange={e =>
                    searchForm.setFieldValue(
                      'hospChartNo',
                      e.target.value || null
                    )
                  }
                />
              </FormField>
              <FormField label='배포여부'>
                <FormSelect
                  name='deliveryYn'
                  value={searchForm.values.deliveryYn}
                  options={deliveryOptions}
                  onChange={searchForm.handleChange}
                  optionValue='value'
                  optionLabel='label'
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
                  value={searchForm.values.wrklstCds}
                  onChange={e => handleWrklstCdsChange(e.value)}
                />
              </FormField>
              <FormField label='리샘플'>
                <FormCheckboxGroups
                  inputData={[{ val: 'Y', txt: '리샘플만 보기' }]}
                  value={searchForm.values.resampleOnly ? ['Y'] : []}
                  onChange={e =>
                    searchForm.setFieldValue(
                      'resampleOnly',
                      (e.value ?? []).includes('Y')
                    )
                  }
                />
              </FormField>
            </FormRow>
          </Form>

          <SearchFormBtns initialize={handleReset} submitForm={handleSearch} />
          {/* SearchForm e */}
        </TwPgContentInner>

        <TwDivLine />

        <TwPgContentInner>
          <div className='grid grid-cols-[60%_1fr] gap-8'>
            {/* ApiDataTable s */}
            <div className='flex min-w-0 gap-2'>
              {sidebarItems.length > 0 && (
                <div className='flex max-h-[680px] w-52 shrink-0 flex-col overflow-hidden rounded border border-gray-200 bg-white'>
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
            <div className='min-w-0 flex-1'>
            <ApiDataTable
              api={testResultService.searchTestResults}
              columns={[...dtColumns, resampleActionColumn]}
              emptyMessage={customEmptyMessageThin()}
              params={mainGridParams}
              dataKey='tstReportId'
              selection={checkedRow}
              selectionMode='multiple'
              onSelectionChange={e => setCheckedRow(e.value)}
              selectedRowKey={selectedRow?.tstReportId}
              selectedRowClassName='bg-green-100'
              onRowClick={e => {
                handleSelectionChange(e.data)
              }}
              topBtns={[
                // { // 기존 정책과의 충돌로 hidden 처리. 추후 복구가 필요한 경우 주석 해제
                //   key: 'add',
                //   txt: 'PPT 일괄 출력',
                //   action: handlePrint,
                // },
                {
                  key: 'excel',
                  txt: '엑셀',
                  action: handleExcelDownload,
                  noDivider: true,
                },
                {
                  key: 'custom',
                  txt: '결과재전송',
                  severity: 'secondary',
                  action: async () => {
                    if (checkedRow.length === 0) {
                      openAlert('알림', '목록에서 1건 이상 선택해주세요.')
                      return
                    }
                    try {
                      await Promise.all(
                        checkedRow.map(row => {
                          const tstReqDtNo =
                            row.tstReqDt.replace(/-/g, '') +
                            String(row.tstReqNo)
                          return testRequestService.resendGenomeApis(
                            tstReqDtNo,
                            row.tstCd
                          )
                        })
                      )
                      openAlert(
                        '성공',
                        `${checkedRow.length}건 결과 재전송이 완료되었습니다.`
                      )
                    } catch {
                      openAlert('오류', '결과 재전송 중 오류가 발생했습니다.')
                    }
                  },
                },
              ]}
              rows={40}
              isPaginator
            />
            </div>
            </div>
            {/* ApiDataTable e */}

            {/* 보고서 미리보기 영역 */}
            <div>
              {selectedRow ? (
                <>
                  {/* 탭 뷰 */}
                  <TabView
                    activeIndex={activeTab}
                    onTabChange={e => setActiveTab(e.index)}
                  >
                    <TabPanel contentClassName='px-4 space-y-4' header='보고서'>
                      {/* 상단 버튼 영역 */}
                      <div className='flex items-center justify-between'>
                        <FormRadioGroups
                          name='isRprsFile'
                          inputData={[
                            { val: true, txt: '대표' },
                            { val: false, txt: '일반' },
                          ]}
                          value={isRprs}
                          onChange={e => setIsRprs(e.value)}
                          defaultValue={true}
                        />
                        <FormBtns btnsList={topBtns} />
                      </div>
                      <div className='mb-4 flex gap-2'>
                        <FormFileMultiInputTest
                          allowedExtensions={[
                            'pdf',
                            'xls',
                            'xlsx',
                            'csv',
                            'jpg',
                            'jpeg',
                            'png',
                            'gif',
                          ]}
                          maxSize={isRprs ? 5 : 50}
                          name='atchGrupId'
                          onFileChange={(files: FileItem[]) => {
                            if (!files) {
                              return
                            }

                            setUploadFiles(files)
                            setIsFileChanged(true)
                          }}
                          onDeleteSuccess={() => {
                            setIsFileChanged(true)
                            formik.setFieldValue('atchGrupId', undefined)
                          }}
                          existingFiles={detailFiles}
                          disabled={!isEditable}
                          maxCount={10} // 일반 파일 가능 갯수
                          isRprs={isRprs} // 대표 파일 모드 여부
                          rprsFileType={'LIMS_PDF'} // 대표파일 type
                          fileType={isRprs ? 'LIMS_PDF' : 'RST_DOC'}
                          isDownloadable={true} // 파일 다운로드 가능 여부
                        />
                      </div>
                      <FileEmbedViewer
                        emptyMessage='보고서 파일이 없습니다.'
                        fileId={viewerFile?.attachedFileId}
                        height='600px'
                        pdfOptions='#navpanes=0'
                        type={viewerFile?.mimeType}
                        width='100%'
                      />
                    </TabPanel>

                    <TabPanel
                      contentClassName='px-4 space-y-4'
                      header='결과(단문)'
                    >
                      <div className='flex justify-end'>
                        <FormBtns btnsList={topBtns} />
                      </div>
                      <FormTextarea
                        key={selectedRow?.tstReportId}
                        name='rstShort'
                        rows={40}
                        value={formik.values.rstShort ?? ''}
                        placeholder='단문 결과가 없습니다'
                        readOnly={!isEditable}
                        onChange={formik.handleChange}
                      />
                    </TabPanel>

                    <TabPanel
                      contentClassName='px-4 space-y-4'
                      header='결과(장문)'
                    >
                      <div className='flex justify-end'>
                        <FormBtns btnsList={topBtns} />
                      </div>
                      <FormTextarea
                        key={selectedRow?.tstReportId}
                        name='rstTxt'
                        rows={40}
                        value={formik.values.rstTxt ?? ''}
                        placeholder='장문 결과가 없습니다'
                        readOnly={!isEditable}
                        onChange={formik.handleChange}
                      />
                    </TabPanel>

                    <TabPanel
                      contentClassName='px-4 space-y-4'
                      header='결과(URL)'
                    >
                      <div className='flex justify-end'>
                        <FormBtns btnsList={topBtns} />
                      </div>
                      <FormTextarea
                        key={selectedRow?.tstReportId}
                        name='rstUrl'
                        rows={40}
                        value={formik.values.rstUrl ?? ''}
                        placeholder='URL 결과가 없습니다'
                        readOnly={!isEditable}
                        onChange={formik.handleChange}
                      />
                    </TabPanel>
                  </TabView>
                </>
              ) : (
                <div className='flex h-[600px] items-center justify-center text-gray-500'>
                  검사결과를 선택하세요
                </div>
              )}
            </div>
          </div>
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
