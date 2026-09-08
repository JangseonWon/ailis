// ID - RECP_XLS_REG
import { ExcelInfoResponse } from '@/core/dto/tst/excelReqInfo.dto'
import excelReqInfoService from '@/core/services/tst/excelReqInfo.service'
import {
  ApiDataTable,
  Form,
  FormAutoInput,
  FormBtns,
  FormField,
  FormRow,
  PageContent,
  PageSubTitle,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { usePageManagement } from '@hooks/shared/usePageManagement'
import { ProcessedExcelRow, useExcelRequest } from '@hooks/tst/useExcelRequest'
import { TwDivLine, TwGridBox, TwPgContentInner } from '@utils/tw-list-guide'
import dayjs from 'dayjs'
import { ColumnProps } from 'primereact/column'
import React, { useMemo } from 'react'

function Page() {
  const { pageTitle } = usePageManagement('일괄의뢰(엑셀)')

  // useExcelRequest 훅
  const {
    // Refs
    fileInputRef,

    // Search
    searchValues, // Taking from hook
    custSearchParams,
    handleSearchChange,
    handleSearch,
    handleInitialize,

    // Customer Table
    selectedCust: hookSelectedCust, // Renamed to avoid conflict
    handleSelectCust: hookHandleSelectCust, // Renamed to avoid conflict
    handleDownloadTemplate,

    // File History Table
    fileHistoryParams,
    selectedFile,
    handleSelectFile,
    selectedFiles,
    setSelectedFiles,
    handleDeleteFiles,
    handleDownloadFile,
    isDownloading,

    // Request Info Table
    reqRows,
    reqRowsColumns,
    handleCellEdit,
    handlePaste,
    handleRevalidate,
    selectedPasteRowKeys,
    gridContainerRef,
    handleRowMouseEnter,
    handleRowMouseLeave,
    handleGridMouseDown,

    // Main Actions
    handleOpenUpload,
    handleUpload,
    handleSubmit,
  } = useExcelRequest({ searchValues: { custCdNm: '' }, selectedCust: null }) // <-- Pass props to hook

  // apiData 참조를 reqRows가 실제로 바뀔 때만 새로 만들어 불필요한 리셋 방지
  const reqRowsApiData = useMemo(
    () => ({ content: reqRows, totalElements: reqRows.length }),
    [reqRows]
  )

  const hasModifiedRows = reqRows.some(row => row._isModified)

  // Group reqRows by reqNo to check validation status per group
  const hasAnyReqNoValidationError = React.useMemo(() => {
    const reqRowsByReqNo = reqRows.reduce(
      (acc, row) => {
        if (!acc[row.reqNo]) {
          acc[row.reqNo] = []
        }
        acc[row.reqNo].push(row)
        return acc
      },
      {} as { [reqNo: string]: ProcessedExcelRow[] }
    )

    return Object.values(reqRowsByReqNo).some((group: ProcessedExcelRow[]) =>
      group.some(
        row => row.procStatCd === 'VALID_FAIL' || row.procStatCd === 'ERROR'
      )
    )
  }, [reqRows])

  // 고객정보 테이블 컬럼 (no change)
  const custColumns: ColumnProps[] = [
    {
      header: '고객코드',
      field: 'custCd',
    },
    {
      header: '고객명',
      field: 'custNm',
      bodyStyle: { textAlign: 'left' },
    },
  ]

  // 파일정보 테이블 컬럼 (no change)
  const fileColumns: ColumnProps[] = [
    {
      header: '파일명',
      field: 'uploadFileNm',
      bodyStyle: { textAlign: 'left' },
    },
    {
      header: '업로드일시',
      field: 'uploadDtime',
      body: (rowData: ExcelInfoResponse) =>
        rowData.uploadDtime
          ? dayjs(rowData.uploadDtime).format('YYYY-MM-DD HH:mm')
          : '',
    },
    {
      header: '등록자',
      field: 'uploadUserId',
    },
    {
      header: '의뢰생성여부',
      field: 'reqCreateYn',
      body: (rowData: ExcelInfoResponse) => (
        <input
          type='checkbox'
          checked={rowData.reqCreateYn}
          disabled={!rowData.reqCreateYn}
        />
      ),
    },
    {
      header: '의뢰생성자',
      field: 'reqCreatorId',
    },
  ]
  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent className='[zoom:0.92]' type='list'>
        <TwPgContentInner>
          {/* SearchForm s */}
          <Form>
            <FormRow>
              <FormField label='고객'>
                <FormAutoInput
                  apiService={excelReqInfoService.getMyCustCdNmAutoCompleteList}
                  displayField='custNm'
                  itemTemplate={item => `${item.custCd} - ${item.custNm}`}
                  name='custCdNm'
                  searchParamKey='custCdNm'
                  value={searchValues.custCdNm}
                  onChange={e =>
                    handleSearchChange({
                      target: { name: 'custCdNm', value: e.value },
                    } as any)
                  }
                />
              </FormField>
            </FormRow>
          </Form>

          <SearchFormBtns
            initialize={handleInitialize}
            submitForm={async () => handleSearch()}
          />
          {/* SearchForm e */}
        </TwPgContentInner>

        <TwDivLine />

        <TwPgContentInner>
          {/* 숨겨진 파일 input */}
          <input
            accept='.xlsx,.xls'
            hidden
            ref={fileInputRef}
            type='file'
            onChange={e => {
              const files = e.target.files
              if (files && files.length > 0) {
                handleUpload(Array.from(files))
                e.target.value = '' // 초기화
              }
            }}
          />

          <div className='grid grid-cols-[20%_1fr] gap-8'>
            <TwGridBox>
              {/* 내 고객정보 테이블 */}
              <ApiDataTable
                api={async (params: any) => {
                  const res = await excelReqInfoService.getMyCustList(params)
                  return {
                    data: {
                      content: res.data,
                      totalElements: res.data?.length ?? 0,
                    },
                  }
                }}
                columns={custColumns}
                dataKey='custCd'
                emptyMessage={customEmptyMessageThin()}
                params={custSearchParams}
                scrollHeight='260px'
                selectedRowClassName='bg-green-100'
                selectedRowKey={hookSelectedCust?.custCd} // <-- Use hookSelectedCust
                title='내 고객정보'
                topBtns={[
                  {
                    key: 'add',
                    txt: '엑셀등록',
                    action: handleOpenUpload,
                    authorities: ['AU_RQR'],
                  },
                  {
                    key: 'excel',
                    txt: '양식다운로드',
                    action: handleDownloadTemplate,
                    authorities: ['AU_RQR'],
                  },
                ]}
                onRowClick={e => hookHandleSelectCust(e.data)} // <-- Use hookHandleSelectCust
                isHideTotal
              />
            </TwGridBox>
            <TwGridBox>
              {/* 파일정보 테이블 */}
              <ApiDataTable
                api={async (params: any) => {
                  if (!params || !params.custCd) {
                    return { data: { content: [], totalElements: 0 } }
                  }
                  const res = await excelReqInfoService.getExcelInfoList(params)
                  return {
                    data: {
                      content: res.data,
                      totalElements: res.data.length,
                    },
                  }
                }}
                columns={fileColumns}
                dataKey='excelInfoId'
                emptyMessage={customEmptyMessageThin()}
                params={fileHistoryParams}
                scrollHeight='260px'
                selectedRowClassName='bg-green-100'
                selectedRowKey={selectedFile?.excelInfoId ?? undefined}
                selection={selectedFiles}
                selectionMode='multiple'
                title='파일정보'
                topBtns={[
                  {
                    key: 'del',
                    txt: '삭제',
                    action: handleDeleteFiles,
                    authorities: ['AU_RQR'],
                  },
                  {
                    key: 'excel',
                    txt: '다운로드',
                    action: handleDownloadFile,
                    disabled: isDownloading,
                    authorities: ['AU_RQR'],
                  },
                ]}
                onRowClick={e => handleSelectFile(e.data)}
                onSelectionChange={e => setSelectedFiles(e.value)}
                isHideTotal
              />
            </TwGridBox>
          </div>

          <div className='flex items-end justify-between'>
            <PageSubTitle>의뢰정보</PageSubTitle>
            <FormBtns
              btnsList={[
                {
                  key: 'custom',
                  txt: '검증',
                  action: handleRevalidate,
                  disabled:
                    !hasModifiedRows || selectedFile?.reqCreateYn === true,
                  authorities: ['AU_RQR'],
                },
                {
                  key: 'add',
                  txt: '의뢰등록',
                  action: handleSubmit,
                  disabled:
                    reqRows.length === 0 ||
                    selectedFile?.reqCreateYn === true ||
                    hasAnyReqNoValidationError, // <-- Use the new derived state
                  authorities: ['AU_RQR'],
                },
              ]}
            />
          </div>

          {/* 의뢰정보 테이블 - 고객별 동적 컬럼 */}
          {/* eslint-disable-next-line jsx-a11y/no-static-element-interactions */}
          <div
            ref={gridContainerRef}
            onMouseDown={handleGridMouseDown}
            onPaste={handlePaste}
          >
            <ApiDataTable
              apiData={reqRowsApiData}
              columns={reqRowsColumns}
              dataKey='_uiKey'
              emptyMessage={customEmptyMessageThin()}
              scrollHeight='440px'
              isHideTotal
              onCellEditComplete={handleCellEdit}
              onRowMouseEnter={handleRowMouseEnter}
              onRowMouseLeave={handleRowMouseLeave}
              rowClassName={(data: any) => {
                // 붙여넣기 대상으로 드래그 지정된 행
                if (selectedPasteRowKeys.has(data._uiKey)) return 'bg-green-100'
                // 에러/검증실패 행에 배경색 적용
                if (data.procStatCd === 'ERROR') return 'bg-red-50'
                if (data.procStatCd === 'VALID_FAIL') return 'bg-orange-50'
                return ''
              }}
            />
          </div>
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
