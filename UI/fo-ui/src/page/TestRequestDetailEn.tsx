import type { ColumnProps } from 'primereact/column'
import {
  ApiDataTable,
  ContentTitle,
  FormField,
  FormList,
  FormText,
  PageContent,
  PageFooter,
  PageHeader,
  PageTitle,
} from '@/components'
import { Button } from 'primereact/button'
import { TestRequestForm01 } from '@/mock/datatable.mock.ts'
import { useNavigate } from 'react-router-dom'
import { useTranslation } from 'react-i18next'

export default function TestRequestDetailEn() {
  const { t } = useTranslation('page/TestRequestDetail')
  const navigate = useNavigate()

  const columns: ColumnProps[] = [
    {
      header: t('col.testCode'),
      field: 'columns01',
      style: { maxWidth: '80px' },
    },
    {
      header: t('col.testName'),
      field: 'columns02',
      style: { maxWidth: '470px' },
      bodyStyle: { textAlign: 'left' },
    },
    {
      header: t('col.specimenCode'),
      field: 'columns03',
      style: { maxWidth: '80px' },
    },
    {
      header: t('col.carrier'),
      field: 'columns04',
      style: { maxWidth: '120px' },
    },
    {
      header: t('col.awbNo'),
      field: 'columns05',
      style: { maxWidth: '150px' },
    },
    {
      header: t('col.registrant'),
      field: 'columns06',
      style: { maxWidth: '150px' },
    },
    {
      header: t('col.regDate'),
      field: 'columns07',
      style: { maxWidth: '150px' },
    },
  ]

  return (
    <>
      <PageHeader>
        <PageTitle>{t('title')}</PageTitle>
      </PageHeader>
      <PageContent className='space-y-2.5'>
        <div className='rounded-lg border-gray-130 bg-white'>
          <div className='flex items-center gap-6 border-b border-gray-110 px-[30px] py-5'>
            <span className='text-lg font-normal text-gray-10'>
              {t('hospitalName')} : <b className='font-semibold'>Singapore General Hospital</b>
            </span>
            <span className='font-normal text-gray-90'>/</span>
            <span className='text-lg font-normal text-gray-10'>
              {t('subHospitalName')} : <b className='font-semibold'>Singapore General Hospital A</b>
            </span>
          </div>
          <div className='px-[30px] py-[15px]'>
            <FormList col={4}>
              <FormField type='col' label={t('form.orderDate')} styleType='default'>
                <FormText>2025-12-03</FormText>
              </FormField>
              <FormField type='col' label={t('form.registrationNo')} styleType='default'>
                <FormText>980 12345</FormText>
              </FormField>
            </FormList>
            <FormList col={4}>
              <FormField type='col' label={t('form.patientInfo')} styleType='default'>
                <FormText>-</FormText>
              </FormField>
              <FormField type='col' label={t('form.chartNo')} styleType='default'>
                <FormText>1010101010</FormText>
              </FormField>
              <FormField type='col' label={t('form.birthDate')} styleType='default'>
                <FormText>1990-10-07</FormText>
              </FormField>
              <FormField type='col' label={t('form.ageGender')} styleType='default'>
                <FormText>35 / -</FormText>
              </FormField>
            </FormList>
            <FormList col={4}>
              <FormField type='col' label={t('form.collectionDate')} styleType='default'>
                <FormText>2025-1-03 12:30</FormText>
              </FormField>
              <FormField type='col' label={t('form.specimenQty')} styleType='default'>
                <FormText>10</FormText>
              </FormField>
              <FormField type='col' label={t('form.orderCategory')} styleType='default'>
                <FormText>-</FormText>
              </FormField>
            </FormList>
            <FormList col={4}>
              <FormField type='col' label={t('form.department')} styleType='default'>
                <FormText>-</FormText>
              </FormField>
              <FormField type='col' label={t('form.ward')} styleType='default'>
                <FormText>-</FormText>
              </FormField>
              <FormField type='col' label={t('form.physician')} styleType='default'>
                <FormText>-</FormText>
              </FormField>
              <FormField type='col' label={t('form.testReport')} styleType='default'>
                <FormText>-</FormText>
              </FormField>
            </FormList>
            <FormList col={4}>
              <FormField
                type='col'
                className='col-span-4 gap-x-2'
                label={t('form.remarks')}
                styleType='default'
              >
                <FormText>-</FormText>
              </FormField>
            </FormList>
          </div>
        </div>
        <div className='rounded-lg border-gray-130 bg-white'>
          <div className='flex gap-[60px] px-[30px] pb-10 pt-[30px]'>
            <div className='w-[800px] space-y-2 desktop:w-[1200px]'>
              <ContentTitle>{t('section.orderList')}</ContentTitle>
              <ApiDataTable apiData={TestRequestForm01} columns={columns} />
            </div>
            <div className='flex-1 space-y-2'>
              <ContentTitle>{t('section.additionalInfo')}</ContentTitle>
              <div className='pt-[15px]'>
                <FormList col={2}>
                  <FormField type='col' label={t('form.height')} styleType='default'>
                    <FormText>165</FormText>
                  </FormField>
                  <FormField type='col' label={t('form.gestationalAge')} styleType='default'>
                    <FormText>12</FormText>
                  </FormField>
                </FormList>
                <FormList col={2}>
                  <FormField type='col' label={t('form.weight')} styleType='default'>
                    <FormText>43</FormText>
                  </FormField>
                  <FormField type='col' label={t('form.fetalCount')} styleType='default'>
                    <FormText>1</FormText>
                  </FormField>
                </FormList>
                <FormList col={2}>
                  <FormField type='col' label={t('form.prenatalTest')} styleType='default'>
                    <FormText>N</FormText>
                  </FormField>
                  <FormField type='col' label={t('form.ivf')} styleType='default'>
                    <FormText>N</FormText>
                  </FormField>
                </FormList>
              </div>
            </div>
          </div>
        </div>
      </PageContent>
      <PageFooter>
        <Button severity='danger' size='large' onClick={() => navigate('/TestRequest')}>
          {t('btn.list')}
        </Button>
        <Button size='large' onClick={() => navigate('/TestRequestForm')}>
          {t('btn.modify')}
        </Button>
      </PageFooter>
    </>
  )
}
