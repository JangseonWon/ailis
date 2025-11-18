// ID -
import {
  ApiDataTable,
  Form,
  FormDlgSearch,
  FormField,
  FormRadioGroups,
  FormRow,
  FormSelect,
  PageContent,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
import { customEmptyMessage } from '@components/shared/datatable/customTemplate'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { tempDtData } from '@pages/temp/temp.constants'
import { usePageHistoryStore } from '@store/usePageHistoryStore'
import { TwDivLine, TwPgContentInner } from '@utils/tw-list-guide'
import { ColumnProps } from 'primereact/column'
import { TabPanel, TabView } from 'primereact/tabview'
import React, { useEffect } from 'react'
import { useLocation } from 'react-router-dom'
import TabTestBasic from './TabTestBasic'
import TabTestCharge from './TabTestCharge'
import TabTestDocument from './TabTestDocument'
import TabTestGene from './TabTestGene'
import TabTestReference from './TabTestReference'
import TabTestSpecimen from './TabTestSpecimen'

function Page() {
  const pageTitle = '검사종목'
  const { pathname } = useLocation()
  const { pageHistoryUpdate } = usePageHistoryStore()

  const BatchDetailDlg = useDialog(DialogType.BatchDetailDlg)

  useEffect(() => {
    pageHistoryUpdate({ pageTitle, pathname })
  }, [pathname])

  const dtColumns: ColumnProps[] = [
    {
      header: '코드',
      field: 'columns01',
    },
    {
      header: '분류',
      field: 'columns02',
    },
    {
      header: '검사명(GC)',
      field: 'columns03',
    },
  ]

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent type='list'>
        <TwPgContentInner>
          {/* SearchForm s */}
          <Form>
            <FormRow rowType='half'>
              <FormField label='분류'>
                <FormSelect />
                <FormSelect />
              </FormField>
              <FormField label='검사부서'>
                <FormDlgSearch dialogType={DialogType.DepartmentSearchDlg} />
              </FormField>
            </FormRow>
            <FormRow>
              <FormField label='사용여부'>
                <FormRadioGroups
                  inputData={[
                    { val: '1', txt: '사용' },
                    { val: '2', txt: '미사용' },
                    { val: '3', txt: '전체' },
                  ]}
                  name={''}
                />
              </FormField>
            </FormRow>
          </Form>

          <SearchFormBtns />
          {/* SearchForm e */}
        </TwPgContentInner>

        <TwDivLine />

        <TwPgContentInner>
          <div className='grid grid-cols-[30%_1fr] gap-8'>
            {/* ApiDataTable s */}
            <ApiDataTable
              apiData={tempDtData}
              columns={dtColumns}
              emptyMessage={customEmptyMessage()}
              topBtns={[{ key: 'add' }]}
              isHideTotal
            />
            {/* ApiDataTable e */}

            <TabView>
              <TabPanel header='기본정보'>
                <TabTestBasic />
              </TabPanel>
              <TabPanel header='기준수가'>
                <TabTestCharge />
              </TabPanel>
              <TabPanel header='검체'>
                <TabTestSpecimen />
              </TabPanel>
              <TabPanel header='참조항목'>
                <TabTestReference />
              </TabPanel>
              <TabPanel header='유전자'>
                <TabTestGene />
              </TabPanel>
              <TabPanel header='필수서류'>
                <TabTestDocument />
              </TabPanel>
            </TabView>
          </div>
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
