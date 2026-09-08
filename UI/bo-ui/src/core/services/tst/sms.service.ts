import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

export interface SmsSendReceiver {
  receiveNum: string
}

export interface SmsSendFile {
  file: string
  fileName: string
  fileNo: string
}

export interface SmsSendPayload {
  tstReqDt?: string
  tstReqNo?: string
  patNm?: string
  custCd?: string
  custNm?: string
  atchFileGrupId?: string
  receiveList: SmsSendReceiver[]
  messageInfo: {
    msgKind: 'I'
    content: string
    callbackNum: string
    channel?: 'MMS' | 'LMS'
    subject?: string
    fileList?: SmsSendFile[]
  }
}

const smsService = {
  sendSms: (payload: SmsSendPayload): Promise<AxiosResponse<any>> =>
    api.post('/api/req/rbs/sms/send', payload),

  getCustContactPhno: (
    custCdList: string[]
  ): Promise<AxiosResponse<{ custCd: string; phno: string }[]>> =>
    api.post('/api/sals/custs/contacts/phno', { custCdList }),
}

export default smsService
