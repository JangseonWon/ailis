// ID - CUST_CHARGE_INFO_VIEW
import {
  ApiDataTableSWR,
  Form,
  FormAutoInput,
  FormDate,
  FormField,
  FormRow,
  PageFormBtns,
  SearchFormBtns,
} from '@components/index'
import chargeService from '@/core/services/customer/charge.service'
import { TwDivLine, TwPgContentInner } from '@utils/tw-list-guide'
import { CustResponse } from '@/core/dto/customer/customer.dto'
import { useTabCustomerCharge } from '@hooks/customer/useTabCustomerCharge'
import { useNavigate } from 'react-router-dom'

interface Props {
  customerData: CustResponse | null
}

function Page({ customerData }: Props) {
  const navigate = useNavigate()
  const {
    values,
    searchParam,
    dtColumns,
    handleChange,
    submitForm,
    handleReset,
    tstCdNmDisplay,
    tstCdNmAutoCompleteHandleChange,
  } = useTabCustomerCharge({ custMstId: customerData?.custMstId })

  return (
    <div className='space-y-8'>
      <TwPgContentInner>
        {/* SearchForm s */}
        <Form>
          <FormRow rowType='half'>
            <FormField label='검사코드/명'>
              <FormAutoInput
                name='tstCd'
                value={tstCdNmDisplay}
                onChange={tstCdNmAutoCompleteHandleChange}
                apiService={chargeService.getTstCdAutoCompleteList}
                searchParamKey='keyword'
                displayField='tstNm'
                itemTemplate={item => `${item.tstCd} - ${item.tstNm}`}
                placeholder='검사코드 또는 검사명 입력'
              />
            </FormField>
            <FormField label='조회기준일'>
              <FormDate
                name='refDt'
                value={values.refDt ? new Date(values.refDt) : null}
                onChange={e => handleChange({ target: { name: 'refDt', value: e.value } })}
              />
            </FormField>
          </FormRow>
        </Form>

        <SearchFormBtns submitForm={submitForm} initialize={handleReset} />
        {/* SearchForm e */}
      </TwPgContentInner>

      <TwDivLine />

      <TwPgContentInner>
        {/* ApiDataTable s */}
        <ApiDataTableSWR
          api={chargeService.getChargePage}
          params={searchParam}
          allowApiCall={!!customerData?.custMstId}
          columns={dtColumns}
          dataKey='custChargeId'
          title='수가정보'
          isPaginator
        />
        {/* ApiDataTable e */}
      </TwPgContentInner>

      {/* PageFormBtns s */}
      <PageFormBtns
        btnsList={[
          {
            key: 'cancel',
            txt: '목록',
            action: () => navigate(`/customer/Customer`),
          },
        ]}
      />
      {/* PageFormBtns e */}
    </div>
  )
}

export default Page
