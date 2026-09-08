// ID - CUST_TST_CD_MPG_UPLD
import {ApiDataTable} from '@components/index'
import {customEmptyMessageThin,} from '@components/shared/datatable/customTemplate'
import {IconClose, IconUpload} from '@components/shared/icons'
import {DialogType} from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import {TwDlgBodyInner} from '@utils/tw-list-guide'
import {Button} from 'primereact/button'
import {Dialog} from 'primereact/dialog'
import React from 'react'
import {useTestCodeUploadDlg} from "@hooks/system/testCodeMapping/useTestCodeUploadDlg";
import {InputText} from "primereact/inputtext";

export default function TestCodeUploadDlg() {
  const { isDialogShow, closeDialog, actionTrigger } = useDialog(DialogType.TestCodeUploadDlg)

  const {
    headerTemplate,
    handleFileChange,
    fileName,
    excelData,
    uploadColumns,
    uploadedData,
    fileInputRef,
    handleFileSelectClick,
    handleUpload,
    handleVerify,
    handleExclude,
    handleSave,
    handleTemplateDownload,
    selection,
    onSelectionChange
  } = useTestCodeUploadDlg({
      onSuccess: () => {
          actionTrigger('refresh');
          closeDialog();
      }
  })

  const allDataValid = uploadedData.length > 0 && uploadedData.every(row => row.status === '정상');

  const footerTemplate = (
    <div className='flex w-full justify-center border-t border-gray-200 py-8'>
      <Button
        label='취소'
        severity='danger'
        size='large'
        outlined
        onClick={() => closeDialog()}
      />
      <Button
          label='저장'
          size='large'
          disabled={!allDataValid} // Only enabled if all data is valid
          onClick={handleSave}
      />
    </div>
  )

  return (
    <Dialog
      closeIcon={<IconClose size={24} />}
      draggable={false}
      footer={footerTemplate}
      header={headerTemplate}
      style={{ width: '50vw' }}
      visible={isDialogShow}
      blockScroll
      onHide={() => {
        closeDialog()
      }}
    >
      <TwDlgBodyInner>
        <input
            ref={fileInputRef}
            type='file'
            className='hidden'
            onChange={handleFileChange}
            accept=".xlsx, .xls"
        />
        <div className={`flex w-[500px]`}>
          {/* 파일 선택 버튼 */}
          <Button
              className='!rounded-e-none'
              severity='info'
              type='button'
              outlined
              onClick={handleFileSelectClick}
          >
            파일 선택
          </Button>
          {/* 파일명 표시 */}
          <InputText
              className='!rounded-none !border-x-0'
              value={fileName || ''}
              placeholder='선택된 파일 없음'
              readOnly
          />
          {/* 업로드 버튼 */}
          <Button
              className='!rounded-s-none'
              severity='secondary'
              type='button'
              onClick={handleUpload} 
          >
            <IconUpload size={14}/>
            업로드
          </Button>
        </div>
        {/* ApiDataTable s */}
        <ApiDataTable
            apiData={excelData}
            columns={uploadColumns}
            emptyMessage={customEmptyMessageThin()}
            selectionMode="checkbox"
            selection={selection}
            onSelectionChange={onSelectionChange}
            dataKey="id"
            topBtns={[
              {key: 'custom', severity: 'secondary', txt: '양식 다운로드', action: handleTemplateDownload},
              {key: 'custom', severity: 'secondary', txt: '검증', action: handleVerify},
              {key: 'custom', severity: 'danger', txt: '제외', action: handleExclude},
            ]}
            isHideTotal
        />
        {/* ApiDataTable e */}
      </TwDlgBodyInner>
    </Dialog>
  )
}