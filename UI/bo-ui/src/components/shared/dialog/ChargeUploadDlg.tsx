// ID - CUST_PRCE_REG
import { ApiDataTable } from '@components/index'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import FormFileInput from '@components/shared/form/FormFileInput'
import { IconClose } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import { useChargeUploadDlg } from '@hooks/customer/charge/useChargeUploadDlg'
import useDialog from '@hooks/shared/useDialog'
import { TwDlgBodyInner } from '@utils/tw-list-guide'
import { BlockUI } from 'primereact/blockui'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import { ProgressSpinner } from 'primereact/progressspinner'
import { Toast } from 'primereact/toast'
import React, { useRef } from 'react'

export default function ChargeUploadDlg() {
  const { isDialogShow, closeDialog, actionTrigger } = useDialog(
    DialogType.ChargeUploadDlg
  )
  const toast = useRef<Toast>(null)

  const {
    // State
    isValidating,
    isSaving,
    canSave,
    selectedRows,
    setSelectedRows,
    fileInputKey,

    // Handlers
    handleFileSelect,
    handleValidate,
    handleSave,
    handleRemoveSelectedRows,
    handleDownloadTemplate,
    resetState,

    // Data
    dtColumns,
    tempDtData,
  } = useChargeUploadDlg({
    isDialogShow,
    closeDialog,
    actionTrigger,
    toast,
  })

  const headerTemplate = '고객수가업로드'

  const footerTemplate = (
    <div className='flex w-full justify-center border-t border-gray-200 py-8'>
      <Button
        label='취소'
        outlined
        severity='danger'
        size='large'
        onClick={() => {
          resetState()
          closeDialog()
        }}
      />
      <Button
        disabled={!canSave || isSaving}
        label={isSaving ? '저장 중...' : '저장'}
        loading={isSaving}
        size='large'
        onClick={handleSave}
      />
    </div>
  )

  const blockTemplate = (
    <div className='flex flex-col items-center justify-center'>
      <ProgressSpinner
        strokeWidth='4'
        style={{ width: '50px', height: '50px' }}
      />
      <div className='text-white-700 mt-4 text-lg font-semibold'>
        {isValidating ? '검증 중입니다...' : '저장 중입니다...'}
      </div>
      <div className='text-white-500 mt-2 text-sm'>잠시만 기다려 주세요</div>
    </div>
  )

  return (
    <>
      <Toast ref={toast} />
      <Dialog
        blockScroll
        closeIcon={<IconClose size={24} />}
        draggable={false}
        footer={footerTemplate}
        header={headerTemplate}
        style={{ width: '80vw' }}
        visible={isDialogShow}
        onHide={() => {
          resetState()
          closeDialog()
        }}
      >
        <BlockUI blocked={isValidating || isSaving} template={blockTemplate}>
          <TwDlgBodyInner>
            <FormFileInput
              key={fileInputKey}
              allowedExtensions={['xlsx', 'xls']}
              className='w-[500px]'
              fileType='CUST_CONTRACT'
              maxSize={10}
              uniqueKey={'CUST_CONTRACT'}
              onError={error => {
                toast.current?.show({
                  severity: 'error',
                  summary: '파일 오류',
                  detail: error,
                  life: 5000,
                })
              }}
              onFileChange={handleFileSelect}
            />
            <ApiDataTable
              apiData={tempDtData}
              columns={dtColumns}
              emptyMessage={customEmptyMessageThin()}
              scrollHeight='440px'
              selection={selectedRows}
              topBtns={[
                {
                  key: 'custom',
                  severity: 'secondary',
                  txt: '양식 다운로드',
                  action: handleDownloadTemplate,
                },
                {
                  key: 'custom',
                  severity: 'secondary',
                  txt: '검증',
                  action: handleValidate,
                },
                {
                  key: 'custom',
                  severity: 'danger',
                  txt: '제외',
                  action: handleRemoveSelectedRows,
                },
              ]}
              onSelectionChange={(e: any) => setSelectedRows(e.value)}
            />
          </TwDlgBodyInner>
        </BlockUI>
      </Dialog>
    </>
  )
}
