import { FormAutoInput } from '@/components'
import { HeaderParams } from '@/core/dto/shared/shared.dto'
import { IconMinus, IconPlus } from '@components/shared/icons'
import useApi, { UseApiProps } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'
import { Button } from 'primereact/button'
import { Tree, TreeExpandedKeysType, TreeNodeClickEvent } from 'primereact/tree'
import { TreeNode } from 'primereact/treenode'
import React, {
  useCallback,
  useEffect,
  useImperativeHandle,
  useState,
} from 'react'

export interface ApiTreeRef {
  expandAll: () => void
  collapseAll: () => void
}

interface Props<T, D> extends UseApiProps<T, D[]> {
  params: T
  tempData?: D[]
  allowApiCall?: boolean
  checkOnlyChild?: boolean
  converter: (from: D) => any
  title?: string
  treeTopFullBox?: React.ReactNode
  treeTopLeftBox?: React.ReactNode
  treeTopRightBox?: React.ReactNode
  onNodeClick?: (event: TreeNodeClickEvent) => void
  className?: string
  gridHeight?: string
  selectionMode?: 'single' | 'multiple' | 'checkbox'
  refreshTrigger?: number
  selectedNodeKey?: any
  // Controlled mode props (optional)
  expandedKeys?: TreeExpandedKeysType
  onExpandedKeysChange?: (keys: TreeExpandedKeysType) => void
  // Ref for exposing methods
  treeRef?: React.Ref<ApiTreeRef>
  isSearch?: boolean
  // Search props (FormAutoInput related)
  searchApiService?: (
    params: any,
    headerParams?: HeaderParams
  ) => Promise<AxiosResponse<any[]>>
  searchValue?: string
  onSearchChange?: (e: { value: string; selectedItem?: any }) => void
  searchParamKey?: string
  searchPlaceholder?: string
  searchMinLength?: number
  searchDebounceTime?: number
  searchAdditionalParams?: Record<string, any>
  searchDisplayField?: string
  searchItemTemplate?: (item: any) => React.ReactNode
  searchValueExtractor?: (displayValue: string) => string
}

