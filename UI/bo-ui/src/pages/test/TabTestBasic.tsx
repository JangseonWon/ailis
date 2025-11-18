// ID -
import {
  Form,
  FormBtns,
  FormCheckboxGroups,
  FormDate,
  FormField,
  FormInput,
  FormRow,
  FormSelect,
  FormTextarea,
} from '@components/index'
import { IconSearch } from '@components/shared/icons'
import { TwPgContentInner } from '@utils/tw-list-guide'
import React from 'react'

function Page() {
  return (
    <TwPgContentInner>
      <div className='flex justify-end'>
        <FormBtns
          btnsList={[{ key: 'add', txt: '변역이력 조회' }, { key: 'save' }]}
        />
      </div>
      <Form>
        <FormRow dlClass='grid-cols-[15%_85%]' rowType='custom'>
          <FormField label='검사코드'>
            <FormInput />
            <FormCheckboxGroups
              inputData={[
                { val: '1', txt: '사용여부' },
                { val: '2', txt: '의뢰가능여부' },
              ]}
            />
          </FormField>
        </FormRow>
        <FormRow dlClass='grid-cols-[15%_35%_15%_35%]' rowType='custom'>
          <FormField label='시작일'>
            <FormDate />
          </FormField>
          <FormField label='종료일'>
            <FormDate />
          </FormField>
        </FormRow>
        <FormRow dlClass='grid-cols-[15%_85%]' rowType='custom'>
          <FormField label='검사분류'>
            <FormSelect />
            <FormSelect />
          </FormField>
          <FormField label='검사명(한글)'>
            <FormInput />
          </FormField>
          <FormField label='검사명(영문)'>
            <FormInput />
          </FormField>
          <FormField label='약어(한글)'>
            <FormInput />
          </FormField>
          <FormField label='약어(영문)'>
            <FormInput />
          </FormField>
        </FormRow>
        <FormRow dlClass='grid-cols-[15%_35%_15%_35%]' rowType='custom'>
          <FormField label='GC명'>
            <FormInput />
          </FormField>
          <FormField label='결과전달 형태'>
            <FormCheckboxGroups
              inputData={[
                { txt: '단문', val: '1' },
                { txt: '장문', val: '2' },
                { txt: '파일', val: '3' },
                { txt: 'URL', val: '4' },
              ]}
            />
          </FormField>
          <FormField label='검사소요일'>
            <FormInput />
          </FormField>
          <FormField label='급여구분'>
            <FormSelect />
          </FormField>
          <FormField label='보험코드'>
            <FormInput />
          </FormField>
          <FormField label='보험분류'>
            <FormInput />
          </FormField>
          <FormField label='검사일(한글)'>
            <FormInput />
          </FormField>
          <FormField label='검사일(영문)'>
            <FormInput />
          </FormField>
          <FormField label='질병'>
            <FormInput className='max-w-[100px]' />
            <FormInput />
            <button type='button'>
              <IconSearch />
            </button>
          </FormField>
          <FormField label='검사방법'>
            <FormInput className='max-w-[100px]' />
            <FormInput />
            <button type='button'>
              <IconSearch />
            </button>
          </FormField>
          <FormField label='참고치(한글)'>
            <FormTextarea rows={3} />
          </FormField>
          <FormField label='참고치(영문)'>
            <FormTextarea rows={3} />
          </FormField>
          <FormField label='임상의의(한글)'>
            <FormTextarea rows={3} />
          </FormField>
          <FormField label='임상의의(영문)'>
            <FormTextarea rows={3} />
          </FormField>
          <FormField label='설명(한글)'>
            <FormTextarea rows={5} />
          </FormField>
          <FormField label='설명((영문)'>
            <FormTextarea rows={5} />
          </FormField>
        </FormRow>
      </Form>
    </TwPgContentInner>
  )
}

export default Page
