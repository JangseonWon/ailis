import {
  cstmTmpltHeader,
  cstmTmpltPaginator,
  customEmptyMessageThin,
} from '@components/datatable/customTemplate'
import { FormBtn } from '@components/index'
import { Column, ColumnProps } from 'primereact/column'
import { DataTable, DataTableProps } from 'primereact/datatable'
import React, { useEffect, useState } from 'react'

interface Props {
  columns: ColumnProps[]
  apiData?: any
  title?: string
  isHideTotal?: boolean
  isPaginator?: boolean
  topBtns?: FormBtn[]
  formBtns?: FormBtn[]
}

function ApiDataTable({
  // api,
  title,
  isHideTotal,
  topBtns,
  formBtns,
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
      apiData.getDtData().then((data: any) => setDataTableValue(data))
    }
  }, [])

  const fnSelectionChange = (e: any) => {
    setSelectedRow(e.value)
    props.onSelectionChange?.(e)
  }

  return (
    <DataTable
      className='cn-datatable-wrap'
      {...props}
      emptyMessage={props.emptyMessage || customEmptyMessageThin()}
      header={cstmTmpltHeader({ title, isHideTotal, topBtns, formBtns })}
      paginator={isPaginator}
      paginatorTemplate={isPaginator ? cstmTmpltPaginator : undefined}
      rows={isPaginator ? rows || 10 : undefined}
      selection={selectedRow!}
      value={props.value ? props.value : dataTableValue}
      resizableColumns
      showGridlines
      onSelectionChange={fnSelectionChange}
    >
      {columns?.map((args, idx) => {
        const unique = `${Math.random()}`
        return <Column {...args} key={`${args.field}-${unique}`} />
      })}
    </DataTable>
  )
}

export default ApiDataTable
