// ID - CUST_SALES_INFO_REG
import {
  customDefaultDate,
  customDefaultInput,
  customDefaultSelect,
} from '@components/datatable/customTemplate'
import { ApiDataTable, PageFormBtns } from '@components/index'
import { tempDtData3 } from '@pages/temp/temp.constants'
import { TwPgContentInner } from '@utils/tw-list-guide'
import { ColumnProps } from 'primereact/column'
import React from 'react'
import { useNavigate } from 'react-router-dom'


function Page() {
  const navigate = useNavigate()

  const dtColumns: ColumnProps[] = [
    {
      selectionMode: 'multiple',
      style: { width: '36px' },
    },
    {
      header: '영업팀',
      field: 'columns01',
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultSelect,
    },
    {
      header: '담당자명',
      field: 'columns02',
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultInput,
    },
    {
      header: '비고',
      field: 'columns03',
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultInput,
    },
    {
      header: '등록자',
      field: 'columns04',
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultInput,
    },
    {
      header: '등록일',
      field: 'columns05',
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
      header: '담당자명',
      field: 'columns01',
      style: { width: '120px' },
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultInput,
    },
    {
      header: '직위/직책',
      field: 'columns02',
      style: { width: '160px' },
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultInput,
    },
    {
      header: '전화번호',
      field: 'columns03',
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultInput,
    },
    {
      header: '휴대폰번호',
      field: 'columns04',
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultInput,
    },
    {
      header: '이메일',
      field: 'columns05',
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultInput,
    },
    {
      header: '비고',
      field: 'columns06',
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultInput,
    },
    {
      header: '등록자',
      field: 'columns07',
      style: { width: '120px' },
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultInput,
    },
    {
      header: '등록일',
      field: 'columns08',
      style: { width: '160px' },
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
      header: '방문일',
      field: 'columns01',
      style: { width: '160px' },
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultDate,
    },
    {
      header: '방문목적',
      field: 'columns02',
      style: { width: '300px' },
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultInput,
    },
    {
      header: '방문대상자',
      field: 'columns03',
      style: { width: '120px' },
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultInput,
    },
    {
      header: '방문대상자 연락처',
      field: 'columns04',
      style: { width: '160px' },
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultInput,
    },
    {
      header: '협의사항',
      field: 'columns05',
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultInput,
    },
    {
      header: '등록자',
      field: 'columns06',
      style: { width: '120px' },
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultInput,
    },
    {
      header: '등록일',
      field: 'columns07',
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
          scrollHeight='160px'
          selectionMode='checkbox'
          title='영업담당자'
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
          apiData={tempDtData3}
          columns={dtColumns2}
          scrollHeight='120px'
          selectionMode='checkbox'
          title='연락처'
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
          apiData={tempDtData3}
          columns={dtColumns3}
          scrollHeight='120px'
          selectionMode='checkbox'
          title='영업활동'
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
