type AutoInputChangeEvent = {
  value: string
  selectedItem?: Record<string, any>
}

type SetFieldValue = (field: string, value: any) => void

interface IdNmAutoCompleteOptions {
  setDisplay: (display: string) => void
  setFieldValue: SetFieldValue
  idField: string
  nmField?: string
  keywordField: string
  selectedIdKey?: string
  selectedNmKey?: string
  keywordClearValue?: any
  emptyValue?: any
}

export const handleIdNmAutoCompleteChange = (
  e: AutoInputChangeEvent,
  {
    setDisplay,
    setFieldValue,
    idField,
    nmField,
    keywordField,
    selectedIdKey = idField,
    selectedNmKey = nmField,
    keywordClearValue = '',
    emptyValue = '',
  }: IdNmAutoCompleteOptions
) => {
  if (e.selectedItem) {
    const selectedId = e.selectedItem[selectedIdKey]
    const selectedNm = selectedNmKey
      ? e.selectedItem[selectedNmKey]
      : undefined

    if (selectedNm !== undefined && selectedNm !== null && `${selectedNm}` !== '') {
      setDisplay(`${selectedId} - ${selectedNm}`)
    } else {
      setDisplay(String(selectedId ?? ''))
    }

    setFieldValue(keywordField, keywordClearValue)
    if (nmField) {
      setFieldValue(nmField, selectedNm ?? emptyValue)
    }
    setFieldValue(idField, selectedId)
    return
  }

  setDisplay(e.value)
  setFieldValue(keywordField, e.value)
  if (nmField) {
    setFieldValue(nmField, emptyValue)
  }
  setFieldValue(idField, emptyValue)
}
