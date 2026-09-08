// 통계 - 수진자별 TAT분석표 (검사의뢰일시 기준, TAT이상)
// Source: LabRegInfo JOIN LabRegOrder, LabRegTest, LabTestCode
// Migrated: tst_scm.rbs_patient JOIN tst_scm.rbs_tst_item JOIN tst_scm.bts_item
import patientTatAnalysisService from '@/core/services/statistics/patientTatAnalysis.service'
import {
  ApiDataTable,
  Form,
  FormDate,
  FormField,
  FormInput,
  FormRow,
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
  const pageTitle = '수진자별 TAT분석표'

  const [tableData, setTableData] = useState<any[]>([])
  const [loading, setLoading] = useState(false)

  const searchForm = useSearchForm(
    {
      startDt: dayjs().startOf('month').format('YYYY-MM-DD'),
      endDt: dayjs().format('YYYY-MM-DD'),
      tstCd: '',
    },
    handleSearch
  )

  const { callApi } = useApi({
    api: patientTatAnalysisService.getPatientTatAnalysis,
    onSuccess: data => setTableData(data ?? []),
    onComplete: () => setLoading(false),
  })

  async function handleSearch() {
    setLoading(true)
    await callApi({
      startDt: searchForm.values.startDt,
      endDt: searchForm.values.endDt,
      tstCd: searchForm.values.tstCd || null,
    })
  }

  const dtColumns: ColumnProps[] = [
    { header: '검사종료일시', field: 'tstEndDtime' },
    { header: '결과보고예정일', field: 'expectedDt' },
    { header: 'TAT일자', field: 'tatDay' },
    { header: 'TAT시간', field: 'tatHour' },
    { header: '초과일자', field: 'exceedDay' },
    { header: '초과시간', field: 'exceedHour' },
    { header: '기타메모', field: 'memo' },
    { header: '지놈예정일', field: 'limsExpectedDt' },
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
              <FormField label='의뢰기간'>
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
              <FormField label='검사코드'>
                <FormInput
                  name='tstCd'
                  value={searchForm.values.tstCd}
                  onChange={searchForm.handleChange}
                  placeholder='검사코드 입력'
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
