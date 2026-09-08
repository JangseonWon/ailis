import { TestItemSpecimenLogsResponse, TestItemSpecimenLogsSearchParam } from '@/core/dto/tst/tstItem.dto'
import tstItemService from '@/core/services/tst/tstItem.service'
import { cstmClmnRowIndex } from '@components/shared/datatable/customTemplate'
import dayjs from 'dayjs'
import { ColumnProps } from 'primereact/column'

export const useTestItemSpecimenHistoryDlg = () => {
  const fetchHistory = (params: TestItemSpecimenLogsSearchParam) => {
    if (!params?.tstCd || !params?.spcmCd) {
      return Promise.resolve({ data: [] } as any)
    }
    return tstItemService.getTestItemSpecimenHistoryLogList(params)
  }

  const historyColumns: ColumnProps[] = [
    {
      header: 'NO',
      style: { width: '36px' },
      body: cstmClmnRowIndex,
    },
    {
      header: '수정일시',
      field: 'editAt',
      style: { width: '160px' },
      body: (rowData: TestItemSpecimenLogsResponse) => {
        if (rowData.editAt) {
          return dayjs(rowData.editAt).format('YYYY-MM-DD HH:mm:ss')
        }
        return ''
      },
    },
    {
      header: '수정자',
      field: 'editBy',
      style: { width: '120px' },
    },
    {
      header: '수정사유',
      field: 'hstDesc',
      style: { width: '300px' },
      bodyStyle: { textAlign: 'left', whiteSpace: 'normal', wordBreak: 'break-word' },
    },
    {
      header: '수정항목 및 내용',
      field: 'editContents',
      style: { width: '900px' },
      bodyStyle: { textAlign: 'left', whiteSpace: 'normal', wordBreak: 'break-word' },
      body: (rowData: TestItemSpecimenLogsResponse) => (
        <div style={{ whiteSpace: 'pre-line' }}>
          {rowData.editContents}
        </div>
      ),
    }
  ]

  return {
    historyColumns,
    fetchHistory
  }
}