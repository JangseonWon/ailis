// ID -
import {
  ApiDataTable,
  Form,
  FormBtns,
  FormDate,
  FormField,
  FormInput,
  FormRow,
} from '@/components'
import { customEmptyMessage } from '@components/shared/datatable/customTemplate'
import { tempDtData } from '@pages/temp/temp.constants'
import { TwPgContentInner } from '@utils/tw-list-guide'
import { ColumnProps } from 'primereact/column'
import React from 'react'

function Page() {
  const dtColumns: ColumnProps[] = [
    {
      header: '시작일',
      field: 'columns01',
    },
    {
      header: '종료일',
      field: 'columns02',
    },
    {
      header: '보험가',
      field: 'columns03',
    },
    {
      header: '기준가',
      field: 'columns04',
    },
    {
      header: '최저가',
      field: 'columns05',
    },
    {
      header: '공급액',
      field: 'columns06',
    },
    {
      header: '부가세',
      field: 'columns07',
    },
  ]

  return (
    <TwPgContentInner>
      <div className='grid grid-cols-[1fr_45%] gap-8'>
        {/* ApiDataTable s */}
        <ApiDataTable
          apiData={tempDtData}
          columns={dtColumns}
          emptyMessage={customEmptyMessage()}
          isHideTotal
        />
        {/* ApiDataTable e */}
        <div className='space-y-4'>
          <div className='flex justify-end'>
            <FormBtns btnsList={[{ key: 'add' }, { key: 'save' }]} />
          </div>
          <Form>
            <FormRow dlClass='grid-cols-[30%_70%]' rowType='custom'>
              <FormField label='수가 시작일'>
                <FormDate />
              </FormField>
              <FormField label='수가 종료일'>
                <FormDate />
              </FormField>
              <FormField label='보험코드'>
                <FormInput />
              </FormField>
              <FormField label='출력 보험코드'>
                <FormInput />
              </FormField>
              <FormField label='보험분류'>
                <FormInput />
              </FormField>
              <FormField label='질가산코드'>
                <FormInput />
              </FormField>
              <FormField label='상대가치점수'>
                <FormInput />
              </FormField>
              <FormField label='공급액'>
                <FormInput />
              </FormField>
              <FormField label='보험수가'>
                <FormInput />
              </FormField>
              <FormField label='부가세'>
                <FormInput />
              </FormField>
              <FormField label='질가산료'>
                <FormInput />
              </FormField>
              <FormField label='기준수가'>
                <FormInput />
              </FormField>
              <FormField label='최저수가'>
                <FormInput />
              </FormField>
              <FormField label='상대가치 질가산점수'>
                <FormInput />
              </FormField>
              <FormField label='질가산료 합'>
                <FormInput />
              </FormField>
            </FormRow>
          </Form>
        </div>
      </div>
    </TwPgContentInner>
  )
}

export default Page
