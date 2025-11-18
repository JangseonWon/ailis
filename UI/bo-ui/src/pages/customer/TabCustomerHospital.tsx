// ID - CUST_CHGE_HIST_VIEW
import {ApiDataTable, Form, FormField, FormRow, FormText, LinkBtn, PageFormBtns, PageSubTitle,} from '@components/index'
import {TwPgContentInner} from '@utils/tw-list-guide'
import {CustResponse} from '@/core/dto/customer/customer.dto'
import React, {useEffect} from 'react'
import {useNavigate} from 'react-router-dom'
import {useTabCustomerHospital} from "@hooks/customer/useTabCustomerHospital";

interface Props {
  customerData: CustResponse | null
}

function Page({ customerData }: Props) {
  const {
    hospitalDetail,
    hospitalMediSbjt,
    hospitalDevice,
    hospitalDeviceColumn,
    hospitalMediSbjtColumn,
    error,
  } = useTabCustomerHospital({ customerData })

  useEffect(() => {
    if (error) {
      alert(`Error: ${error}`)
    }
  }, [error])

  const navigate = useNavigate()

  return (
    <div className='space-y-8'>
      <TwPgContentInner>
        <PageSubTitle>요양기관 정보</PageSubTitle>
        <Form>
          <FormRow rowType='half'>
            <FormField label='요양기관명'>
              <FormText>{hospitalDetail?.careInstNm}</FormText>
            </FormField>
            <FormField label='종별코드'>
              <FormText>{hospitalDetail?.asrtCd}</FormText>
            </FormField>
            <FormField label='설립구분명'>
              <FormText>{hospitalDetail?.estbDivNm}</FormText>
            </FormField>
            <FormField label='시도명'>
              <FormText>{hospitalDetail?.sidoNm}</FormText>
            </FormField>
            <FormField label='시구군명'>
              <FormText>{hospitalDetail?.sgguNm}</FormText>
            </FormField>
            <FormField label='읍면동'>
              <FormText>{hospitalDetail?.emd}</FormText>
            </FormField>
          </FormRow>
          <FormRow>
            <FormField label='주소'>
              <FormText>{hospitalDetail?.addr}</FormText>
            </FormField>
          </FormRow>
          <FormRow rowType='half'>
            <FormField label='전화번호'>
              <FormText>{hospitalDetail?.telno}</FormText>
            </FormField>
            <FormField label='홈페이지 URL'>
              <FormText>
                <LinkBtn path={hospitalDetail?.hpUrl || ''} />
              </FormText>
            </FormField>
            <FormField label='개원일자'>
              <FormText>{hospitalDetail?.openDt}</FormText>
            </FormField>
            <FormField label='폐원일자'>
              <FormText>{hospitalDetail?.closeDt}</FormText>
            </FormField>
            <FormField label='의사수'>
              <FormText>{hospitalDetail?.drCnt}</FormText>
            </FormField>
            <FormField label='병상수'>
              <FormText>{hospitalDetail?.sickbedCnt}</FormText>
            </FormField>
            <FormField label='지도좌표'>
              <FormText>{hospitalDetail?.mapCodnX}, {hospitalDetail?.mapCodnY}</FormText>
            </FormField>
            <FormField label='등록일시'>
              <FormText>{hospitalDetail?.createDtime}</FormText>
            </FormField>
          </FormRow>
        </Form>
      </TwPgContentInner>

      <TwPgContentInner>
        {/* ApiDataTable s */}
        <ApiDataTable
          apiData={hospitalDevice}
          columns={hospitalDeviceColumn}
          scrollHeight='230px'
          title='장비정보'
          isHideTotal
          scrollable
        />
        {/* ApiDataTable e */}
      </TwPgContentInner>

      <TwPgContentInner>
        {/* ApiDataTable s */}
        <ApiDataTable
          apiData={hospitalMediSbjt}
          columns={hospitalMediSbjtColumn}
          scrollHeight='230px'
          title='진료과목'
          isHideTotal
          scrollable
        />
        {/* ApiDataTable e */}
      </TwPgContentInner>

      {/* PageFormBtns s */}
      <PageFormBtns
        btnsList={[
          {
            key: 'cancel',
            txt: '목록',
            action: () => navigate(`/Customer`),
          },
        ]}
      />
      {/* PageFormBtns e */}
    </div>
  )
}

export default Page