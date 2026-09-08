// ID - CUST_BASE_INFO_REG
import { FormDlgSearch } from '@/components'
import { CustResponse } from '@/core/dto/customer/customer.dto'
import customerService from '@/core/services/customer/customer.service'
import { useTabCustomerBasic } from '@/hooks/customer/useTabCustomerBasic'
import {
  Form,
  FormAddress,
  FormAutoInput,
  FormDate,
  FormField,
  FormInput,
  FormRadioGroups,
  FormRow,
  FormSelect,
  PageFormBtns,
  PageSubTitle,
} from '@components/index'
import NotiText from '@components/shared/noti/NotiText'
import { DialogType } from '@enums/shared/common.enums'
import { TwPgContentInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { ProgressSpinner } from 'primereact/progressspinner'
import { RadioButton } from 'primereact/radiobutton'
import React from 'react'

interface Props {
  setTabActive: React.Dispatch<any>
  customerData: CustResponse | null
  onUpdateSuccess?: () => void
}

function Page({ setTabActive, customerData, onUpdateSuccess }: Props) {
  const {
    isCodeDuplicate,
    isEditMode,
    handleDuplicateCheck,
    handleSave,
    handleCancel,
    formik,
    custDivOptions,
    custTypeOptions,
    custStatusOptions,
    custHospTypeOptions,
    rprsCustYnOptions,
    studyProjCustYnOptions,
    addtaxInclYnOptions,
    outamtWritingYnOptions,
    frgnAcctYnOptions,
    billPublYnOptions,
    rprsAcctBillCombPublYnOptions,
    reqDivOptions,
    reqPossTstLimitYnOptions,
    payMethodOptions,
    cellChargeTypeOptions,
    sampleCollectorOptions,
    countryOptions,
    currencyOptions,
    salesOfficeOptions,
    salesRepOptions,
    gcgPickupRepOptions,
    dayOptions,
    payRtdayOptions,
    directAcctCdNmDisplay,
    rprsCustCdNmDisplay,
    directAcctCdNmAutoCompleteHandleChange,
    rprsCustCdNmAutoCompleteHandleChange,
    handleCareInstChange,
    handleErpCodeCheck,
    handleBillPublYnChange,
    handleFrgnAcctYnChange,
    isSystemCodesLoading,
    isSystemCodesLoaded,
  } = useTabCustomerBasic({ customerData, setTabActive, onUpdateSuccess })

  return (
    <div className='relative space-y-8'>
      {/* Loading overlay with blur effect */}
      {isSystemCodesLoading && (
        <div className='absolute inset-0 z-50 flex items-center justify-center bg-white/70 backdrop-blur-sm'>
          <ProgressSpinner strokeWidth='6' />
        </div>
      )}

      {/* Form content - rendered but blurred/disabled while loading */}
      <div
        className={`space-y-8 ${isSystemCodesLoading ? 'pointer-events-none' : ''}`}
      >
        <TwPgContentInner>
          <PageSubTitle>기본정보</PageSubTitle>
          <Form>
            <FormRow rowType='half'>
              <FormField label='고객코드' required>
                <FormInput
                  className='max-w-[140px]'
                  name='custCd'
                  value={formik.values.custCd}
                  onChange={formik.handleChange}
                  readOnly={isEditMode}
                />
                {!isEditMode && (
                  <Button
                    type='button'
                    severity={
                      isCodeDuplicate === true
                        ? 'danger'
                        : isCodeDuplicate === false
                          ? 'success'
                          : 'secondary'
                    }
                    outlined
                    onClick={handleDuplicateCheck}
                  >
                    중복확인
                  </Button>
                )}
                {isCodeDuplicate === true && (
                  <NotiText type='error'>사용중인 고객코드입니다</NotiText>
                )}
                {isCodeDuplicate === false && (
                  <NotiText>사용가능한 고객코드입니다.</NotiText>
                )}
              </FormField>
              <FormField label='고객명' required>
                <FormInput
                  name='custNm'
                  value={formik.values.custNm}
                  onChange={formik.handleChange}
                />
              </FormField>
              <FormField label='직접거래처여부' required>
                <FormRadioGroups
                  inputData={custDivOptions}
                  name='custDivCd'
                  value={formik.values.custDivCd}
                  onChange={e =>
                    formik.setFieldValue('custDivCd', e.target.value)
                  }
                />
              </FormField>
              <FormField
                label='직접거래처명/거래처코드'
                required={formik.values.custDivCd === 'CSDV_RA'}
              >
                <FormAutoInput
                  disabled={
                    formik.values.custDivCd ===
                    (custDivOptions.length > 0 ? custDivOptions[0].val : '')
                  } // 직접거래처면 disabled
                  name='directAcctCdNm' // 직접거래처코드/명
                  value={directAcctCdNmDisplay}
                  onChange={directAcctCdNmAutoCompleteHandleChange}
                  apiService={customerService.getDirectAcctCdNmAutoCompleteList}
                  searchParamKey='directAcctCdNm'
                  displayField='directAcctNm'
                  itemTemplate={item =>
                    `${item.directAcctCd} - ${item.directAcctNm}`
                  }
                  placeholder='직접거래처코드 또는 고객명 입력'
                />
                <FormInput
                  name='directAcctCd'
                  value={formik.values.directAcctCd}
                  onChange={formik.handleChange}
                  disabled
                />
              </FormField>
              <FormField label='대표자명'>
                <FormInput
                  name='rprsNm'
                  value={formik.values.rprsNm}
                  onChange={formik.handleChange}
                />
              </FormField>
              <FormField label='결과지출력고객명'>
                <FormInput
                  name='rstOutputCustNm'
                  value={formik.values.rstOutputCustNm}
                  onChange={formik.handleChange}
                />
              </FormField>
              <FormField label='심평원병원명'>
                <FormDlgSearch
                  name='careInstId'
                  dialogType={DialogType.HospitalSearchDlg}
                  value={formik.values.careInstId ?? ''}
                  displayValue={formik.values.careInstNm}
                  onSelect={handleCareInstChange}
                  onChange={formik.handleChange}
                  onBlur={formik.handleBlur}
                  valueField='careInstId'
                />
              </FormField>
              <FormField label='고객유형' required>
                <FormSelect
                  name='custTypeCd'
                  options={custTypeOptions}
                  value={formik.values.custTypeCd}
                  optionLabel='label'
                  optionValue='value'
                  onChange={formik.handleChange}
                />
              </FormField>
              <FormField label='영업소' required>
                <FormSelect
                  name='bzoffiCd'
                  options={salesOfficeOptions}
                  value={formik.values.bzoffiCd}
                  optionLabel='label'
                  optionValue='value'
                  onChange={formik.handleChange}
                />
              </FormField>
              <FormField label='영업소담당자'>
                <FormSelect
                  name='bzoffiPicId'
                  options={salesRepOptions}
                  value={formik.values.bzoffiPicId}
                  optionLabel='label'
                  optionValue='value'
                  onChange={formik.handleChange}
                  placeholder='선택'
                />
              </FormField>
              <FormField label='고객상태' required>
                <FormSelect
                  name='custStatCd'
                  options={custStatusOptions}
                  value={formik.values.custStatCd}
                  optionLabel='label'
                  optionValue='value'
                  onChange={formik.handleChange}
                />
              </FormField>
              <FormField label='의뢰구분코드' required>
                <FormSelect
                  name='reqDivCd'
                  options={reqDivOptions}
                  value={formik.values.reqDivCd}
                  optionLabel='label'
                  optionValue='value'
                  onChange={formik.handleChange}
                  placeholder='선택'
                />
              </FormField>
              <FormField label='연구과제여부' required>
                <FormRadioGroups
                  inputData={studyProjCustYnOptions}
                  name='studyProjCustYn'
                  value={formik.values.studyProjCustYn}
                  onChange={e =>
                    formik.setFieldValue('studyProjCustYn', e.value)
                  }
                />
              </FormField>
              <FormField
                label='연구과제명'
                required={formik.values.studyProjCustYn}
              >
                <FormInput
                  name='studyProjNm'
                  value={formik.values.studyProjNm}
                  onChange={formik.handleChange}
                />
              </FormField>
              <FormField label='종별코드'>
                <FormSelect
                  name='asrtCd'
                  options={custHospTypeOptions}
                  value={formik.values.asrtCd}
                  optionLabel='label'
                  optionValue='value'
                  onChange={formik.handleChange}
                  placeholder='선택'
                />
              </FormField>
              <FormField label='요양기관번호'>
                <FormInput
                  name='careInstNo'
                  value={formik.values.careInstNo}
                  onChange={formik.handleChange}
                />
              </FormField>
              <FormField label='전화번호'>
                <FormInput
                  name='telNo'
                  value={formik.values.telNo}
                  onChange={formik.handleChange}
                />
              </FormField>
              <FormField label='팩스번호'>
                <FormInput
                  name='faxNo'
                  value={formik.values.faxNo}
                  onChange={formik.handleChange}
                />
              </FormField>
            </FormRow>
            <FormRow>
              <FormField label='주소'>
                <FormAddress
                  zipCodeName='zipcd'
                  addressName='addr1'
                  addressDetailName='addr2'
                  values={{
                    zipcd: formik.values.zipcd,
                    addr1: formik.values.addr1,
                    addr2: formik.values.addr2,
                  }}
                  onChange={formik.setFieldValue}
                  onBlur={formik.handleBlur}
                />
              </FormField>
            </FormRow>
          </Form>
        </TwPgContentInner>

        <TwPgContentInner>
          <PageSubTitle>사업자등록정보</PageSubTitle>
          <Form>
            <FormRow rowType='half'>
              <FormField label='사업자등록번호'>
                <FormInput
                  className='max-w-[140px]'
                  name='bizrno'
                  value={formik.values.bizrno}
                  onChange={formik.handleChange}
                />
                <Button
                  type='button'
                  onClick={handleErpCodeCheck}
                  severity='secondary'
                  outlined
                >
                  ERP 코드확인
                </Button>
              </FormField>
              <FormField label='ERP고객코드'>
                <FormInput
                  name='sapCustCd'
                  value={formik.values.sapCustCd}
                  readOnly
                />
              </FormField>
              <FormField label='법인번호'>
                <FormInput
                  name='corpNo'
                  value={formik.values.corpNo}
                  onChange={formik.handleChange}
                />
              </FormField>
              <FormField label='사업자명'>
                <FormInput
                  name='biznm'
                  value={formik.values.biznm}
                  onChange={formik.handleChange}
                />
              </FormField>
              <FormField label='업종'>
                <FormInput
                  name='bztp'
                  value={formik.values.bztp}
                  onChange={formik.handleChange}
                />
              </FormField>
              <FormField label='업태'>
                <FormInput
                  name='bzse'
                  value={formik.values.bzse}
                  onChange={formik.handleChange}
                />
              </FormField>
              <FormField label='사업자대표명'>
                <FormInput
                  name='bizregRprsNm'
                  value={formik.values.bizregRprsNm}
                  onChange={formik.handleChange}
                />
              </FormField>
              <FormField label='개업일(개원일)'>
                <FormDate
                  name='openDt'
                  value={
                    formik.values.openDt ? new Date(formik.values.openDt) : null
                  }
                  onChange={e => formik.setFieldValue('openDt', e.value)}
                  onBlur={formik.handleBlur}
                />
              </FormField>
            </FormRow>
          </Form>
        </TwPgContentInner>

        <TwPgContentInner>
          <PageSubTitle>수금/정산/계산서정보</PageSubTitle>
          <Form>
            <FormRow rowType='half'>
              <FormField label='계산서발행대상여부' required>
                <FormRadioGroups
                  inputData={billPublYnOptions}
                  name='billPublYn'
                  value={formik.values.billPublYn}
                  onChange={e => handleBillPublYnChange(e.value)}
                />
              </FormField>
              <FormField label='부가세포함여부' required>
                <FormRadioGroups
                  inputData={addtaxInclYnOptions}
                  name='addtaxInclYn'
                  value={formik.values.addtaxInclYn}
                  onChange={e => formik.setFieldValue('addtaxInclYn', e.value)}
                />
              </FormField>
              <FormField label='대표거래처여부' required>
                <FormRadioGroups
                  disabled={formik.values.custDivCd === 'CSDV_RA'}
                  inputData={rprsCustYnOptions}
                  name='rprsCustYn'
                  value={formik.values.rprsCustYn}
                  onChange={e => formik.setFieldValue('rprsCustYn', e.value)}
                />
              </FormField>
              <FormField
                label='대표거래처명/거래처코드'
                required={!formik.values.rprsCustYn}
              >
                <FormAutoInput
                  disabled={
                    formik.values.rprsCustYn ||
                    formik.values.custDivCd === 'CSDV_RA'
                  } // 대표거래처 또는 재수탁거래처면 disabled
                  name='rprsCustCdNm' // 대표거래처코드/명
                  value={rprsCustCdNmDisplay}
                  onChange={rprsCustCdNmAutoCompleteHandleChange}
                  apiService={customerService.getRprsCustCdNmAutoCompleteList}
                  searchParamKey='rprsCustCdNm'
                  displayField='rprsCustNm'
                  itemTemplate={item =>
                    `${item.rprsCustCd} - ${item.rprsCustNm}`
                  }
                  placeholder='대표거래처코드 또는 대표거래처명 입력'
                />
                <FormInput
                  name='rprsCustCd'
                  value={formik.values.rprsCustCd}
                  onChange={formik.handleChange}
                  disabled
                />
              </FormField>
              <FormField
                label='고객계산서담당자명'
                required={formik.values.billPublYn}
              >
                <FormInput
                  disabled={!formik.values.billPublYn}
                  name='billPic'
                  value={formik.values.billPic}
                  onChange={formik.handleChange}
                />
              </FormField>
              <FormField
                label='계산서담당자이메일'
                required={formik.values.billPublYn}
              >
                <FormInput
                  disabled={!formik.values.billPublYn}
                  name='billPicEmaiAddr'
                  value={formik.values.billPicEmaiAddr}
                  onChange={formik.handleChange}
                />
              </FormField>
              <FormField
                label='계산서담당자연락처'
                required={formik.values.billPublYn}
              >
                <FormInput
                  disabled={!formik.values.billPublYn}
                  name='billPicTelno'
                  value={formik.values.billPicTelno}
                  onChange={formik.handleChange}
                />
              </FormField>
              <FormField label='계산서발행일'>
                <FormSelect
                  disabled={!formik.values.billPublYn}
                  name='billPublDt'
                  options={dayOptions}
                  value={formik.values.billPublDt}
                  optionLabel='label'
                  optionValue='value'
                  onChange={formik.handleChange}
                  placeholder='선택'
                />
              </FormField>
              <FormField label='결제회전일'>
                <FormSelect
                  name='payRtday'
                  options={payRtdayOptions}
                  value={formik.values.payRtday}
                  optionLabel='label'
                  optionValue='value'
                  onChange={formik.handleChange}
                  placeholder='선택'
                />
              </FormField>
              <FormField label='결제예정일'>
                <FormSelect
                  name='payPlanDt'
                  options={dayOptions}
                  value={formik.values.payPlanDt}
                  optionLabel='label'
                  optionValue='value'
                  onChange={formik.handleChange}
                  placeholder='선택'
                />
              </FormField>
              <FormField label='결제수단'>
                <FormSelect
                  name='payMethodCd'
                  options={payMethodOptions}
                  value={formik.values.payMethodCd}
                  optionLabel='label'
                  optionValue='value'
                  onChange={formik.handleChange}
                  placeholder='선택'
                />
              </FormField>
              <FormField label='계산서통합발행여부(부속거래처)' required>
                <FormRadioGroups
                  disabled={formik.values.rprsCustYn}
                  inputData={rprsAcctBillCombPublYnOptions}
                  name='rprsAcctBillCombPublYn'
                  value={formik.values.rprsAcctBillCombPublYn}
                  onChange={e =>
                    formik.setFieldValue('rprsAcctBillCombPublYn', e.value)
                  }
                />
              </FormField>
              <FormField label='Cell정산방식' required>
                <FormSelect
                  name='gccStmtMethodCd'
                  options={cellChargeTypeOptions}
                  value={formik.values.gccStmtMethodCd}
                  optionLabel='label'
                  optionValue='value'
                  onChange={formik.handleChange}
                  placeholder='선택'
                />
              </FormField>
              <FormField label='검체수거주체' required>
                <div className='flex flex-wrap gap-8'>
                  {sampleCollectorOptions.map((item, idx) => {
                    const id = `spcmPickupMethodCd-${String(item.val)}-${idx}`
                    return (
                      <React.Fragment key={id}>
                        <label
                          className='flex cursor-pointer items-center gap-2'
                          htmlFor={id}
                        >
                          <RadioButton
                            inputId={id}
                            name='spcmPickupMethodCd'
                            value={item.val}
                            checked={
                              formik.values.spcmPickupMethodCd === item.val
                            }
                            onChange={e =>
                              formik.setFieldValue(
                                'spcmPickupMethodCd',
                                e.target.value
                              )
                            }
                          />
                          <span className='text-gray-700'>{item.txt}</span>
                        </label>
                        {idx === 1 && (
                          <FormSelect
                            disabled={
                              formik.values.spcmPickupMethodCd !== item.val
                            }
                            className='max-w-[200px]'
                            name='gcgPickupPicEmpNo'
                            options={gcgPickupRepOptions}
                            optionLabel='label'
                            optionValue='value'
                            value={formik.values.gcgPickupPicEmpNo}
                            onChange={formik.handleChange}
                            placeholder='선택'
                          />
                        )}
                      </React.Fragment>
                    )
                  })}
                </div>
              </FormField>
            </FormRow>
            <FormRow>
              <FormField label='미수금표기여부' required>
                <FormRadioGroups
                  inputData={outamtWritingYnOptions}
                  name='outamtWritingYn'
                  value={formik.values.outamtWritingYn}
                  onChange={e =>
                    formik.setFieldValue('outamtWritingYn', e.value)
                  }
                />
              </FormField>
            </FormRow>
          </Form>
        </TwPgContentInner>

        <TwPgContentInner>
          <PageSubTitle>해외거래처정보</PageSubTitle>
          <Form>
            <FormRow rowType='half'>
              <FormField label='해외거래처 여부' required>
                <FormRadioGroups
                  inputData={frgnAcctYnOptions}
                  name='frgnAcctYn'
                  value={formik.values.frgnAcctYn}
                  onChange={e => handleFrgnAcctYnChange(e.value)}
                />
              </FormField>
              <FormField label='국가' required>
                <FormSelect
                  name='natnCd'
                  options={countryOptions}
                  value={formik.values.natnCd}
                  optionLabel='label'
                  optionValue='value'
                  onChange={formik.handleChange}
                  placeholder='선택'
                />
              </FormField>
              <FormField label='통화' required>
                <FormSelect
                  name='crcyCd'
                  options={currencyOptions}
                  value={formik.values.crcyCd}
                  optionLabel='label'
                  optionValue='value'
                  onChange={formik.handleChange}
                  placeholder='선택'
                />
              </FormField>
            </FormRow>
          </Form>
        </TwPgContentInner>

        {/* PageFormBtns s */}
        <PageFormBtns
          btnsList={[
            {
              key: 'cancel',
              txt: '목록',
              action: handleCancel,
            },
            {
              key: 'save',
              action: handleSave,
              authorities: ['AU_CSM'],
            },
          ]}
        />
        {/* PageFormBtns e */}
      </div>
    </div>
  )
}

export default Page
