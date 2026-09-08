// ID - CUST_EXCEL_SET
import ifFieldInfoService from '@/core/services/customer/ifFieldInfo.service'
import ifCustInfoService from '@/core/services/customer/ifCustInfo.service'
import { IfCustInfoCommand } from '@/core/dto/customer/ifCustInfo.dto'
import {
  ApiDataTable,
  Form,
  FormField,
  FormInput,
  FormRadioGroups,
  FormRow,
  FormText,
} from '@components/index'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { useTabCustomerExcel } from '@hooks/customer/useTabCustomerExcel'
import { ColumnProps } from 'primereact/column'
import React, { useCallback, useEffect, useMemo, useState } from 'react'
import { TwDivLine, TwPgContentInner } from '@/utils/tw-list-guide'
import * as Yup from 'yup'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'

const validationSchema = Yup.object({
  headerInclYn: Yup.boolean().required(),
  skipRowCnt: Yup.number()
    .min(0, '무시행갯수는 0 이상이어야 합니다.')
    .required(),
  columnMappings: Yup.array()
    .min(1, '컬럼 매핑 정보를 1개 이상 등록해야 합니다.')
    .required(),
})

interface TabCustomerExcelProps {
  customerData: any
}

interface ColumnMapping {
  ifConfInfoId?: string
  ifFieldInfoId: string
  ifFieldNm?: string
  colIdx: number
  _uiKey?: string
}

