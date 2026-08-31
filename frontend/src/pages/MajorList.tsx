import { useEffect, useMemo, useState } from 'react'
import { Link } from 'react-router-dom'
import { Card, Col, Empty, Input, Pagination, Row, Select, Space, Spin, Tag, Typography } from 'antd'
import { SearchOutlined, ReadOutlined } from '@ant-design/icons'
import type { Major } from '@/types'
import { fetchMajors } from '@/mock/api'
import MockDataTag from '@/components/MockDataTag'
import { CATEGORIES } from '@/constants/options'

const { Title, Text, Paragraph } = Typography
const PAGE_SIZE = 12

const CATEGORY_COLORS: Record<string, string> = {
  工学: 'blue',
  理学: 'purple',
  经济学: 'gold',
  管理学: 'cyan',
  法学: 'magenta',
  医学: 'red',
  文学: 'orange',
}

export default function MajorList() {
  const [list, setList] = useState<Major[]>([])
  const [loading, setLoading] = useState(true)
  const [keyword, setKeyword] = useState('')
  const [category, setCategory] = useState('全部')
  const [page, setPage] = useState(1)

  useEffect(() => {
    let mounted = true
    setLoading(true)
    fetchMajors({ keyword, category }).then((data) => {
      if (!mounted) return
      setList(data)
      setLoading(false)
      setPage(1)
    })
    return () => {
      mounted = false
    }
  }, [keyword, category])

  const paged = useMemo(() => {
    const start = (page - 1) * PAGE_SIZE
    return list.slice(start, start + PAGE_SIZE)
  }, [list, page])

  return (
    <div>
      <Space direction="vertical" size={8} style={{ marginBottom: 20 }}>
        <Title level={3} style={{ margin: 0 }}>
          专业库
        </Title>
        <Space>
          <Paragraph type="secondary" style={{ marginBottom: 0 }}>
            查询专业信息与开设院校
          </Paragraph>
          <MockDataTag />
        </Space>
      </Space>

      <Card style={{ marginBottom: 16 }}>
        <Row gutter={[12, 12]} align="middle">
          <Col xs={24} sm={10} lg={8}>
            <Input
              allowClear
              placeholder="搜索专业名称"
              prefix={<SearchOutlined style={{ color: '#9ca3af' }} />}
              onChange={(e) => setKeyword(e.target.value.trim())}
            />
          </Col>
          <Col xs={24} sm={10} lg={6}>
            <Select
              value={category}
              onChange={setCategory}
              style={{ width: '100%' }}
              options={[{ label: '全部门类', value: '全部' }, ...CATEGORIES.map((c) => ({ label: c, value: c }))]}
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
          <Empty description="未找到匹配的专业" />
        </Card>
      ) : (
        <>
          <Row gutter={[16, 16]}>
            {paged.map((m) => (
              <Col xs={24} sm={12} lg={8} key={m.id}>
                <Card hoverable style={{ height: '100%' }}>
                  <Space direction="vertical" size={10} style={{ width: '100%' }}>
                    <Space>
                      <Tag color={CATEGORY_COLORS[m.category] ?? 'default'}>{m.category}</Tag>
                      <MockDataTag />
                    </Space>
                    <Link to={`/majors/${m.id}`}>
                      <Title level={4} style={{ margin: 0, color: '#1f2937' }}>
                        {m.name}
                      </Title>
                    </Link>
                    <Text type="secondary" style={{ fontSize: 12 }}>
                      专业代码：{m.code}
                    </Text>
                    <Paragraph type="secondary" ellipsis={{ rows: 2 }} style={{ marginBottom: 0, minHeight: 44 }}>
                      {m.description}
                    </Paragraph>
                    <div style={{ textAlign: 'right' }}>
                      <Link to={`/majors/${m.id}`}>
                        <ReadOutlined /> 查看详情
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
