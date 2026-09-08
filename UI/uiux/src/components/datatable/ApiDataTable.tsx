import { Column, type ColumnProps } from 'primereact/column'
import { DataTable, type DataTableProps } from 'primereact/datatable'
import { useEffect, useState } from 'react'

interface Props {
  columns: ColumnProps[]
  apiData?: any
  isPaginator?: boolean
}

function ApiDataTable({
  columns,
  apiData,
  isPaginator,
  rows,
  ...props
}: Props & Omit<DataTableProps<any>, 'data'>) {
  const [dataTableValue, setDataTableValue] = useState<any[]>([])
  const [selectedRow, setSelectedRow] = useState<any | null>(null)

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
      {...props}
      paginator={isPaginator}
      rows={isPaginator ? rows || 15 : undefined}
      selection={selectedRow!}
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
