// ID - CUST_CONTRACT_INFO_REG
import {
  customDefaultInput,
  customDefaultSelect,
  customFileUploadBtn,
  customFileUploadList,
} from '@components/datatable/customTemplate'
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
import { DialogType } from '@enums/common.enums'
import { tempDtData } from '@pages/temp/temp.constants'
import { TwDivLine, TwPgContentInner } from '@utils/tw-list-guide'
import { ColumnProps } from 'primereact/column'
import React from 'react'
import { useNavigate } from 'react-router-dom'

function Page() {
  const navigate = useNavigate()

  const tempDtData2 = {
    getData() {
      return [
        {
          id: '1000',
          columns01: '',
          columns02: '',
          columns03: '',
          columns04: '',
          columns05: '',
          columns06: '',
        },
        {
          id: '1001',
          columns01: '계약서',
          columns02: ['2025_고객사 계약서.doc'],
          columns03: '',
          columns04: '2.108K',
          columns05: '2025-01-01',
          columns06: '김모모',
        },
      ]
    },
    getDtData() {
      // eslint-disable-next-line react/no-this-in-sfc
      return Promise.resolve(this.getData().slice(0, 20))
    },
  }

  const dtColumns: ColumnProps[] = [
    {
      selectionMode: 'multiple',
      style: { width: '36px' },
    },
    {
      header: '계약번호',
      field: 'columns01',
      style: { width: '120px' },
    },
    {
      header: '계약시작일',
      field: 'columns02',
      style: { width: '160px' },
    },
    {
      header: '계약종료일',
      field: 'columns03',
      style: { width: '160px' },
    },
    {
      header: '계약일자',
      field: 'columns04',
      style: { width: '160px' },
    },
    {
      header: '계약명',
      field: 'columns05',
    },
    {
      header: '계약담당자',
      field: 'columns06',
      style: { width: '100px' },
    },
    {
      header: '등록자',
      field: 'columns07',
      style: { width: '100px' },
    },
    {
      header: '등록일',
      field: 'columns08',
      style: { width: '160px' },
    },
    {
      header: '수정자',
      field: 'columns09',
      style: { width: '100px' },
    },
    {
      header: '수정일',
      field: 'columns10',
      style: { width: '160px' },
    },
  ]

  const dtColumns2: ColumnProps[] = [
    {
      selectionMode: 'multiple',
      style: { width: '36px' },
    },
    {
      header: '계약유형',
      field: 'columns01',
      style: { width: '300px' },
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultSelect,
    },
    {
      header: '첨부파일명',
      field: 'columns02',
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customFileUploadList,
    },
    {
      header: '파일첨부',
      field: 'columns03',
      style: { width: '110px' },
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customFileUploadBtn,
    },
    {
      header: '사이즈',
      field: 'columns04',
      style: { width: '180px' },
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultInput,
    },
    {
      header: '등록일',
      field: 'columns05',
      style: { width: '180px' },
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultInput,
    },
    {
      header: '등록자',
      field: 'columns06',
      style: { width: '180px' },
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultInput,
    },
  ]

  return (
    <div className='space-y-8'>
      <TwPgContentInner>
        {/* ApiDataTable s */}
        <ApiDataTable
          apiData={tempDtData}
          columns={dtColumns}
          scrollHeight='160px'
          selectionMode='checkbox'
          title='계약목록'
          topBtns={[{ key: 'add' }, { key: 'del' }]}
          isHideTotal
          scrollable
        />
        {/* ApiDataTable e */}
      </TwPgContentInner>
      <TwDivLine />
      <TwPgContentInner>
        <div className='flex items-end justify-between'>
          <PageSubTitle>계약상세</PageSubTitle>
          <FormBtns btnsList={[{ key: 'save' }]} />
        </div>
        <Form>
          <FormRow rowType='half'>
            <FormField label='계약번호'>
              <FormInput />
            </FormField>
            <FormField label='계약유형'>
              <FormSelect />
            </FormField>
          </FormRow>
          <FormRow
            dlClass='grid grid-cols-[10%_15%_10%_15%_10%_40%]'
            rowType='custom'
          >
            <FormField label='계약일자'>
              <FormDate />
            </FormField>
            <FormField label='재계약월'>
              <FormSelect />
            </FormField>
            <FormField label='계약기간'>
              <FormDate />
              ~
              <FormDate />
            </FormField>
          </FormRow>
          <FormRow rowType='half'>
            <FormField label='계약명'>
              <FormInput />
            </FormField>
            <FormField label='계약담당자'>
              <FormDlgSearch dialogType={DialogType.UserSearchDlg} disabled />
            </FormField>
          </FormRow>
          <FormRow>
            <FormField label='계약내용'>
              <FormTextarea rows={10} />
            </FormField>
          </FormRow>
        </Form>

        {/* ApiDataTable s */}
        <ApiDataTable
          apiData={tempDtData2}
          columns={dtColumns2}
          selectionMode='checkbox'
          title='첨부파일'
          topBtns={[{ key: 'add', txt: '+ 추가' }, { key: 'del' }]}
          isHideTotal
        />
        {/* ApiDataTable e */}
      </TwPgContentInner>

      {/* PageFormBtns s */}
      <PageFormBtns
        btnsList={[
          {
            key: 'cancel',
            txt: '목록',
            action: () => navigate(`/customer/Customer`),
          },
        ]}
      />
      {/* PageFormBtns e */}
    </div>
  )
}

export default Page
