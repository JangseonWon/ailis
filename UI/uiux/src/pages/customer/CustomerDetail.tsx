import { PageContent, PageTitle } from '@components/index'
import { TabPanel, TabView } from 'primereact/tabview'
import React, { useState } from 'react'
import TabCustomerAdd from './TabCustomerAdd'
import TabCustomerBasic from './TabCustomerBasic'
import TabCustomerCharge from './TabCustomerCharge'
import TabCustomerContract from './TabCustomerContract'
import TabCustomerHistory from './TabCustomerHistory'
import TabCustomerHospital from './TabCustomerHospital'
import TabCustomerSales from './TabCustomerSales'

function Page() {
  const pageTitle = '고객정보 등록'

  const [tabActive, setTabActive] = useState(false)

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent type='tabs'>
        {tabActive}
        <TabView>
          <TabPanel header='기본정보'>
            <TabCustomerBasic setTabActive={setTabActive} />
          </TabPanel>
          {tabActive && (
            <TabPanel header='계약정보'>
              <TabCustomerContract />
            </TabPanel>
          )}
          {tabActive && (
            <TabPanel header='영업정보'>
              <TabCustomerSales />
            </TabPanel>
          )}
          {tabActive && (
            <TabPanel header='심평원병원정보'>
              <TabCustomerHospital />
            </TabPanel>
          )}
          {tabActive && (
            <TabPanel header='추가정보'>
              <TabCustomerAdd />
            </TabPanel>
          )}
          {tabActive && (
            <TabPanel header='수가정보'>
              <TabCustomerCharge />
            </TabPanel>
          )}
          {tabActive && (
            <TabPanel header='변경이력'>
              <TabCustomerHistory />
            </TabPanel>
          )}
        </TabView>
      </PageContent>
    </>
  )
}

export default Page
