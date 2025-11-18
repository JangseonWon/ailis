// ID - CUST_BASE_INFO_REG
import { FormDlgSearch } from '@/components'
import { CustResponse } from '@/core/dto/customer/customer.dto'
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
import React from 'react'

interface Props {
  setTabActive: React.Dispatch<any>
  customerData: CustResponse | null
}

function Page({ setTabActive, customerData }: Props) {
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
    reqPossYnOptions,
    rprsCustYnOptions,
    studyProjCustYnOptions,
    addtaxInclYnOptions,
    outamtWritingYnOptions,
    frgnAcctYnOptions,
    billPublYnOptions,
    rprsAcctBillCombPublYnOptions,
    payMethodOptions,
    cellChargeTypeOptions,
    sampleCollectorOptions,
    countryOptions,
    currencyOptions,
    languageOptions,
    salesOfficeOptions,
    salesRepOptions,
    dayOptions,
  } = useTabCustomerBasic({ customerData, setTabActive })

  return (
    <div className='space-y-8'>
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
                  severity='danger'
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
            <FormField label='직접거래처여부'>
              <FormRadioGroups
                inputData={custDivOptions}
                name='custDivCd'
                value={formik.values.custDivCd}
                onChange={e =>
                  formik.setFieldValue('custDivCd', e.target.value)
                }
              />
            </FormField>
            <FormField label='직접거래처명/거래처코드'>
              <FormAutoInput />
              /
              <FormAutoInput />
            </FormField>
            <FormField label='대표자명'>
              <FormInput />
            </FormField>
            <FormField label='결과지출력고객명'>
              <FormInput />
            </FormField>
            <FormField label='심평원병원명'>
              <FormDlgSearch
                dialogType={DialogType.HospitalSearchDlg}
                disabled
              />
            </FormField>
            <FormField label='고객유형'>
              <FormSelect
                name='custTypeCd'
                options={custTypeOptions}
                value={formik.values.custTypeCd}
                optionLabel='label'
                optionValue='value'
                onChange={formik.handleChange}
              />
            </FormField>
            <FormField label='영업소'>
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
            <FormField label='고객상태'>
              <FormSelect
                name='custStatCd'
                options={custStatusOptions}
                value={formik.values.custStatCd}
                optionLabel='label'
                optionValue='value'
                onChange={formik.handleChange}
              />
            </FormField>
            <FormField label='의뢰가능여부'>
              <FormRadioGroups
                inputData={reqPossYnOptions}
                name='reqPossYn'
                value={formik.values.reqPossYn}
                onChange={e => formik.setFieldValue('reqPossYn', e.value)}
              />
            </FormField>
            <FormField label='대표거래처여부'>
              <FormRadioGroups
                inputData={rprsCustYnOptions}
                name='rprsCustYn'
                value={formik.values.rprsCustYn}
                onChange={e => formik.setFieldValue('rprsCustYn', e.value)}
              />
            </FormField>
            <FormField label='대표거래처'>
              <FormAutoInput disabled={formik.values.rprsCustYn} />
            </FormField>
            <FormField label='연구과제여부'>
              <FormRadioGroups
                inputData={studyProjCustYnOptions}
                name='studyProjCustYn'
                value={formik.values.studyProjCustYn}
                onChange={e => formik.setFieldValue('studyProjCustYn', e.value)}
              />
            </FormField>
            <FormField label='연구과제명'>
              <FormInput />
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
              <FormInput />
            </FormField>
            <FormField label='전화번호'>
              <FormInput />
            </FormField>
            <FormField label='팩스번호'>
              <FormInput />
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
              <FormInput className='max-w-[140px]' />
              <Button severity='danger' outlined>
                ERP 코드확인
              </Button>
            </FormField>
            <FormField label='ERP고객코드'>
              <FormInput readOnly />
            </FormField>
            <FormField label='법인번호'>
              <FormInput />
            </FormField>
            <FormField label='사업자명'>
              <FormInput />
            </FormField>
            <FormField label='업종'>
              <FormInput />
            </FormField>
            <FormField label='업태'>
              <FormInput />
            </FormField>
            <FormField label='사업자대표명'>
              <FormInput />
            </FormField>
            <FormField label='개업일(개원일)'>
              <FormDate />
            </FormField>
          </FormRow>
        </Form>
      </TwPgContentInner>

      <TwPgContentInner>
        <PageSubTitle>수금/정산/계산서정보</PageSubTitle>
        <Form>
          <FormRow rowType='half'>
            <FormField label='계산서발행대상여부'>
              <FormRadioGroups
                inputData={billPublYnOptions}
                name='billPublYn'
                value={formik.values.billPublYn}
                onChange={e => formik.setFieldValue('billPublYn', e.value)}
              />
            </FormField>
            <FormField label='부가세포함여부'>
              <FormRadioGroups
                inputData={addtaxInclYnOptions}
                name='addtaxInclYn'
                value={formik.values.addtaxInclYn}
                onChange={e => formik.setFieldValue('addtaxInclYn', e.value)}
              />
            </FormField>
            <FormField label='고객계산서담당자명'>
              <FormInput />
            </FormField>
            <FormField label='계산서담당자이메일'>
              <FormInput />
            </FormField>
            <FormField label='계산서담당자연락처'>
              <FormInput />
            </FormField>
            <FormField label='계산서발행일'>
              <FormSelect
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
                options={dayOptions}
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
            <FormField label='계산서통합발행여부'>
              <FormRadioGroups
                inputData={rprsAcctBillCombPublYnOptions}
                name='rprsAcctBillCombPublYn'
                value={formik.values.rprsAcctBillCombPublYn}
                onChange={e =>
                  formik.setFieldValue('rprsAcctBillCombPublYn', e.value)
                }
              />
            </FormField>
            <FormField label='Cell정산방식'>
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
            <FormField label='검체수거주체'>
              <FormRadioGroups
                inputData={sampleCollectorOptions}
                name='spcmPickupMethodCd'
                value={formik.values.spcmPickupMethodCd}
                onChange={e =>
                  formik.setFieldValue('spcmPickupMethodCd', e.target.value)
                }
              />
              <FormSelect className='max-w-[200px]' />
            </FormField>
          </FormRow>
          <FormRow>
            <FormField label='미수금표기여부'>
              <FormRadioGroups
                inputData={outamtWritingYnOptions}
                name='outamtWritingYn'
                value={formik.values.outamtWritingYn}
                onChange={e => formik.setFieldValue('outamtWritingYn', e.value)}
              />
            </FormField>
          </FormRow>
        </Form>
      </TwPgContentInner>

      <TwPgContentInner>
        <PageSubTitle>해외거래처정보</PageSubTitle>
        <Form>
          <FormRow rowType='half'>
            <FormField label='해외거래처 여부'>
              <FormRadioGroups
                inputData={frgnAcctYnOptions}
                name='frgnAcctYn'
                value={formik.values.frgnAcctYn}
                onChange={e => formik.setFieldValue('frgnAcctYn', e.value)}
              />
            </FormField>
            <FormField label='국가'>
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
            <FormField label='언어'>
              <FormSelect
                name='useLangCd'
                options={languageOptions}
                value={formik.values.useLangCd}
                optionLabel='label'
                optionValue='value'
                onChange={formik.handleChange}
                placeholder='선택'
              />
            </FormField>
            <FormField label='통화'>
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
            action: handleCancel,
          },
          {
            key: 'save',
            action: handleSave,
          },
        ]}
      />
      {/* PageFormBtns e */}
    </div>
  )
}

export default Page
