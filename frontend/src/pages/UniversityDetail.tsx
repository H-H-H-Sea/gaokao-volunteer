import { useEffect, useMemo, useState } from 'react'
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
  Statistic,
  Table,
  Tabs,
  Tag,
  Typography,
} from 'antd'
import { ArrowLeftOutlined, GlobalOutlined, StarOutlined, SwapOutlined } from '@ant-design/icons'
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
import { useAuth } from '@/context/AuthContext'
import { addFavorite, removeFavorite, listFavorites } from '@/api/favorite'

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
  const { user } = useAuth()
  const [favorited, setFavorited] = useState(false)
  const [favoriteLoading, setFavoriteLoading] = useState(false)

  const handleFavorite = async () => {
    if (!user) {
      message.info('请先登录后再收藏')
      navigate('/login')
      return
    }
    setFavoriteLoading(true)
    try {
      if (favorited) {
        await removeFavorite(universityId)
        message.success('已取消收藏')
        setFavorited(false)
      } else {
        await addFavorite(universityId)
        message.success('收藏成功')
        setFavorited(true)
      }
    } catch (e) {
      message.error((e as Error).message)
    } finally {
      setFavoriteLoading(false)
    }
  }

  // 登录后根据真实后端收藏数据初始化收藏状态（刷新页面后仍正确）
  useEffect(() => {
    if (!user || !universityId) {
      setFavorited(false)
      return
    }
    let mounted = true
    listFavorites(1, 100)
      .then((resp) => {
        if (mounted) {
          setFavorited(resp.records.some((u) => u.id === universityId))
        }
      })
      .catch(() => {})
    return () => {
      mounted = false
    }
  }, [user, universityId])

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

  const latest = useMemo(() => records[records.length - 1], [records])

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
        return major ? <Link to={`/majors/${major.id}`}>{major.name}</Link> : '—'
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
    <div className="fade-in">
      <Breadcrumb
        style={{ marginBottom: 16 }}
        items={[{ title: <Link to="/universities">院校库</Link> }, { title: university.name }]}
      />

      <Card style={{ marginBottom: 16 }}>
        <Row gutter={[24, 16]} align="middle">
          <Col flex="auto" style={{ minWidth: 280 }}>
            <Space direction="vertical" size={10} style={{ width: '100%' }}>
              <Space wrap>
                <LevelTag level={university.level} />
                <Tag>{university.type}</Tag>
                <Tag color="default">{university.nature}</Tag>
                <MockDataTag />
              </Space>
              <Space align="baseline" wrap>
                <Title level={3} style={{ margin: 0 }}>
                  {university.name}
                </Title>
                <Paragraph type="secondary" style={{ margin: 0 }}>
                  {university.englishName}
                </Paragraph>
              </Space>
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
                <Button icon={<GlobalOutlined />} onClick={() => message.info('演示环境，不跳转外部站点')} block>
                  官方网站
                </Button>
              )}
              <Button
                icon={<StarOutlined />}
                onClick={handleFavorite}
                loading={favoriteLoading}
                danger={favorited}
                block
              >
                {favorited ? '取消收藏' : '收藏院校'}
              </Button>
              <Button
                type="primary"
                icon={<SwapOutlined />}
                onClick={() => navigate('/compare', { state: { initIds: [university.id] } })}
                block
              >
                加入对比
              </Button>
            </Space>
          </Col>
        </Row>
      </Card>

      {/* 关键数据 */}
      {latest && (
        <Row gutter={[16, 16]} style={{ marginBottom: 16 }}>
          <Col xs={12} lg={6}>
            <Card>
              <Statistic title={`${latest.year} 年最低分`} value={latest.minScore} suffix="分" valueStyle={{ color: '#2563eb' }} />
            </Card>
          </Col>
          <Col xs={12} lg={6}>
            <Card>
              <Statistic title={`${latest.year} 年最低位次`} value={latest.minRank} suffix="名" valueStyle={{ color: '#fa8c16' }} />
            </Card>
          </Col>
          <Col xs={12} lg={6}>
            <Card>
              <Statistic title={`${latest.year} 年录取人数`} value={latest.admitCount} suffix="人" valueStyle={{ color: '#16a34a' }} />
            </Card>
          </Col>
          <Col xs={12} lg={6}>
            <Card>
              <Statistic title="开设专业" value={ums.length} suffix="个" />
            </Card>
          </Col>
        </Row>
      )}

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
        <Button icon={<ArrowLeftOutlined />} onClick={() => navigate('/universities')} type="text" style={{ paddingLeft: 0 }}>
          返回院校库
        </Button>
      </div>
    </div>
  )
}
