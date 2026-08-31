import { Tag } from 'antd'

const LEVEL_COLORS: Record<string, string> = {
  '985': 'red',
  '211': 'geekblue',
  双一流: 'green',
  普通本科: 'default',
}

export default function LevelTag({ level }: { level: string }) {
  return <Tag color={LEVEL_COLORS[level] ?? 'default'}>{level}</Tag>
}
