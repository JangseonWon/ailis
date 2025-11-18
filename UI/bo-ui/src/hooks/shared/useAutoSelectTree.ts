import { useCallback, useState } from 'react'

/**
 * 트리 데이터 자동 선택 훅
 * 트리 데이터가 로드될 때 자동으로 첫 번째 항목을 선택하는 기능을 제공
 *
 * @template T - 트리 아이템의 타입
 * @param onAutoSelect - 자동 선택 시 실행될 콜백 함수
 * @param selectFirst - 첫 번째 항목을 자동으로 선택할지 여부 (기본값: true)
 * @returns 선택된 아이템과 관련 핸들러들
 */
export const useAutoSelectTree = <T>(
  onAutoSelect?: (item: T) => void,
  selectFirst = true
) => {
  const [selectedItem, setSelectedItem] = useState<T>()

  /**
   * 트리 데이터 로드 완료 시 호출되는 핸들러
   * 첫 번째 항목을 자동으로 선택
   */
  const handleTreeLoaded = useCallback((treeData: T[]) => {
    if (selectFirst && treeData?.length > 0 && !selectedItem) {
      const firstItem = treeData[0]
      setSelectedItem(firstItem)
      onAutoSelect?.(firstItem)
    }
  }, [selectedItem, selectFirst, onAutoSelect])

  /**
   * 수동으로 아이템을 선택하는 핸들러
   */
  const handleItemSelect = useCallback((item: T) => {
    setSelectedItem(item)
    onAutoSelect?.(item)
  }, [onAutoSelect])

  /**
   * 선택된 아이템을 초기화하는 핸들러
   */
  const clearSelection = useCallback(() => {
    setSelectedItem(undefined)
  }, [])

  return {
    selectedItem,
    handleTreeLoaded,
    handleItemSelect,
    clearSelection,
    setSelectedItem
  }
}