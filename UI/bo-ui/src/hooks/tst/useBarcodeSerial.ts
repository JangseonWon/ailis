import { useBarcodeSerialStore } from '@store/useBarcodeSerialStore'

export function useBarcodeSerial() {
  const { isConnected, isPrinting, statusMessage, portLabel, connect, disconnect, printPayload, sendBase64 } =
    useBarcodeSerialStore()
  const isSupported = 'serial' in navigator
  return { isSupported, isConnected, isPrinting, statusMessage, portLabel, connect, disconnect, printPayload, sendBase64 }
}
