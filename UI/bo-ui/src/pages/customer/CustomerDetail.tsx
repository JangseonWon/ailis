import { PageContent, PageTitle } from '@components/index'
import { useCustomerDetail } from '@/hooks/customer/useCustomerDetail'
import { ProgressSpinner } from 'primereact/progressspinner'
import { TabPanel, TabView } from 'primereact/tabview'
import React, { useEffect, useState } from 'react'
import TabCustomerAdd from './TabCustomerAdd'
import TabCustomerBasic from './TabCustomerBasic'
import TabCustomerCharge from './TabCustomerCharge'
import TabCustomerContract from './TabCustomerContract'
import TabCustomerHistory from './TabCustomerHistory'
import TabCustomerHospital from './TabCustomerHospital'
import TabCustomerSales from './TabCustomerSales'

function Page() {
  const { custMstId, customerData, pageTitle, loading } = useCustomerDetail()

  const [tabActive, setTabActive] = useState(false)

  useEffect(() => {
    if (custMstId) {
      setTabActive(true)
    }
  }, [custMstId])

  if (loading) {
    return (
      <div className='w-full h-full flex justify-center items-center'>
        <ProgressSpinner />
      </div>
    )
  }

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent type='tabs'>
        <TabView>
          <TabPanel header='기본정보'>
            <TabCustomerBasic
              setTabActive={setTabActive}
              customerData={customerData}
            />
          </TabPanel>
          {tabActive && (
            <TabPanel header='계약정보'>
              <TabCustomerContract customerData={customerData} />
            </TabPanel>
          )}
          {tabActive && (
            <TabPanel header='영업정보'>
              <TabCustomerSales customerData={customerData} />
            </TabPanel>
          )}
          {tabActive && (
            <TabPanel header='심평원병원정보'>
              <TabCustomerHospital customerData={customerData} />
            </TabPanel>
          )}
          {tabActive && (
            <TabPanel header='추가정보'>
              <TabCustomerAdd customerData={customerData} />
            </TabPanel>
          )}
          {tabActive && (
            <TabPanel header='수가정보'>
              <TabCustomerCharge customerData={customerData} />
            </TabPanel>
          )}
          {tabActive && (
            <TabPanel header='변경이력'>
              <TabCustomerHistory customerData={customerData} />
            </TabPanel>
          )}
        </TabView>
      </PageContent>
    </>
  )
}

export default Page
