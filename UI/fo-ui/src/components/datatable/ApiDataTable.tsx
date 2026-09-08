import { Column, type ColumnProps } from 'primereact/column'
import { DataTable, type DataTableProps } from 'primereact/datatable'
import { useEffect, useState } from 'react'
import { useTranslation } from 'react-i18next'

interface Props {
  columns: ColumnProps[]
  apiData?: any
  isPaginator?: boolean
  serverSideSort?: boolean
}

function ApiDataTable({
  columns,
  apiData,
  isPaginator,
  serverSideSort = false,
  rows,
  ...props
}: Props & Omit<DataTableProps<any>, 'data'>) {
  const { t } = useTranslation('component/ApiDataTable')
  const [dataTableValue, setDataTableValue] = useState<any[]>([])
  const [selectedRow, setSelectedRow] = useState<any | null>(null)
  const defaultEmptyMessage = t('emptyMessage')

  useEffect(() => {
    if (apiData) {
      apiData.getDataSlice().then((data: any) => setDataTableValue(data))
    }
  }, [])

  const selectionChange = (e: any) => {
    setSelectedRow(e.value)
    props.onSelectionChange?.(e)
  }

  return (
    <DataTable
      emptyMessage={defaultEmptyMessage}
      {...props}
      paginator={isPaginator}
      rows={isPaginator ? rows || 15 : undefined}
      selection={selectedRow!}
      sortMode={serverSideSort ? 'single' : undefined}
      value={props.value ? props.value : dataTableValue}
      onSelectionChange={selectionChange}
    >
      {columns?.map((item) => {
        return <Column {...item} key={item.field} />
      })}
    </DataTable>
  )
}

export default ApiDataTable
