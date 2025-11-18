// ID - COMM_POST_POP
import { IconClose } from '@components/icons'
import { DialogType } from '@enums/common.enums'
import useDaumPostcodeScript from '@hooks/useDaumPostcodeScript'
import useDialog from '@hooks/useDialog'
import { TwDlgBodyInner } from '@utils/tw-list-guide'
import { Dialog } from 'primereact/dialog'
import React, { useRef, useState } from 'react'


declare global {
  interface Window {
    daum: any
  }
}

export default function PostSearchDlg() {
  const { isDialogShow, closeDialog, dialogKind, dialogData, actionTrigger } =
    useDialog(DialogType.PostSearchDlg)

  const headerTemplate = '주소검색'

  const [address, setAddress] = useState('')
  const [zoneCode, setZoneCode] = useState('')
  const [showPostcode, setShowPostcode] = useState(false)

  const postcodeRef = useRef<HTMLDivElement>(null)

  useDaumPostcodeScript()

  const loadPostcode = () => {
    if (!window.daum || !window.daum.Postcode) {
      alert('카카오 주소 API를 불러오지 못했습니다.')
      return
    }

    const postcode = new window.daum.Postcode({
      oncomplete: (data: any) => {
        setAddress(data.address)
        setZoneCode(data.zonecode)
        setShowPostcode(false) // 주소 선택 후 창 닫기
      },
      width: '100%',
      height: '100%',
    })

    if (postcodeRef.current) {
      setShowPostcode(true)
      postcode.embed(postcodeRef.current)
    }
  }

  return (
    <Dialog
      closeIcon={<IconClose size={24} />}
      draggable={false}
      header={headerTemplate}
      style={{ width: '600px' }}
      visible={isDialogShow}
      blockScroll
      onHide={() => {
        closeDialog()
      }}
      onShow={loadPostcode}
    >
      <TwDlgBodyInner>
        <div
          ref={postcodeRef}
          style={{
            position: 'relative',
            width: '100%',
            height: '446px',
            border: '1px solid #DEDEDE',
          }}
        />
      </TwDlgBodyInner>
    </Dialog>
  )
}
