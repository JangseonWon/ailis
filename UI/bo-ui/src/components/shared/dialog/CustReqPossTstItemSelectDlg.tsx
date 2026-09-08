import { ApiDataTable, Form, FormField, FormInput, FormRow, SearchFormBtns } from '@components/index'
import { IconClose } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { useCustReqPossTstItemSelectDlg } from '@hooks/customer/useCustReqPossTstItemSelectDlg'
import { TwDivLine, TwDlgBodyInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import { useEffect } from 'react'

export default function CustReqPossTstItemSelectDlg() {
  const { isDialogShow, closeDialog, dialogData, actionTrigger } = useDialog(
    DialogType.CustReqPossTstItemSelectDlg
  )
  const existingTstCds: string[] = (dialogData as any)?.existingTstCds ?? []

  const {
    values,
    handleChange,
    submitForm,
    handleReset,
    apiData,
    dtColumns,
    selected,
    setSelected,
    handleConfirm,
  } = useCustReqPossTstItemSelectDlg({
    existingTstCds,
    onConfirm: (items) => {
      actionTrigger('onAdd', items)
      closeDialog()
    },
  })

  useEffect(() => {
    if (isDialogShow) {
      submitForm()
    } else {
      handleReset()
    }
  }, [isDialogShow])

  const footerTemplate = (
    <div className='flex w-full justify-center border-t border-gray-200 py-8'>
      <Button
        label='취소'
        outlined
        severity='danger'
        size='large'
        onClick={() => closeDialog()}
      />
      <Button
        disabled={selected.length === 0}
        label='저장'
        size='large'
        onClick={handleConfirm}
      />
    </div>
  )

  return (
    <Dialog
      blockScroll
      closeIcon={<IconClose size={24} />}
      draggable={false}
      footer={footerTemplate}
      header='의뢰가능 검사코드 선택'
      style={{ width: '600px' }}
      visible={isDialogShow}
      onHide={() => closeDialog()}
    >
      <TwDlgBodyInner>
        <Form>
          <FormRow dlClass='grid-cols-2' rowType='custom'>
            <FormField label='검사코드'>
              <FormInput
                name='tstCd'
                value={values.tstCd}
                onChange={handleChange}
                onKeyDown={e => { if (e.key === 'Enter') void submitForm() }}
              />
            </FormField>
            <FormField label='검사명'>
              <FormInput
                name='tstNm'
                value={values.tstNm}
                onChange={handleChange}
                onKeyDown={e => { if (e.key === 'Enter') void submitForm() }}
              />
            </FormField>
          </FormRow>
        </Form>
        <SearchFormBtns initialize={handleReset} submitForm={submitForm} />
      </TwDlgBodyInner>
      <TwDivLine />
      <TwDlgBodyInner>
        <ApiDataTable
          apiData={apiData}
          columns={dtColumns}
          dataKey='tstCd'
          onSelectionChange={e => setSelected(e.value)}
          scrollHeight='380px'
          selection={selected}
          selectionMode='checkbox'
          isHideTotal
          scrollable
        />
      </TwDlgBodyInner>
    </Dialog>
  )
}
