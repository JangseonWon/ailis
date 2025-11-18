import { createSlice } from '@reduxjs/toolkit'

export type PgAuthType = '내부관리자' | '검진기관' | '고객사'

interface TempDataStore {
  deployDomain: string
  tempSelectData: { txt: string; val: string }[]
  tempCheckboxData: { txt: string; val: string }[]
  tempCheckboxData2: { txt: string; val: string }[]
  tempRadioData: { txt: string; val: string }[]
  tempStoreGridData: {
    columns01: string
    columns02: string
    columns03: string
    columns04: string
    columns05: string
    columns051: string
    columns052: string
    columns06: string
  }[]
}

const initialState: { value: TempDataStore } = {
  value: {
    deployDomain: 'https://pub-lfchk-bo.netlify.app',
    tempSelectData: [
      {
        txt: '옵션 01',
        val: 'select01',
      },
      {
        txt: '옵션 02',
        val: 'select02',
      },
    ],
    tempCheckboxData: [
      {
        txt: '체크박스01',
        val: 'checkbox01',
      },
      {
        txt: '체크박스02',
        val: 'checkbox02',
      },
    ],
    tempCheckboxData2: [
      {
        txt: '체크박스01',
        val: 'checkbox01',
      },
      {
        txt: '체크박스02',
        val: 'checkbox02',
      },
      {
        txt: '체크박스03',
        val: 'checkbox03',
      },
      {
        txt: '체크박스04',
        val: 'checkbox04',
      },
    ],
    tempRadioData: [
      {
        txt: '라디오버튼01',
        val: 'radio01',
      },
      {
        txt: '라디오버튼02',
        val: 'radio02',
      },
      {
        txt: '라디오버튼03',
        val: 'radio03',
      },
      {
        txt: '라디오버튼04',
        val: 'radio04',
      },
    ],
    tempStoreGridData: [
      {
        columns01: '데이터 01',
        columns02: '데이터 02',
        columns03: '데이터 03',
        columns04: '데이터 04',
        columns05: '1234',
        columns051: '5678',
        columns052: '9012',
        columns06: '데이터 06',
      },
      {
        columns01: '데이터 01',
        columns02: '데이터 02',
        columns03: '데이터 03',
        columns04: '데이터 04',
        columns05: '1234',
        columns051: '5678',
        columns052: '9012',
        columns06: '데이터 06',
      },
    ],
  },
}

export const tempDataStoreSlice = createSlice({
  name: 'tempDataStore',
  initialState,
  reducers: {
    setState: (state, action) => {},
  },
})

export const { setState } = tempDataStoreSlice.actions

export const { reducer } = tempDataStoreSlice
