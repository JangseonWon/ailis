import {
  ApiDataTable,
  ContentTitle,
  FormDate,
  FormField,
  FormSelect,
  PageContent,
  PageHeader,
  PageSearch,
  PageTitle,
  SearchBtns,
} from '@/components'
import { useExcelRequest } from '@/hooks/testRequest/useExcelRequest'
import { Button } from 'primereact/button'
import type { ColumnProps } from 'primereact/column'
import { useTranslation } from 'react-i18next'
import dayjs from 'dayjs'

export default function TestExcelUpload() {
  const { t } = useTranslation('page/TestExcelUpload')

  const {
    fileInputRef,
    custCd,
    reqRows,
    reqRowsColumns,
    selectedFile,
    fileListKey,
    isSaving,
    isDownloading,
    hasAnyValidationError,
    isAlreadyRegistered,
    searchReqCreateYn,
    searchFromDt,
    searchToDt,
    setSearchReqCreateYn,
    setSearchFromDt,
    setSearchToDt,
    getFilesByCustCd,
    handleOpenUpload,
    handleUpload,
    handleSelectFile,
    handleDeleteFiles,
    handleDownloadFile,
    handleDownloadTemplate,
    handleCellEdit,
    handlePaste,
    selectedPasteRowKeys,
    gridContainerRef,
    handleRowMouseEnter,
    handleRowMouseLeave,
    handleGridMouseDown,
    handleSearch,
    handleReset,
    excelReqProcCd,
    handleRegister,
    handleRevalidate,
  } = useExcelRequest()

  const hasModifiedRows = reqRows.some((row) => row._isModified)

  const reqCreateYnOptions = [
    { label: t('search.reqCreateYn.all'), value: null },
    { label: t('search.reqCreateYn.done'), value: true },
    { label: t('search.reqCreateYn.pending'), value: false },
  ]

  // 파일 목록 컬럼
  const fileColumns: ColumnProps[] = [
    {
      header: t('col.requestStatus'),
      field: 'reqCreateYn',
      style: { width: '70px' },
      body: (row: any) => (
        <input checked={row.reqCreateYn} disabled={!row.reqCreateYn} type='checkbox' />
      ),
    },
    {
      header: t('col.sendDate'),
      field: 'reqCreateDtime',
      style: { maxWidth: '195px' },
      body: (row: any) =>
        row.reqCreateDtime ? dayjs(row.reqCreateDtime).format('YYYY-MM-DD HH:mm') : '',
    },
    {
      header: t('col.fileName'),
      field: 'uploadFileNm',
      bodyStyle: { textAlign: 'left' },
    },
    {
      header: t('col.extension'),
      field: 'fileExt',
      style: { maxWidth: '90px' },
    },
    {
      header: t('col.registrant'),
      field: 'uploadUserId',
      style: { maxWidth: '90px' },
    },
  ]

  return (
    <>
      <PageHeader>
        <PageTitle>{t('title')}</PageTitle>
        <PageSearch>
          <div className='flex flex-wrap gap-6'>
            <FormField className='gap-x-2' label={t('search.requestStatus')}>
              <FormSelect
                className='w-[200px]'
                options={reqCreateYnOptions}
                value={searchReqCreateYn}
                onChange={(e) => setSearchReqCreateYn(e.value)}
              />
            </FormField>
            <FormField className='gap-x-2' label={t('search.sendDate')}>
              <div className='flex items-center gap-1'>
                <FormDate
                  className='w-[150px]'
                  value={searchFromDt}
                  onChange={(e) => setSearchFromDt(e.value as Date | null)}
                />
                ~
                <FormDate
                  className='w-[150px]'
                  value={searchToDt}
                  onChange={(e) => setSearchToDt(e.value as Date | null)}
                />
              </div>
            </FormField>
            <SearchBtns onReset={handleReset} onSearch={handleSearch} />
          </div>
        </PageSearch>
      </PageHeader>

      {/* 숨겨진 파일 input */}
      <input
        accept='.xlsx,.xls'
        hidden
        ref={fileInputRef}
        type='file'
        onChange={(e) => {
          const files = e.target.files
          if (files && files.length > 0) {
            handleUpload(Array.from(files))
            e.target.value = ''
          }
        }}
      />

      <PageContent className='flex gap-6'>
        {/* 좌측: 파일 목록 */}
        <div className='w-[600px] rounded-lg border-gray-130 bg-white pb-5 desktop:w-[740px]'>
          <div className='space-y-2 px-[30px] py-5'>
            <div className='flex items-center justify-between'>
              <ContentTitle>{t('fileList.title')}</ContentTitle>
              <div className='flex gap-2.5'>
                <Button severity='danger' onClick={handleDeleteFiles}>
                  {t('btn.delete')}
                </Button>
                <Button
                  disabled={isDownloading || !selectedFile}
                  severity='secondary'
                  onClick={handleDownloadFile}
                >
                  {t('btn.download')}
                </Button>
                <Button severity='secondary' onClick={handleOpenUpload}>
                  {t('btn.excelRegister')}
                </Button>
                <Button severity='secondary' onClick={handleDownloadTemplate}>
                  {t('btn.templateDownload')}
                </Button>
              </div>
            </div>
            <ApiDataTable
              key={fileListKey}
              apiData={{
                getDataSlice: async () => {
                  if (!custCd) return []
                  const res = await getFilesByCustCd()
                  return Array.isArray(res.data) ? res.data : []
                },
              }}
              columns={fileColumns}
              dataKey='excelInfoId'
              isPaginator={true}
              rows={10}
              selection={selectedFile}
              selectionMode='single'
              value={undefined}
              onSelectionChange={(e: any) => handleSelectFile(e.value)}
            />
          </div>
        </div>

        {/* 우측: 의뢰정보 */}
        <div className='min-w-0 flex-1 rounded-lg border-gray-130 bg-white pb-5'>
          <div className='space-y-2.5 px-[30px] py-5'>
            <div className='flex items-center justify-between'>
              <ContentTitle>{t('detail.title')}</ContentTitle>
              <div className='flex gap-2'>
                {excelReqProcCd === 'ERPC_DR' && hasModifiedRows && (
                  <Button
                    className='!border-[#5492BD] !bg-[#5492BD] !text-white hover:!bg-[#5492BD] disabled:!cursor-not-allowed disabled:!opacity-40'
                    disabled={selectedFile?.reqCreateYn === true}
                    onMouseDown={handleRevalidate}
                  >
                    {t('btn.revalidate', '검증')}
                  </Button>
                )}
                {excelReqProcCd === 'ERPC_DR' ? (
                  <Button
                    className='!border-[#5492BD] !bg-[#5492BD] !text-white hover:!bg-[#5492BD] disabled:!cursor-not-allowed disabled:!opacity-40'
                    disabled={
                      isSaving ||
                      reqRows.length === 0 ||
                      hasAnyValidationError ||
                      isAlreadyRegistered ||
                      selectedFile?.reqCreateYn === true
                    }
                    onMouseDown={handleRegister}
                  >
                    {t('btn.register', '의뢰등록')}
                  </Button>
                ) : (
                  <Button
                    className='!border-[#5492BD] !bg-[#5492BD] !text-white hover:!bg-[#5492BD] disabled:!cursor-not-allowed disabled:!opacity-40'
                    disabled={!hasModifiedRows || selectedFile?.reqCreateYn === true}
                    onMouseDown={handleRevalidate}
                  >
                    {t('btn.save', '저장')}
                  </Button>
                )}
              </div>
            </div>
            {/* eslint-disable-next-line jsx-a11y/no-static-element-interactions */}
            <div ref={gridContainerRef} onMouseDown={handleGridMouseDown} onPaste={handlePaste}>
              <ApiDataTable
                apiData={{
                  getDataSlice: async () => reqRows,
                }}
                columns={reqRowsColumns.map((col) =>
                  col.editor ? { ...col, onCellEditComplete: handleCellEdit } : col,
                )}
                dataKey='_uiKey'
                editMode='cell'
                rowClassName={(data: any) =>
                  selectedPasteRowKeys.has(data._uiKey) ? 'bg-blue-150' : ''
                }
                scrollHeight='440px'
                showGridlines
                size='small'
                value={reqRows}
                onRowMouseEnter={handleRowMouseEnter}
                onRowMouseLeave={handleRowMouseLeave}
              />
            </div>
          </div>
        </div>
      </PageContent>
    </>
  )
}
