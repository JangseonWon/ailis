// ID - COMM_POST_POP
import { IconClose } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDaumPostcodeScript from '@hooks/shared/useDaumPostcodeScript'
import useDialog from '@hooks/shared/useDialog'
import { TwDlgBodyInner } from '@utils/tw-list-guide'
import { Dialog } from 'primereact/dialog'
import React, { useCallback, useRef, useState } from 'react'

declare global {
  interface Window {
    daum: any
  }
}

export default function PostSearchDlg() {
  const { isDialogShow, closeDialog, dialogKind, dialogData, actionTrigger } =
    useDialog(DialogType.PostSearchDlg)
  const { openAlert } = useDialog(DialogType.CustomDlg)

  const headerTemplate = '주소검색'

  const postcodeRef = useRef<HTMLDivElement>(null)

  useDaumPostcodeScript()

  const loadPostcode = useCallback(() => {
    if (!window.daum || !window.daum.Postcode) {
      openAlert('오류', '카카오 주소 API를 불러오지 못했습니다.')
      return
    }

    const postcode = new window.daum.Postcode({
      oncomplete: (data: any) => {
        let fullAddress = data.address
        if (data.userSelectedType === 'R') {
          fullAddress = data.roadAddress
        } else if (data.userSelectedType === 'J') {
          fullAddress = data.jibunAddress
        }

        actionTrigger('onSelectAddress', {
          zipCode: data.zonecode,
          address: fullAddress,
        })
        closeDialog() // 주소 선택 후 창 닫기
      },
      width: '100%',
      height: '100%',
    })

    if (postcodeRef.current) {
      postcode.embed(postcodeRef.current)
    }
  }, [postcodeRef, closeDialog, actionTrigger])

  return (
    <Dialog
      closeIcon={<IconClose size={24} />}
      draggable={false}
      header={headerTemplate}
      style={{ width: '600px' }}
      visible={isDialogShow}
      blockScroll
      onHide={() => closeDialog()}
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
