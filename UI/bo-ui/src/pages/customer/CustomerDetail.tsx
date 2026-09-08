import { useCustomerDetail } from '@/hooks/customer/useCustomerDetail'
import { PageContent, PageTitle } from '@components/index'
import { ProgressSpinner } from 'primereact/progressspinner'
import { TabPanel, TabView } from 'primereact/tabview'
import React, { useEffect, useState } from 'react'
import TabCustomerAdd from './TabCustomerAdd'
import TabCustomerBasic from './TabCustomerBasic'
import TabCustomerCharge from './TabCustomerCharge'
import TabCustomerContract from './TabCustomerContract'
import TabCustomerExcel from './TabCustomerExcel'
import TabCustomerHistory from './TabCustomerHistory'
import TabCustomerHospital from './TabCustomerHospital'
import TabCustomerSales from './TabCustomerSales'

function Page() {
  const {
    custMstId,
    customerData,
    pageTitle,
    loading,
    refetch,
    systemCodesLoaded,
  } = useCustomerDetail()

  const [tabActive, setTabActive] = useState(false)
  const [activeIndex, setActiveIndex] = useState<number>(0)

  useEffect(() => {
    if (custMstId) {
      setTabActive(true)
    }
  }, [custMstId])

  if (loading || !systemCodesLoaded) {
    return (
      <div className='flex h-full w-full items-center justify-center'>
        <ProgressSpinner />
      </div>
    )
  }

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent type='tabs'>
        <TabView
          activeIndex={activeIndex}
          onTabChange={e => setActiveIndex(e.index)}
        >
          <TabPanel header='기본정보'>
            <TabCustomerBasic
              setTabActive={setTabActive}
              customerData={customerData}
              onUpdateSuccess={refetch}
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
            <TabPanel header='일괄의뢰(엑셀)'>
              <TabCustomerExcel customerData={customerData} />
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
