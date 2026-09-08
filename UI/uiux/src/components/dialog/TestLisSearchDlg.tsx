import { ApiDataTable, FormField, FormInput, PageSearch, SearchBtns } from '@/components'
import { TestLisSearchDlg01 } from '@/mock/datatable.mock.ts'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import type { ColumnProps } from 'primereact/column'
import type { DlgProps } from '@/types/common.ts'

export default function TestLisSearchDlg({ visible, setVisible }: DlgProps) {
  const columns: ColumnProps[] = [
    {
      selectionMode: 'multiple',
      style: { width: '40px' },
    },
    {
      header: '검사코드',
      field: 'columns01',
      style: { maxWidth: '80px' },
    },
    {
      header: '검사명',
      field: 'columns02',
      style: { maxWidth: '530px' },
      bodyStyle: { textAlign: 'left' },
    },
    {
      header: '검체코드',
      field: 'columns03',
      style: { maxWidth: '80px' },
    },
  ]

  return (
    <Dialog
      header={<span className='text-xl'>검사항목조회</span>}
      visible={visible}
      style={{ width: '800px' }}
      onHide={() => {
        if (!visible) return
        setVisible(false)
      }}
    >
      <div className='space-y-6'>
        <PageSearch>
          <div className='flex gap-5'>
            {/* 검사명 */}
            <FormField label='검사명' className='gap-x-2'>
              <FormInput className='w-[300px]' />
            </FormField>
            {/* 검사코드 */}
            <FormField label='검사코드' className='gap-x-2'>
              <FormInput className='w-[100px]' />
            </FormField>
            {/* 조회 */}
            <SearchBtns />
          </div>
        </PageSearch>
        <ApiDataTable apiData={TestLisSearchDlg01} columns={columns} isPaginator rows={8} />
        <div className='flex justify-center gap-2'>
          <Button
            size='large'
            severity='danger'
            onClick={() => {
              setVisible(false)
            }}
          >
            취소
          </Button>
          <Button
            size='large'
            onClick={() => {
              setVisible(false)
            }}
          >
            확인
          </Button>
        </div>
      </div>
    </Dialog>
  )
}
