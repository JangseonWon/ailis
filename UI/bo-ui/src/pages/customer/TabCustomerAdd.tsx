// ID - CUST_ADD_INFO_REG
import { CustResponse } from '@/core/dto/customer/customer.dto'
import {
  CustAddInfoRow,
  HpLoginUserRow,
  useTabCustomerAdd,
} from '@/hooks/customer/useTabCustomerAdd'
import {
  ApiDataTable,
  Form,
  FormBtns,
  FormDlgSearch,
  FormField,
  FormInput,
  FormRadioGroups,
  FormRow,
  FormSelect,
  FormTextarea,
  PageFormBtns,
  PageSubTitle,
} from '@components/index'
import {
  customDefaultInput,
  customDefaultSelect,
  customFileUploadBtn,
  customFileUploadList,
} from '@components/shared/datatable/customTemplate'
import { DialogType } from '@enums/shared/common.enums'
import { tempDtData3 } from '@pages/temp/temp.constants'
import { TwDivLine, TwPgContentInner } from '@utils/tw-list-guide'
import { ColumnProps } from 'primereact/column'
import React, { useCallback, useEffect, useMemo, useState } from 'react'
import { useNavigate } from 'react-router-dom'

interface Props {
  customerData: CustResponse | null
}

function Page({ customerData }: Props) {
  const navigate = useNavigate()

  const {
    custAddInfoList,
    hpLoginUserList,
    isLoading,
    error,
    handleSave,
    handleCustAddInfoCellEditComplete,
    handleDeleteCustAddInfo,
    handleSaveHpLoginUser,
    handleHpLoginUserCellEditComplete,
    handleDeleteHpLoginUser,
    spnoteDivCdOptions,
  } = useTabCustomerAdd({ customerData })

  const [selectedCustAddInfos, setSelectedCustAddInfos] = useState<
    CustAddInfoRow[]
  >([])
  const [selectedHpLoginUsers, setSelectedHpLoginUsers] = useState<
    HpLoginUserRow[]
  >([])

  useEffect(() => {
    setSelectedCustAddInfos([])
  }, [custAddInfoList])

  useEffect(() => {
    setSelectedHpLoginUsers([])
  }, [hpLoginUserList])

  const onSelectCustAddInfos = useCallback((e: any) => {
    setSelectedCustAddInfos(e.value)
  }, [])

  const onSelectHpLoginUsers = useCallback((e: any) => {
    setSelectedHpLoginUsers(e.value)
  }, [])

  useEffect(() => {
    if (error) {
      alert(`Error: ${error}`)
    }
  }, [error])

  const custAddInfoDtData = useMemo(
    () => ({
      getData() {
        return custAddInfoList
      },
      getDtData() {
        return Promise.resolve(custAddInfoList)
      },
    }),
    [custAddInfoList]
  )

  const hpLoginUserDtData = useMemo(
    () => ({
      getData() {
        return hpLoginUserList
      },
      getDtData() {
        return Promise.resolve(hpLoginUserList)
      },
    }),
    [hpLoginUserList]
  )

  const tempDtData = useMemo(
    () => ({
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
        ]
      },
      getDtData() {
        return Promise.resolve(this.getData().slice(0, 20))
      },
    }),
    []
  )

  const dtColumns: ColumnProps[] = useMemo(
    () => [
      {
        selectionMode: 'multiple',
        style: { width: '36px' },
      },
      {
        header: '특이사항유형',
        field: 'spnoteDivCd',
        style: { width: '200px' },
        bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
        editorType: 'select',
        editorOptions: spnoteDivCdOptions.map(o => ({
          txt: o.label,
          val: o.value,
        })),
        body: (row: any) =>
          spnoteDivCdOptions.find(o => o.value === row.spnoteDivCd)?.label ??
          row.spnoteDivCd ??
          '',
      },
      {
        header: '특이사항',
        field: 'spnote',
        bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
        editorType: 'input',
      },
      {
        header: '등록자',
        field: 'creator',
        style: { width: '120px' },
      },
      {
        header: '등록일',
        field: 'createDtime',
        style: { width: '160px' },
      },
    ],
    [spnoteDivCdOptions]
  )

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
      header: '로그인ID',
      field: 'loginId',
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      editorType: 'input',
    },
    {
      header: 'PWD',
      field: 'loginPswd',
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      editorType: 'input',
    },
    {
      header: '로그인실패횟수',
      field: 'loginFailNum',
      style: { width: '140px' },
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
    },
    {
      header: '최종로그인일시',
      field: 'lastLoginDtime',
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
    },
    {
      header: '비밀번호변경일시',
      field: 'pswdChngDtime',
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
    },
    {
      header: '홈페이지고객구분',
      field: 'hpCustDiv',
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      editorType: 'input',
    },
    {
      header: '로그인명',
      field: 'loginNm',
      style: { width: '120px' },
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      editorType: 'input',
    },
    {
      header: '연락처',
      field: 'loginPersonContact',
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      editorType: 'input',
    },
    {
      header: '등록자',
      field: 'creator',
      style: { width: '120px' },
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
    },
    {
      header: '등록일',
      field: 'createDtime',
      style: { width: '160px' },
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
    },
  ]

  return (
    <div className='space-y-8'>
      <TwPgContentInner>
        {/* ApiDataTable s */}
        <ApiDataTable
          apiData={custAddInfoDtData}
          buttonType={'datatable'}
          columns={dtColumns}
          dataKey='_uiKey'
          loading={isLoading}
          onSelectionChange={onSelectCustAddInfos}
          onRowEditComplete={handleCustAddInfoCellEditComplete}
          scrollHeight='120px'
          selection={selectedCustAddInfos}
          selectionMode='checkbox'
          title='특이사항'
          topBtns={[
            {
              key: 'add',
              txt: '+ 추가',
            },
            {
              key: 'del',
              action: () => handleDeleteCustAddInfo(selectedCustAddInfos),
            },
            { key: 'save', action: handleSave },
          ]}
          isHideTotal
          scrollable
        />
        {/* ApiDataTable e */}
      </TwPgContentInner>

      <TwDivLine />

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
          apiData={hpLoginUserDtData}
          buttonType={'datatable'}
          columns={dtColumns4}
          dataKey='_uiKey'
          loading={isLoading}
          onSelectionChange={onSelectHpLoginUsers}
          onRowEditComplete={handleHpLoginUserCellEditComplete}
          scrollHeight='120px'
          selection={selectedHpLoginUsers}
          selectionMode='checkbox'
          title='홈페이지 로그인 사용자'
          topBtns={[
            {
              key: 'add',
              txt: '+ 추가',
            },
            {
              key: 'del',
              action: () => handleDeleteHpLoginUser(selectedHpLoginUsers),
            },
            { key: 'save', action: handleSaveHpLoginUser },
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
            action: () => navigate(`/Customer`),
          },
        ]}
      />
      {/* PageFormBtns e */}
    </div>
  )
}

export default Page
