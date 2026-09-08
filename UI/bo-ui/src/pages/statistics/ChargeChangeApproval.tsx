// 경영 - 수가변경 승인처리 (시검취소, 미완료승인대기제외)
// Source: ProgCompOrderChange WHERE IsApprovalEnd=1
// Migrated: tst_scm.rbs_tst_item (charge_change_cd)
import chargeChangeApprovalService from '@/core/services/statistics/chargeChangeApproval.service'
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

// OrderChangeKind 코드 → 사유명 매핑 (SQL CASE WHEN 기반)
const CHANGE_KIND_LABELS: Record<string, string> = {
  '01': '시험검사',
  '02': '선결재차감/연구검사',
  '03': '확진/가족검사',
  '04': '기타',
  '05': '취소',
  A01: '검체량부족(Q.N.S)',
  A02: '검사불능(부적합검체)',
  A03: '의뢰취소요구(고객)-미검사',
  A05: '검사 실험 오류-미검사',
  A06: '검체분실',
  A07: '검체미도착',
  A10: '검사방법변경으로 인한 취소-미검사',
  A11: '의뢰입력오류-미검사',
  A13: '바코드오류-미검사',
  A16: '랩스전산 삭제',
  B03: '의뢰취소요구(고객)-검사',
  B04: '검사 결과입력 오류-검사',
  B05: '검사 실험 오류-검사',
  B10: '검사방법변경으로 인한 취소-검사',
  B11: '의뢰입력오류-검사',
  B16: '마감후취소-검사',
}

const CHANGE_KIND_OPTIONS = Object.entries(CHANGE_KIND_LABELS).map(
  ([value, label]) => ({ label, value })
)

function Page() {
  const pageTitle = '수가변경 승인처리'

  const [tableData, setTableData] = useState<any[]>([])
  const [loading, setLoading] = useState(false)

  const searchForm = useSearchForm(
    {
      startDt: dayjs().startOf('month').format('YYYY-MM-DD'),
      endDt: dayjs().format('YYYY-MM-DD'),
      tstCd: '',
      custCd: '',
      changeKindCd: '',
    },
    handleSearch
  )

  const { callApi } = useApi({
    api: chargeChangeApprovalService.getChargeChangeApprovals,
    onSuccess: data => setTableData(data ?? []),
    onComplete: () => setLoading(false),
  })

  async function handleSearch() {
    setLoading(true)
    await callApi({
      startDt: searchForm.values.startDt || null,
      endDt: searchForm.values.endDt || null,
      tstCd: searchForm.values.tstCd || null,
      custCd: searchForm.values.custCd || null,
      changeKindCd: searchForm.values.changeKindCd || null,
    })
  }

  const dtColumns: ColumnProps[] = [
    { header: '등록일자', field: 'tstReqDt' },
    { header: '등록번호', field: 'tstReqNo' },
    { header: '의뢰코드', field: 'tstCd' },
    { header: '변경사유', field: 'changeKindNm' },
    { header: '메모', field: 'memo' },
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
            <FormRow
              dlClass='grid grid-cols-[10%_40%_10%_40%]'
              rowType='custom'
            >
              <FormField label='거래처코드'>
                <FormInput
                  name='custCd'
                  value={searchForm.values.custCd}
                  onChange={searchForm.handleChange}
                  placeholder='거래처코드 입력'
                  enterAction={handleSearch}
                />
              </FormField>
              <FormField label='변경사유'>
                <FormSelect
                  name='changeKindCd'
                  placeholder='전체'
                  value={searchForm.values.changeKindCd}
                  options={CHANGE_KIND_OPTIONS}
                  onChange={e =>
                    searchForm.formik.setFieldValue(
                      'changeKindCd',
                      e.value ?? ''
                    )
                  }
                  showClear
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
