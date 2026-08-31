import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { Button, Card, Col, Empty, Row, Space, Spin, Tag, Typography, message } from 'antd'
import { DeleteOutlined, EnvironmentOutlined } from '@ant-design/icons'
import { listFavorites, removeFavorite } from '@/api/favorite'
import type { University } from '@/types'
import LevelTag from '@/components/LevelTag'
import PageHeader from '@/components/PageHeader'

const { Title, Text } = Typography

export default function Favorites() {
  const [list, setList] = useState<University[]>([])
  const [loading, setLoading] = useState(true)

  const load = async () => {
    setLoading(true)
    try {
      const resp = await listFavorites(1, 100)
      setList(resp.records)
    } catch (e) {
      message.error((e as Error).message)
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    load()
  }, [])

  const onRemove = async (id: number) => {
    try {
      await removeFavorite(id)
      message.success('已取消收藏')
      load()
    } catch (e) {
      message.error((e as Error).message)
    }
  }

  return (
    <div className="fade-in">
      <PageHeader title="我的收藏" subtitle="收藏的院校列表" />

      {loading ? (
        <div style={{ textAlign: 'center', padding: 60 }}>
          <Spin size="large" />
        </div>
      ) : list.length === 0 ? (
        <Card>
          <Empty description="暂无收藏，去院校库逛逛吧" />
        </Card>
      ) : (
        <Row gutter={[16, 16]}>
          {list.map((u) => (
            <Col xs={24} sm={12} lg={8} key={u.id}>
              <Card hoverable style={{ height: '100%' }}>
                <Space direction="vertical" size={10} style={{ width: '100%' }}>
                  <Space wrap>
                    <LevelTag level={u.level} />
                    <Tag>{u.type}</Tag>
                  </Space>
                  <Link to={`/universities/${u.id}`}>
                    <Title level={4} style={{ margin: 0 }}>
                      {u.name}
                    </Title>
                  </Link>
                  <Space size={6} style={{ color: '#6b7280' }}>
                    <EnvironmentOutlined />
                    <Text type="secondary">
                      {u.province} · {u.city}
                    </Text>
                  </Space>
                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                    <Text type="secondary" ellipsis style={{ maxWidth: 180 }}>
                      {u.description}
                    </Text>
                    <Button danger size="small" icon={<DeleteOutlined />} onClick={() => onRemove(u.id)}>
                      取消收藏
                    </Button>
                  </div>
                </Space>
              </Card>
            </Col>
          ))}
        </Row>
      )}
    </div>
  )
}
