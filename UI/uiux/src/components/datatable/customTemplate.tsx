import { IconDownload, IconPaperClip } from '@components/icons'
import {
  FormBtns,
  FormDate,
  FormInput,
  FormSelect,
  PageSubTitle,
} from '@components/index'
import { Badge } from 'primereact/badge'
import { Button } from 'primereact/button'
import { Checkbox } from 'primereact/checkbox'
import {
  PaginatorFirstPageLinkOptions,
  PaginatorLastPageLinkOptions,
  PaginatorNextPageLinkOptions,
  PaginatorPrevPageLinkOptions,
} from 'primereact/paginator'
import { classNames } from 'primereact/utils'
import React, { useState } from 'react'
import {
  MdFirstPage,
  MdKeyboardArrowLeft,
  MdKeyboardArrowRight,
  MdLastPage,
} from 'react-icons/md'

export const cstmTmpltHeader = (param: any) =>
  (param.title || !param.isHideTotal || param.topBtns || param.formBtns) && (
    <div className='flex h-[28px] w-full items-end justify-between'>
      <div className='flex gap-4'>
        {param.title && <PageSubTitle>{param.title}</PageSubTitle>}
        {!param.isHideTotal && (
          <p className='font-normal text-gray-550'>
            Total <span>1074</span>건
          </p>
        )}
        {param.formBtns && <FormBtns btnsList={param.formBtns} />}
      </div>
      {param.topBtns && <FormBtns btnsList={param.topBtns} />}
    </div>
  )

export const cstmClmnRowIndex = (dtData: any, dtOption: any) => (
  <span>{dtOption.rowIndex + 1}</span>
)

export const customEmptyMessage = (text?: any) => (
  <div className='flex min-h-[44rem] w-full items-center justify-center text-gray-600'>
    {text ? <span>{text}</span> : <span>데이터가 없습니다</span>}
  </div>
)

export const customEmptyMessageThin = (text?: any) => (
  <div className='flex min-h-[6rem] w-full items-center justify-center text-gray-600'>
    {text ? <span>{text}</span> : <span>데이터가 없습니다</span>}
  </div>
)

export const customDefaultYN = (dtData: any, dtOption: any) => (
  // 데이터가 참이면 text-secondary 추가
  <div className={dtData[dtOption.field] && 'text-secondary'}>
    {dtData[dtOption.field]}
  </div>
)

export const customDefaultInput = (dtData: any, dtOption: any) => (
  <div>
    {dtData[dtOption.field] === '' ? <FormInput /> : dtData[dtOption.field]}
  </div>
)

export const customDefaultCheck = (dtData: any, dtOption: any) => {
  const [isChecked, setIsChecked] = useState(false)
  return (
    <div>
      {dtData[dtOption.field] === '' ? (
        <Checkbox
          checked={isChecked}
          onChange={e => setIsChecked(e.target.checked ?? false)}
        />
      ) : (
        dtData[dtOption.field]
      )}
    </div>
  )
}

export const customDefaultSelect = (dtData: any, dtOption: any) => (
  <div>
    {dtData[dtOption.field] === '' ? <FormSelect /> : dtData[dtOption.field]}
  </div>
)

export const customDefaultDate = (dtData: any, dtOption: any) => (
  <div>
    {dtData[dtOption.field] === '' ? <FormDate /> : dtData[dtOption.field]}
  </div>
)

export const customFileUploadList = (dtData: any, dtOption: any) => (
  <div className='flex flex-wrap justify-center gap-x-[16px] gap-y-[4px]'>
    {dtData[dtOption.field].length === 0 ? (
      <FormInput readOnly />
    ) : (
      dtData[dtOption.field].map((item: any, idx: any) => (
        <div className='flex items-center gap-x-[8px]' key={idx}>
          {item}
          <Button className='!p-[5px]' severity='danger' type='button' outlined>
            <IconDownload />
          </Button>
        </div>
      ))
    )}
  </div>
)

