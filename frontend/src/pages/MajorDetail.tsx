import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { Breadcrumb, Button, Card, Empty, Space, Spin, Table, Tag, Typography } from 'antd'
import { ArrowLeftOutlined } from '@ant-design/icons'
import type { Major, UniversityMajor } from '@/types'
import { fetchMajor, fetchMajorUniversities } from '@/mock/api'
import { getUniversity } from '@/mock/data'
import LevelTag from '@/components/LevelTag'
import MockDataTag from '@/components/MockDataTag'

const { Title, Paragraph, Text } = Typography

export default function MajorDetail() {
  const { id } = useParams()
  const navigate = useNavigate()
  const majorId = Number(id)

  const [major, setMajor] = useState<Major>()
  const [ums, setUms] = useState<UniversityMajor[]>([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    if (!majorId) return
    let mounted = true
    Promise.all([fetchMajor(majorId), fetchMajorUniversities(majorId)]).then(([m, list]) => {
      if (!mounted) return
      setMajor(m)
      setUms(list)
      setLoading(false)
    })
    return () => {
      mounted = false
    }
  }, [majorId])

  if (loading) {
    return (
      <div style={{ textAlign: 'center', padding: 80 }}>
        <Spin size="large" />
      </div>
    )
  }

  if (!major) {
    return (
      <Card>
        <Empty description="未找到该专业" />
      </Card>
    )
  }

  const columns = [
    {
      title: '院校名称',
      key: 'name',
      render: (_: unknown, um: UniversityMajor) => {
        const u = getUniversity(um.universityId)
        return u ? <Link to={`/universities/${u.id}`}>{u.name}</Link> : '—'
      },
    },
    {
      title: '院校层次',
      key: 'level',
      render: (_: unknown, um: UniversityMajor) => {
        const u = getUniversity(um.universityId)
        return u ? <LevelTag level={u.level} /> : '—'
      },
    },
    {
      title: '所在地区',
      key: 'region',
      render: (_: unknown, um: UniversityMajor) => {
        const u = getUniversity(um.universityId)
        return u ? `${u.province} · ${u.city}` : '—'
      },
    },
    {
      title: '参考最低分',
      dataIndex: 'minScore',
      key: 'minScore',
      render: (v: number) => <span style={{ fontWeight: 600 }}>{v}</span>,
    },
  ]

  return (
    <div>
      <Breadcrumb
        style={{ marginBottom: 16 }}
        items={[{ title: <Link to="/majors">专业库</Link> }, { title: major.name }]}
      />

      <Card style={{ marginBottom: 16 }}>
        <Space direction="vertical" size={10} style={{ width: '100%' }}>
          <Space wrap>
            <Tag color="blue">{major.category}</Tag>
            <MockDataTag />
          </Space>
          <Title level={3} style={{ margin: 0 }}>
            {major.name}
          </Title>
          <Text type="secondary">专业代码：{major.code}</Text>
          <Paragraph style={{ marginBottom: 0, color: '#374151' }}>{major.description}</Paragraph>
        </Space>
      </Card>

      <Title level={4}>开设该专业的院校（{ums.length} 所）</Title>
      <Card>
        <Table rowKey="id" columns={columns} dataSource={ums} pagination={false} />
      </Card>

      <div style={{ marginTop: 16 }}>
        <Button icon={<ArrowLeftOutlined />} onClick={() => navigate('/majors')} type="text">
          返回专业库
        </Button>
      </div>
    </div>
  )
}
