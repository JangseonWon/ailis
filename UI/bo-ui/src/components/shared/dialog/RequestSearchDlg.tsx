// ID - RECP_SEARCH_POP
import { TstItemListSearchParam } from '@/core/dto/tst/testRequest.dto'
import testRequestService from '@/core/services/tst/testRequest.service'
import {
  ApiDataTable,
  Form,
  FormDate,
  FormField,
  FormInput,
  FormRow,
  SearchFormBtns,
} from '@components/index'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { IconClose } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { TwDivLine, TwDlgBodyInner } from '@utils/tw-list-guide'
import dayjs from 'dayjs'
import { Button } from 'primereact/button'
import { ColumnProps } from 'primereact/column'
import { Dialog } from 'primereact/dialog'
import React, { useCallback, useState } from 'react'

const getInitialSearchValues = () => ({
  startTstReqDt: dayjs().toDate(),
  endTstReqDt: dayjs().toDate(),
  startTstReqNo: '' as string,
  endTstReqNo: '' as string,
})

const formatDateToString = (date: Date | null): string | null => {
  if (!date) return null
  return dayjs(date).format('YYYY-MM-DD')
}

export default function RequestSearchDlg() {
  const { isDialogShow, closeDialog, actionTrigger } =
    useDialog(DialogType.RequestSearchDlg)

  const [searchValues, setSearchValues] = useState(getInitialSearchValues)
  const [searchParam, setSearchParam] = useState<TstItemListSearchParam | null>(
    null
  )
  const [selectedRow, setSelectedRow] = useState<any>(null)

  const handleChange = useCallback((e: any) => {
    const { name, value } = e.target
    setSearchValues(prev => ({ ...prev, [name]: value }))
  }, [])

  const handleSearch = useCallback(async () => {
    const param = {
      startTstReqDt: formatDateToString(searchValues.startTstReqDt),
      endTstReqDt: formatDateToString(searchValues.endTstReqDt),
      startTstReqNo: searchValues.startTstReqNo
        ? Number(searchValues.startTstReqNo)
        : null,
      endTstReqNo: searchValues.endTstReqNo
        ? Number(searchValues.endTstReqNo)
        : null,
      deptCd: null,
      deptCds: [],
      custCdNm: null,
      custCd: null,
      custCds: [],
      patNm: null,
      hospChartNo: null,
      directAcctCd: null,
      directAcctNm: null,
      directAcctCdNm: null,
      creator: null,
      creatorNm: null,
      creatorIdNm: null,
      empUserId: null,
      empUserNm: null,
      empUserIdNm: null,
      salsTeamCd: null,
      reqDivCd: null,
      tstDeptCd: null,
      wrklstCds: [],
      tstCd: null,
      genomeRegNo: null,
    } as TstItemListSearchParam
    setSearchParam(param)
  }, [searchValues])

  const handleInitialize = useCallback(() => {
    setSearchValues(getInitialSearchValues())
    setSearchParam(null)
    setSelectedRow(null)
  }, [])

  const handleClose = useCallback(() => {
    handleInitialize()
    closeDialog()
  }, [handleInitialize, closeDialog])

  const handleSelect = useCallback(() => {
    if (!selectedRow) return
    actionTrigger('onSelect', selectedRow)
    handleInitialize()
    closeDialog()
  }, [selectedRow, actionTrigger, handleInitialize, closeDialog])

  const dtColumns: ColumnProps[] = [
    {
      selectionMode: 'single',
      style: { width: '36px' },
    },
    {
      header: '의뢰일자',
      field: 'tstReqDt',
      style: { width: '100px' },
    },
    {
      header: '의뢰번호',
      field: 'tstReqNo',
      style: { width: '100px' },
    },
    {
      header: '고객코드',
      field: 'custCd',
      style: { width: '100px' },
    },
    {
      header: '고객명',
      field: 'custNm',
    },
    {
      header: (
        <div>
          직접거래처
          <br />
          코드
        </div>
      ),
      field: 'directAcctCd',
      style: { width: '100px' },
      headerStyle: { paddingTop: '0', paddingBottom: '0' },
    },
    {
      header: (
        <div>
          직접거래처
          <br />
          명
        </div>
      ),
      field: 'directAcctNm',
      headerStyle: { paddingTop: '0', paddingBottom: '0' },
    },
    {
      header: '수진자명',
      field: 'patNm',
      style: { width: '100px' },
    },
    {
      header: '검사코드',
      field: 'tstCd',
      style: { width: '100px' },
    },
    {
      header: '검사명',
      field: 'tstNm',
    },
  ]

  const headerTemplate = '의뢰 조회'

  const footerTemplate = (
    <div className='flex w-full justify-center border-t border-gray-200 py-8'>
      <Button
        label='취소'
        severity='danger'
        size='large'
        outlined
        onClick={handleClose}
      />
      <Button
        disabled={!selectedRow}
        label='선택'
        size='large'
        onClick={handleSelect}
      />
    </div>
  )

  return (
    <Dialog
      closeIcon={<IconClose size={24} />}
      draggable={false}
      footer={footerTemplate}
      header={headerTemplate}
      style={{ width: '60vw' }}
      visible={isDialogShow}
      blockScroll
      onHide={handleClose}
    >
      <TwDlgBodyInner>
        <Form>
          <FormRow dlClass='grid-cols-[20%_30%_20%_30%]' rowType='custom'>
            <FormField label='의뢰일자'>
              <FormDate
                name='startTstReqDt'
                value={searchValues.startTstReqDt}
                onChange={handleChange}
              />
              ~
              <FormDate
                name='endTstReqDt'
                value={searchValues.endTstReqDt}
                onChange={handleChange}
              />
            </FormField>
            <FormField label='의뢰번호'>
              <FormInput
                name='startTstReqNo'
                value={searchValues.startTstReqNo}
                onChange={handleChange}
                type='number'
              />
              ~
              <FormInput
                name='endTstReqNo'
                value={searchValues.endTstReqNo}
                onChange={handleChange}
                type='number'
              />
            </FormField>
          </FormRow>
        </Form>
        <SearchFormBtns initialize={handleInitialize} submitForm={handleSearch} />
      </TwDlgBodyInner>
      <TwDivLine />
      <TwDlgBodyInner>
        {/* ApiDataTable s */}
        <ApiDataTable
          api={searchParam ? testRequestService.getTstItemListPage : undefined}
          columns={dtColumns}
          dataKey='tstItemId'
          emptyMessage={customEmptyMessageThin()}
          params={searchParam}
          scrollHeight='430px'
          selection={selectedRow}
          selectionMode='single'
          isHideTotal
          scrollable
          onSelectionChange={e => setSelectedRow(e.value)}
        />
        {/* ApiDataTable e */}
      </TwDlgBodyInner>
    </Dialog>
  )
}