function TabCustomerExcel({ customerData }: TabCustomerExcelProps) {
  const {
    formik,
    fieldList,
    fieldMap,
    isLoading,
    error,
    handleSave,
    handleDeleteColumns,
    isEditMode,
    selectedConfigId,
    setIsLoading,
    setSelectedConfigId,
    fetchExcelConfigs,
  } = useTabCustomerExcel({ customerData })

  // Dialog hook
  const { openDialog } = useDialog(DialogType.IfFieldMultiSelectDlg)
  const { openAlert } = useDialog(DialogType.CustomDlg)

  // Selection state (managed locally like TabCustomerSales)
  const [selectedRows, setSelectedRows] = useState<ColumnMapping[]>([])

  // 이미 추가된 필드 ID 목록 (다이얼로그에서 제외)
  const excludedFieldIds = useMemo(
    () => formik.values.columnMappings.map(m => m.ifFieldInfoId).filter(Boolean),
    [formik.values.columnMappings]
  )

  // 다이얼로그 열기 핸들러
  const handleOpenFieldDialog = useCallback(() => {
    openDialog({
      actions: {
        onSelect: (selectedFields: any[]) => {
          const maxColIdx = formik.values.columnMappings.reduce(
            (max, m) => Math.max(max, m.colIdx || 0),
            0
          )

          const newRows = selectedFields.map((field, idx) => ({
            _uiKey: `temp-${Date.now()}-${idx}`,
            ifFieldInfoId: field.ifFieldInfoId,
            ifFieldNm: field.ifFieldNm,
            colIdx: maxColIdx + idx + 1,
          }))

          formik.setFieldValue('columnMappings', [
            ...newRows,
            ...formik.values.columnMappings,
          ])
        },
      },
      data: {
        excludedFieldIds,
      },
    })
  }, [openDialog, formik, excludedFieldIds])

  // 데이터 변경 시 selection 초기화
  useEffect(() => {
    setSelectedRows([])
  }, [formik.values.columnMappings])

  // Stable handlers
  const onSelectionChange = useCallback((e: any) => {
    setSelectedRows(e.value)
  }, [])

  const performSave = useCallback(
    async ({
      modifiedRows,
      baseMappings,
    }: {
      modifiedRows: any
      baseMappings?: ColumnMapping[]
    }) => {
      // 1. updatedMappings 생성 (baseMappings가 있으면 그것을, 없으면 formik의 현재 상태를 사용)
      let updatedMappings = [
        ...(baseMappings || formik.values.columnMappings),
      ]

      // 1-1. 기존 행 수정사항 반영
      if (modifiedRows?.updatedRows && modifiedRows.updatedRows.length > 0) {
        updatedMappings = updatedMappings.map(mapping => {
          const editedRow = modifiedRows.updatedRows.find(
            (r: any) => r._uiKey === mapping._uiKey
          )
          return editedRow || mapping
        })
      }

      // 1-2. 새로 추가된 행 처리 (colIdx 자동 할당)
      if (modifiedRows?.createdRows && modifiedRows.createdRows.length > 0) {
        const maxColIdx = updatedMappings.reduce(
          (max, m) => Math.max(max, m.colIdx || 0),
          0
        )
        const existingKeys = new Set(updatedMappings.map(m => m._uiKey))
        const newRows = modifiedRows.createdRows
          .filter((r: any) => !existingKeys.has(r._uiKey))
          .map((r: any, idx: number) => ({
            ...r,
            colIdx: r.colIdx || maxColIdx + idx + 1,
          }))
        updatedMappings = [...updatedMappings, ...newRows]
      }

      // 2. 중복 필드 검증
      const ifFieldInfoIds = updatedMappings
        .map(m => m.ifFieldInfoId)
        .filter(Boolean)
      const duplicateIds = ifFieldInfoIds.filter(
        (id, index) => ifFieldInfoIds.indexOf(id) !== index
      )

      if (duplicateIds.length > 0) {
        const uniqueDuplicates = [...new Set(duplicateIds)]
        openAlert(
          '알림',
          `중복된 필드가 있습니다:\n${uniqueDuplicates.join(
            ', '
          )}\n\n각 필드는 한 번만 등록할 수 있습니다.`
        )
        return
      }

      // 2-1. 중복 열순서 검증
      const colIdxList = updatedMappings
        .map(m => m.colIdx)
        .filter(idx => idx !== undefined && idx !== null && idx !== 0)
      const duplicateColIdx = colIdxList.filter(
        (idx, index) => colIdxList.indexOf(idx) !== index
      )

      if (duplicateColIdx.length > 0) {
        const uniqueDuplicateColIdx = [...new Set(duplicateColIdx)]
        openAlert(
          '알림',
          `중복된 열순서가 있습니다:\n${uniqueDuplicateColIdx.join(
            ', '
          )}\n\n각 열순서는 고유해야 합니다.`
        )
        return
      }

      // 3. 최신 매핑 기준으로 validate (formik state 비동기 이슈 해결)
      const valuesForValidate = {
        ...formik.values,
        columnMappings: updatedMappings,
      }

      const errors = await formik.validateForm(valuesForValidate)
      if (Object.keys(errors).length > 0) {
        for (const key of Object.keys(validationSchema.fields)) {
          const k = key as keyof typeof errors
          if (errors[k]) {
            openAlert('알림', String(errors[k]))
            return
          }
        }
      }

      // 4. command 직접 생성 (updatedMappings 사용, formik.values 읽기 X)
      const command: IfCustInfoCommand = {
        custMstId: customerData.custMstId,
        custCd: customerData.custCd,
        applyStartDt: new Date().toISOString().split('T')[0],
        headerInclYn: formik.values.headerInclYn,
        skipRowCnt: formik.values.skipRowCnt,
        ifDesc: formik.values.ifDesc,
        confInfoList: updatedMappings.map((m: any, idx: number) => ({
          ifConfInfoId: m.ifConfInfoId,
          ifFieldInfoId: m.ifFieldInfoId,
          colIdx: Number(m.colIdx ?? 0) || idx + 1, // 방어 로직
        })),
      }

      // 5. API 직접 호출 (백엔드에서 이력 관리 자동 처리)
      try {
        setIsLoading(true)

        // 신규/수정 구분 없이 항상 createIfCustInfo 호출
        // 백엔드에서 이력 관리 로직에 따라 INSERT/UPDATE 자동 결정
        await ifCustInfoService.createIfCustInfo(command)
        openAlert('성공', '저장되었습니다.')

        // 저장 후 custMstId로 목록 조회 (신규/수정 공통)
        await fetchExcelConfigs()
      } catch (err: any) {
        const errorMessage =
          err?.response?.data?.detail || '저장에 실패했습니다.'
        openAlert('오류', errorMessage)
      } finally {
        setIsLoading(false)
      }
    },
    [formik, customerData, setIsLoading, fetchExcelConfigs]
  )

  // DataTable Columns
  const dtColumns: ColumnProps[] = useMemo(
    () => [
      {
        selectionMode: 'multiple',
        style: { width: '36px' },
      },
      {
        header: '필드명',
        field: 'ifFieldInfoId',
        bodyStyle: {
          paddingTop: '4px',
          paddingBottom: '4px',
          textAlign: 'left',
        },
        body: (row: ColumnMapping) => {
          const id = row.ifFieldInfoId
          if (!id) return '-'
          const fieldInfo = fieldMap[id]
          return fieldInfo
            ? `${fieldInfo.ifFieldInfoId} - ${fieldInfo.ifFieldNm}`
            : id
        },
      },
      {
        header: '열순서',
        field: 'colIdx',
        style: { width: '130px' },
        body: (row: ColumnMapping, options: any) => {
          // colIdx가 없으면 자동으로 행 번호 + 1 표시
          return row.colIdx || options.rowIndex + 1
        },
        editor: (options: any) => (
          <input
            className='p-inputtext p-component w-full'
            type='text'
            value={options.value || ''}
            onChange={e => {
              const value = e.target.value
              // 빈 값이거나 숫자만 허용
              if (value === '' || /^\d+$/.test(value)) {
                options.editorCallback(value === '' ? '' : Number(value))
              }
            }}
            onInput={e => e.stopPropagation()}
            onKeyDown={e => e.stopPropagation()}
          />
        ),
        onCellEditComplete: (e: any) => {
          const { rowIndex, newValue } = e
          const updatedMappings = formik.values.columnMappings.map((row, idx) =>
            idx === rowIndex
              ? { ...row, colIdx: newValue === '' || newValue === 0 ? rowIndex + 1 : Number(newValue) }
              : row
          )
          formik.setFieldValue('columnMappings', updatedMappings)
        },
      },
    ],
    [fieldMap, formik]
  )

  // topBtns (추가, 삭제, 저장)
  const topBtns = useMemo(
    () => [
      {
        key: 'add' as const,
        txt: '+ 추가',
        action: handleOpenFieldDialog,
        authorities: ['AU_CSM'],
      },
      {
        key: 'del' as const,
        authorities: ['AU_CSM'],
        action: async () => {
          if (
            selectedRows.length > 0 &&
            window.confirm('삭제하시겠습니까?')
          ) {
            const selectedKeys = new Set(selectedRows.map(r => r._uiKey))
            const remainingMappings = formik.values.columnMappings.filter(
              r => !selectedKeys.has(r?._uiKey)
            )

            setSelectedRows([])
            // 삭제된 데이터를 기준으로 저장 로직 호출
            await performSave({
              modifiedRows: {},
              baseMappings: remainingMappings,
            })
          }
        },
      },
      {
        key: 'save' as const,
        // ApiDataTable에서 modifiedRows를 인자로 전달하므로, 이를 performSave에 맞게 전달
        action: (modifiedRows: any) => performSave({ modifiedRows }),
        authorities: ['AU_CSM'],
      },
    ],
    [selectedRows, formik, performSave, handleOpenFieldDialog]
  )

  return (
    <TwPgContentInner>
      <Form>
        <FormRow dlClass='grid-cols-[20%_1fr]' rowType='custom'>
          <FormField label='고객코드' required>
            <FormText>{customerData?.custCd || '-'}</FormText>
          </FormField>
          <FormField label='고객명' required>
            <FormText>{customerData?.custNm || '-'}</FormText>
          </FormField>
          <FormField label='헤더여부' required>
            <FormRadioGroups
              inputData={[
                { val: '1', txt: 'Yes' },
                { val: '2', txt: 'No' },
              ]}
              name='headerInclYn'
              value={formik.values.headerInclYn ? '1' : '2'}
              onChange={e =>
                formik.setFieldValue('headerInclYn', e.value === '1')
              }
            />
          </FormField>
          <FormField label='무시행갯수' required>
            <FormInput
              type='number'
              value={String(formik.values.skipRowCnt)}
              onChange={e =>
                formik.setFieldValue('skipRowCnt', Number(e.target.value))
              }
            />
          </FormField>
          <FormField label='비고'>
            <FormInput
              name='ifDesc'
              value={formik.values.ifDesc || ''}
              onChange={e => formik.setFieldValue('ifDesc', e.target.value)}
            />
          </FormField>
        </FormRow>
      </Form>

      {/* 구분선 */}
      <TwDivLine />

      <ApiDataTable
        apiData={formik.values.columnMappings}
        columns={dtColumns}
        dataKey='_uiKey'
        emptyMessage={customEmptyMessageThin()}
        scrollHeight='470px'
        selectionMode='checkbox'
        selection={selectedRows}
        onSelectionChange={onSelectionChange}
        title='컬럼 매핑 설정'
        topBtns={topBtns}
        buttonType='datatable'
        isHideTotal
        scrollable
        loading={isLoading}
      />
    </TwPgContentInner>
  )
}

export default TabCustomerExcel
