import { FormField, FormInput, PageSearch } from '@/components'
import testItemService from '@/core/services/testItem.service'
import type { TestItemSimpleDto } from '@/core/dto/testItem.dto'
import { useAuthStore } from '@/store/useAuthStore'
import { Button } from 'primereact/button'
import { Column } from 'primereact/column'
import { DataTable } from 'primereact/datatable'
import { Dialog } from 'primereact/dialog'
import { Paginator } from 'primereact/paginator'
import type { DlgProps } from '@/types/common.ts'
import { useEffect, useState } from 'react'
import { useTranslation } from 'react-i18next'

interface TestLisSearchDlgProps extends DlgProps {
  onSelect?: (items: { tstCd: string; tstNm: string }[]) => void
}

const PAGE_SIZE = 15

export default function TestLisSearchDlg({ visible, setVisible, onSelect }: TestLisSearchDlgProps) {
  const { t } = useTranslation('component/TestLisSearchDlg')
  const { user } = useAuthStore()
  const [selected, setSelected] = useState<TestItemSimpleDto[]>([])
  const [keyword, setKeyword] = useState('')
  const [debouncedKeyword, setDebouncedKeyword] = useState('')
  const [page, setPage] = useState(0)
  const [totalRecords, setTotalRecords] = useState(0)
  const [items, setItems] = useState<TestItemSimpleDto[]>([])

  useEffect(() => {
    const timer = setTimeout(() => {
      setDebouncedKeyword(keyword)
      setPage(0)
    }, 300)
    return () => clearTimeout(timer)
  }, [keyword])

  useEffect(() => {
    if (!visible) return
    let cancelled = false
    ;(async () => {
      try {
        const params = { keyword: debouncedKeyword, page, size: PAGE_SIZE }
        const res = user?.reqPossTstLimitYn
          ? await testItemService.getCustPossSimpleList(params)
          : await testItemService.getSimpleList(params)
        if (!cancelled) {
          setItems(res.data.content)
          setTotalRecords(res.data.totalElements)
        }
      } catch {
        if (!cancelled) {
          setItems([])
          setTotalRecords(0)
        }
      }
    })()
    return () => {
      cancelled = true
    }
  }, [visible, debouncedKeyword, page, user?.reqPossTstLimitYn])

  useEffect(() => {
    if (!visible) {
      setSelected([])
      setKeyword('')
      setDebouncedKeyword('')
      setPage(0)
      setItems([])
      setTotalRecords(0)
    }
  }, [visible])

  const handleConfirm = () => {
    onSelect?.(selected.map((item) => ({ tstCd: item.tstCd, tstNm: item.tstNm })))
    setSelected([])
    setVisible(false)
  }

  return (
    <Dialog
      header={<span className='text-xl'>{t('title')}</span>}
      visible={visible}
      style={{ width: '800px' }}
      onHide={() => {
        if (!visible) return
        setSelected([])
        setVisible(false)
      }}
    >
      <div className='space-y-6'>
        <PageSearch>
          <div className='flex items-end gap-5'>
            <FormField label={t('testName')} className='gap-x-2'>
              <FormInput
                className='w-[300px]'
                onKeyDown={(e) => {
                  if (e.key === 'Enter') {
                    setDebouncedKeyword(keyword)
                    setPage(0)
                  }
                }}
                value={keyword}
                onChange={(e) => setKeyword(e.target.value)}
              />
            </FormField>
            <Button
              onClick={() => {
                setDebouncedKeyword(keyword)
                setPage(0)
              }}
            >
              {t('search')}
            </Button>
          </div>
        </PageSearch>
        <DataTable
          dataKey="tstCd"
          emptyMessage={t('noData')}
          onSelectionChange={(e) => setSelected(e.value as TestItemSimpleDto[])}
          scrollHeight="400px"
          scrollable
          selection={selected}
          selectionMode="multiple"
          value={items}
        >
          <Column selectionMode="multiple" style={{ width: '40px' }} />
          <Column field="tstCd" header={t('col.testCode')} style={{ maxWidth: '80px' }} />
          <Column
            bodyStyle={{ textAlign: 'left' }}
            field="tstNm"
            header={t('col.testName')}
            style={{ maxWidth: '610px' }}
          />
        </DataTable>
        <Paginator
          first={page * PAGE_SIZE}
          rows={PAGE_SIZE}
          totalRecords={totalRecords}
          onPageChange={(e) => setPage(e.page)}
        />
        <div className='flex justify-center gap-2'>
          <Button
            size='large'
            severity='danger'
            onClick={() => {
              setSelected([])
              setVisible(false)
            }}
          >
            {t('cancel')}
          </Button>
          <Button size='large' onClick={handleConfirm}>
            {t('confirm')}
          </Button>
        </div>
      </div>
    </Dialog>
  )
}
