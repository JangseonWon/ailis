// ID - COMM_MENU_RSRC
import {
  ApiDataTable,
  Form,
  FormField,
  FormInput,
  FormRow,
  FormSelect,
  SearchFormBtns,
} from '@/components'
import resourceService from '@/core/services/system/resource.service'
import { customEmptyMessage } from '@components/shared/datatable/customTemplate'
import { IconClose } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { useResourceSearchDlg } from '@hooks/system/resource/useResourceSearchDlg'
import { TwDivLine, TwDlgBodyInner } from '@utils/tw-list-guide'

import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'

export default function ResourcesSearchDlg() {
  const { isDialogShow, closeDialog, dialogKind, dialogData, actionTrigger } =
    useDialog(DialogType.ResourcesSearchDlg)

  const {
    values,
    handleChange,
    submitForm,
    searchParam,
    dtColumns,
    selectedResource,
    handleSelectionChange,
    handleApply: onApply,
    handleInitializeSearch,
    searchOptions,
  } = useResourceSearchDlg({
    onApply: resource => {
      actionTrigger('onSelect', { resourceId: resource.resourceId, authCd: resource.authCd })
      closeDialog()
    },
  })

  const headerTemplate = '리소스 검색'

  const footerTemplate = (
    <div className='flex w-full justify-center border-t border-gray-200 py-8'>
      <Button
        label='취소'
        severity='danger'
        size='large'
        outlined
        onClick={() => closeDialog()}
      />
      <Button label='적용' size='large' onClick={onApply} />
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
            <FormField label='검색'>
              <FormSelect
                name='searchType'
                value={values.searchType}
                onChange={handleChange}
                options={searchOptions}
                optionLabel='label'
                optionValue='value'
                className='max-w-[200px]'
              />
              <FormInput
                name='searchValue'
                value={values.searchValue}
                onChange={handleChange}
              />
            </FormField>
          </FormRow>
        </Form>
        <SearchFormBtns
          submitForm={submitForm}
          initialize={handleInitializeSearch}
        />
      </TwDlgBodyInner>
      <TwDivLine />
      <TwDlgBodyInner>
        <ApiDataTable
          api={resourceService.searchResources}
          columns={dtColumns}
          dataKey='resourceId'
          emptyMessage={customEmptyMessage()}
          params={searchParam}
          selection={selectedResource}
          onSelectionChange={handleSelectionChange}
          selectionMode='single'
          scrollable
          scrollHeight='430px'
        />
      </TwDlgBodyInner>
    </Dialog>
  )
}
