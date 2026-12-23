/*
 * 所属模块：问题状态 F03
 * 文件职责：统一问题状态的显示名称及选项。
 * 对应计划：plan.md 第5、9步。
 */

// 与后端 QuestionStatus 枚举的 value 一致
export const QUESTION_STATUS = {
  WAITING: 'WAITING',
  ANSWERING: 'ANSWERING',
  RESOLVED: 'RESOLVED',
  CLOSED: 'CLOSED',
}

// 状态下拉选项
export const QUESTION_STATUS_OPTIONS = [
  { value: QUESTION_STATUS.WAITING, label: '待接单' },
  { value: QUESTION_STATUS.ANSWERING, label: '答疑中' },
  { value: QUESTION_STATUS.RESOLVED, label: '已解决' },
  { value: QUESTION_STATUS.CLOSED, label: '已关闭' },
]

// 状态 → 中文名称
export function statusLabel(status) {
  const item = QUESTION_STATUS_OPTIONS.find((o) => o.value === status)
  return item ? item.label : status
}

// 状态 → Element Plus 标签颜色
export function statusTagType(status) {
  switch (status) {
    case QUESTION_STATUS.WAITING:
      return 'warning'
    case QUESTION_STATUS.ANSWERING:
      return 'primary'
    case QUESTION_STATUS.RESOLVED:
      return 'success'
    case QUESTION_STATUS.CLOSED:
      return 'info'
    default:
      return 'info'
  }
}
