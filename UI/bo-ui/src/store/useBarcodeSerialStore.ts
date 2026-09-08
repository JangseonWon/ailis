import { BarcodePatientRequest } from '@/core/dto/tst/barcode.dto'
import barcodeService from '@/core/services/tst/barcode.service'
import { create } from 'zustand'

type BarcodeSerialStore = {
  port: SerialPort | null
  portLabel: string
  isConnected: boolean
  isPrinting: boolean
  statusMessage: string
  _cacheKey: string
  _cachePayload: string
  connect: () => Promise<void>
  disconnect: () => Promise<void>
  printPayload: (
    patients: BarcodePatientRequest[],
    xOffset?: number,
    yOffset?: number
  ) => Promise<void>
  sendBase64: (
    base64: string,
    onProgress?: (printed: number, total: number) => void
  ) => Promise<void>
}

const writeZplLabels = async (
  port: SerialPort,
  base64: string,
  onProgress?: (printed: number, total: number) => void
) => {
  const zpl = atob(base64)
  const labels = zpl.match(/~DGR:[\s\S]*?\^XZ\r?\n?/g) ?? []
  const total = labels.length
  const writer = port.writable!.getWriter()
  try {
    for (let i = 0; i < labels.length; i++) {
      await writer.ready
      await writer.write(new TextEncoder().encode(labels[i]))
      onProgress?.(i + 1, total)
    }
  } finally {
    writer.releaseLock()
  }
}

export const useBarcodeSerialStore = create<BarcodeSerialStore>((set, get) => ({
  port: null,
  portLabel: '',
  isConnected: false,
  isPrinting: false,
  statusMessage: '',
  _cacheKey: '',
  _cachePayload: '',

  connect: async () => {
    if (!('serial' in navigator)) return
    try {
      const port: SerialPort = await (navigator as any).serial.requestPort()
      await port.open({ baudRate: 9600 })
      const info = port.getInfo()
      const label =
        info.usbVendorId != null
          ? `USB ${info.usbVendorId.toString(16).toUpperCase()}:${info.usbProductId?.toString(16).toUpperCase()}`
          : '시리얼 포트'
      set({ port, portLabel: label, isConnected: true, statusMessage: '연결됨' })
    } catch (err: any) {
      if (err.name !== 'NotFoundError') {
        set({ statusMessage: '연결 실패: ' + (err.message ?? '알 수 없는 오류') })
      }
    }
  },

  disconnect: async () => {
    const { port } = get()
    if (port) {
      try {
        await port.close()
      } catch {
        // ignore
      }
      set({ port: null, portLabel: '', isConnected: false, statusMessage: '' })
    }
  },

  sendBase64: async (base64, onProgress) => {
    const { port, isConnected, isPrinting } = get()
    if (!port || !isConnected) {
      set({ statusMessage: '포트가 연결되어 있지 않습니다.' })
      return
    }
    if (isPrinting) {
      set({ statusMessage: '이미 인쇄 중입니다.' })
      return
    }
    set({ isPrinting: true, statusMessage: '인쇄 중...' })
    try {
      await writeZplLabels(port, base64, onProgress)
      set({ statusMessage: '인쇄 완료' })
    } catch (err: any) {
      set({ statusMessage: '인쇄 실패: ' + (err.message ?? '알 수 없는 오류') })
    } finally {
      set({ isPrinting: false })
    }
  },

  printPayload: async (patients, xOffset = 0, yOffset = 0) => {
    const { port, isConnected, _cacheKey, _cachePayload } = get()
    if (!port || !isConnected) {
      set({ statusMessage: '포트가 연결되어 있지 않습니다.' })
      return
    }
    set({ isPrinting: true, statusMessage: '인쇄 중...' })
    try {
      const cacheKey = JSON.stringify({ patients, xOffset, yOffset })
      let base64: string
      if (cacheKey === _cacheKey && _cachePayload) {
        base64 = _cachePayload
      } else {
        const response = await barcodeService.generateBarcodes({ patients, xOffset, yOffset })
        base64 = response.data.payload
        set({ _cacheKey: cacheKey, _cachePayload: base64 })
      }
      await writeZplLabels(port, base64)
      set({ statusMessage: `인쇄 완료 (${patients.length}건)` })
    } catch (err: any) {
      set({ statusMessage: '인쇄 실패: ' + (err.message ?? '알 수 없는 오류') })
    } finally {
      set({ isPrinting: false })
    }
  },
}))
