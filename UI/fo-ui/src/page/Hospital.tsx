import {
  ApiDataTable,
  FormField,
  FormInput,
  FormList,
  PageContent,
  PageHeader,
  PageTitle,
} from '@/components'
import type { HospitalResponse } from '@/core/dto/hospital.dto'
import { DialogType } from '@/core/enums/common.enums'
import useDialog from '@/hooks/shared/useDialog'
import useHospital from '@/hooks/hospital/useHospital'
import { useAuthStore } from '@/store/useAuthStore'
import dayjs from 'dayjs'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import type { ColumnProps } from 'primereact/column'
import { useState } from 'react'
import DaumPostcode, { type Address } from 'react-daum-postcode'
import { useTranslation } from 'react-i18next'

type PageMode = 'default' | 'create' | 'modify'

type FormData = {
  custNm: string
  telNo: string
  zipcd: string
  addr1: string
  addr2: string
}

const initialForm: FormData = {
  custNm: '',
  telNo: '',
  zipcd: '',
  addr1: '',
  addr2: '',
}

export default function Hospital() {
  const { t } = useTranslation('page/Hospital')
  const user = useAuthStore((state) => state.user)
  const { openAlert } = useDialog(DialogType.CustomDlg)

  const [pageMode, setPageMode] = useState<PageMode>('default')
  const [selectedHospital, setSelectedHospital] = useState<HospitalResponse | null>(null)
  const [formData, setFormData] = useState<FormData>(initialForm)
  const [postcodeVisible, setPostcodeVisible] = useState(false)

  const { hospitalList, handleCreate, handleUpdate } = useHospital()

  const handleRowClick = (e: any) => {
    const row = e.data as HospitalResponse
    setSelectedHospital(row)
    setFormData({
      custNm: row.custNm,
      telNo: row.telNo || '',
      zipcd: row.zipcd || '',
      addr1: row.addr1 || '',
      addr2: row.addr2 || '',
    })
    setPageMode('modify')
  }

  const handleRegisterClick = () => {
    setSelectedHospital(null)
    setFormData(initialForm)
    setPageMode('create')
  }

  const handleCancel = () => {
    setPageMode('default')
    setFormData(initialForm)
    setSelectedHospital(null)
  }

  const handleAddressSelect = (address: Address) => {
    setFormData((prev) => ({
      ...prev,
      zipcd: address.zonecode,
      addr1: address.roadAddress || address.jibunAddress,
    }))
    setPostcodeVisible(false)
  }

  const handleSave = async () => {
    if (!formData.custNm.trim()) {
      openAlert(t('msg.alert'), t('msg.nameRequired'))
      return
    }
    if (!user) return

    const command = {
      custNm: formData.custNm,
      telNo: formData.telNo || undefined,
      zipcd: formData.zipcd || undefined,
      addr1: formData.addr1 || undefined,
      addr2: formData.addr2 || undefined,
      custDivCd: 'CSDV_RA',
      directAcctCd: user.custCd,
      custTypeCd: 'CSTP_H',
      custStatCd: 'CSST_N',
      reqPossYn: true,
      rprsCustYn: false,
      studyProjCustYn: false,
      reqDivCd: 'RQDV_NR',
      billPublYn: false,
      addtaxInclYn: false,
      rprsAcctBillCombPublYn: true,
      gccStmtMethodCd: 'CSMT_AT',
      spcmPickupMethodCd: user.spcmPickupMethodCd,
      outamtWritingYn: false,
      frgnAcctYn: user.frgnAcctYn,
      natnCd: user.natnCd,
      useLangCd: user.useLangCd,
      crcyCd: user.crcyCd,
    }

    try {
      if (pageMode === 'create') {
        await handleCreate(command)
        handleCancel()
      } else if (pageMode === 'modify' && selectedHospital) {
        await handleUpdate(selectedHospital.custMstId, command)
        handleCancel()
      }
    } catch (e: any) {
      if (e?.response?.data?.exceptionType === 'DuplicateKeyException') {
        openAlert(t('msg.alert'), t('msg.duplicate'))
      }
    }
  }

  const columns: ColumnProps[] = [
    {
      header: t('col.hospitalName'),
      field: 'custNm',
      style: { maxWidth: '540px' },
      bodyStyle: { textAlign: 'left' },
    },
    {
      header: t('col.contact'),
      field: 'telNo',
      style: { maxWidth: '150px' },
    },
    {
      header: t('col.address'),
      field: 'addr1',
      style: { maxWidth: '300px' },
      bodyStyle: { textAlign: 'left' },
    },
    {
      header: t('col.regDate'),
      field: 'createDtime',
      style: { maxWidth: '120px' },
      body: (rowData) =>
        rowData.createDtime ? dayjs(rowData.createDtime).format('YYYY-MM-DD') : '',
    },
  ]

  return (
    <>
      <PageHeader>
        <PageTitle>{t('title')}</PageTitle>
      </PageHeader>
      <PageContent className='flex gap-6'>
        <div className='w-[800px] rounded-lg border-gray-130 bg-white pb-5 desktop:w-[1200px]'>
          <div className='space-y-2 px-[30px] py-5'>
            <div className='flex justify-end'>
              <Button severity='secondary' onClick={handleRegisterClick}>
                {t('btn.register')}
              </Button>
            </div>
            <ApiDataTable
              value={hospitalList}
              columns={columns}
              isPaginator
              onRowClick={handleRowClick}
            />
          </div>
        </div>

        <div className='min-h-[600px] min-w-0 flex-1 rounded-lg border-gray-130 bg-white pb-5'>
          <div className='flex h-full flex-col justify-between px-[30px] pt-5'>
            {/* 미선택 */}
            {pageMode === 'default' && (
              <div className='flex h-full items-center justify-center'>
                <p className='text-sm text-gray-400'>{t('msg.selectRow')}</p>
              </div>
            )}

            {/* 등록 / 수정 폼 */}
            {(pageMode === 'create' || pageMode === 'modify') && (
              <div>
                <FormList className='py-[8px] first:pt-[8px]'>
                  <FormField styleType='required' className='gap-x-[30px]' label={t('form.hospitalName')}>
                    <FormInput
                      value={formData.custNm}
                      onChange={(e) => setFormData({ ...formData, custNm: e.target.value })}
                    />
                  </FormField>
                </FormList>
                <FormList className='py-[8px]'>
                  <FormField styleType='default' className='gap-x-[30px]' label={t('form.contact')}>
                    <FormInput
                      value={formData.telNo}
                      onChange={(e) => setFormData({ ...formData, telNo: e.target.value })}
                    />
                  </FormField>
                </FormList>
                <FormList className='py-[8px]'>
                  <FormField styleType='default' className='gap-x-[30px]' label={t('form.address')}>
                    <div className='flex w-full flex-col gap-2.5'>
                      {user?.frgnAcctYn ? (
                        <>
                          <FormInput
                            placeholder={t('form.zipcode')}
                            value={formData.zipcd}
                            onChange={(e) => setFormData({ ...formData, zipcd: e.target.value })}
                          />
                          <FormInput
                            placeholder={t('form.address1')}
                            value={formData.addr1}
                            onChange={(e) => setFormData({ ...formData, addr1: e.target.value })}
                          />
                        </>
                      ) : (
                        <>
                          <div className='flex gap-2.5'>
                            <FormInput
                              readOnly
                              placeholder={t('form.zipcode')}
                              value={formData.zipcd}
                              className='max-w-[140px]'
                            />
                            <Button size='large' severity='info' onClick={() => setPostcodeVisible(true)}>
                              {t('btn.findPostal')}
                            </Button>
                          </div>
                          <FormInput readOnly value={formData.addr1} placeholder={t('form.address1')} />
                        </>
                      )}
                      <FormInput
                        value={formData.addr2}
                        placeholder={t('form.address2')}
                        onChange={(e) => setFormData({ ...formData, addr2: e.target.value })}
                      />
                    </div>
                  </FormField>
                </FormList>
              </div>
            )}

            <div className='mt-5 flex justify-center gap-2'>
              {(pageMode === 'create' || pageMode === 'modify') && (
                <>
                  <Button severity='secondary' onClick={handleCancel}>
                    {t('btn.cancel')}
                  </Button>
                  <Button onClick={handleSave}>{t('btn.save')}</Button>
                </>
              )}
            </div>
          </div>
        </div>
      </PageContent>

      {/* 우편번호 다이얼로그 */}
      {!user?.frgnAcctYn && (
        <Dialog
          header={t('btn.findPostal')}
          visible={postcodeVisible}
          style={{ width: '560px' }}
          onHide={() => setPostcodeVisible(false)}
        >
          <DaumPostcode onComplete={handleAddressSelect} />
        </Dialog>
      )}
    </>
  )
}
