export const DialogType = {
  CustomDlg: 'CustomDlg',
  PolicyDlg: 'PolicyDlg',
} as const

export type DialogType = (typeof DialogType)[keyof typeof DialogType]