function ApiTree<T, D>({
  api,
  params,
  onSuccess,
  onError,
  onComplete,
  tempData,
  allowApiCall = true,
  converter,
  title,
  treeTopFullBox,
  treeTopLeftBox,
  treeTopRightBox,
  className,
  onNodeClick,
  gridHeight,
  selectionMode,
  refreshTrigger,
  selectedNodeKey,
  expandedKeys: controlledExpandedKeys,
  onExpandedKeysChange,
  treeRef,
  isSearch = false,
  searchApiService,
  searchValue,
  onSearchChange,
  searchParamKey,
  searchPlaceholder,
  searchMinLength,
  searchDebounceTime,
  searchAdditionalParams,
  searchDisplayField,
  searchItemTemplate,
  searchValueExtractor,
  ...props
}: Props<T, D>) {
  const [nodes, setNodes] = useState<TreeNode[]>([])
  const treeContainerRef = React.useRef<HTMLDivElement>(null)
  const [shouldScrollToSelected, setShouldScrollToSelected] = useState(false)

  // Uncontrolled mode를 위한 내부 상태
  const [internalExpandedKeys, setInternalExpandedKeys] =
    useState<TreeExpandedKeysType>({
      '0': true,
      '0-0': true,
    })

  // Controlled 모드 여부 확인
  const isControlled = controlledExpandedKeys !== undefined

  // 실제 사용할 값과 setter
  const expandedKeys = isControlled
    ? controlledExpandedKeys
    : internalExpandedKeys
  const setExpandedKeys = (keys: TreeExpandedKeysType) => {
    if (isControlled) {
      onExpandedKeysChange?.(keys)
    } else {
      setInternalExpandedKeys(keys)
    }
  }

  const convertDataToTreeNodes = (data: D[]): TreeNode[] =>
    data.map(item => converter(item))

  // 재귀적으로 노드와 그 자식들을 모두 펼치는 함수
  const expandNode = useCallback(
    (node: TreeNode, _expandedKeys: TreeExpandedKeysType) => {
      if (node.children && node.children.length && node.key !== undefined) {
        _expandedKeys[node.key] = true
        node.children.forEach(child => expandNode(child, _expandedKeys))
      }
    },
    []
  )

  // 모든 노드 펼치기
  const expandAll = useCallback(() => {
    const _expandedKeys: TreeExpandedKeysType = {}
    nodes.forEach(node => expandNode(node, _expandedKeys))
    setExpandedKeys(_expandedKeys)
  }, [nodes, expandNode])

  // 모든 노드 접기
  const collapseAll = useCallback(() => {
    setExpandedKeys({})
  }, [])

  // Ref를 통해 외부에서 사용할 수 있도록 expose
  useImperativeHandle(
    treeRef,
    () => ({
      expandAll,
      collapseAll,
    }),
    [expandAll, collapseAll]
  )

  const { callApi } = useApi<T, D[]>({
    api,
    onSuccess: (data: D[]) => {
      setNodes(convertDataToTreeNodes(data))
      if (onSuccess) onSuccess(data)
    },
    onError,
    onComplete,
  })

  useEffect(() => {
    if (allowApiCall) callApi(params)
  }, [params, refreshTrigger])

  // 검색으로 선택된 노드로 스크롤 (플래그가 true일 때만)
  useEffect(() => {
    if (
      shouldScrollToSelected &&
      selectedNodeKey &&
      expandedKeys &&
      Object.keys(expandedKeys).length > 0 &&
      treeContainerRef.current
    ) {
      const scrollToSelectedNode = () => {
        const wrapper = treeContainerRef.current
        const treeElement = wrapper?.querySelector('.p-tree') as HTMLElement

        // 방법 1: 선택된 노드는 p-highlight 클래스를 가짐
        let nodeElement = treeElement?.querySelector(
          '.p-treenode.p-highlight'
        ) as HTMLElement

        // 방법 2: aria-selected="true"로 찾기
        if (!nodeElement) {
          nodeElement = treeElement?.querySelector(
            '[aria-selected="true"]'
          ) as HTMLElement
        }

        if (nodeElement && treeElement) {
          // 노드를 중앙에 위치시키기 위한 스크롤 위치 계산
          const treeRect = treeElement.getBoundingClientRect()
          const nodeRect = nodeElement.getBoundingClientRect()

          // 현재 스크롤 위치 기준으로 계산
          const nodeTop = nodeRect.top - treeRect.top + treeElement.scrollTop
          const scrollTop = nodeTop - treeRect.height / 2 + nodeRect.height / 2

          treeElement.scrollTo({
            top: scrollTop,
            behavior: 'smooth',
          })

        }
      }

      // 트리 펼치기 애니메이션이 완료될 때까지 충분한 시간 대기
      setTimeout(() => {
        scrollToSelectedNode()
        // 플래그 리셋
        setShouldScrollToSelected(false)
      }, 500) // 트리 펼치기 애니메이션이 완전히 끝날 시간
    }
  }, [shouldScrollToSelected, selectedNodeKey, expandedKeys])

  // 검색 선택 시 트리 펼치기 + 스크롤 플래그 설정
  const handleSearchChange = useCallback(
    (e: { value: string; selectedItem?: any }) => {
      if (e.selectedItem) {
        expandAll()
        // 검색으로 인한 확장임을 표시
        setShouldScrollToSelected(true)
      }
      onSearchChange?.(e)
    },
    [expandAll, onSearchChange]
  )

  return (
    <div className='flex flex-1 flex-col'>
      <div className='flex flex-wrap justify-end gap-2 border border-b-0 border-grid-brd p-2'>
        {isSearch && (
          <FormAutoInput
            additionalParams={searchAdditionalParams}
            apiService={searchApiService}
            debounceTime={searchDebounceTime}
            displayField={searchDisplayField}
            itemTemplate={searchItemTemplate}
            minSearchLength={searchMinLength}
            placeholder={searchPlaceholder}
            searchParamKey={searchParamKey}
            value={searchValue}
            valueExtractor={searchValueExtractor}
            onChange={handleSearchChange}
          />
        )}
        <Button
          className='!p-[5px]'
          severity='danger'
          outlined
          onClick={expandAll}
        >
          <IconPlus size={16} />
        </Button>
        <Button
          className='!p-[5px]'
          severity='danger'
          outlined
          onClick={collapseAll}
        >
          <IconMinus size={16} />
        </Button>
      </div>
      <div ref={treeContainerRef} className={`flex-1 ${className}`}>
        <Tree
          className='cn-scrollbar-custom overflow-auto'
          emptyMessage='조회 결과가 없습니다.'
          expandedKeys={expandedKeys}
          selectionKeys={selectedNodeKey}
          selectionMode={selectionMode || 'single'}
          value={nodes}
          onNodeClick={onNodeClick}
          onToggle={e => setExpandedKeys(e.value)}
        />
      </div>
    </div>
  )
}

export default React.memo(ApiTree) as typeof ApiTree
