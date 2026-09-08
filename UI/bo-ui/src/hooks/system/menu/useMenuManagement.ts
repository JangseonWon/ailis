import {
  MenuCreateCommand,
  MenuDetailResponse,
  MenuTreeNode,
  MenuUpdateCommand,
} from '@/core/dto/system/menu.dto'
import menuService from '@/core/services/system/menu.service'
import { DialogType } from '@enums/shared/common.enums'
import useApi from '@hooks/shared/api/useApi'
import useDialog from '@hooks/shared/useDialog'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import { usePageHistoryStore } from '@store/usePageHistoryStore'
import { useLocation } from 'react-router-dom'
import { TreeExpandedKeysType } from 'primereact/tree'
import { TreeNode } from 'primereact/treenode'
import { useCallback, useEffect, useMemo, useState } from 'react'
import { FormBtn } from '@/components/shared/button/FormBtns'

export const useMenuManagement = () => {
  const { pathname } = useLocation()
  const { pageHistoryUpdate } = usePageHistoryStore()
  const [selectedMenu, setSelectedMenu] = useState<MenuTreeNode | null>(
    null
  )
  const [refreshKey, setRefreshKey] = useState(0)
  const [keyToSelect, setKeyToSelect] = useState<string | null>(null)
  const [expandedKeys, setExpandedKeys] = useState<TreeExpandedKeysType>({})
  const [treeData, setTreeData] = useState<MenuTreeNode[]>([])

  const { getSystemCodeName } = useSystemCode(['AU'])

  const MenuDetailDlg = useDialog(DialogType.MenuDetailDlg)

  const { callApi: createMenu } = useApi({
    api: menuService.createMenu,
    onSuccess: (newlyCreatedMenu: MenuDetailResponse) => {
      setKeyToSelect(newlyCreatedMenu.menuId)
      setRefreshKey(prev => prev + 1)
    },
    onError: err => {
      openAlert('오류', err.response?.data?.message || '메뉴 생성에 실패했습니다.')
    },
  })

  const { callApi: updateMenu } = useApi({
    api: (params: MenuUpdateCommand & { menuId: string }) => {
      const { menuId, ...data } = params
      return menuService.updateMenu(menuId, data)
    },
    onSuccess: () => {
      setRefreshKey(prev => prev + 1)
    },
  })

  const { callApi: deleteMenu } = useApi({
    api: menuService.deleteMenu,
    onSuccess: () => {
      setRefreshKey(prev => prev + 1)
      setSelectedMenu(null)
    },
  })

  const convertToTreeObj = useCallback((apiData: MenuTreeNode): TreeNode => {
    const treeNode: TreeNode = {
      key: apiData.menuId,
      label: apiData.menuNm,
      data: apiData,
    }

    if (apiData.children && apiData.children.length > 0) {
      treeNode.children = apiData.children.map(child => convertToTreeObj(child))
    }

    return treeNode
  }, [])

  const findNodeByKey = useCallback(
    (nodes: MenuTreeNode[], key: string): MenuTreeNode | null => {
      for (const node of nodes) {
        if (node.menuId === key) {
          return node
        }
        if (node.children) {
          const found = findNodeByKey(node.children, key)
          if (found) {
            return found
          }
        }
      }
      return null
    },
    []
  )

  const findPathToNode = useCallback(
    (nodes: MenuTreeNode[], key: string, path: string[]): string[] | null => {
      for (const node of nodes) {
        const currentPath = [...path, node.menuId]
        if (node.menuId === key) {
          return currentPath
        }
        if (node.children) {
          const result = findPathToNode(node.children, key, currentPath)
          if (result) {
            return result
          }
        }
      }
      return null
    },
    []
  )

  const selectMenu = useCallback(
    (e: { node: TreeNode }) => {
      if (e.node?.data) {
        setSelectedMenu(e.node.data as MenuTreeNode)
        const path = findPathToNode(treeData, e.node.key as string, [])
        if (path) {
          const keysToExpand: TreeExpandedKeysType = {}
          path.forEach(p => {
            keysToExpand[p] = true
          })
          setExpandedKeys(keysToExpand)
        }
      }
    },
    [treeData, findPathToNode]
  )

  const handleTreeLoaded = useCallback(
    (loadedTreeData: MenuTreeNode[]) => {
      setTreeData(loadedTreeData)
      if (keyToSelect) {
        const nodeToSelect = findNodeByKey(loadedTreeData, keyToSelect)
        if (nodeToSelect) {
          selectMenu({ node: convertToTreeObj(nodeToSelect) })

          const path = findPathToNode(loadedTreeData, keyToSelect, [])
          if (path) {
            const keysToExpand: TreeExpandedKeysType = {}
            path.forEach(p => {
              keysToExpand[p] = true
            })
            setExpandedKeys(keysToExpand)
          }
        }
        setKeyToSelect(null) // Reset after selection
      } else if (loadedTreeData && loadedTreeData.length > 0) {
        const firstNodeAsTreeNode = convertToTreeObj(loadedTreeData[0])
        selectMenu({ node: firstNodeAsTreeNode })
        setExpandedKeys({})
      }
    },
    [
      keyToSelect,
      convertToTreeObj,
      selectMenu,
      findNodeByKey,
      findPathToNode,
      setTreeData,
    ]
  )

  const handleAddParentMenu = () => {
    MenuDetailDlg.openDialog({
      dialogKind: 'create',
      data: { upMenuId: null, depth: 1 },
      actions: {
        onConfirm: (values: MenuCreateCommand) => {
          createMenu(values)
        },
      },
    })
  }

  const handleAddChildMenu = () => {
    if (!selectedMenu) return
    MenuDetailDlg.openDialog({
      dialogKind: 'create',
      data: { upMenuId: selectedMenu.menuId, depth: selectedMenu.depth + 1 },
      actions: {
        onConfirm: (values: MenuCreateCommand) => {
          createMenu(values)
        },
      },
    })
  }

  const handleUpdateMenu = () => {
    if (!selectedMenu) return
    MenuDetailDlg.openDialog({
      dialogKind: 'modify',
      data: selectedMenu,
      actions: {
        onConfirm: (values: MenuUpdateCommand) => {
          setKeyToSelect(selectedMenu.menuId)
          updateMenu({ ...values, menuId: selectedMenu.menuId })
        },
      },
    })
  }

  const { openAlert } = useDialog(DialogType.CustomDlg)

  const handleDeleteMenu = () => {
    if (selectedMenu) {
      deleteMenu(selectedMenu.menuId)
    }
  }

  const btnsList: FormBtn[] = useMemo(
    () => [
      {
        key: 'add',
        txt: '상위메뉴 등록',
        action: handleAddParentMenu,
        authorities: ['AU_SMM'],
      },
      {
        key: 'add',
        txt: '하위메뉴 등록',
        action: handleAddChildMenu,
        disabled: !selectedMenu,
        authorities: ['AU_SMM'],
      },
      { key: 'del', action: handleDeleteMenu, disabled: !selectedMenu, authorities: ['AU_SMM'] },
      { key: 'edit', action: handleUpdateMenu, disabled: !selectedMenu, authorities: ['AU_SMM'] },
    ],
    [selectedMenu]
  )

  useEffect(() => {
    // pathname 을 하드코딩('/system/menu')하면 실제 라우트('/system/Menu')와
    // 대소문자가 어긋나 헤더의 현재 페이지 제목 대조가 실패한다. 실제 값을 쓴다.
    pageHistoryUpdate({ pageTitle: '메뉴관리', pathname })
  }, [pathname])

  useEffect(() => {
    setSelectedMenu(null)
  }, [refreshKey])

  return {
    // 상태
    selectedMenu,
    refreshKey,
    btnsList,
    MenuDetailDlg,
    expandedKeys,

    // API 및 서비스
    menuService,
    convertToTreeObj,

    // 핸들러
    selectMenu,
    handleTreeLoaded,
    getSystemCodeName,
    setExpandedKeys,
  }
}
