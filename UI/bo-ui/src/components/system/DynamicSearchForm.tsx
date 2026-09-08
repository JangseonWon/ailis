import { BzStndConfType } from '@/core/dto/system/businessCode.dto'
import {
  Form,
  FormDate,
  FormField,
  FormInput,
  FormRow,
  FormSelect,
  SearchFormBtns,
} from '@components/index'
import { useReferenceData } from '@hooks/shared/useReferenceData'
import { useSearchForm } from '@hooks/shared/useSearchForm'
import useSystemCodeStore from '@store/useSystemCodeStore'
import { Checkbox } from 'primereact/checkbox'
import { useCallback, useEffect, useMemo } from 'react'

interface DynamicSearchFormProps {
  confVal?: BzStndConfType[]
  onSearch: (searchParams: Record<string, any>) => void
  onReset?: () => void
}

interface SearchField {
  name: string
  label: string
  type: string
  size?: number
  systemCodeCd?: string
}

// 개별 필드 컴포넌트 (makeCodeOptions를 props로 받음)
const FieldInput = ({
  field,
  value,
  onChange,
  makeCodeOptions,
}: {
  field: SearchField
  value: any
  onChange: (e: any) => void
  makeCodeOptions: (cateCd: string) => any[]
}) => {
  const { name, type, systemCodeCd } = field

  // makeCodeOptions는 일반 함수이므로 안전하게 호출 가능
  const options = systemCodeCd ? makeCodeOptions(systemCodeCd) : []

  const handleSelectChange = (e: any) => {
    onChange({ target: { name, value: e.value } })
  }

  // 1. Boolean (Checkbox) - BSDT_CB
  if (type === 'BSDT_CB') {
    return (
      <Checkbox
        checked={value === true}
        onChange={e => onChange({ target: { name, value: e.checked } })}
      />
    )
  }

  // 2. 시스템코드 (Select) - BSDT_SC
  if (type === 'BSDT_SC' && systemCodeCd) {
    return (
      <FormSelect
        name={name}
        value={value}
        options={options}
        onChange={handleSelectChange}
        optionLabel='label'
        optionValue='value'
        showClear
        placeholder='선택하세요'
      />
    )
  }

  // 3. 기준정보 (Select) - BSDT_SI 및 하위 타입
  if (type.startsWith('BSDT_SI') && systemCodeCd) {
    return (
      <FormSelect
        name={name}
        value={value}
        options={options}
        onChange={handleSelectChange}
        optionLabel='label'
        optionValue='value'
        showClear
        placeholder='선택하세요'
      />
    )
  }

  // 4. 날짜 (Date Picker) - BSDT_DT
  if (type === 'BSDT_DT') {
    return (
      <FormDate
        name={name}
        value={value}
        onChange={onChange}
        showIcon
        placeholder='날짜 선택'
      />
    )
  }

  // 5. 숫자 (Number Input) - BSDT_NO
  if (type === 'BSDT_NO') {
    return (
      <FormInput
        name={name}
        type='number'
        value={value || ''}
        onChange={onChange}
        placeholder='숫자 입력'
      />
    )
  }

  // 6. 기본: 텍스트 (Text Input) - BSDT_TX 또는 기타
  return (
    <FormInput
      name={name}
      value={value || ''}
      onChange={onChange}
      placeholder='검색어 입력'
    />
  )
}

/* ============================================
 * 사용 방법:
 * - confVal의 searchable: true인 컬럼별로 개별 검색 필드 생성
 * - itemVal01, itemVal02 등으로 AND 조건 검색 가능
 * - 백엔드 BzValSearchParam에 개별 필드 추가 필요
 * ============================================
 */
