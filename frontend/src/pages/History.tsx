import { useEffect, useState } from 'react'
import { Button, Card, Empty, List, Popconfirm, Space, Spin, Tag, Typography, message } from 'antd'
import { DeleteOutlined } from '@ant-design/icons'
import type { RecommendationHistory } from '@/types'
import { listHistory, deleteHistory } from '@/api/recommendationHistory'
import PageHeader from '@/components/PageHeader'

const { Text } = Typography

export default function History() {
  const [list, setList] = useState<RecommendationHistory[]>([])
  const [loading, setLoading] = useState(true)

  const load = async () => {
    setLoading(true)
    try {
      setList(await listHistory())
    } catch (e) {
      message.error((e as Error).message)
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    load()
  }, [])

  const onDelete = async (id: number) => {
    try {
      await deleteHistory(id)
      message.success('已删除')
      load()
    } catch (e) {
      message.error((e as Error).message)
    }
  }

  return (
    <div className="fade-in">
      <PageHeader title="推荐历史" subtitle="我的推荐记录" />

      {loading ? (
        <div style={{ textAlign: 'center', padding: 60 }}><Spin size="large" /></div>
      ) : list.length === 0 ? (
        <Card><Empty description="暂无推荐历史" /></Card>
      ) : (
        <List
          dataSource={list}
          renderItem={(item) => (
            <Card size="small" style={{ marginBottom: 8 }}>
              <Space style={{ width: '100%', justifyContent: 'space-between' }}>
                <Space direction="vertical" size={2}>
                  <Space>
                    <Tag color={item.recommendationType === 'MAJOR' ? 'purple' : 'blue'}>
                      {item.recommendationType === 'MAJOR' ? '专业推荐' : '院校推荐'}
                    </Tag>
                    <Text>{item.province} {item.year} 年 位次 {item.candidateRank}</Text>
                  </Space>
                  <Text type="secondary" style={{ fontSize: 12 }}>{item.createdAt}</Text>
                </Space>
                <Popconfirm title="确认删除？" onConfirm={() => onDelete(item.id)}>
                  <Button size="small" danger icon={<DeleteOutlined />} />
                </Popconfirm>
              </Space>
            </Card>
          )}
        />
      )}
    </div>
  )
}
