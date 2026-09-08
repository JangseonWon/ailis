import { useEffect, useState } from 'react'

interface useTstDescEditDlgProps {
  isDialogShow: boolean
  onConfirm: (value: string) => void
}

export const useTestDescEditDlg = ({
  isDialogShow,
  onConfirm,
}: useTstDescEditDlgProps) => {
  const [tempValue, setTempValue] = useState('')

  const handleConfirm = () => {
    onConfirm(tempValue)
  }

  const handleValueChange = (value: string) => {
    setTempValue(value)
  }

  const resetValue = () => {
    setTempValue('')
  }

  useEffect(() => {
    if (!isDialogShow) {
      resetValue()
    }
  }, [isDialogShow])

  return {
    tempValue,
    setTempValue,
    handleConfirm,
    handleValueChange,
    resetValue,
  }
}
