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
import { useNavigate } from 'react-router-dom'
import { useTranslation } from 'react-i18next'
import { useTestRequestDetailKo } from '@/hooks/testRequest/useTestRequestDetailKo'

export default function TestRequestDetailKo() {
  const { t, i18n } = useTranslation('page/TestRequestDetail')
  const navigate = useNavigate()
  const { detail, patientId } = useTestRequestDetailKo()

  const columns: ColumnProps[] = [
    {
      header: t('col.testCode'),
      field: 'tstCd',
      style: { maxWidth: '80px' },
    },
    {
      header: t('col.testName'),
      field: 'tstNm',
      style: { maxWidth: '540px' },
      bodyStyle: { textAlign: 'left' },
    },
    {
      header: t('col.specimenCode'),
      field: 'spcmCd',
      style: { maxWidth: '80px' },
    },
    {
      header: t('col.specimenName'),
      field: 'spcmNm',
      style: { maxWidth: '200px' },
    },
    {
      header: t('col.registrant'),
      field: 'creator',
      style: { maxWidth: '150px' },
    },
    {
      header: t('col.regDate'),
      field: 'createDtime',
      style: { maxWidth: '150px' },
    },
  ]

  const genderLabel = detail?.patGenderCd === 'M' ? t('gender.male') : detail?.patGenderCd === 'F' ? t('gender.female') : '-'

  return (
    <>
      <PageHeader>
        <PageTitle>{t('title')}</PageTitle>
      </PageHeader>
      <PageContent className='space-y-2.5'>
        <div className='rounded-lg border-gray-130 bg-white'>
          <div className='flex items-center gap-6 border-b border-gray-110 px-[30px] py-5'>
            <span className='text-lg font-normal text-gray-10'>{t('hospitalName')}</span>
            <FormText>{detail?.custNm ?? '-'}</FormText>
          </div>
          <div className='px-[30px] py-[15px]'>
            <FormList col={4}>
              <FormField label={t('form.orderDate')} styleType='default'>
                <FormText>{detail?.tstReqDt ?? '-'}</FormText>
              </FormField>
              <FormField label={t('form.registrationNo')} styleType='default'>
                <FormText>{detail?.tstReqNo ?? '-'}</FormText>
              </FormField>
            </FormList>
            <FormList col={4}>
              <FormField label={t('form.patientInfo')} styleType='default'>
                <FormText>{detail?.patNm ?? '-'}</FormText>
              </FormField>
              <FormField label={t('form.chartNo')} styleType='default'>
                <FormText>{detail?.hospChartNo ?? '-'}</FormText>
              </FormField>
              <FormField label={t('form.birthDate')} styleType='default'>
                <FormText>{detail?.patBday ?? '-'}</FormText>
              </FormField>
              <FormField label={t('form.ageGender')} styleType='default'>
                <FormText>{detail ? `${detail.patAge ?? '-'} / ${genderLabel}` : '-'}</FormText>
              </FormField>
            </FormList>
            <FormList col={4}>
              <FormField label={t('form.collectionDate')} styleType='default'>
                <FormText>{detail?.spcmTakeDt ?? '-'}</FormText>
              </FormField>
              <FormField label={t('form.specimenQty')} styleType='default'>
                <FormText>{detail?.spcmCnt ?? '-'}</FormText>
              </FormField>
              <FormField label={t('form.orderCategory')} styleType='default'>
                <FormText>{detail?.tstReqDivCd ? t(`tstReqDiv.${detail.tstReqDivCd}`, { defaultValue: detail.tstReqDivCd }) : '-'}</FormText>
              </FormField>
            </FormList>
            <FormList col={4}>
              <FormField label={t('form.department')} styleType='default'>
                <FormText>{detail?.mediSbjtNm ?? '-'}</FormText>
              </FormField>
              <FormField label={t('form.ward')} styleType='default'>
                <FormText>{detail?.sikRoom ?? '-'}</FormText>
              </FormField>
              <FormField label={t('form.physician')} styleType='default'>
                <FormText>{detail?.drNm ?? '-'}</FormText>
              </FormField>
              <FormField label={t('form.testReport')} styleType='default'>
                <FormText>{detail?.reportLanCd ? t(`reportLan.${detail.reportLanCd}`, { defaultValue: detail.reportLanCd }) : '-'}</FormText>
              </FormField>
            </FormList>
            <FormList col={4}>
              <FormField className='col-span-4 gap-x-2' label={t('form.remarks')} styleType='default'>
                <FormText>{detail?.remark ?? '-'}</FormText>
              </FormField>
            </FormList>
          </div>
        </div>
        <div className='rounded-lg border-gray-130 bg-white'>
          <div className='flex gap-[60px] px-[30px] pb-10 pt-[30px]'>
            <div className='flex-1 space-y-2'>
              <ContentTitle>{t('section.orderList')}</ContentTitle>
              <ApiDataTable value={detail?.tstItems ?? []} columns={columns} />
            </div>
            <div className='flex-1 space-y-2'>
              <ContentTitle>{t('section.additionalInfo')}</ContentTitle>
              <div className='max-h-[400px] overflow-y-auto pt-[15px]'>
                {(detail?.refItems ?? []).length > 0 && (
                  <div className='grid grid-cols-[7fr_3fr_7fr_3fr] items-center gap-x-2 gap-y-1'>
                    {(detail?.refItems ?? []).flatMap((item) => [
                      <div
                        key={`label-${item.refCd}`}
                        className={`cn-field-style ${item.estlYn ? 'cn-field-style-required' : 'cn-field-style-default'} flex items-center`}
                      >
                        <div className='cn-label-wrap'>
                          <span className='cn-label'>
                            {i18n.language === 'en' && item.refEngNm ? item.refEngNm : item.refNm}
                          </span>
                        </div>
                      </div>,
                      <div key={`value-${item.refCd}`} className='flex items-center'>
                        <FormText>{item.refCont || '-'}</FormText>
                      </div>,
                    ])}
                  </div>
                )}
              </div>
            </div>
          </div>
        </div>
      </PageContent>
      <PageFooter>
        <Button severity='danger' size='large' onClick={() => navigate('/TestRequest')}>
          {t('btn.list')}
        </Button>
        <Button size='large' onClick={() => navigate(`/TestRequestForm/${patientId}`)}>
          {t('btn.modify')}
        </Button>
      </PageFooter>
    </>
  )
}
