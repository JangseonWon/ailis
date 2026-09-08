import { SystemCodeResponse } from '@/core/dto/system/systemCode.dto'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import { ColumnProps } from 'primereact/column'
import { useEffect, useMemo, useState } from 'react'

interface UseNoticeTargetSelectDlgProps {
  onApply: (codes: string[]) => void
  initialSelection?: string[]
  isDialogShow?: boolean
}

export const useNoticeTargetSelectDlg = ({
  onApply,
  initialSelection = [],
  isDialogShow = false,
}: UseNoticeTargetSelectDlgProps) => {
  const memoizedUpCds = useMemo(() => ['NTSCP'], [])
  const { systemCodes } = useSystemCode(memoizedUpCds)

  const nttgCodes = useMemo(
    () => systemCodes['NTSCP'] || [],
    // eslint-disable-next-line react-hooks/exhaustive-deps
    [systemCodes['NTSCP']]
  )

  const [selectedTargets, setSelectedTargets] = useState<SystemCodeResponse[]>(
    []
  )

  useEffect(() => {
    if (!isDialogShow || nttgCodes.length === 0) return

    if (initialSelection.length > 0) {
      const preSelected = nttgCodes.filter(code =>
        initialSelection.includes(code.etc2 ?? code.cd)
      )
      setSelectedTargets(preSelected)
    } else {
      setSelectedTargets([])
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [isDialogShow, nttgCodes.length, JSON.stringify(initialSelection)])

  const handleSelectionChange = (e: any) => {
    setSelectedTargets(e.value || [])
  }

  const handleApply = () => {
    const codes = selectedTargets.map(t => t.etc2 ?? t.cd)
    onApply(codes)
  }

  const dtColumns: ColumnProps[] = useMemo(
    () => [
      {
        selectionMode: 'multiple' as const,
        headerStyle: { width: '3rem' },
      },
      {
        header: '코드',
        field: 'cd',
        style: { width: '150px' },
      },
      {
        header: '코드명',
        field: 'cdNm',
      },
    ],
    []
  )

  return {
    nttgCodes,
    selectedTargets,
    handleSelectionChange,
    handleApply,
    dtColumns,
  }
}
