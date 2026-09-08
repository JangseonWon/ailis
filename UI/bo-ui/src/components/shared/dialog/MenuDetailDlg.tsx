// ID - COMM_MENU_REG
import {
  Form,
  FormDlgSearch,
  FormField,
  FormInput,
  FormRow,
  FormSelect,
} from '@/components'
import { MenuDetailResponse } from '@/core/dto/system/menu.dto'
import FormFileInput from '@components/shared/form/FormFileInput'
import { IconClose, IconSearch } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import { useMenuDetailDlg } from '@hooks/system/menu/useMenuDetailDlg'
import { TwDlgBodyInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import React from 'react'

const systemCodeGroups = ['AU']

const MENU_ICON_OPTIONS = [
  { label: 'IconObjectColums', value: 'IconObjectColums' },
  { label: 'IconBuilding', value: 'IconBuilding' },
  { label: 'IconUsers', value: 'IconUsers' },
  { label: 'IconFile', value: 'IconFile' },
  { label: 'CashRegister', value: 'CashRegister' },
  { label: 'ClipboardCheck', value: 'ClipboardCheck' },
  { label: 'Cog', value: 'Cog' },
  { label: 'Document', value: 'Document' },
  { label: 'ECommerce', value: 'ECommerce' },
  { label: 'Health', value: 'Health' },
]

export default function MenuDetailDlg() {
  const { isDialogShow, closeDialog, dialogKind, dialogData, actionTrigger } =
    useDialog(DialogType.MenuDetailDlg)
  const { getSystemCodeName } = useSystemCode(systemCodeGroups)

  const {
    menuData,
    errors,
    handleChange,
    handleResourceSelect,
    handleFileChange,
    handleSave,
  } = useMenuDetailDlg({
    dialogKind,
    dialogData,
    isDialogShow,
    onConfirm: dataToSave => {
      actionTrigger('onConfirm', dataToSave)
      closeDialog()
    },
  })

  const headerTemplate = <div>메뉴관리 등록</div>

  const footerTemplate = (
    <div className='flex w-full justify-center border-t border-gray-200 py-8'>
      <Button
        label='취소'
        severity='danger'
        size='large'
        outlined
        onClick={() => closeDialog()}
      />
      <Button label='저장' size='large' onClick={handleSave} />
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
        <Form>
          <FormRow dlClass='grid-cols-[20%_80%]' rowType='custom'>
            <FormField label='메뉴번호'>
              <FormInput value={menuData.menuId || '자동생성'} disabled />
            </FormField>
            <FormField label='메뉴명' required error={errors.menuNm}>
              <FormInput
                name='menuNm'
                value={menuData.menuNm || ''}
                onChange={handleChange}
              />
            </FormField>
            <FormField label='리소스'>
              <FormDlgSearch
                dialogType={DialogType.ResourcesSearchDlg}
                value={menuData.resourceId}
                displayValue={menuData.resourceId?.toString()}
                onSelect={handleResourceSelect}
              />
            </FormField>
            <FormField label='메뉴아이콘'>
              <FormSelect
                name='menuIcon'
                value={menuData.menuIcon || ''}
                options={MENU_ICON_OPTIONS}
                optionLabel='label'
                optionValue='value'
                onChange={e =>
                  handleChange({
                    target: { name: 'menuIcon', value: e.value },
                  } as React.ChangeEvent<HTMLInputElement>)
                }
              />
            </FormField>
            <FormField label='사용권한'>
              <FormInput
                value={getSystemCodeName('AU', menuData.authCd) || ''}
                readOnly
              />
            </FormField>
            <FormField label='메뉴설명'>
              <FormInput
                name='menuDesc'
                value={menuData.menuDesc || ''}
                onChange={handleChange}
              />
            </FormField>
            <FormField label='정렬순서' required error={errors.sortOrder}>
              <FormInput
                name='sortOrder'
                type='text'
                value={
                  menuData.sortOrder === null ||
                  menuData.sortOrder === undefined
                    ? ''
                    : String(menuData.sortOrder)
                }
                onChange={handleChange}
              />
            </FormField>
          </FormRow>
        </Form>
      </TwDlgBodyInner>
    </Dialog>
  )
}
