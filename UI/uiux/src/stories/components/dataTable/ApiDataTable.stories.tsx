import { TempData } from '@/pages/temp/temp.constants'
import {
  cstmClmnRowIndex,
  customEmptyMessage,
  customEmptyMessageThin,
} from '@components/datatable/customTemplate'
import { ApiDataTable } from '@components/index'
import type { Meta, StoryObj } from '@storybook/react'
import React from 'react'

const meta = {
  title: 'Component/DataTable/ApiDataTable',
  component: ApiDataTable,
  parameters: {
    layout: 'padded',
    docs: {
      subtitle: '테이블',
      description: {
        component: `
- <a href='https://primereact.org/datatable/' target='_blank'>prime-react > datatable</a> 참조

\`\`\`js
import { ApiDataTable } from '@components/index';
\`\`\`
        `,
      },
    },
  },
  argTypes: {
    title: {
      description: '테이블 타이틀',
    },
    isPaginator: {
      description: '페이지네이션 여부',
    },
    scrollable: {
      description: '세로 스크롤 여부',
    },
    isHideTotal: {
      description: 'Total 숨김 여부',
    },
    topBtns: {
      description: '테이블 상단 버튼',
    },
    scrollHeight: {
      description: '테이블 높이 지정 (px 단위)',
    },
    selectionMode: {
      description: '테이블 선택 모드',
      control: 'select',
      options: ['checkbox', 'radiobutton', 'single', 'multiple', null],
    },
  },
  args: {
    title: '',
    isPaginator: false,
    scrollable: false,
    isHideTotal: false,
    topBtns: [],
    scrollHeight: '',
    selectionMode: null,
    columns: [
      {
        header: 'Columns01',
        field: 'columns01',
        style: { width: '100px' },
      },
      {
        header: 'Columns02',
        field: 'columns02',
        style: { width: '120px' },
      },
      {
        header: 'Columns03',
        field: 'columns03',
        style: { width: '120px' },
      },
      {
        header: 'Columns04',
        field: 'columns04',
        style: { width: '60px' },
      },
    ],
    apiData: {
      getData(): TempData[] {
        return [
          {
            id: '1000',
            columns01: '데이터 01',
            columns02: '데이터 02',
            columns03: '데이터 03',
            columns04: '데이터 04',
          },
          {
            id: '1001',
            columns01: '데이터 01',
            columns02: '데이터 02',
            columns03: '데이터 03',
            columns04: '데이터 04',
          },
          {
            id: '1002',
            columns01: '데이터 01',
            columns02: '데이터 02',
            columns03: '데이터 03',
            columns04: '데이터 04',
          },
          {
            id: '1003',
            columns01: '데이터 01',
            columns02: '데이터 02',
            columns03: '데이터 03',
            columns04: '데이터 04',
          },
          {
            id: '1004',
            columns01: '데이터 01',
            columns02: '데이터 02',
            columns03: '데이터 03',
            columns04: '데이터 04',
          },
          {
            id: '1005',
            columns01: '데이터 01',
            columns02: '데이터 02',
            columns03: '데이터 03',
            columns04: '데이터 04',
          },
          {
            id: '1006',
            columns01: '데이터 01',
            columns02: '데이터 02',
            columns03: '데이터 03',
            columns04: '데이터 04',
          },
          {
            id: '1007',
            columns01: '데이터 01',
            columns02: '데이터 02',
            columns03: '데이터 03',
            columns04: '데이터 04',
          },
          {
            id: '1008',
            columns01: '데이터 01',
            columns02: '데이터 02',
            columns03: '데이터 03',
            columns04: '데이터 04',
          },
          {
            id: '1009',
            columns01: '데이터 01',
            columns02: '데이터 02',
            columns03: '데이터 03',
            columns04: '데이터 04',
          },
          {
            id: '1010',
            columns01: '데이터 01',
            columns02: '데이터 02',
            columns03: '데이터 03',
            columns04: '데이터 04',
          },
          {
            id: '1011',
            columns01: '데이터 01',
            columns02: '데이터 02',
            columns03: '데이터 03',
            columns04: '데이터 04',
          },
          {
            id: '1012',
            columns01: '데이터 01',
            columns02: '데이터 02',
            columns03: '데이터 03',
            columns04: '데이터 04',
          },
          {
            id: '1013',
            columns01: '데이터 01',
            columns02: '데이터 02',
            columns03: '데이터 03',
            columns04: '데이터 04',
          },
          {
            id: '1014',
            columns01: '데이터 01',
            columns02: '데이터 02',
            columns03: '데이터 03',
            columns04: '데이터 04',
          },
          {
            id: '1015',
            columns01: '데이터 01',
            columns02: '데이터 02',
            columns03: '데이터 03',
            columns04: '데이터 04',
          },
          {
            id: '1016',
            columns01: '데이터 01',
            columns02: '데이터 02',
            columns03: '데이터 03',
            columns04: '데이터 04',
          },
        ]
      },
      getDtData() {
        return Promise.resolve(this.getData().slice(0, 20))
      },
    },
  },
  tags: ['autodocs'],
} satisfies Meta<typeof ApiDataTable>

