import { Tag, Tooltip } from 'antd'
import { ExperimentOutlined } from '@ant-design/icons'

export default function MockDataTag() {
  return (
    <Tooltip title="该数据为模拟数据，仅用于系统功能演示">
      <Tag icon={<ExperimentOutlined />} color="orange" style={{ marginInlineEnd: 0 }}>
        MOCK · 模拟数据
      </Tag>
    </Tooltip>
  )
}
