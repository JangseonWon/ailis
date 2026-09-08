// ID - CUST_ADD_INFO_REG
import { CustResponse } from '@/core/dto/customer/customer.dto'
import {
  CustAddInfoRow,
  CustReqPossTstItemRow,
  HpLoginUserRow,
  useTabCustomerAdd,
} from '@/hooks/customer/useTabCustomerAdd'
import {
  ApiDataTable,
  Form,
  FormBtns,
  FormField,
  FormRadioGroups,
  FormRow,
  FormSelect,
  PageFormBtns,
  PageSubTitle,
} from '@components/index'
import { IconDownload } from '@components/shared/icons'
import { TwDivLine, TwPgContentInner } from '@utils/tw-list-guide'
import dayjs from 'dayjs'
import { Button } from 'primereact/button'
import { ColumnProps } from 'primereact/column'
import React, { useCallback, useEffect, useMemo, useState } from 'react'
import { useNavigate } from 'react-router-dom'

const DF_DATE = 'YYYY-MM-DD'

interface Props {
  customerData: CustResponse | null
}

function Page({ customerData }: Props) {
  const navigate = useNavigate()

  const {
    custAddInfoList,
    custAddInfoToDelete,
    hpLoginUserList,
    custReqPossTstItemList,
    custReqPossTstItemsToDelete,
    reqPossTstLimitYn,
    isLoading,
    error,
    handleSave,
    handleCustAddInfoCellEditComplete,
    handleDeleteCustAddInfo,
    handleDeleteHpLoginUser,
    openHpLoginUserCreateDlg,
    openHpLoginUserEditDlg,
    handleSaveReqRstIfMethod,
    handleSaveCustReqPossTstItems,
    handleCustReqPossTstItemCellEditComplete,
    handleDeleteCustReqPossTstItems,
    openCustReqPossTstItemSelectDlg,
    excelFileInputRef,
    handleExcelUploadForTstItems,
    setReqPossTstLimitYn,
    spnoteDivCdOptions,
    hpCustDivOptions,
    reqMethodRadioOptions,
    reqIfTypeRQIFOptions,
    reqIfTypeRITPOptions,
    excelReqProcOptions,
    visibleFiles,
    setAttachedDocFiles,
    fileInputRef,
    handleFileSelect,
    handleDeleteFiles,
    downloadingFileId,
    handleDownloadFile,
    handleSaveAttachedDocs,
    caftOptions,
  } = useTabCustomerAdd({ customerData })

  const [selectedCustAddInfos, setSelectedCustAddInfos] = useState<
    CustAddInfoRow[]
  >([])
  const [selectedHpLoginUsers, setSelectedHpLoginUsers] = useState<
    HpLoginUserRow[]
  >([])
  const [selectedHpLoginUserId, setSelectedHpLoginUserId] = useState<
    string | undefined
  >(undefined)
  const [selectedCustReqPossTstItems, setSelectedCustReqPossTstItems] =
    useState<CustReqPossTstItemRow[]>([])
  const [selectedAttachedDocs, setSelectedAttachedDocs] = useState<any[]>([])

  // 연동정보 Form state
  const [reqMethodCd, setReqMethodCd] = useState<string>('RQMT_RQHN')
  const [reqIfTypeCd, setReqIfTypeCd] = useState<string>('')
  const [excelReqProcCd, setExcelReqProcCd] = useState<string>('ERPC_RV')

  useEffect(() => {
    setSelectedCustAddInfos([])
  }, [custAddInfoList])

  useEffect(() => {
    setSelectedHpLoginUsers([])
  }, [hpLoginUserList])

  useEffect(() => {
    setSelectedCustReqPossTstItems([])
  }, [custReqPossTstItemList])

  // 고객 데이터에서 연동정보 반영
  useEffect(() => {
    if (customerData) {
      setReqMethodCd(customerData.reqMethodCd || 'RQMT_RQHN')
      setReqIfTypeCd(customerData.reqIfTypeCd || '')
      setExcelReqProcCd(customerData.excelReqProcCd || 'ERPC_RV')
    } else {
      setReqMethodCd('RQMT_RQHN')
      setReqIfTypeCd('')
      setExcelReqProcCd('ERPC_RV')
    }
  }, [customerData])

  const onSelectCustAddInfos = useCallback((e: any) => {
    setSelectedCustAddInfos(e.value)
  }, [])

  const onSelectHpLoginUsers = useCallback((e: any) => {
    setSelectedHpLoginUsers(e.value)
  }, [])

  const onSelectCustReqPossTstItems = useCallback((e: any) => {
    setSelectedCustReqPossTstItems(e.value)
  }, [])

  // Radio 변경 시 Dropdown 초기화
  const handleReqMethodChange = useCallback((value: string) => {
    setReqMethodCd(value)
    setReqIfTypeCd('')
  }, [])

  // 동적 Dropdown 옵션 (Radio 선택에 따라 변경)
  const dropdownOptionsMap = useMemo(
    () => ({
      RQMT_RQIF: reqIfTypeRQIFOptions,
      RQMT_RQHN: reqIfTypeRITPOptions,
    }),
    [reqIfTypeRQIFOptions, reqIfTypeRITPOptions]
  )

  const currentDropdownOptions =
    dropdownOptionsMap[reqMethodCd as keyof typeof dropdownOptionsMap] || []

  const custAddInfoDtData = useMemo(
    () => ({
      getData() {
        return custAddInfoList
      },
      getDtData() {
        return Promise.resolve(custAddInfoList)
      },
    }),
    [custAddInfoList]
  )

  const hpLoginUserDtData = useMemo(
    () => ({
      getData() {
        return hpLoginUserList
      },
      getDtData() {
        return Promise.resolve(hpLoginUserList)
      },
    }),
    [hpLoginUserList]
  )
  const custReqPossTstItemDtData = useMemo(
    () => ({
      getData() {
        return custReqPossTstItemList
      },
      getDtData() {
        return Promise.resolve(custReqPossTstItemList)
      },
    }),
    [custReqPossTstItemList]
  )

  const dtColumns: ColumnProps[] = useMemo(
    () => [
      {
        selectionMode: 'multiple',
        style: { width: '36px' },
      },
      {
        header: '특이사항유형',
        field: 'spnoteDivCd',
        style: { width: '200px' },
        bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
        editorType: 'select',
        editorOptions: spnoteDivCdOptions.map(o => ({
          txt: o.label,
          val: o.value,
        })),
        body: (row: any) =>
          spnoteDivCdOptions.find(o => o.value === row.spnoteDivCd)?.label ??
          row.spnoteDivCd ??
          '',
      },
      {
        header: '특이사항',
        field: 'spnote',
        bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
        editorType: 'input',
      },
      {
        header: '등록자',
        field: 'creator',
        style: { width: '120px' },
      },
      {
        header: '등록일자',
        field: 'createDtime',
        style: { width: '160px' },
        body: (row: any) =>
          row.createDtime ? dayjs(row.createDtime).format(DF_DATE) : '',
      },
    ],
    [spnoteDivCdOptions]
  )

  const fileColumns: ColumnProps[] = useMemo(
    () => [
      {
        selectionMode: 'multiple',
        style: { width: '36px' },
      },
      {
        header: '파일명',
        field: 'orgFileName',
        style: { minWidth: '200px' },
      },
      {
        header: '크기',
        field: 'fileSize',
        style: { width: '100px' },
        body: (row: any) =>
          row.fileSize ? `${(row.fileSize / 1024).toFixed(1)} KB` : '',
      },
      {
        header: '등록자',
        field: 'creator',
        style: { width: '100px' },
      },
      {
        header: '등록일자',
        field: 'createDtime',
        style: { width: '120px' },
        body: (row: any) =>
          row.createDtime ? dayjs(row.createDtime).format('YYYY-MM-DD') : '',
      },
      {
        header: '구분',
        style: { width: '180px' },
        body: (row: any, { rowIndex }: any) => (
          <FormSelect
            key={`file_type_${row._uiKey}`}
            name={`file_type_${rowIndex}`}
            value={row.additionalInfoCd}
            options={caftOptions}
            optionLabel='label'
            optionValue='value'
            placeholder='유형 선택'
            onChange={e => {
              setAttachedDocFiles(prev => {
                const newFiles = [...prev]
                const index = newFiles.findIndex(f => f._uiKey === row._uiKey)
                if (index !== -1) {
                  newFiles[index] = {
                    ...newFiles[index],
                    additionalInfoCd: e.value || '',
                  }
                }
                return newFiles
              })
            }}
            className='w-full'
          />
        ),
      },
      {
        header: '다운로드',
        style: { width: '80px', textAlign: 'center' },
        body: (row: any) =>
          row.isExisting && row.attachedFileId ? (
            <Button
              type='button'
              size='small'
              severity='info'
              outlined
              disabled={downloadingFileId === row.attachedFileId}
              loading={downloadingFileId === row.attachedFileId}
              onClick={() => handleDownloadFile(row)}
            >
              <IconDownload size={14} />
            </Button>
          ) : null,
      },
    ],
    [caftOptions, setAttachedDocFiles, downloadingFileId, handleDownloadFile]
  )

  const dtColumns3: ColumnProps[] = useMemo(
    () => [
      {
        selectionMode: 'multiple',
        style: { width: '36px' },
      },
      {
        header: '검사코드/명',
        field: 'tstCd',
        bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
        body: (rowData: any) => {
          const displayText = rowData.tstNm
            ? `${rowData.tstCd} - ${rowData.tstNm}`
            : rowData.tstCd
          return <span>{displayText}</span>
        },
      },
      {
        header: '등록자',
        field: 'creator',
        style: { width: '120px' },
        bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      },
      {
        header: '등록일자',
        field: 'createDtime',
        style: { width: '160px' },
        bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
        body: (row: any) =>
          row.createDtime ? dayjs(row.createDtime).format(DF_DATE) : '',
      },
    ],
    []
  )

  const dtColumns4: ColumnProps[] = useMemo(
    () => [
      {
        selectionMode: 'multiple',
        style: { width: '36px' },
      },
      {
        header: '로그인ID',
        field: 'loginId',
        style: { width: '150px' },
        bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      },
      {
        header: '사용자구분',
        field: 'hpCustDiv',
        style: { width: '180px' },
        bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
        body: (row: any) =>
          hpCustDivOptions.find(o => o.value === row.hpCustDiv)?.label ??
          row.hpCustDiv ??
          '',
      },
      {
        header: '사용자이름',
        field: 'loginNm',
        style: { width: '120px' },
        bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      },
      {
        header: '휴대폰번호',
        field: 'loginPersonContact',
        style: { width: '150px' },
        bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      },
      {
        header: '사용여부',
        field: 'useYn',
        style: { width: '90px' },
        bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
        body: (row: any) =>
          row.useYn ? '사용' : <span className='text-red-500'>미사용</span>,
      },
      {
        header: '등록자',
        field: 'creator',
        style: { width: '120px' },
        bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      },
      {
        header: '등록일자',
        field: 'createDtime',
        style: { width: '160px' },
        bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
        body: (row: any) =>
          row.createDtime ? dayjs(row.createDtime).format(DF_DATE) : '',
      },
    ],
    [hpCustDivOptions]
  )

  return (
    <div className='space-y-8'>
      {error && (
        <div className='rounded-md border border-red-300 bg-red-50 px-3 py-2 text-sm text-red-700'>
          {error}
        </div>
      )}

      <TwPgContentInner>
        {/* ApiDataTable s */}
        <ApiDataTable
          apiData={custAddInfoDtData}
          buttonType={'datatable'}
          columns={dtColumns}
          dataKey='_uiKey'
          deleteValues={custAddInfoToDelete}
          loading={isLoading}
          onSelectionChange={onSelectCustAddInfos}
          onRowEditComplete={handleCustAddInfoCellEditComplete}
          scrollHeight='200px'
          selection={selectedCustAddInfos}
          selectionMode='checkbox'
          title='특이사항'
          topBtns={[
            {
              key: 'add',
              txt: '+ 추가',
              authorities: ['AU_CSM'],
            },
            {
              key: 'del',
              action: () => handleDeleteCustAddInfo(selectedCustAddInfos),
              authorities: ['AU_CSM'],
            },
            { key: 'save', action: handleSave, authorities: ['AU_CSM'] },
          ]}
          isHideTotal
          scrollable
        />
        {/* ApiDataTable e */}
      </TwPgContentInner>

      <TwDivLine />

      <TwPgContentInner>
        <input
          ref={fileInputRef}
          type='file'
          multiple
          onChange={handleFileSelect}
          className='hidden'
        />

        <ApiDataTable
          apiData={visibleFiles}
          columns={fileColumns}
          dataKey='_uiKey'
          selectionMode='checkbox'
          selection={selectedAttachedDocs}
          onSelectionChange={e => setSelectedAttachedDocs(e.value)}
          title='첨부문서'
          topBtns={[
            {
              key: 'add',
              txt: '파일 찾기',
              action: () => fileInputRef.current?.click(),
              authorities: ['AU_CSM'],
            },
            {
              key: 'del',
              action: () => handleDeleteFiles(selectedAttachedDocs),
              authorities: ['AU_CSM'],
            },
            {
              key: 'save',
              action: handleSaveAttachedDocs,
              authorities: ['AU_CSM'],
            },
          ]}
          scrollHeight='200px'
          scrollable
          isHideTotal
        />

        <div className='bg-white p-2 text-right text-sm text-gray-600'>
          ({visibleFiles.length}/10) * 파일당 최대 50MB / 최대 10개
        </div>
      </TwPgContentInner>

      <TwPgContentInner>
        <input
          ref={excelFileInputRef}
          accept='.xlsx,.xls'
          className='hidden'
          onChange={handleExcelUploadForTstItems}
          type='file'
        />
        <div className='mb-3 flex items-center gap-x-[30px]'>
          <FormRadioGroups
            inputData={[
              { val: 'false', txt: '제한없음' },
              { val: 'true', txt: '제한있음' },
            ]}
            name='reqPossTstLimitYn'
            onChange={e => setReqPossTstLimitYn(e.value === 'true')}
            value={String(reqPossTstLimitYn ?? true)}
          />
        </div>
        {/* ApiDataTable s */}
        <ApiDataTable
          apiData={custReqPossTstItemDtData}
          buttonType={'datatable'}
          columns={dtColumns3}
          dataKey='_uiKey'
          deleteValues={custReqPossTstItemsToDelete}
          loading={isLoading}
          onSelectionChange={onSelectCustReqPossTstItems}
          scrollHeight='400px'
          selection={selectedCustReqPossTstItems}
          selectionMode='checkbox'
          title='의뢰가능 검사코드'
          topBtns={[
            {
              key: 'add',
              txt: '+ 추가',
              action: openCustReqPossTstItemSelectDlg,
              authorities: ['AU_CSM'],
            },
            {
              key: 'custom',
              txt: '엑셀업로드',
              severity: 'danger',
              action: () => excelFileInputRef.current?.click(),
              authorities: ['AU_CSM'],
            },
            {
              key: 'del',
              action: () =>
                handleDeleteCustReqPossTstItems(selectedCustReqPossTstItems),
              authorities: ['AU_CSM'],
            },
            {
              key: 'save',
              action: handleSaveCustReqPossTstItems,
              authorities: ['AU_CSM'],
            },
          ]}
          isHideTotal
          scrollable
        />
        {/* ApiDataTable e */}
      </TwPgContentInner>

      <TwPgContentInner>
        <div className='flex items-end justify-between'>
          <PageSubTitle>연동정보</PageSubTitle>
          <FormBtns
            btnsList={[
              {
                key: 'save',
                action: () =>
                  handleSaveReqRstIfMethod(
                    reqMethodCd,
                    reqIfTypeCd,
                    excelReqProcCd
                  ),
                authorities: ['AU_CSM'],
              },
            ]}
          />
        </div>
        <Form>
          <FormRow rowType='half'>
            <FormField label='의뢰방식'>
              <FormRadioGroups
                inputData={reqMethodRadioOptions}
                name='reqMethodCd'
                onChange={e => handleReqMethodChange(e.value)}
                value={reqMethodCd}
              />
            </FormField>
            <FormField label='연동 유형'>
              <FormSelect
                optionLabel='txt'
                optionValue='val'
                onChange={e => setReqIfTypeCd(e.value)}
                options={[{ txt: '선택', val: '' }, ...currentDropdownOptions]}
                value={reqIfTypeCd}
              />
            </FormField>
          </FormRow>
          <FormRow>
            <FormField label='엑셀의뢰처리방식'>
              <FormSelect
                optionLabel='label'
                optionValue='value'
                onChange={e => setExcelReqProcCd(e.value)}
                options={excelReqProcOptions}
                value={excelReqProcCd}
              />
            </FormField>
          </FormRow>
        </Form>
      </TwPgContentInner>

      <TwPgContentInner>
        {/* ApiDataTable s */}
        <ApiDataTable
          apiData={hpLoginUserDtData}
          buttonType={'datatable'}
          columns={dtColumns4}
          dataKey='_uiKey'
          loading={isLoading}
          onRowClick={e => {
            setSelectedHpLoginUserId(e.data._uiKey)
          }}
          onSelectionChange={onSelectHpLoginUsers}
          scrollHeight='200px'
          selectedRowClassName='bg-green-100'
          selectedRowKey={selectedHpLoginUserId}
          selection={selectedHpLoginUsers}
          selectionMode='checkbox'
          title='홈페이지 로그인 사용자'
          topBtns={[
            {
              key: 'add',
              txt: '+ 추가',
              action: openHpLoginUserCreateDlg,
              authorities: ['AU_CSM'],
            },
            {
              key: 'edit',
              txt: '수정',
              disabled: !selectedHpLoginUserId,
              action: () => {
                const row = hpLoginUserList.find(
                  r => r._uiKey === selectedHpLoginUserId
                )
                if (row) openHpLoginUserEditDlg(row)
              },
              authorities: ['AU_CSM'],
            },
            {
              key: 'del',
              action: () => handleDeleteHpLoginUser(selectedHpLoginUsers),
              authorities: ['AU_CSM'],
            },
          ]}
          isHideTotal
          scrollable
        />
        {/* ApiDataTable e */}
      </TwPgContentInner>

      {/* PageFormBtns s */}
      <PageFormBtns
        btnsList={[
          {
            key: 'cancel',
            txt: '목록',
            action: () => navigate(`/customer/Customer`),
          },
        ]}
      />
      {/* PageFormBtns e */}
    </div>
  )
}

export default Page
