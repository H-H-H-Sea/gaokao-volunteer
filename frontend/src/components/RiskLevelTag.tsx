import { Tag } from 'antd'
import type { RiskLevel } from '@/types'

const CONFIG: Record<RiskLevel, { color: string; label: string; hint: string }> = {
  RUSH: { color: '#fa8c16', label: '冲', hint: '冲刺院校' },
  STABLE: { color: '#52c41a', label: '稳', hint: '稳妥院校' },
  SAFE: { color: '#1677ff', label: '保', hint: '保底院校' },
}

export default function RiskLevelTag({ level }: { level: RiskLevel }) {
  const c = CONFIG[level]
  return (
    <Tag color={c.color} style={{ fontWeight: 600, borderRadius: 6, marginInlineEnd: 0 }}>
      {c.label}
    </Tag>
  )
}

export { CONFIG as RISK_LEVEL_CONFIG }