export default meta
type Story = StoryObj<typeof meta>

export const Default: Story = {
  tags: ['!autodocs'],
  render: function Render({ ...args }) {
    return <ApiDataTable {...args} />
  },
}

export const Title: Story = {
  args: {
    title: '타이틀',
  },
  render: function Render({ ...args }) {
    return <ApiDataTable {...args} />
  },
}

export const IsPaginator: Story = {
  args: {
    title: '페이지네이션',
    isPaginator: true,
  },
  render: function Render({ ...args }) {
    return <ApiDataTable {...args} />
  },
}

export const Scrollable: Story = {
  args: {
    title: '스크롤',
    scrollHeight: '300px',
  },
  render: function Render({ ...args }) {
    return <ApiDataTable {...args} />
  },
}

export const IsHideTotal: Story = {
  args: {
    title: 'Total 숨김',
    isHideTotal: true,
  },
  render: function Render({ ...args }) {
    return <ApiDataTable {...args} />
  },
}

export const Checkbox: Story = {
  args: {
    columns: [
      { selectionMode: 'multiple', style: { width: '36px' } },
      {
        header: 'Columns01',
        field: 'columns01',
      },
      {
        header: 'Columns02',
        field: 'columns02',
      },
    ],
    selectionMode: 'checkbox',
    title: '체크박스',
    isPaginator: true,
  },
  render: function Render({ ...args }) {
    return <ApiDataTable {...args} dataKey='id' />
  },
}

export const Radio: Story = {
  args: {
    columns: [
      { header: '선택', selectionMode: 'single', style: { width: '36px' } },
      {
        header: 'Columns01',
        field: 'columns01',
      },
      {
        header: 'Columns02',
        field: 'columns02',
      },
    ],
    selectionMode: 'radiobutton',
    title: '라디오버튼',
    isPaginator: true,
  },
  render: function Render({ ...args }) {
    return <ApiDataTable {...args} />
  },
}

export const Index: Story = {
  args: {
    columns: [
      {
        header: 'NO',
        style: { width: '40px' },
        body: cstmClmnRowIndex,
      },
      {
        header: 'Columns01',
        field: 'columns01',
      },
      {
        header: 'Columns02',
        field: 'columns02',
      },
    ],
    title: '순번표기',
    isPaginator: true,
  },
  render: function Render({ ...args }) {
    return <ApiDataTable {...args} />
  },
}

export const CustomEmptyMessage: Story = {
  args: {
    apiData: {
      getData(): TempData[] {
        return []
      },
      getDtData() {
        return Promise.resolve(this.getData().slice(0, 20))
      },
    },
    title: '큰 메세지',
    emptyMessage: customEmptyMessage('데이터가 없습니다.'),
    isHideTotal: true,
  },
  render: function Render({ ...args }) {
    return <ApiDataTable {...args} />
  },
}

export const CustomEmptyMessageThin: Story = {
  args: {
    apiData: {
      getData(): TempData[] {
        return []
      },
      getDtData() {
        return Promise.resolve(this.getData().slice(0, 20))
      },
    },
    title: '작은 메세지',
    emptyMessage: customEmptyMessageThin('데이터가 없습니다.'),
    isHideTotal: true,
  },
  render: function Render({ ...args }) {
    return <ApiDataTable {...args} />
  },
}
