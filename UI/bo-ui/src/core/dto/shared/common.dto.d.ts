type NotificationRegisterCommand = {
  userId: string
  ntcnType: string
  ntcnTitle: string
  ntcnCont: string
  ntcnLink?: string
  useYn?: boolean
}

type NotificationResponse = {
  userNtcnId: number
  userId: string
  ntcnType: string
  ntcnTitle: string
  ntcnCont: string
  linkType?: string
  readYn: boolean
  creator: string
  createDtime: string
  updater: string
  updateDtime: string
  useYn: boolean
}

type NotificationSearchParam = {
  readYn?: boolean
  creator?: string
  startDate?: string
  endDate?: string
}

export type {
  NotificationRegisterCommand,
  NotificationResponse,
  NotificationSearchParam,
}
