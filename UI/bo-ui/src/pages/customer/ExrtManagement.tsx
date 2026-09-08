import type { ExrtRow } from '@/core/dto/customer/exrt.dto'
import exrtService from '@/core/services/customer/exrt.service'
import {
  ApiDataTable,
  Form,
  FormDate,
  FormField,
  FormRow,
  FormSelect,
  PageContent,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { useExrtManagement } from '@hooks/customer/useExrtManagement'
import { usePageHistoryStore } from '@store/usePageHistoryStore'
import { TwDivLine, TwPgContentInner } from '@utils/tw-list-guide'
import dayjs from 'dayjs'
import { ColumnEditorOptions, ColumnProps } from 'primereact/column'
import React, { useEffect, useMemo } from 'react'
import { useLocation } from 'react-router-dom'

function Page() {
  const pageTitle = '환율조회'
  const { pathname } = useLocation()
  const { pageHistoryUpdate } = usePageHistoryStore()

  const {
    currencyOptions,
    searchParams,
    setSearchParams,
    handleSearch,
    handleReset,
    handleSave,
  } = useExrtManagement()

  useEffect(() => {
    pageHistoryUpdate({ pageTitle, pathname })
  }, [pathname, pageHistoryUpdate, pageTitle])

  // DataTable 컬럼 정의 (방안 A - 행별 차등 편집)
  const dtColumns: ColumnProps[] = useMemo(
    () => [
      {
        header: '기준일자',
        field: 'stndDt',
        style: { width: '150px' },
        editor: (options: ColumnEditorOptions) => {
          const isNewRow = options.rowData?.isCreatedRow === true

          if (!isNewRow) {
            return <span className='text-gray-700'>{options.value}</span>
          }

          return (
            <FormDate
              onChange={e => {
                options.editorCallback?.(
                  e.value ? dayjs(e.value).format('YYYY-MM-DD') : ''
                )
              }}
              value={options.value ? dayjs(options.value).toDate() : null}
            />
          )
        },
        body: (row: ExrtRow) =>
          row.stndDt ? dayjs(row.stndDt).format('YYYY-MM-DD') : '',
      },
      {
        header: '통화코드',
        field: 'crcyCd',
        style: { width: '120px' },
        editor: (options: ColumnEditorOptions) => {
          const isNewRow = options.rowData?.isCreatedRow === true

          if (!isNewRow) {
            const label = currencyOptions.find(
              o => o.value === options.value
            )?.label
            return <span className='text-gray-700'>{label || options.value}</span>
          }

          return (
            <FormSelect
              onChange={e => options.editorCallback?.(e.value)}
              optionLabel='label'
              optionValue='value'
              options={currencyOptions}
              value={options.value}
            />
          )
        },
        body: (row: ExrtRow) =>
          currencyOptions.find(o => o.value === row.crcyCd)?.label ??
          row.crcyCd,
      },
      {
        header: '기준환율',
        field: 'stndExrt',
        editorType: 'input',
        bodyStyle: { textAlign: 'right' },
        style: { width: '150px' },
        body: (row: ExrtRow) =>
          row.stndExrt ? Number(row.stndExrt).toLocaleString() : '',
      },
      {
        header: '등록자',
        field: 'creator',
        style: { width: '100px' },
      },
      {
        header: '등록일시',
        field: 'createDtime',
        style: { width: '160px' },
        body: (row: ExrtRow) =>
          row.createDtime
            ? dayjs(row.createDtime).format('YYYY-MM-DD HH:mm')
            : '',
      },
      {
        header: '수정자',
        field: 'updater',
        style: { width: '100px' },
      },
      {
        header: '수정일시',
        field: 'updateDtime',
        style: { width: '160px' },
        body: (row: ExrtRow) =>
          row.updateDtime
            ? dayjs(row.updateDtime).format('YYYY-MM-DD HH:mm')
            : '',
      },
    ],
    [currencyOptions]
  )

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent type='list'>
        <TwPgContentInner>
          {/* SearchForm s */}
          <Form>
            <FormRow rowType='flex'>
              <FormField label='기준일자'>
                <FormDate
                  onChange={e =>
                    setSearchParams(prev => ({
                      ...prev,
                      stndDtFrom: e.value
                        ? dayjs(e.value).format('YYYY-MM-DD')
                        : '',
                    }))
                  }
                  value={
                    searchParams.stndDtFrom
                      ? dayjs(searchParams.stndDtFrom).toDate()
                      : null
                  }
                />
                ~
                <FormDate
                  onChange={e =>
                    setSearchParams(prev => ({
                      ...prev,
                      stndDtTo: e.value
                        ? dayjs(e.value).format('YYYY-MM-DD')
                        : '',
                    }))
                  }
                  value={
                    searchParams.stndDtTo
                      ? dayjs(searchParams.stndDtTo).toDate()
                      : null
                  }
                />
              </FormField>
              <FormField label='통화코드'>
                <FormSelect
                  onChange={e =>
                    setSearchParams(prev => ({
                      ...prev,
                      crcyCd: e.value,
                    }))
                  }
                  optionLabel='label'
                  optionValue='value'
                  options={[{ label: '전체', value: '' }, ...currencyOptions]}
                  value={searchParams.crcyCd}
                />
              </FormField>
            </FormRow>
          </Form>
        </TwPgContentInner>
        <SearchFormBtns initialize={handleReset} submitForm={handleSearch} />
        {/* SearchForm e */}

        <TwDivLine />

        <TwPgContentInner>
          {/* ApiDataTable s */}
          <ApiDataTable
            api={exrtService.getExrtList}
            buttonType='datatable'
            columns={dtColumns}
            dataKey='exrtId'
            emptyMessage={customEmptyMessageThin()}
            isPaginator
            params={searchParams}
            rows={searchParams.size}
            scrollable
            selectionMode='multiple'
            title='환율 목록'
            topBtns={[
              { key: 'add', txt: '+ 추가' },
              { key: 'del' },
              { key: 'save', action: handleSave },
            ]}
          />
          {/* ApiDataTable e */}
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
