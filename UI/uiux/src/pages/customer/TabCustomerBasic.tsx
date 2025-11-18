// ID - CUST_BASE_INFO_REG
import {
  Form,
  FormAddress,
  FormAutoInput,
  FormDate,
  FormDlgSearch,
  FormField,
  FormInput,
  FormRadioGroups,
  FormRow,
  FormSelect,
  PageFormBtns,
  PageSubTitle,
} from '@components/index'
import NotiText from '@components/noti/NotiText'
import { DialogType } from '@enums/common.enums'
import { TwPgContentInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import React from 'react'
import { useNavigate } from 'react-router-dom'

interface Props {
  setTabActive: React.Dispatch<any>
}

function Page({ setTabActive }: Props) {
  const navigate = useNavigate()

  return (
    <div className='space-y-8'>
      <TwPgContentInner>
        <PageSubTitle>기본정보</PageSubTitle>
        <Form>
          <FormRow rowType='half'>
            <FormField label='고객코드' required>
              <FormInput className='max-w-[140px]' />
              <Button severity='danger' outlined>
                중복확인
              </Button>
              <NotiText type='error'>사용중인 고객코드입니다</NotiText>
              <NotiText>사용가능한 고객코드입니다.</NotiText>
            </FormField>
            <FormField label='고객명' required>
              <FormInput />
            </FormField>
            <FormField label='직접거래처여부'>
              <FormRadioGroups
                inputData={[
                  { val: '1', txt: '직접거래' },
                  { val: '2', txt: '재수탁거래처' },
                ]}
                name='radio01'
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
              <FormSelect />
            </FormField>
            <FormField label='영업소'>
              <FormSelect />
            </FormField>
            <FormField label='영업소담당자'>
              <FormSelect />
            </FormField>
            <FormField label='고객상태'>
              <FormSelect />
            </FormField>
            <FormField label='의뢰가능여부'>
              <FormRadioGroups
                inputData={[
                  { val: '1', txt: '의뢰가능' },
                  { val: '2', txt: '의뢰불가능' },
                ]}
                name='radio02'
              />
            </FormField>
            <FormField label='대표거래처여부'>
              <FormRadioGroups
                inputData={[
                  { val: '1', txt: '대표거래처아님' },
                  { val: '2', txt: '대표거래처' },
                ]}
                name='radio03'
              />
            </FormField>
            <FormField label='대표거래처'>
              <FormAutoInput />
            </FormField>
            <FormField label='연구과제여부'>
              <FormRadioGroups
                inputData={[
                  { val: '1', txt: '연구과제아님' },
                  { val: '2', txt: '연구과제' },
                ]}
                name='radio04'
              />
            </FormField>
            <FormField label='연구과제명'>
              <FormInput />
            </FormField>
            <FormField label='종별코드'>
              <FormSelect />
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
              <FormAddress />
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
                inputData={[
                  { val: '1', txt: '대상' },
                  { val: '2', txt: '대상아님' },
                ]}
                name='radio05'
              />
            </FormField>
            <FormField label='부가세포함여부'>
              <FormRadioGroups
                inputData={[
                  { val: '1', txt: '포함' },
                  { val: '2', txt: '포함하지않음' },
                ]}
                name='radio06'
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
              <FormSelect />
            </FormField>
            <FormField label='결제회전일'>
              <FormSelect />
            </FormField>
            <FormField label='결제예정일'>
              <FormSelect />
            </FormField>
            <FormField label='결제수단'>
              <FormSelect />
            </FormField>
            <FormField label='계산서통합발행여부'>
              <FormRadioGroups
                inputData={[
                  { val: '1', txt: '개별발행' },
                  { val: '2', txt: '통합발행' },
                ]}
                name='radio07'
              />
            </FormField>
            <FormField label='Cell정산방식'>
              <FormSelect />
            </FormField>
            <FormField label='검체수거주체'>
              <FormRadioGroups
                inputData={[
                  { val: '1', txt: 'GC Cell' },
                  { val: '2', txt: 'GC 지놈' },
                ]}
                name='radio08'
              />
              <FormSelect className='max-w-[200px]' />
            </FormField>
          </FormRow>
          <FormRow>
            <FormField label='미수금표기여부'>
              <FormRadioGroups
                inputData={[
                  { val: '1', txt: '표기' },
                  { val: '2', txt: '미표기' },
                ]}
                name='radio09'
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
                inputData={[
                  { val: '1', txt: '국내거래처' },
                  { val: '2', txt: '해외거래처' },
                ]}
                name='radio10'
              />
            </FormField>
            <FormField label='국가'>
              <FormSelect />
            </FormField>
            <FormField label='언어'>
              <FormSelect />
            </FormField>
            <FormField label='통화'>
              <FormSelect />
            </FormField>
          </FormRow>
        </Form>
      </TwPgContentInner>

      {/* PageFormBtns s */}
      <PageFormBtns
        btnsList={[
          {
            key: 'cancel',
            action: () => navigate(`/customer/Customer`),
          },
          {
            key: 'save',
            action: () => {
              setTabActive(true)
            },
          },
        ]}
      />
      {/* PageFormBtns e */}
    </div>
  )
}

export default Page
