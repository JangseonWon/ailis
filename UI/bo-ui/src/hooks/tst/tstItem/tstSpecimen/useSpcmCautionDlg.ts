import { useEffect, useState } from 'react'

interface useSpcmCautionEditDlgProps {
  isDialogShow: boolean
  onConfirm: (value: string) => void
}

export const useSpcmCautionEditDlg = ({
  isDialogShow,
  onConfirm,
}: useSpcmCautionEditDlgProps) => {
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