const DynamicSearchForm = ({
  confVal,
  onSearch,
  onReset,
}: DynamicSearchFormProps) => {
  // searchable한 필드 추출 및 정렬
  const searchableFields = useMemo(() => {
    if (!confVal) return []

    const activeColumns = confVal
      .filter(col => col.useYn)
      .sort((a, b) => a.orderNum - b.orderNum)

    return activeColumns
      .map((col, index): SearchField | null => {
        if (!col.searchable) return null

        const fieldName = `itemVal${String(index + 1).padStart(2, '0')}`

        // 시스템코드/기준정보 타입은 그 자체가 카테고리 코드
        let systemCodeCd: string | undefined
        if (col.type.startsWith('BSDT_SC') || col.type.startsWith('BSDT_SI')) {
          systemCodeCd = col.type
        }

        return {
          name: fieldName,
          label: col.colName,
          type: col.type,
          size: col.size,
          systemCodeCd, // BSDT_SC_* 또는 BSDT_SI_*
        }
      })
      .filter((field): field is SearchField => field !== null)
  }, [confVal])

  // 필요한 시스템코드 목록 추출
  const requiredSystemCodes = useMemo(() => {
    return searchableFields
      .filter(field => field.systemCodeCd?.startsWith('BSDT_SC'))
      .map(field => field.systemCodeCd)
      .filter((code): code is string => code !== undefined)
      .filter((code, index, self) => self.indexOf(code) === index) // 중복 제거
  }, [searchableFields])

  // 필요한 기준정보 타입 추출
  const requiredReferenceTypes = useMemo(() => {
    return searchableFields
      .filter(field => field.systemCodeCd?.startsWith('BSDT_SI'))
      .map(field => field.systemCodeCd)
      .filter((code): code is string => code !== undefined)
      .filter((code, index, self) => self.indexOf(code) === index) // 중복 제거
  }, [searchableFields])

  // 시스템코드 로드
  const { getSystemCodes, makeCodeOptions: makeSystemCodeOptions } =
    useSystemCodeStore()

  useEffect(() => {
    if (requiredSystemCodes.length > 0) {
      getSystemCodes(['BSDT', ...requiredSystemCodes])
    }
  }, [requiredSystemCodes, getSystemCodes])

  // 기준정보 데이터 로드
  const { loadReferenceData, makeReferenceOptions } = useReferenceData()

  useEffect(() => {
    if (requiredReferenceTypes.length > 0) {
      loadReferenceData(requiredReferenceTypes)
    }
  }, [requiredReferenceTypes, loadReferenceData])

  // 통합 옵션 생성 함수
  const makeCodeOptions = useCallback(
    (type: string) => {
      // 시스템코드 타입
      if (type.startsWith('BSDT_SC')) {
        return makeSystemCodeOptions(type)
      }
      // 기준정보 타입
      else if (type.startsWith('BSDT_SI')) {
        return makeReferenceOptions(type)
      }
      // 기타
      return []
    },
    [makeSystemCodeOptions, makeReferenceOptions]
  )

  // 초기 검색 값 생성
  const initialSearchValues = useMemo(() => {
    const values: Record<string, any> = {}
    searchableFields.forEach(field => {
      if (field.type === 'BSDT_CB') {
        values[field.name] = undefined
      } else if (field.type === 'BSDT_SC' || field.type === 'BSDT_SI') {
        values[field.name] = undefined // selectbox는 undefined
      } else {
        values[field.name] = ''
      }
    })
    return values
  }, [searchableFields])

  const { values, handleChange, submitForm, setValues } = useSearchForm(
    initialSearchValues,
    params => {
      onSearch(params)
    }
  )

  const handleInitialize = () => {
    setValues(initialSearchValues)
    if (onReset) {
      onReset()
    }
  }


  // 검색 가능한 필드가 없을 때
  if (searchableFields.length === 0) {
    return (
      <div style={{ padding: '20px', color: '#999', textAlign: 'center' }}>
        검색 가능한 필드가 없습니다.
      </div>
    )
  }

  return (
    <>
      <Form>
        <FormRow rowType='half'>
          {searchableFields.map(field => (
            <FormField key={field.name} label={field.label}>
              <FieldInput
                field={field}
                value={values[field.name]}
                onChange={handleChange}
                makeCodeOptions={makeCodeOptions}
              />
            </FormField>
          ))}
        </FormRow>
      </Form>

      <SearchFormBtns initialize={handleInitialize} submitForm={submitForm} />
    </>
  )
}

export default DynamicSearchForm
