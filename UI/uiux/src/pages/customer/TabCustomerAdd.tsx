// ID - CUST_ADD_INFO_REG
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
  FormDlgSearch,
  FormField,
  FormRadioGroups,
  FormRow,
  FormSelect,
  PageFormBtns,
  PageSubTitle,
} from '@components/index'
import { DialogType } from '@enums/common.enums'
import { tempDtData3 } from '@pages/temp/temp.constants'
import { TwPgContentInner } from '@utils/tw-list-guide'
import { ColumnProps } from 'primereact/column'
import React from 'react'
import { useNavigate } from 'react-router-dom'

function Page() {
  const navigate = useNavigate()

  const tempDtData = {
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
          columns01: '사업자등록증',
          columns02: ['2025_고객사 사업자등록증.jpg'],
          columns03: '',
          columns04: '2.108K',
          columns05: '김모모',
          columns06: '2025-01-01',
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
      header: '특이사항유형',
      field: 'columns01',
      style: { width: '300px' },
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultSelect,
    },
    {
      header: '특이사항',
      field: 'columns02',
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultInput,
    },
    {
      header: '등록자',
      field: 'columns03',
      style: { width: '160px' },
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultInput,
    },
    {
      header: '등록일',
      field: 'columns04',
      style: { width: '160px' },
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultInput,
    },
  ]

  const dtColumns2: ColumnProps[] = [
    {
      selectionMode: 'multiple',
      style: { width: '36px' },
    },
    {
      header: '첨부파일 유형',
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
      header: '등록자',
      field: 'columns05',
      style: { width: '180px' },
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultInput,
    },
    {
      header: '등록일',
      field: 'columns06',
      style: { width: '180px' },
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultInput,
    },
  ]

  const dtColumns3: ColumnProps[] = [
    {
      selectionMode: 'multiple',
      style: { width: '36px' },
    },
    {
      header: '검사코드',
      field: 'columns01',
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: (rowData: any) =>
        rowData.columns01 === '' ? (
          <div className='flex items-center gap-[8px]'>
            <FormDlgSearch dialogType={DialogType.TestSearchDlg} readOnly />
          </div>
        ) : (
          rowData.columns01
        ),
    },
    {
      header: '검사명',
      field: 'columns02',
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultInput,
    },
    {
      header: '등록자',
      field: 'columns03',
      style: { width: '160px' },
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultInput,
    },
    {
      header: '등록일',
      field: 'columns04',
      style: { width: '160px' },
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultInput,
    },
  ]

  const dtColumns4: ColumnProps[] = [
    {
      selectionMode: 'multiple',
      style: { width: '36px' },
    },
    {
      header: '아이디',
      field: 'columns01',
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultInput,
    },
    {
      header: 'PWD',
      field: 'columns02',
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultInput,
    },
    {
      header: '접속오류횟수',
      field: 'columns03',
      style: { width: '100px' },
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultInput,
    },
    {
      header: '최종접속일시',
      field: 'columns04',
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultInput,
    },
    {
      header: '비밀번호변경일시',
      field: 'columns05',
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultInput,
    },
    {
      header: '사용자구분',
      field: 'columns06',
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultInput,
    },
    {
      header: '사용여부',
      field: 'columns07',
      style: { width: '120px' },
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultSelect,
    },
    {
      header: '사용자이름',
      field: 'columns08',
      style: { width: '120px' },
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultInput,
    },
    {
      header: '휴대폰번호',
      field: 'columns09',
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultInput,
    },
    {
      header: '등록자',
      field: 'columns10',
      style: { width: '120px' },
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultInput,
    },
    {
      header: '등록일',
      field: 'columns11',
      style: { width: '160px' },
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultInput,
    },
  ]

  return (
    <div className='space-y-8'>
      <TwPgContentInner>
        {/* ApiDataTable s */}
        <ApiDataTable
          apiData={tempDtData3}
          columns={dtColumns}
          scrollHeight='120px'
          selectionMode='checkbox'
          title='특이사항'
          topBtns={[
            { key: 'add', txt: '+ 추가' },
            { key: 'del' },
            { key: 'save' },
          ]}
          isHideTotal
          scrollable
        />
        {/* ApiDataTable e */}
      </TwPgContentInner>

      <TwPgContentInner>
        {/* ApiDataTable s */}
        <ApiDataTable
          apiData={tempDtData}
          columns={dtColumns2}
          selectionMode='checkbox'
          title='첨부문서'
          topBtns={[
            { key: 'add', txt: '+ 추가' },
            { key: 'del' },
            { key: 'save' },
          ]}
          isHideTotal
        />
        {/* ApiDataTable e */}
      </TwPgContentInner>

      <TwPgContentInner>
        <div className='flex items-end justify-between'>
          <div className='flex items-center gap-x-[30px]'>
            <PageSubTitle>의뢰가능 검사코드</PageSubTitle>
            <FormRadioGroups
              inputData={[
                { val: '1', txt: '제한없음' },
                { val: '2', txt: '제한있음' },
              ]}
              name='radio01'
            />
          </div>
          <FormBtns
            btnsList={[
              { key: 'add', txt: '+ 추가' },
              { key: 'del' },
              { key: 'save' },
            ]}
          />
        </div>
        {/* ApiDataTable s */}
        <ApiDataTable
          apiData={tempDtData3}
          columns={dtColumns3}
          scrollHeight='120px'
          selectionMode='checkbox'
          isHideTotal
          scrollable
        />
        {/* ApiDataTable e */}
      </TwPgContentInner>

      <TwPgContentInner>
        <div className='flex items-end justify-between'>
          <PageSubTitle>연동정보</PageSubTitle>
          <FormBtns btnsList={[{ key: 'save' }]} />
        </div>
        <Form>
          <FormRow rowType='half'>
            <FormField label='의뢰방식'>
              <FormRadioGroups
                inputData={[
                  { val: '1', txt: '수기 접수' },
                  { val: '2', txt: '연동 접수' },
                ]}
                name='radio02'
              />
            </FormField>
            <FormField label='연동 유형'>
              <FormSelect />
            </FormField>
          </FormRow>
        </Form>
      </TwPgContentInner>

      <TwPgContentInner>
        {/* ApiDataTable s */}
        <ApiDataTable
          apiData={tempDtData3}
          columns={dtColumns4}
          scrollHeight='120px'
          selectionMode='checkbox'
          title='홈페이지 로그인 사용자'
          topBtns={[{ key: 'add', txt: '+ 추가' }, { key: 'save' }]}
          isHideTotal
          scrollable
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
