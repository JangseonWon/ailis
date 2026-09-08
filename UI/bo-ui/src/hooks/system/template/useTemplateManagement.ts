import { FormBtn } from '@/components'
import {
  TemplateRegisterCommand,
  TemplateResponse,
  TemplateSearchParam,
  TemplateUpdateCommand,
} from '@/core/dto/system/template.dto'
import templateService from '@/core/services/system/template.service'
import { cstmClmnRowIndex } from '@components/shared/datatable/customTemplate'
import { DialogType } from '@enums/shared/common.enums'
import useApi from '@hooks/shared/api/useApi'
import useDialog from '@hooks/shared/useDialog'
import { usePageManagement } from '@hooks/shared/usePageManagement'
import { useSearchForm } from '@hooks/shared/useSearchForm'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import { ColumnProps } from 'primereact/column'
import { useCallback, useEffect, useMemo, useRef, useState } from 'react'
import { usePageDraft } from '@hooks/shared/usePageDraft'

const initialSearchValues: TemplateSearchParam = {
  tmplDivCd: undefined,
  useYn: undefined,
}

const requiredSystemCodes = ['TT', 'TRC']

export const useTemplateManagement = () => {
  const isDraftReadyRef = useRef(false)
  const { getDraft, saveDraft } = usePageDraft<{
    values: TemplateSearchParam
  }>({ version: 1 })

  const { openAlert, openConfirm } = useDialog(DialogType.CustomDlg)
  const { pageTitle } = usePageManagement('메일/SMS 템플릿 관리')

  // System Code
  const { getSystemCodeName, systemCodes } =
    useSystemCode(requiredSystemCodes)

  // State
  const [selectedTemplate, setSelectedTemplate] =
    useState<TemplateResponse | null>(null)
  const [formData, setFormData] = useState<TemplateRegisterCommand | null>(null)
  const [apiParams, setApiParams] = useState(initialSearchValues)
  const [formMode, setFormMode] = useState<'add' | 'edit'>('add')
  const keyToSelectRef = useRef<number | null>(null)
  const isManualAddRef = useRef(false)
  const refreshTableRef = useRef<(() => void) | null>(null)

  // Options
  const templateTypeOptions = useMemo(
    () =>
      (systemCodes['TT'] || [])
        .filter(code => code.useYn === true)
        .map(code => ({
          label: code.cdNm,
          value: code.cd,
        })),
    // eslint-disable-next-line react-hooks/exhaustive-deps
    [systemCodes['TT']]
  )
  const templateTypeSearchOptions = useMemo(
    () => [{ label: '전체', value: undefined }, ...templateTypeOptions],
    [templateTypeOptions]
  )
  const replacementKeywordsOptions = useMemo(
    () =>
      (systemCodes['TRC'] || [])
        .filter(code => code.useYn === true)
        .map(code => ({
          label: code.cdNm,
          value: code.cd,
          description: code.cdDesc || '',
        })),
    // eslint-disable-next-line react-hooks/exhaustive-deps
    [systemCodes['TRC']]
  )
  const useYnOptions = useMemo(
    () => [
      { label: '사용', value: true },
      { label: '미사용', value: false },
    ],
    []
  )
  const useYnSearchOptions = useMemo(
    () => [{ label: '전체', value: undefined }, ...useYnOptions],
    [useYnOptions]
  )

  const getUseYnLabel = useCallback(
    (value: boolean) => {
      return useYnOptions.find(opt => opt.value === value)?.label || ''
    },
    [useYnOptions]
  )

  //- Handlers
  const setRefreshTable = (func: () => void) => {
    refreshTableRef.current = func
  }

  // API Hooks
  const { callApi: registerApi } = useApi({
    api: templateService.registerTemplate,
    onSuccess: (newlyCreatedTemplate: TemplateResponse) => {
      openAlert('성공', '템플릿이 등록되었습니다.')
      setSelectedTemplate(newlyCreatedTemplate)
      setFormMode('edit')
      if (refreshTableRef.current) refreshTableRef.current()
    },
  })
  const { callApi: updateApi } = useApi({
    api: (params: { tmplId: number; data: TemplateUpdateCommand }) =>
      templateService.updateTemplate(params.tmplId, params.data),
    onSuccess: () => {
      openAlert('성공', '템플릿이 수정되었습니다.')
      if (refreshTableRef.current) refreshTableRef.current()
    },
  })
  const { callApi: deleteApi } = useApi({
    api: templateService.deleteTemplate,
    onSuccess: () => {
      openAlert('성공', '템플릿이 삭제되었습니다.')
      if (refreshTableRef.current) refreshTableRef.current()
      setSelectedTemplate(null)
      setFormMode('add')
      isManualAddRef.current = true
    },
  })

  // Search Form
  const onSearch = useCallback(
    (values: TemplateSearchParam) => {
      if (JSON.stringify(values) !== JSON.stringify(apiParams)) {
        setApiParams(values)
      } else {
        if (refreshTableRef.current) refreshTableRef.current()
      }
    },
    [apiParams]
  )
  const {
    values: searchParams,
    handleChange: handleSearchChange,
    setValues,
    submitForm: submitSearch,
  } = useSearchForm(initialSearchValues, onSearch)

  // eslint-disable-next-line react-hooks/exhaustive-deps
  useEffect(() => {
    const draft = getDraft()
    if (draft) {
      setValues(draft.values)
    }
    isDraftReadyRef.current = true
  }, [])

  useEffect(() => {
    if (!isDraftReadyRef.current) return
    saveDraft({ values: searchParams })
  }, [searchParams, saveDraft])

  const handleInitializeSearch = () => {
    setSelectedTemplate(null)
    setValues(initialSearchValues)
  }

  const handleSearch = () => {
    setSelectedTemplate(null)
    return submitSearch()
  }

  // Main Data Table Columns
  const dtColumns: ColumnProps[] = useMemo(
    () => [
      { header: 'NO', style: { width: '36px' }, body: cstmClmnRowIndex },
      {
        header: '템플릿 유형',
        field: 'tmplDivCd',
        style: { width: '80px' },
        body: (rowData: TemplateResponse) =>
          rowData ? getSystemCodeName('TT', rowData.tmplDivCd) : '',
      },
      { header: '템플릿명', field: 'tmplTitle' },
      {
        header: '사용여부',
        field: 'useYn',
        style: { width: '60px' },
        body: (rowData: TemplateResponse) => getUseYnLabel(rowData.useYn),
      },
    ],
    [getSystemCodeName, getUseYnLabel]
  )
  const dtColumns2: ColumnProps[] = useMemo(
    () => [
      { header: '치환문자', field: 'label', style: { width: '90px' } },
      {
        header: '치환문자예약어',
        field: 'value',
        style: { width: '130px' },
        body: rowData => `#${rowData.value}#`,
      },
      { header: '설명', field: 'description' },
    ],
    []
  )

  // Form and Table Handlers
  useEffect(() => {
    if (formMode === 'edit' && selectedTemplate) {
      setFormData({
        tmplDivCd: selectedTemplate.tmplDivCd,
        tmplTitle: selectedTemplate.tmplTitle,
        tmplCont: selectedTemplate.tmplCont,
        useYn: selectedTemplate.useYn,
      })
    } else {
      setFormData({
        tmplDivCd: templateTypeOptions[0]?.value || '',
        tmplTitle: '',
        tmplCont: '',
        useYn: true,
      })
    }
  }, [formMode, selectedTemplate, templateTypeOptions])

  const handleTemplateSelect = useCallback((e: any) => {
    setSelectedTemplate(e.value)
    setFormMode('edit')
  }, [])

  const handleTemplatesLoaded = useCallback(
    (templates: TemplateResponse[]) => {
      if (templates && templates.length > 0) {
        if (keyToSelectRef.current) {
          const templateToSelect = templates.find(
            t => t.tmplId === keyToSelectRef.current
          )
          setSelectedTemplate(templateToSelect || templates[0])
          keyToSelectRef.current = null // Reset ref
          setFormMode('edit') // Set to edit mode only if an item is selected
        } else if (
          !selectedTemplate &&
          formMode === 'add' &&
          !isManualAddRef.current
        ) {
          setSelectedTemplate(templates[0])
          setFormMode('edit') // Set to edit mode if first item is selected
        } else if (selectedTemplate) {
          setFormMode('edit') // If an item is already selected, ensure formMode is 'edit'
        } else {
          setFormMode('add') // If no item is selected, stay in 'add' mode
        }
      } else {
        setSelectedTemplate(null)
        setFormMode('add')
      }
      isManualAddRef.current = false
    },
    [formMode, selectedTemplate]
  )

  const handleFormChange = (
    e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>
  ) => {
    const { name, value } = e.target
    setFormData(prev => (prev ? { ...prev, [name]: value } : null))
  }

  const handleFormSelectChange = (name: string, value: any) => {
    setFormData(prev => (prev ? { ...prev, [name]: value } : null))
  }

  const handleAdd = useCallback(() => {
    setSelectedTemplate(null)
    setFormMode('add')
    isManualAddRef.current = true
  }, [])

  const handleDelete = useCallback(() => {
    if (selectedTemplate) {
      openConfirm('확인', '선택한 템플릿을 삭제하시겠습니까?', async () => {
        deleteApi(selectedTemplate.tmplId)
      })
    }
  }, [selectedTemplate, openConfirm, deleteApi])

  const handleSave = () => {
    if (formData) {
      if (formMode === 'edit' && selectedTemplate && selectedTemplate.tmplId) {
        keyToSelectRef.current = selectedTemplate.tmplId
        updateApi({ tmplId: selectedTemplate.tmplId, data: formData })
      } else {
        registerApi(formData)
      }
    }
  }

  // Button Lists
  const topBtns: FormBtn[] = useMemo(
    () => [
      { key: 'add', action: handleAdd, authorities: ['AU_SMM'] },
      {
        key: 'del',
        action: handleDelete,
        disabled: !selectedTemplate,
        authorities: ['AU_SMM'],
      },
    ],
    [selectedTemplate, handleAdd, handleDelete]
  )

  const formBtns: FormBtn[] = useMemo(
    () => [
      {
        key: 'save',
        action: handleSave,
        disabled: !formData,
        authorities: ['AU_SMM'],
      },
    ],
    [formData, handleSave]
  )

  return {
    pageTitle,
    searchParams,
    apiParams,
    handleSearchChange,
    handleInitializeSearch,
    submitSearch,
    dtColumns,
    dtColumns2,
    smsEmailTmplMgmtService: templateService,
    selectedTemplate,
    handleTemplateSelect,
    handleTemplatesLoaded,
    topBtns,
    formBtns,
    formData,
    formMode,
    handleFormChange,
    handleFormSelectChange,
    templateTypeOptions,
    templateTypeSearchOptions,
    useYnOptions,
    useYnSearchOptions,
    setRefreshTable,
    replacementKeywordsOptions,
    handleSearch,
  }
}
