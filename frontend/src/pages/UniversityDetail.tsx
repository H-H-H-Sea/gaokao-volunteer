import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import {
  Breadcrumb,
  Button,
  Card,
  Col,
  Descriptions,
  Empty,
  message,
  Row,
  Space,
  Spin,
  Table,
  Tabs,
  Tag,
  Typography,
} from 'antd'
import {
  ArrowLeftOutlined,
  GlobalOutlined,
  StarOutlined,
  SwapOutlined,
} from '@ant-design/icons'
import type { University, AdmissionRecord, UniversityMajor, EnrollmentPlan } from '@/types'
import {
  fetchUniversity,
  fetchAdmissionRecords,
  fetchUniversityMajors,
  fetchEnrollmentPlans,
} from '@/mock/api'
import { getMajor } from '@/mock/data'
import LevelTag from '@/components/LevelTag'
import MockDataTag from '@/components/MockDataTag'
import EChart from '@/components/EChart'
import { buildTrendOption } from '@/utils/charts'

const { Title, Paragraph } = Typography

export default function UniversityDetail() {
  const { id } = useParams()
  const navigate = useNavigate()
  const universityId = Number(id)

  const [university, setUniversity] = useState<University>()
  const [records, setRecords] = useState<AdmissionRecord[]>([])
  const [ums, setUms] = useState<UniversityMajor[]>([])
  const [plans, setPlans] = useState<EnrollmentPlan[]>([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    if (!universityId) return
    let mounted = true
    Promise.all([
      fetchUniversity(universityId),
      fetchAdmissionRecords(universityId),
      fetchUniversityMajors(universityId),
      fetchEnrollmentPlans(universityId),
    ]).then(([u, r, m, p]) => {
      if (!mounted) return
      setUniversity(u)
      setRecords(r)
      setUms(m)
      setPlans(p)
      setLoading(false)
    })
    return () => {
      mounted = false
    }
  }, [universityId])

  if (loading) {
    return (
      <div style={{ textAlign: 'center', padding: 80 }}>
        <Spin size="large" />
      </div>
    )
  }

  if (!university) {
    return (
      <Card>
        <Empty description="未找到该院校" />
      </Card>
    )
  }

  const admissionColumns = [
    { title: '年份', dataIndex: 'year', key: 'year' },
    { title: '科类', dataIndex: 'subjectType', key: 'subjectType' },
    { title: '最低分', dataIndex: 'minScore', key: 'minScore' },
    { title: '平均分', dataIndex: 'avgScore', key: 'avgScore' },
    { title: '最低位次', dataIndex: 'minRank', key: 'minRank' },
    { title: '录取人数', dataIndex: 'admitCount', key: 'admitCount' },
  ]

  const majorColumns = [
    {
      title: '专业名称',
      key: 'name',
      render: (_: unknown, um: UniversityMajor) => {
        const major = getMajor(um.majorId)
        return major ? (
          <Link to={`/majors/${major.id}`}>{major.name}</Link>
        ) : (
          '—'
        )
      },
    },
    {
      title: '学科门类',
      key: 'category',
      render: (_: unknown, um: UniversityMajor) => {
        const major = getMajor(um.majorId)
        return major ? major.category : '—'
      },
    },
    {
      title: '参考最低分',
      dataIndex: 'minScore',
      key: 'minScore',
      render: (v: number) => <span style={{ fontWeight: 600 }}>{v}</span>,
    },
  ]

  const planColumns = [
    { title: '年份', dataIndex: 'year', key: 'year' },
    { title: '招生省份', dataIndex: 'province', key: 'province' },
    { title: '计划招生人数', dataIndex: 'planCount', key: 'planCount' },
  ]

  return (
    <div>
      <Breadcrumb
        style={{ marginBottom: 16 }}
        items={[
          { title: <Link to="/universities">院校库</Link> },
          { title: university.name },
        ]}
      />

      <Card style={{ marginBottom: 16 }}>
        <Row gutter={[16, 16]}>
          <Col flex="auto">
            <Space direction="vertical" size={10} style={{ width: '100%' }}>
              <Space wrap>
                <LevelTag level={university.level} />
                <Tag>{university.type}</Tag>
                <Tag color="default">{university.nature}</Tag>
                <MockDataTag />
              </Space>
              <Title level={3} style={{ margin: 0 }}>
                {university.name}
              </Title>
              <Paragraph type="secondary" style={{ marginBottom: 0 }}>
                {university.englishName}
              </Paragraph>
              <Descriptions column={{ xs: 1, sm: 2, md: 3 }} size="small">
                <Descriptions.Item label="院校代码">{university.code}</Descriptions.Item>
                <Descriptions.Item label="所在地区">
                  {university.province} · {university.city}
                </Descriptions.Item>
                <Descriptions.Item label="办学性质">{university.nature}</Descriptions.Item>
              </Descriptions>
              <Paragraph style={{ marginBottom: 0, color: '#374151' }}>{university.description}</Paragraph>
              <Space size={4} wrap>
                {university.tags.map((t) => (
                  <Tag key={t}>{t}</Tag>
                ))}
              </Space>
            </Space>
          </Col>
          <Col>
            <Space direction="vertical" size={8}>
              {university.website && (
                <Button icon={<GlobalOutlined />} onClick={() => message.info('演示环境，不跳转外部站点')}>
                  官方网站
                </Button>
              )}
              <Button
                icon={<StarOutlined />}
                onClick={() => message.success('已收藏（演示功能）')}
              >
                收藏院校
              </Button>
              <Button
                type="primary"
                icon={<SwapOutlined />}
                onClick={() => navigate('/compare', { state: { initIds: [university.id] } })}
              >
                加入对比
              </Button>
            </Space>
          </Col>
        </Row>
      </Card>

      <Tabs
        defaultActiveKey="trend"
        items={[
          {
            key: 'trend',
            label: '历年录取趋势',
            children: (
              <Card>
                {records.length > 0 ? (
                  <>
                    <EChart option={buildTrendOption(records)} height={360} />
                    <Table
                      style={{ marginTop: 16 }}
                      rowKey="id"
                      columns={admissionColumns}
                      dataSource={records}
                      pagination={false}
                      size="middle"
                    />
                  </>
                ) : (
                  <Empty description="暂无录取数据" />
                )}
              </Card>
            ),
          },
          {
            key: 'majors',
            label: '开设专业',
            children: (
              <Card>
                <Table rowKey="id" columns={majorColumns} dataSource={ums} pagination={false} />
              </Card>
            ),
          },
          {
            key: 'enrollment',
            label: '招生计划',
            children: (
              <Card>
                <Table rowKey="id" columns={planColumns} dataSource={plans} pagination={false} />
              </Card>
            ),
          },
        ]}
      />

      <div style={{ marginTop: 16 }}>
        <Button icon={<ArrowLeftOutlined />} onClick={() => navigate('/universities')} type="text">
          返回院校库
        </Button>
      </div>
    </div>
  )
}
