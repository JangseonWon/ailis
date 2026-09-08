// 기초 - 임상검사코드 전체항목 (미사용포함, 부속코드제외)
// Source: LabTestCode JOIN LabPartCode, LabStatisticCode, LabMethodCode, LabOrderPrice
// Migrated: tst_scm.bts_item JOIN tst_scm.bts_stnd_charge
import clinicalTestCodeService from '@/core/services/statistics/clinicalTestCode.service'
import {
  ApiDataTable,
  Form,
  FormDate,
  FormField,
  FormInput,
  FormRow,
  FormSelect,
  PageContent,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
import useApi from '@hooks/shared/api/useApi'
import { useSearchForm } from '@hooks/shared/useSearchForm'
import { TwDivLine, TwPgContentInner } from '@utils/tw-list-guide'
import dayjs from 'dayjs'
import { ColumnProps } from 'primereact/column'
import React, { useState } from 'react'

function Page() {
  const pageTitle = '임상검사코드 전체항목'

  const [tableData, setTableData] = useState<any[]>([])
  const [loading, setLoading] = useState(false)

  const searchForm = useSearchForm(
    {
      tstCd: '',
      tstNm: '',
      partCd: '',
      tstStatCd: '',
      useYn: '',
      startDt: '',
      endDt: '',
    },
    handleSearch
  )

  const { callApi } = useApi({
    api: clinicalTestCodeService.getClinicalTestCodes,
    onSuccess: data => setTableData(data ?? []),
    onComplete: () => setLoading(false),
  })

  async function handleSearch() {
    setLoading(true)
    await callApi({
      tstCd: searchForm.values.tstCd || null,
      tstNm: searchForm.values.tstNm || null,
      partCd: searchForm.values.partCd || null,
      tstStatCd: searchForm.values.tstStatCd || null,
      useYn: searchForm.values.useYn || null,
      startDt: searchForm.values.startDt || null,
      endDt: searchForm.values.endDt || null,
    })
  }

  const dtColumns: ColumnProps[] = [
    { header: '검사코드', field: 'tstCd' },
    {
      header: '사용',
      field: 'useYn',
      body: (row: any) => <span>{row.useYn ? 'Y' : 'N'}</span>,
    },
    { header: '검사항목명', field: 'tstNm' },
    { header: '검체정보', field: 'spcmInfo' },
    { header: '검사파트', field: 'partNm' },
    { header: '검사방법', field: 'tstMethodNm' },
    { header: '통계그룹', field: 'tstStatNm' },
    { header: '통계그룹01', field: 'tstStatNm2' },
    { header: '검사일정', field: 'tstDayweek' },
    { header: 'TAT(일자)', field: 'tatDay' },
    { header: 'TAT(시간)', field: 'tatHour' },
    {
      header: '외주여부',
      field: 'outsourceYn',
      body: (row: any) => (
        <span>{row.outsourceYn === null ? '' : row.outsourceYn ? 'Y' : 'N'}</span>
      ),
    },
    { header: '적정채취량', field: 'takeQnty' },
    { header: '검사항목안내', field: 'tstGuide' },
    {
      header: '기준수가',
      field: 'stndPrice',
      bodyStyle: { textAlign: 'right' },
    },
    {
      header: '공급가액',
      field: 'supval',
      bodyStyle: { textAlign: 'right' },
    },
    {
      header: '부가세액',
      field: 'addtax',
      bodyStyle: { textAlign: 'right' },
    },
  ]

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent type='list'>
        <TwPgContentInner>
          <Form>
            <FormRow
              dlClass='grid grid-cols-[10%_40%_10%_40%]'
              rowType='custom'
            >
              <FormField label='검사코드'>
                <FormInput
                  name='tstCd'
                  value={searchForm.values.tstCd}
                  onChange={searchForm.handleChange}
                  placeholder='검사코드 입력'
                  enterAction={handleSearch}
                />
              </FormField>
              <FormField label='검사항목명'>
                <FormInput
                  name='tstNm'
                  value={searchForm.values.tstNm}
                  onChange={searchForm.handleChange}
                  placeholder='검사항목명 입력'
                  enterAction={handleSearch}
                />
              </FormField>
            </FormRow>
            <FormRow
              dlClass='grid grid-cols-[10%_40%_10%_40%]'
              rowType='custom'
            >
              <FormField label='사용기간'>
                <FormDate
                  name='startDt'
                  value={searchForm.values.startDt ? dayjs(searchForm.values.startDt).toDate() : null}
                  onChange={e =>
                    searchForm.formik.setFieldValue(
                      'startDt',
                      e.value ? dayjs(e.value).format('YYYY-MM-DD') : ''
                    )
                  }
                />
                ~
                <FormDate
                  name='endDt'
                  value={searchForm.values.endDt ? dayjs(searchForm.values.endDt).toDate() : null}
                  onChange={e =>
                    searchForm.formik.setFieldValue(
                      'endDt',
                      e.value ? dayjs(e.value).format('YYYY-MM-DD') : ''
                    )
                  }
                />
              </FormField>
              <FormField label='사용여부'>
                <FormSelect
                  name='useYn'
                  placeholder='전체'
                  value={searchForm.values.useYn}
                  options={[
                    { label: '사용', value: 'true' },
                    { label: '미사용', value: 'false' },
                  ]}
                  onChange={e =>
                    searchForm.formik.setFieldValue('useYn', e.value ?? '')
                  }
                  showClear
                />
              </FormField>
            </FormRow>
            <FormRow
              dlClass='grid grid-cols-[10%_40%_10%_40%]'
              rowType='custom'
            >
              <FormField label='검사파트'>
                <FormInput
                  name='partCd'
                  value={searchForm.values.partCd}
                  onChange={searchForm.handleChange}
                  placeholder='검사파트 입력'
                  enterAction={handleSearch}
                />
              </FormField>
              <FormField label='검사통계그룹'>
                <FormInput
                  name='tstStatCd'
                  value={searchForm.values.tstStatCd}
                  onChange={searchForm.handleChange}
                  placeholder='검사통계그룹 입력'
                  enterAction={handleSearch}
                />
              </FormField>
            </FormRow>
          </Form>
          <SearchFormBtns
            loading={loading}
            submitForm={handleSearch}
            initialize={searchForm.handleReset}
          />
        </TwPgContentInner>

        <TwDivLine />

        <TwPgContentInner>
          <ApiDataTable
            apiData={tableData}
            columns={dtColumns}
            title={pageTitle}
            topBtns={[{ key: 'excel' }]}
            isHideTotal
          />
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
