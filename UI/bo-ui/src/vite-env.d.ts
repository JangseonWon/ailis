/// <reference types="vite/client" />

declare module '*.mp4' {
  const src: string
  export default src
}

declare module '*.png' {
  const value: string
  export default value
}

interface ImportMetaEnv {
  readonly VITE_BO_GW_API_URL: string
  readonly VITE_SESSION_WARNING_TIME: string
  readonly VITE_SUPERSET_URL: string
  readonly VITE_SUPERSET_MAIN_DASHBOARD: string
  // 추가 환경 변수가 있다면 여기에 정의해주세요
}

// Web Serial API
interface SerialPortInfo {
  usbVendorId?: number
  usbProductId?: number
}
interface SerialOptions {
  baudRate: number
  dataBits?: number
  stopBits?: number
  parity?: 'none' | 'even' | 'odd'
  bufferSize?: number
  flowControl?: 'none' | 'hardware'
}
interface SerialPort {
  open(options: SerialOptions): Promise<void>
  close(): Promise<void>
  readonly readable: ReadableStream<Uint8Array> | null
  readonly writable: WritableStream<Uint8Array> | null
  getInfo(): SerialPortInfo
}
interface SerialPortRequestOptions {
  filters?: SerialPortInfo[]
}
interface Serial extends EventTarget {
  requestPort(options?: SerialPortRequestOptions): Promise<SerialPort>
  getPorts(): Promise<SerialPort[]>
}
interface Navigator {
  readonly serial: Serial
}
