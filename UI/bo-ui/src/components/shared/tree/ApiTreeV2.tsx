import { IconMinus, IconPlus } from '@components/shared/icons'
import useApi, { UseApiProps } from '@hooks/shared/api/useApi'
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
  ...props
}: Props<T, D>) {
  const [nodes, setNodes] = useState<TreeNode[]>([])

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

  return (
    <div className='flex flex-1 flex-col'>
      <div className='flex flex-wrap justify-end gap-2 border border-b-0 border-grid-brd p-2'>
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
      <div className={`flex-1 ${className}`}>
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
