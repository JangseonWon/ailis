type AttachedFileDto = {
  attachedFileId: string
  attachedFileGroupId: string | null
  filePath: string
  fileName: string
  orgFileName: string
  fileExtension: string | null
  fileSize: number
  mimeType: string | null
  useYn: boolean
}

export type { AttachedFileDto }
