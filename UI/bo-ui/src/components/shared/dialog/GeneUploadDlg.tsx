import { ApiDataTable } from '@components/index'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { IconClose } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { useGeneUploadDlg } from '@hooks/tst/tstItem/tstGene/useGeneUploadDlg'
import { TwDlgBodyInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import { InputText } from 'primereact/inputtext'
import React from 'react'

export default function GeneUploadDlg() {
  const { isDialogShow, closeDialog, actionTrigger, dialogData } = useDialog(
    DialogType.GeneUploadDlg
  )
  const tstCd = (dialogData?.tstCd as string) ?? ''

  const {
    headerTemplate,
    handleFileChange,
    fileName,
    excelData,
    uploadColumns,
    uploadedData,
    fileInputRef,
    handleFileSelectClick,
    handleVerify,
    handleExclude,
    handleSave,
    handleTemplateDownload,
    canSave,
    selection,
    onSelectionChange,
    resetState,
  } = useGeneUploadDlg({
    tstCd,
    onSuccess: () => {
      actionTrigger('refresh')
      closeDialog(resetState)
    },
  })

  const footerTemplate = (
    <div className='flex w-full justify-center border-t border-gray-200 py-8'>
      <Button
        label='취소'
        outlined
        severity='danger'
        size='large'
        onClick={() => closeDialog(resetState)}
      />
      <Button
        disabled={!canSave}
        label='저장'
        size='large'
        onClick={handleSave}
      />
    </div>
  )

  return (
    <Dialog
      blockScroll
      closeIcon={<IconClose size={24} />}
      draggable={false}
      footer={footerTemplate}
      header={headerTemplate}
      style={{ width: '45vw' }}
      visible={isDialogShow}
      onHide={() => closeDialog(resetState)}
    >
      <TwDlgBodyInner>
        <input
          ref={fileInputRef}
          accept='.xlsx, .xls'
          className='hidden'
          type='file'
          onChange={handleFileChange}
        />
        <div className='flex flex-col gap-1'>
          <div className='flex w-[400px]'>
            <Button
              className='!rounded-e-none'
              outlined
              severity='info'
              type='button'
              onClick={handleFileSelectClick}
            >
              파일 선택
            </Button>
            <InputText
              className='!rounded-s-none'
              placeholder='선택된 파일 없음'
              readOnly
              value={fileName || ''}
            />
          </div>
          <span className='text-xs text-gray-400'>
            파일형식: xlsx, xls / 최대 10MB
          </span>
        </div>
        <ApiDataTable
          apiData={excelData}
          columns={uploadColumns}
          dataKey='id'
          emptyMessage={customEmptyMessageThin()}
          isHideTotal
          selection={selection}
          selectionMode='multiple'
          topBtns={[
            {
              key: 'custom',
              severity: 'secondary',
              txt: '양식 다운로드',
              action: handleTemplateDownload,
            },
            {
              key: 'custom',
              severity: 'secondary',
              txt: '검증',
              action: handleVerify,
            },
            {
              key: 'custom',
              severity: 'danger',
              txt: '제외',
              action: handleExclude,
            },
          ]}
          onSelectionChange={onSelectionChange}
        />
      </TwDlgBodyInner>
    </Dialog>
  )
}
