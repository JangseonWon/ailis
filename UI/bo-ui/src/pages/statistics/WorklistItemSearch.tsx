// 검사 - 워크리스트 항목별 이전자료 검색
// Table: tst_scm.bbs_wrklist_itm JOIN tst_scm.bbs_wrklist
import worklistItemSearchService from '@/core/services/statistics/worklistItemSearch.service'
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
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { useSearchForm } from '@hooks/shared/useSearchForm'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import { TwDivLine, TwPgContentInner } from '@utils/tw-list-guide'
import dayjs from 'dayjs'
import { ColumnProps } from 'primereact/column'
import React, { useState } from 'react'

function Page() {
  const pageTitle = '워크리스트 항목별 이전자료 검색'
  const { openAlert } = useDialog(DialogType.CustomDlg)
  const { getSystemCodeName } = useSystemCode(['RQST', 'GD'])

  const formatDatetime = (value: string | null) => {
    if (!value) return ''
    const d = dayjs(value)
    const ampm = d.hour() < 12 ? '오전' : '오후'
    return d.format(`YYYY-MM-DD [${ampm}] hh:mm:ss`)
  }

  const [tableData, setTableData] = useState<any[]>([])
  const [loading, setLoading] = useState(false)

  const searchForm = useSearchForm(
    {
      startDt: dayjs().startOf('month').format('YYYY-MM-DD'),
      endDt: dayjs().format('YYYY-MM-DD'),
      wrklistCd: '',
      tstCd: '',
      spcmCd: '',
    },
    handleSearch
  )

  const { callApi } = useApi({
    api: worklistItemSearchService.getWorklistItems,
    onSuccess: data => setTableData(data ?? []),
    onComplete: () => setLoading(false),
  })

  async function handleExcelDownload() {
    const { startDt, endDt } = searchForm.values
    if (startDt && endDt && dayjs(endDt).isAfter(dayjs(startDt).add(1, 'month'))) {
      openAlert('알림', '조회 기간은 최대 1개월까지 설정할 수 있습니다.')
      return
    }
    const response = await worklistItemSearchService.getWorklistItemsExcel({
      startDt: startDt || null,
      endDt: endDt || null,
      wrklistCd: searchForm.values.wrklistCd || null,
      tstCd: searchForm.values.tstCd || null,
      spcmCd: searchForm.values.spcmCd || null,
    })
    const url = URL.createObjectURL(response.data)
    const a = document.createElement('a')
    a.href = url
    a.download = `워크리스트항목별조회_${dayjs().format('YYYYMMDDHHmm')}.xlsx`
    document.body.appendChild(a)
    a.click()
    a.remove()
    URL.revokeObjectURL(url)
  }

  async function handleSearch() {
    const { startDt, endDt } = searchForm.values
    if (startDt && endDt && dayjs(endDt).isAfter(dayjs(startDt).add(1, 'month'))) {
      openAlert('알림', '조회 기간은 최대 1개월까지 설정할 수 있습니다.')
      return
    }
    setLoading(true)
    await callApi({
      startDt: searchForm.values.startDt || null,
      endDt: searchForm.values.endDt || null,
      wrklistCd: searchForm.values.wrklistCd || null,
      tstCd: searchForm.values.tstCd || null,
      spcmCd: searchForm.values.spcmCd || null,
    })
  }

  const dtColumns: ColumnProps[] = [
    { header: '등록일자', field: 'reqDt' },
    { header: '등록번호', field: 'tstReqNo' },
    { header: '거래처코드', field: 'custCd' },
    { header: '거래처명', field: 'custNm' },
    { header: '수진자명', field: 'patNm' },
    { header: '나이', field: 'patAge' },
    {
      header: '성별',
      field: 'patGender',
      body: (row: any) => <span>{getSystemCodeName('GD', row.patGender)}</span>,
    },
    { header: '생년월일', field: 'patBday' },
    { header: '차트번호', field: 'chartNo' },
    {
      header: '상태',
      field: 'statNm',
      body: (row: any) => <span>{getSystemCodeName('RQST', row.statNm)}</span>,
    },
    { header: '검사코드', field: 'tstCd' },
    { header: '검사항목명', field: 'tstNm' },
    { header: '진료과명', field: 'deptNm' },
    { header: '관리그룹', field: 'mngGroup' },
    { header: '기타메모', field: 'memo' },
    { header: '참고사항', field: 'remark' },
    {
      header: '오더등록일시',
      field: 'orderRegDtime',
      body: (row: any) => <span>{formatDatetime(row.orderRegDtime)}</span>,
    },
    {
      header: '림스전송일시',
      field: 'limsApplyDtime',
      body: (row: any) => <span>{formatDatetime(row.limsApplyDtime)}</span>,
    },
    { header: '부속거래처명', field: 'subCustNm' },
    { header: '타기관등록번호', field: 'otherInstRegNo' },
    { header: '결과보고예정일', field: 'expectedDt' },
    {
      header: '동의서',
      field: 'agreeYn',
      body: (row: any) => <span>{row.agreeYn ? 'Y' : 'N'}</span>,
    },
    {
      header: '의뢰서',
      field: 'reqDocYn',
      body: (row: any) => <span>{row.reqDocYn ? 'Y' : 'N'}</span>,
    },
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
              <FormField label='기간'>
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
              <FormField label='워크리스트코드'>
                <FormInput
                  name='wrklistCd'
                  value={searchForm.values.wrklistCd}
                  onChange={searchForm.handleChange}
                  placeholder='워크리스트코드 입력'
                  enterAction={handleSearch}
                />
              </FormField>
            </FormRow>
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
              <FormField label='검체코드'>
                <FormInput
                  name='spcmCd'
                  value={searchForm.values.spcmCd}
                  onChange={searchForm.handleChange}
                  placeholder='검체코드 입력'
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
            topBtns={[{ key: 'excel', action: handleExcelDownload }]}
            isHideTotal
          />
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
