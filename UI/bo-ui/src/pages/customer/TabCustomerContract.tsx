import { CustResponse } from '@/core/dto/customer/customer.dto'
import { useTabCustomerContract } from '@/hooks/customer/useTabCustomerContract'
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
import {
  customDefaultInput,
  customFileUploadBtn,
  customFileUploadList,
} from '@components/shared/datatable/customTemplate'
import { DialogType } from '@enums/shared/common.enums'
import { TwDivLine, TwPgContentInner } from '@utils/tw-list-guide'
import dayjs from 'dayjs'
import { ColumnProps } from 'primereact/column'
import React, { useEffect, useMemo } from 'react'

interface Props {
  customerData: CustResponse | null
}

function Page({ customerData }: Props) {
  const {
    formik,
    contractList,
    selectedContract,
    isLoading,
    error,
    handleSave,
    handleCancel,
    handleNewContract,
    handleSelectContract,
    handleSelectCntrPic,
    resolveUserNm,
    cntrTypeOptions,
    caftOptions,
    isReady, // ⬅️ 추가
  } = useTabCustomerContract({ customerData })

  useEffect(() => {
    if (error) {
      alert(`Error: ${error}`)
    }
  }, [error])

  const tempDtData2 = useMemo(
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
        return Promise.resolve(this.getData().slice(0, 20))
      },
    }),
    []
  )

  const dtColumns: ColumnProps[] = useMemo(
    () => [
      {
        header: '계약번호',
        field: 'cntrNo',
        style: { width: '120px' },
      },
      {
        header: '계약시작일',
        field: 'cntrStartDt',
        style: { width: '160px' },
      },
      {
        header: '계약종료일',
        field: 'cntrEndDt',
        style: { width: '160px' },
      },
      {
        header: '계약일자',
        field: 'cntrDt',
        style: { width: '160px' },
      },
      {
        header: '계약명',
        field: 'cntrNm',
      },
      {
        header: '계약담당자',
        field: 'cntrPicNm',
        style: { width: '100px' },
      },
      {
        header: '등록자',
        field: 'creator',
        style: { width: '100px' },
      },
      {
        header: '등록일',
        field: 'createDtime',
        style: { width: '160px' },
      },
      {
        header: '수정자',
        field: 'updater',
        style: { width: '100px' },
      },
      {
        header: '수정일',
        field: 'updateDtime',
        style: { width: '160px' },
      },
    ],
    []
  )

  const dtColumns2: ColumnProps[] = useMemo(
    () => [
      {
        selectionMode: 'multiple',
        style: { width: '36px' },
      },
      {
        header: '계약유형',
        field: 'columns01',
        style: { width: '300px' },
        bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
        editorType: 'select',
        editorOptions: caftOptions,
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
    ],
    [caftOptions]
  )

  return (
    <div className='space-y-8'>
      <TwPgContentInner>
        {/* ApiDataTable s */}
        <ApiDataTable
          apiData={contractList}
          columns={dtColumns}
          dataKey='custCntrId'
          scrollHeight='160px'
          selectionMode='single'
          selection={selectedContract}
          onSelectionChange={e => {
            const id = e?.value?.custCntrId
            if (id != null) {
              handleSelectContract(id)
            }
          }}
          title='계약목록'
          topBtns={[
            { key: 'add', action: handleNewContract },
            { key: 'del', action: () => console.log('Delete contract') }, // Placeholder
          ]}
          isHideTotal
          scrollable
          loading={isLoading}
        />
        {/* ApiDataTable e */}
      </TwPgContentInner>

      <TwDivLine />

      <TwPgContentInner>
        <div className='flex items-end justify-between'>
          <PageSubTitle>계약상세</PageSubTitle>
          <FormBtns btnsList={[{ key: 'save', action: handleSave }]} />
        </div>

        <Form>
          <FormRow rowType='half'>
            <FormField label='계약번호'>
              <FormInput
                name='cntrNo'
                value={formik.values.cntrNo}
                onChange={formik.handleChange}
              />
            </FormField>

            <FormField label='계약유형'>
              <FormSelect
                name='cntrType'
                options={cntrTypeOptions}
                value={formik.values.cntrType}
                optionLabel='label'
                optionValue='value'
                onChange={formik.handleChange}
                disabled={!isReady}
              />
            </FormField>
          </FormRow>

          <FormRow
            dlClass='grid grid-cols-[10%_15%_10%_15%_10%_40%]'
            rowType='custom'
          >
            <FormField label='계약일자'>
              <FormDate
                name='cntrDt'
                value={
                  formik.values.cntrDt
                    ? dayjs(formik.values.cntrDt).toDate()
                    : null
                }
                onChange={e =>
                  formik.setFieldValue(
                    'cntrDt',
                    e.value ? dayjs(e.value).format('YYYY-MM-DD') : null
                  )
                }
              />
            </FormField>

            <FormField label='재계약월'>
              <FormInput
                name='recntrMonth'
                value={formik.values.recntrMonth}
                onChange={formik.handleChange}
              />
            </FormField>

            <FormField label='계약기간'>
              <FormDate
                name='cntrStartDt'
                value={
                  formik.values.cntrStartDt
                    ? dayjs(formik.values.cntrStartDt).toDate()
                    : null
                }
                onChange={e =>
                  formik.setFieldValue(
                    'cntrStartDt',
                    e.value ? dayjs(e.value).format('YYYY-MM-DD') : null
                  )
                }
              />
              ~
              <FormDate
                name='cntrEndDt'
                value={
                  formik.values.cntrEndDt
                    ? dayjs(formik.values.cntrEndDt).toDate()
                    : null
                }
                onChange={e =>
                  formik.setFieldValue(
                    'cntrEndDt',
                    e.value ? dayjs(e.value).format('YYYY-MM-DD') : null
                  )
                }
              />
            </FormField>
          </FormRow>

          <FormRow rowType='half'>
            <FormField label='계약명'>
              <FormInput
                name='cntrNm'
                value={formik.values.cntrNm}
                onChange={formik.handleChange}
              />
            </FormField>

            <FormField label='계약담당자'>
              <FormDlgSearch
                name='cntrPicId'
                dialogType={DialogType.UserSearchDlg}
                value={formik.values.cntrPicId}
                onSelect={handleSelectCntrPic}
                onChange={formik.handleChange}
                valueField='userId'
                displayValue={resolveUserNm}
              />
            </FormField>
          </FormRow>

          <FormRow>
            <FormField label='계약내용'>
              <FormTextarea
                name='cntrCont'
                rows={10}
                value={formik.values.cntrCont}
                onChange={formik.handleChange}
              />
            </FormField>
          </FormRow>
        </Form>

        {/* 첨부파일 테이블 */}
        <ApiDataTable
          apiData={tempDtData2}
          columns={dtColumns2}
          selectionMode='checkbox'
          title='첨부파일'
          topBtns={[
            {
              key: 'add',
              txt: '+ 추가',
              action: () => console.log('Add attachment'),
            },
            { key: 'del', action: () => console.log('Delete attachment') },
          ]}
          isHideTotal
        />
      </TwPgContentInner>

      <PageFormBtns
        btnsList={[
          {
            key: 'cancel',
            txt: '목록',
            action: handleCancel,
          },
        ]}
      />
    </div>
  )
}

export default Page
