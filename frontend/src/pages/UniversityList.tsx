import { useEffect, useMemo, useState } from 'react'
import { Link } from 'react-router-dom'
import { Button, Card, Col, Empty, Input, Pagination, Row, Select, Space, Spin, Tag, Typography } from 'antd'
import { SearchOutlined, EnvironmentOutlined, BankOutlined } from '@ant-design/icons'
import type { University } from '@/types'
import { fetchUniversities } from '@/mock/api'
import LevelTag from '@/components/LevelTag'
import MockDataTag from '@/components/MockDataTag'
import { PROVINCES, LEVELS, TYPES } from '@/constants/options'

const { Title, Text, Paragraph } = Typography
const PAGE_SIZE = 9

export default function UniversityList() {
  const [list, setList] = useState<University[]>([])
  const [loading, setLoading] = useState(true)
  const [keyword, setKeyword] = useState('')
  const [province, setProvince] = useState('全部')
  const [level, setLevel] = useState('全部')
  const [type, setType] = useState('全部')
  const [page, setPage] = useState(1)

  useEffect(() => {
    let mounted = true
    setLoading(true)
    fetchUniversities({ keyword, province, level, type }).then((data) => {
      if (!mounted) return
      setList(data)
      setLoading(false)
      setPage(1)
    })
    return () => {
      mounted = false
    }
  }, [keyword, province, level, type])

  const paged = useMemo(() => {
    const start = (page - 1) * PAGE_SIZE
    return list.slice(start, start + PAGE_SIZE)
  }, [list, page])

  return (
    <div>
      <Space direction="vertical" size={8} style={{ marginBottom: 20 }}>
        <Title level={3} style={{ margin: 0 }}>
          院校库
        </Title>
        <Space>
          <Paragraph type="secondary" style={{ marginBottom: 0 }}>
            查询院校信息、层次与所在地区
          </Paragraph>
          <MockDataTag />
        </Space>
      </Space>

      <Card style={{ marginBottom: 16 }}>
        <Row gutter={[12, 12]} align="middle">
          <Col xs={24} sm={10} lg={8}>
            <Input
              allowClear
              placeholder="搜索院校名称"
              prefix={<SearchOutlined style={{ color: '#9ca3af' }} />}
              onChange={(e) => setKeyword(e.target.value.trim())}
            />
          </Col>
          <Col xs={8} sm={4} lg={3}>
            <Select
              value={province}
              onChange={setProvince}
              style={{ width: '100%' }}
              options={[{ label: '全部省份', value: '全部' }, ...PROVINCES.map((p) => ({ label: p, value: p }))]}
            />
          </Col>
          <Col xs={8} sm={5} lg={4}>
            <Select
              value={level}
              onChange={setLevel}
              style={{ width: '100%' }}
              options={[{ label: '全部层次', value: '全部' }, ...LEVELS.map((l) => ({ label: l, value: l }))]}
            />
          </Col>
          <Col xs={8} sm={5} lg={4}>
            <Select
              value={type}
              onChange={setType}
              style={{ width: '100%' }}
              options={[{ label: '全部类型', value: '全部' }, ...TYPES.map((t) => ({ label: t, value: t }))]}
            />
          </Col>
        </Row>
      </Card>

      {loading ? (
        <div style={{ textAlign: 'center', padding: 60 }}>
          <Spin size="large" />
        </div>
      ) : list.length === 0 ? (
        <Card>
          <Empty description="未找到匹配的院校" />
        </Card>
      ) : (
        <>
          <Row gutter={[16, 16]}>
            {paged.map((u) => (
              <Col xs={24} sm={12} lg={8} key={u.id}>
                <Card hoverable style={{ height: '100%' }}>
                  <Space direction="vertical" size={10} style={{ width: '100%' }}>
                    <Space wrap>
                      <LevelTag level={u.level} />
                      <Tag>{u.type}</Tag>
                      <Tag color="default">{u.nature}</Tag>
                    </Space>
                    <Link to={`/universities/${u.id}`}>
                      <Title level={4} style={{ margin: 0, color: '#1f2937' }}>
                        {u.name}
                      </Title>
                    </Link>
                    <Space size={6} style={{ color: '#6b7280' }}>
                      <EnvironmentOutlined />
                      <Text type="secondary">
                        {u.province} · {u.city}
                      </Text>
                    </Space>
                    <Paragraph type="secondary" ellipsis={{ rows: 2 }} style={{ marginBottom: 0, minHeight: 44 }}>
                      {u.description}
                    </Paragraph>
                    <Space size={4} wrap>
                      {u.tags.map((t) => (
                        <Tag key={t} style={{ fontSize: 12 }}>
                          {t}
                        </Tag>
                      ))}
                    </Space>
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                      <MockDataTag />
                      <Link to={`/universities/${u.id}`}>
                        <Button type="link" size="small" icon={<BankOutlined />}>
                          查看详情
                        </Button>
                      </Link>
                    </div>
                  </Space>
                </Card>
              </Col>
            ))}
          </Row>
          <div style={{ textAlign: 'center', marginTop: 24 }}>
            <Pagination
              current={page}
              pageSize={PAGE_SIZE}
              total={list.length}
              onChange={setPage}
              showSizeChanger={false}
            />
          </div>
        </>
      )}
    </div>
  )
}
