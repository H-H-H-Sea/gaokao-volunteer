import type { ReactNode } from 'react'
import { Space, Typography } from 'antd'

const { Title, Text } = Typography

interface PageHeaderProps {
  title: string
  subtitle?: ReactNode
  extra?: ReactNode
}

export default function PageHeader({ title, subtitle, extra }: PageHeaderProps) {
  return (
    <div className="page-header">
      <Space direction="vertical" size={4}>
        <Title level={3} style={{ margin: 0, fontWeight: 700, letterSpacing: 0.2 }}>
          {title}
        </Title>
        {subtitle && (
          <Text type="secondary" style={{ fontSize: 14 }}>
            {subtitle}
          </Text>
        )}
      </Space>
      {extra && <div>{extra}</div>}
    </div>
  )
}
