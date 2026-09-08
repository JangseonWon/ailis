import { ApiDataTable, Form, FormField, FormInput, FormRow } from '@/components'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { IconClose } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { useDeptTypeSelectDlg } from '@hooks/system/department/useDeptTypeSelectDlg'
import { TwDivLine, TwDlgBodyInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import React, { useRef } from 'react'

export default function DeptTypeSelectDlg() {
  const inputRef = useRef<HTMLInputElement>(null)

  const { isDialogShow, closeDialog, dialogData, actionTrigger } = useDialog(
    DialogType.DeptTypeSelectDlg
  )

  const {
    filteredDeptTypes,
    selectedDeptTypes,
    handleSelectionChange,
    handleApply,
    searchValue,
    setSearchValue,
    dtColumns,
  } = useDeptTypeSelectDlg({
    onApply: (deptTypes: Array<{ deptTypeCd: string; deptTypeNm: string }>) => {
      actionTrigger('onSelect', deptTypes)
      closeDialog()
    },
    initialSelection: dialogData?.initialSelection || [],
    isDialogShow,
  })

  const handleDialogShow = () => {
    inputRef.current?.focus()
  }

  const headerTemplate = '부서유형 선택'

  const footerTemplate = (
    <div className='flex w-full justify-center border-t border-gray-200 py-8'>
      <Button
        label='취소'
        outlined
        severity='danger'
        size='large'
        onClick={() => closeDialog()}
      />
      <Button label='적용' size='large' onClick={handleApply} />
    </div>
  )

  return (
    <Dialog
      blockScroll
      closeIcon={<IconClose size={24} />}
      draggable={false}
      footer={footerTemplate}
      header={headerTemplate}
      style={{ width: '50vw' }}
      visible={isDialogShow}
      onHide={() => closeDialog()}
      onShow={handleDialogShow}
    >
      <TwDlgBodyInner>
        <ApiDataTable
          apiData={filteredDeptTypes}
          allowApiCall={false}
          columns={dtColumns}
          dataKey='value'
          emptyMessage={customEmptyMessageThin()}
          scrollHeight='430px'
          selection={selectedDeptTypes}
          selectionMode='checkbox'
          onSelectionChange={handleSelectionChange}
          isHideTotal
          scrollable
        />
      </TwDlgBodyInner>
    </Dialog>
  )
}