export const customFileUploadBtn = (dtData: any, dtOption: any) => (
  <div>
    <Button severity='info' type='button' outlined>
      <IconPaperClip size={14} />
      파일찾기
    </Button>
  </div>
)

export const customDefaultBadge = (dtData: any, dtOption: any) => (
  <div>
    <Badge
      className='!px-3'
      severity={dtData[dtOption.field] === '정상' ? 'success' : 'danger'}
      size='large'
      value={dtData[dtOption.field]}
    />
  </div>
)

export const cstmTmpltPaginator = {
  layout:
    'FirstPageLink PrevPageLink PageLinks NextPageLink LastPageLink RowsPerPageDropdown',
  // eslint-disable-next-line react/no-unstable-nested-components
  FirstPageLink: (options: PaginatorFirstPageLinkOptions) => {
    const { className, disabled, onClick } = options
    return (
      <button
        className={classNames(
          className,
          'user-none relative m-[4px] inline-flex h-[22px] min-w-[22px] items-center justify-center overflow-hidden rounded-none border-0 leading-none text-gray-900 outline-none ring-0 transition duration-200 focus:shadow-[0_0_0_0.1rem_rgba(0,0,0,0.1)] focus:outline-none focus:outline-offset-0 disabled:text-gray-200'
        )}
        disabled={disabled}
        type='button'
        onClick={onClick}
      >
        <span className='hidden'>First</span>
        <MdFirstPage className='h-6 w-6' />
      </button>
    )
  },
  // eslint-disable-next-line react/no-unstable-nested-components
  PrevPageLink: (options: PaginatorPrevPageLinkOptions) => {
    const { className, disabled, onClick } = options
    return (
      <button
        className={classNames(
          className,
          'user-none relative m-[4px] inline-flex h-[22px] min-w-[22px] items-center justify-center overflow-hidden rounded-none border-0 leading-none text-gray-900 outline-none ring-0 transition duration-200 focus:shadow-[0_0_0_0.1rem_rgba(0,0,0,0.1)] focus:outline-none focus:outline-offset-0 disabled:text-gray-200'
        )}
        data-pc-section='previouspagebutton'
        disabled={disabled}
        type='button'
        onClick={onClick}
      >
        <span className='hidden'>Prev</span>
        <MdKeyboardArrowLeft className='h-6 w-6' />
      </button>
    )
  },
  // eslint-disable-next-line react/no-unstable-nested-components
  NextPageLink: (options: PaginatorNextPageLinkOptions) => {
    const { className, disabled, onClick } = options
    return (
      <button
        className={classNames(
          className,
          'user-none relative m-[4px] inline-flex h-[22px] min-w-[22px] items-center justify-center overflow-hidden rounded-none border-0 leading-none text-gray-900 outline-none ring-0 transition duration-200 focus:shadow-[0_0_0_0.1rem_rgba(0,0,0,0.1)] focus:outline-none focus:outline-offset-0 disabled:text-gray-200'
        )}
        disabled={disabled}
        type='button'
        onClick={onClick}
      >
        <span className='hidden'>Next</span>
        <MdKeyboardArrowRight className='h-6 w-6' />
      </button>
    )
  },
  // eslint-disable-next-line react/no-unstable-nested-components
  LastPageLink: (options: PaginatorLastPageLinkOptions) => {
    const { className, disabled, onClick } = options
    return (
      <button
        className={classNames(
          className,
          'user-none relative m-[4px] inline-flex h-[22px] min-w-[22px] items-center justify-center overflow-hidden rounded-none border-0 leading-none text-gray-900 outline-none ring-0 transition duration-200 focus:shadow-[0_0_0_0.1rem_rgba(0,0,0,0.1)] focus:outline-none focus:outline-offset-0 disabled:text-gray-200'
        )}
        disabled={disabled}
        type='button'
        onClick={onClick}
      >
        <span className='hidden'>Last</span>
        <MdLastPage className='h-6 w-6' />
      </button>
    )
  },
}
