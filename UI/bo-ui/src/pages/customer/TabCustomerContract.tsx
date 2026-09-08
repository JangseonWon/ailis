import { CustResponse } from '@/core/dto/customer/customer.dto'
import { useTabCustomerContract } from '@/hooks/customer/useTabCustomerContract'
import {
  ApiDataTable,
  Form,
  FormBtns,
  FormDate,
  FormDlgSearch,
  FormField,
  FormInput,
  FormRow,
  FormSelect,
  FormTextarea,
  PageFormBtns,
  PageSubTitle,
} from '@components/index'
import { IconDownload } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { TwDivLine, TwPgContentInner } from '@utils/tw-list-guide'
import dayjs from 'dayjs'
import { Button } from 'primereact/button'
import { ColumnProps } from 'primereact/column'
import React, { useEffect, useMemo, useState } from 'react'
import { useNavigate } from 'react-router-dom'

const DF_DATE = 'YYYY-MM-DD'
const MAX_FILE_SIZE_MB = 50
const MAX_FILE_COUNT = 10

interface Props {
  customerData: CustResponse | null
}

function Page({ customerData }: Props) {
  const {
    formik,
    contractList,
    selectedContracts,
    selectedContractId,
    selectedContract,
    isLoading,
    error,
    handleSave,
    handleNewContract,
    handleSelectionChange,
    handleRowClick,
    handleDeleteContract,
    handleSelectCntrPic,
    resolveUserNm,
    cntrTypeOptions,
    caftOptions,
    optionsLoadKey,
    renewMonthOptions,
    visibleFiles,
    setContractFiles,
    fileInputRef,
    handleFileSelect,
    handleDeleteFiles,
    downloadingFileId,
    handleDownloadFile,
  } = useTabCustomerContract({ customerData })

  const [selectedFiles, setSelectedFiles] = useState<any[]>([])
  const { openAlert } = useDialog(DialogType.CustomDlg)

  useEffect(() => {
    if (error) {
      openAlert('오류', `Error: ${error}`)
    }
  }, [error])

  const dtColumns: ColumnProps[] = useMemo(
    () => [
      {
        selectionMode: 'multiple',
        style: { width: '36px' },
      },
      {
        header: '상태',
        field: 'useYn',
        style: { width: '60px', textAlign: 'center' },
        body: (row: any) =>
          row.useYn ? null : (
            <span className='text-xs text-red-400'>삭제</span>
          ),
      },
      {
        header: '계약번호',
        field: 'cntrNo',
        style: { width: '120px' },
      },
      {
        header: '계약시작일자',
        field: 'cntrStartDt',
        style: { width: '160px' },
      },
      {
        header: '계약종료일자',
        field: 'cntrEndDt',
        style: { width: '160px' },
      },
      {
        header: '계약일자',
        field: 'cntrDt',
        style: { width: '160px' },
      },
      {
        header: '계약명',
        field: 'cntrNm',
      },
      {
        header: '계약담당자',
        field: 'cntrPicNm',
        style: { width: '100px' },
      },
      {
        header: '등록자',
        field: 'creator',
        style: { width: '100px' },
      },
      {
        header: '등록일자',
        field: 'createDtime',
        style: { width: '160px' },
        body: (row: any) =>
          row.createDtime ? dayjs(row.createDtime).format(DF_DATE) : '',
      },
      {
        header: '수정자',
        field: 'updater',
        style: { width: '100px' },
      },
      {
        header: '수정일자',
        field: 'updateDtime',
        style: { width: '160px' },
        body: (row: any) =>
          row.updateDtime ? dayjs(row.updateDtime).format(DF_DATE) : '',
      },
    ],
    []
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
        field: 'creatorNm',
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
              setContractFiles(prev => {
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
    [caftOptions, setContractFiles, downloadingFileId, handleDownloadFile]
  )

  const navigate = useNavigate()

  return (
    <div className='space-y-8'>
      <TwPgContentInner>
        {/* ApiDataTable s */}
        <ApiDataTable
          apiData={contractList}
          columns={dtColumns}
          dataKey='custCntrId'
          scrollHeight='160px'
          selectionMode='checkbox'
          selection={selectedContracts}
          onSelectionChange={e => handleSelectionChange(e.value)}
          onRowClick={handleRowClick}
          selectedRowKey={selectedContractId}
          selectedRowClassName='bg-green-100'
          rowClassName={(row: any) => (row.useYn ? '' : 'opacity-50 line-through')}
          title='계약목록'
          topBtns={[
            { key: 'add', action: handleNewContract, authorities: ['AU_CSM'] },
            { key: 'del', action: handleDeleteContract, authorities: ['AU_CSM'] },
          ]}
          isHideTotal
          scrollable
          loading={isLoading}
        />
        {/* ApiDataTable e */}
      </TwPgContentInner>

      <TwDivLine />

      <TwPgContentInner>
        <div className='flex items-end justify-between'>
          <PageSubTitle>계약상세</PageSubTitle>
          <FormBtns btnsList={[{ key: 'save', action: handleSave, authorities: ['AU_CSM'] }]} />
        </div>

        <Form>
          <FormRow rowType='half'>
            <FormField label='계약번호' required>
              <FormInput
                name='cntrNo'
                value={formik.values.cntrNo}
                onChange={formik.handleChange}
              />
            </FormField>

            <FormField label='계약유형' required>
              <FormSelect
                key={`cntrType-${optionsLoadKey}`}
                name='cntrType'
                options={cntrTypeOptions}
                value={formik.values.cntrType}
                optionLabel='label'
                optionValue='value'
                placeholder='계약유형을 선택하세요'
                onChange={e => {
                  console.log('[계약유형] 선택:', e.value)
                  formik.setFieldValue('cntrType', e.value || undefined)
                }}
              />
            </FormField>
          </FormRow>

          <FormRow
            dlClass='grid grid-cols-[10%_15%_10%_15%_10%_40%]'
            rowType='custom'
          >
            <FormField label='계약일자' required>
              <FormDate
                name='cntrDt'
                value={
                  formik.values.cntrDt
                    ? dayjs(formik.values.cntrDt).toDate()
                    : null
                }
                onChange={e =>
                  formik.setFieldValue(
                    'cntrDt',
                    e.value ? dayjs(e.value).format('YYYY-MM-DD') : null
                  )
                }
              />
            </FormField>

            <FormField label='재계약월'>
              <FormSelect
                className='max-w-[200px]'
                name='recntrMonth'
                options={renewMonthOptions}
                value={formik.values.recntrMonth}
                optionLabel='label'
                optionValue='value'
                onChange={formik.handleChange}
              />
            </FormField>

            <FormField label='계약기간' required>
              <FormDate
                name='cntrStartDt'
                value={
                  formik.values.cntrStartDt
                    ? dayjs(formik.values.cntrStartDt).toDate()
                    : null
                }
                onChange={e =>
                  formik.setFieldValue(
                    'cntrStartDt',
                    e.value ? dayjs(e.value).format('YYYY-MM-DD') : null
                  )
                }
              />
              ~
              <FormDate
                name='cntrEndDt'
                value={
                  formik.values.cntrEndDt
                    ? dayjs(formik.values.cntrEndDt).toDate()
                    : null
                }
                onChange={e =>
                  formik.setFieldValue(
                    'cntrEndDt',
                    e.value ? dayjs(e.value).format('YYYY-MM-DD') : null
                  )
                }
              />
            </FormField>
          </FormRow>

          <FormRow rowType='half'>
            <FormField label='계약명' required>
              <FormInput
                name='cntrNm'
                value={formik.values.cntrNm}
                onChange={formik.handleChange}
              />
            </FormField>

            <FormField label='계약담당자'>
              <FormDlgSearch
                name='cntrPicId'
                dialogType={DialogType.UserSearchDlg}
                value={formik.values.cntrPicId}
                onSelect={handleSelectCntrPic}
                onChange={formik.handleChange}
                valueField='userId'
                displayValue={resolveUserNm}
              />
            </FormField>
          </FormRow>

          <FormRow>
            <FormField label='계약내용'>
              <FormTextarea
                name='cntrCont'
                rows={10}
                value={formik.values.cntrCont}
                onChange={formik.handleChange}
              />
            </FormField>
          </FormRow>
        </Form>
        {selectedContract && !selectedContract.useYn && (
          <div className='flex justify-end'>
            <span className='text-sm font-medium text-red-500'>삭제된 계약입니다.</span>
          </div>
        )}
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
          selection={selectedFiles}
          onSelectionChange={e => setSelectedFiles(e.value)}
          title='첨부파일'
          topBtns={[
            {
              key: 'add',
              txt: '파일 찾기',
              action: () => fileInputRef.current?.click(),
              authorities: ['AU_CSM'],
            },
            {
              key: 'del',
              action: () => handleDeleteFiles(selectedFiles),
              authorities: ['AU_CSM'],
            },
          ]}
          scrollHeight='300px'
          scrollable
          isHideTotal
        />

        <div className='flex justify-end bg-white p-2 text-sm text-gray-600'>
          ({visibleFiles.length}/{MAX_FILE_COUNT}) * 파일당 최대{' '}
          {MAX_FILE_SIZE_MB}MB / 최대 {MAX_FILE_COUNT}개
        </div>
      </TwPgContentInner>

      <PageFormBtns
        btnsList={[
          {
            key: 'cancel',
            txt: '목록',
            action: () => navigate(`/customer/Customer`),
          },
        ]}
      />
    </div>
  )
}

export default Page
