// ID - CUST_CUST_LIST
import { ApiDataTable } from '@/components'
import { useCustomerManagement } from '@/hooks/customer/useCustomerManagement'
import { parseYmdToLocalDate } from '@utils/shared/date.utils'
import React from 'react'
import {
  Form,
  FormAutoInput,
  FormDate,
  FormField,
  FormInput,
  FormRow,
  FormSelect,
  PageContent,
  PageTitle,
  SearchFormBtns,
  StateToggleBtn,
} from '@/components/index'
import { customEmptyMessageThin } from '@/components/shared/datatable/customTemplate'
import {
  TwDivLine,
  TwPgContentInner,
  TwSearchConditionToggleWrap,
} from '@/utils/tw-list-guide'

function Page() {
  const {
    pageTitle,
    dtColumns,
    values,
    custStatusOptions,
    custDivOptions,
    custHospTypeOptions,
    mediSubjTypeOptions,
    renewMonthOptions,
    custTypeOptions,
    YnOptions,
    salesOfficeOptions,
    searchParam,
    isAccrdToggle,
    topBtns,
    customerService,
    setIsAccrdToggle,
    handleInitializeSearch,
    submitForm,
    handleRowClick,
    handleChange,
    custCdNmAutoCompleteHandleChange,
    rprsCustCdNmAutoCompleteHandleChange,
    empUserIdNmAutoCompleteHandleChange,
    custCdNmDisplay,
    rprsCustCdNmDisplay,
    empUserIdNmDisplay,
  } = useCustomerManagement()
  const toDateOrUndefined = (value: string | null | undefined) =>
    parseYmdToLocalDate(value) ?? undefined

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent type='list'>
        <TwPgContentInner>
          {/* SearchForm s */}
          <Form>
            <FormRow rowType='quarter'>
              <FormField label='영업소'>
                <FormSelect
                  name='bzoffiCd'
                  value={values.bzoffiCd}
                  onChange={handleChange}
                  options={salesOfficeOptions}
                  optionLabel='label'
                  optionValue='value'
                />
              </FormField>
              <FormField label='고객코드/명'>
                <FormAutoInput
                  name='custCdNm'
                  value={custCdNmDisplay} // 노출값
                  onChange={custCdNmAutoCompleteHandleChange}
                  apiService={customerService.getCustCdNmAutoCompleteList}
                  searchParamKey='custCdNm'
                  displayField='custNm'
                  itemTemplate={item => `${item.custCd} - ${item.custNm}`}
                  placeholder='고객코드 또는 고객명 입력'
                />
              </FormField>
              <FormField label='대표거래처/명'>
                <FormAutoInput
                  name='rprsCustCdNm'
                  value={rprsCustCdNmDisplay} // 노출값
                  onChange={rprsCustCdNmAutoCompleteHandleChange}
                  apiService={customerService.getRprsCustCdNmAutoCompleteList}
                  searchParamKey='rprsCustCdNm'
                  displayField='rprsCustNm'
                  itemTemplate={item =>
                    `${item.rprsCustCd} - ${item.rprsCustNm}`
                  }
                  placeholder='대표거래처코드 또는 대표거래처명 입력'
                />
              </FormField>
              <FormField label='고객상태'>
                <FormSelect
                  name='custStatCd'
                  options={custStatusOptions}
                  value={values.custStatCd}
                  optionLabel='label'
                  optionValue='value'
                  onChange={handleChange}
                />
              </FormField>
            </FormRow>
            <FormRow
              dlClass='grid grid-cols-[10%_40%_10%_15%_10%_15%]'
              rowType='custom'
            >
              <FormField label='등록일자'>
                <FormDate
                  name='regStartDt'
                  value={parseYmdToLocalDate(values.regStartDt)}
                  onChange={e =>
                    handleChange({
                      target: { name: 'regStartDt', value: e.value },
                    })
                  }
                />
                ~
                <FormDate
                  name='regEndDt'
                  value={parseYmdToLocalDate(values.regEndDt)}
                  onChange={e =>
                    handleChange({
                      target: { name: 'regEndDt', value: e.value },
                    })
                  }
                />
              </FormField>
              <FormField label='담당사원'>
                <FormAutoInput
                  name='empUserIdNm'
                  value={empUserIdNmDisplay}
                  onChange={empUserIdNmAutoCompleteHandleChange}
                  apiService={customerService.getSalsPicAutoCompleteList}
                  searchParamKey='empUserIdNm'
                  displayField='empUserNm'
                  itemTemplate={item => `${item.empUserId} - ${item.empUserNm}`}
                  placeholder='담당사원 아이디 또는 이름 입력'
                />
              </FormField>
              <FormField label='고객구분'>
                <FormSelect
                  name='custDivCd'
                  options={custDivOptions}
                  value={values.custDivCd}
                  optionLabel='label'
                  optionValue='value'
                  onChange={handleChange}
                />
              </FormField>
            </FormRow>
            {isAccrdToggle && (
              <>
                <FormRow rowType='quarter'>
                  <FormField label='종별등급'>
                    <FormSelect
                      name='asrtCd'
                      options={custHospTypeOptions}
                      value={values.asrtCd}
                      optionLabel='label'
                      optionValue='value'
                      onChange={handleChange}
                    />
                  </FormField>
                  <FormField label='진료과목'>
                    <FormSelect
                      name='medicalSubj'
                      options={mediSubjTypeOptions}
                      value={values.medicalSubj}
                      optionLabel='label'
                      optionValue='value'
                      onChange={handleChange}
                    />
                  </FormField>
                  <FormField label='사업자번호'>
                    <FormInput
                      name='bizrno'
                      value={values.bizrno}
                      onChange={handleChange}
                    />
                  </FormField>
                  <FormField label='요양기관번호'>
                    <FormInput
                      name='careInstNo'
                      value={values.careInstNo}
                      onChange={handleChange}
                    />
                  </FormField>
                </FormRow>
                <FormRow rowType='half'>
                  <FormField label='계약일'>
                    <FormDate
                      name='cntrStartDt'
                      value={parseYmdToLocalDate(values.cntrStartDt)}
                      onChange={e =>
                        handleChange({
                          target: { name: 'cntrStartDt', value: e.value },
                        })
                      }
                    />
                    ~
                    <FormDate
                      name='cntrEndDt'
                      value={parseYmdToLocalDate(values.cntrEndDt)}
                      onChange={e =>
                        handleChange({
                          target: { name: 'cntrEndDt', value: e.value },
                        })
                      }
                    />
                  </FormField>
                  <FormField label='계약종료일'>
                    <FormDate
                      name='cntrEndStartDt'
                      value={parseYmdToLocalDate(values.cntrEndStartDt)}
                      onChange={e =>
                        handleChange({
                          target: { name: 'cntrEndStartDt', value: e.value },
                        })
                      }
                    />
                    ~
                    <FormDate
                      name='cntrEndEndDt'
                      value={parseYmdToLocalDate(values.cntrEndEndDt)}
                      onChange={e =>
                        handleChange({
                          target: { name: 'cntrEndEndDt', value: e.value },
                        })
                      }
                    />
                  </FormField>
                </FormRow>
                <FormRow>
                  <FormField label='재계약월'>
                    <FormSelect
                      className='max-w-[200px]'
                      name='recntrMonth'
                      options={renewMonthOptions}
                      value={values.recntrMonth}
                      optionLabel='label'
                      optionValue='value'
                      onChange={handleChange}
                    />
                  </FormField>
                </FormRow>
                <FormRow rowType='quarter'>
                  <FormField label='해외거래처여부'>
                    <FormSelect
                      name='frgnAcctYn'
                      options={YnOptions}
                      value={values.frgnAcctYn}
                      optionLabel='label'
                      optionValue='value'
                      onChange={handleChange}
                    />
                  </FormField>
                  <FormField label='연구과제여부'>
                    <FormSelect
                      name='studyProjCustYn'
                      options={YnOptions}
                      value={values.studyProjCustYn}
                      optionLabel='label'
                      optionValue='value'
                      onChange={handleChange}
                    />
                  </FormField>
                  <FormField label='SAP고객코드'>
                    <FormInput
                      name='sapCustCd'
                      value={values.sapCustCd}
                      onChange={handleChange}
                    />
                  </FormField>
                  <FormField label='고객유형'>
                    <FormSelect
                      name='custTypeCd'
                      options={custTypeOptions}
                      value={values.custTypeCd}
                      optionLabel='label'
                      optionValue='value'
                      onChange={handleChange}
                    />
                  </FormField>
                </FormRow>
              </>
            )}{' '}
          </Form>

          <SearchFormBtns
            submitForm={submitForm}
            initialize={handleInitializeSearch}
          />

          <TwSearchConditionToggleWrap>
            <StateToggleBtn
              handleClick={setIsAccrdToggle}
              isAccrdToggle={isAccrdToggle}
            />
          </TwSearchConditionToggleWrap>
          {/* SearchForm e */}
        </TwPgContentInner>

        <TwDivLine />

        <TwPgContentInner>
          {/* ApiDataTable s */}
          <ApiDataTable
            api={customerService.getCustList}
            params={searchParam}
            columns={dtColumns}
            dataKey='custMstId'
            emptyMessage={customEmptyMessageThin()}
            selectionMode='single'
            topBtns={topBtns}
            onRowClick={handleRowClick}
            rows={15}
            isPaginator
          />
          {/* ApiDataTable e */}
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
