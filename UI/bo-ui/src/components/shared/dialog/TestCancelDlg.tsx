// ID - RECP_CANCEL_REG
import {
  ApiDataTable,
  Form,
  FormDate,
  FormField,
  FormInput,
  FormRow,
  FormSelect,
  FormText,
  FormTextarea,
  SearchFormBtns,
} from '@components/index'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { IconClose } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { tempDtData } from '@pages/temp/temp.constants'
import { TwDivLine, TwDlgBodyInner, TwGridBox } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { ColumnProps } from 'primereact/column'
import { Dialog } from 'primereact/dialog'
import React from 'react'

export default function TestCancelDlg() {
  const { isDialogShow, closeDialog, dialogKind, dialogData, actionTrigger } =
    useDialog(DialogType.TestCancelDlg)

  const dtColumns: ColumnProps[] = [
    {
      header: '구분',
      field: 'columns01',
    },
    {
      header: '단계',
      field: 'columns02',
    },
    {
      header: '의뢰일자',
      field: 'columns03',
    },
    {
      header: '의뢰번호',
      field: 'columns04',
    },
    {
      header: '고객코드',
      field: 'columns05',
    },
    {
      header: '고객명',
      field: 'columns06',
    },
    {
      header: '직접거래처',
      field: 'columns07',
    },
    {
      header: '수진자',
      field: 'columns08',
    },
    {
      header: '검사코드',
      field: 'columns09',
    },
    {
      header: '검사명',
      field: 'columns10',
    },
    {
      header: '기준수가',
      field: 'columns11',
    },
    {
      header: '청구수가',
      field: 'columns12',
    },
    {
      header: '공급가액',
      field: 'columns13',
    },
    {
      header: '부가세',
      field: 'columns14',
    },
  ]

  const dtColumns2: ColumnProps[] = [
    {
      header: '부서',
      field: 'columns01',
    },
    {
      header: '승인자',
      field: 'columns02',
    },
    {
      header: '승인단계',
      field: 'columns03',
    },
    {
      header: '승인일시',
      field: 'columns04',
    },
  ]

  const headerTemplate = '취소신청'

  const footerTemplate = (
    <div className='flex w-full justify-center border-t border-gray-200 py-8'>
      <Button
        label='취소'
        severity='danger'
        size='large'
        outlined
        onClick={() => closeDialog()}
      />
      <Button label='저장' size='large' />
    </div>
  )

  return (
    <Dialog
      closeIcon={<IconClose size={24} />}
      draggable={false}
      footer={footerTemplate}
      header={headerTemplate}
      style={{ width: '80vw' }}
      visible={isDialogShow}
      blockScroll
      onHide={() => {
        closeDialog()
      }}
    >
      <TwDlgBodyInner>
        <Form>
          <FormRow dlClass='grid-cols-[20%_80%]' rowType='custom'>
            <FormField label='의뢰일자'>
              <FormDate />
              ~
              <FormDate />
            </FormField>
            <FormField label='의뢰번호'>
              <FormInput />
              ~
              <FormInput />
            </FormField>
          </FormRow>
        </Form>
        <SearchFormBtns />
      </TwDlgBodyInner>
      <TwDivLine />
      <TwDlgBodyInner className='space-y-8'>
        {/* ApiDataTable s */}
        <ApiDataTable
          apiData={tempDtData}
          columns={dtColumns}
          emptyMessage={customEmptyMessageThin()}
          scrollHeight='430px'
          selectionMode='single'
          topBtns={[{ key: 'add', txt: '취소신청' }]}
          isHideTotal
          scrollable
        />
        {/* ApiDataTable e */}

        <div className='grid grid-cols-2 gap-8'>
          <TwGridBox>
            <Form>
              <FormRow dlClass='grid-cols-[120px_1fr]' rowType='custom'>
                <FormField label='취소사유'>
                  <FormSelect />
                  <FormSelect />
                </FormField>
                <FormField label='메모'>
                  <FormTextarea rows={5} />
                </FormField>
              </FormRow>
            </Form>
          </TwGridBox>

          <TwGridBox>
            <Form>
              <FormRow
                dlClass='grid-cols-[100px_1fr_100px_1fr]'
                rowType='custom'
              >
                <FormField label='신청자'>
                  <FormText>정*석(TS-G팀)</FormText>
                </FormField>
                <FormField label='신청일시'>
                  <FormText>2025-11-01</FormText>
                </FormField>
              </FormRow>
            </Form>
            {/* ApiDataTable s */}
            <ApiDataTable
              apiData={tempDtData}
              columns={dtColumns2}
              emptyMessage={customEmptyMessageThin()}
              scrollHeight='148px'
              title='승인정보'
              isHideTotal
              scrollable
            />
            {/* ApiDataTable e */}
          </TwGridBox>
        </div>
      </TwDlgBodyInner>
    </Dialog>
  )
}
