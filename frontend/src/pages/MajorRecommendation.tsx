import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { Button, Card, Col, Form, InputNumber, Row, Select, Space, Tag, Typography, message, Empty } from 'antd'
import { StarOutlined, SaveOutlined, ThunderboltOutlined } from '@ant-design/icons'
import type { MajorRecommendationResultVO, RiskLevel } from '@/types'
import { recommendMajors } from '@/api/majorRecommendation'
import { addMajorFavorite } from '@/api/majorFavorite'
import { saveHistory } from '@/api/recommendationHistory'
import { useAuth } from '@/context/AuthContext'
import RiskLevelTag from '@/components/RiskLevelTag'
import MockDataTag from '@/components/MockDataTag'
import PageHeader from '@/components/PageHeader'
import { PROVINCES, SUBJECT_COMBINATIONS, MAJOR_PREFERENCES } from '@/constants/options'

const { Text, Title } = Typography

export default function MajorRecommendation() {
  const navigate = useNavigate()
  const { user } = useAuth()
  const [form] = Form.useForm()
  const [results, setResults] = useState<MajorRecommendationResultVO[]>([])
  const [loading, setLoading] = useState(false)
  const [lastValues, setLastValues] = useState<Record<string, unknown> | null>(null)

  const onFinish = async (values: Record<string, unknown>) => {
    setLoading(true)
    try {
      const data = await recommendMajors(values as never)
      setResults(data)
      setLastValues(values)
    } catch (e) {
      message.error((e as Error).message)
    } finally {
      setLoading(false)
    }
  }

  const handleFavorite = async (r: MajorRecommendationResultVO) => {
    if (!user) {
      message.info('请先登录后再收藏')
      navigate('/login')
      return
    }
    try {
      await addMajorFavorite(r.universityId, r.majorId)
      message.success('已收藏专业')
    } catch (e) {
      message.error((e as Error).message)
    }
  }

  const handleSaveHistory = async () => {
    if (!user || !lastValues) return
    try {
      await saveHistory({
        recommendationType: 'MAJOR',
        province: lastValues.province as string,
        year: lastValues.year as number,
        subjectType: lastValues.subjectType as string,
        candidateRank: lastValues.rank as number,
        requestSnapshot: JSON.stringify(lastValues),
        resultSnapshot: JSON.stringify(results),
      })
      message.success('已保存推荐历史')
    } catch (e) {
      message.error((e as Error).message)
    }
  }

  const grouped = (level: RiskLevel) => results.filter((r) => r.riskLevel === level)

  return (
    <div className="fade-in">
      <PageHeader
        title="专业推荐"
        subtitle={<Space><span>基于专业级历史录取数据的冲稳保推荐</span><MockDataTag /></Space>}
      />

      <Card style={{ marginBottom: 24 }}>
        <Form
          form={form}
          layout="vertical"
          onFinish={onFinish}
          initialValues={{ province: '四川', year: 2023, subjectType: '物理类', rank: 9200, preferredMajors: [] }}
        >
          <Row gutter={16}>
            <Col xs={24} sm={12} lg={6}>
              <Form.Item label="省份" name="province" rules={[{ required: true }]}>
                <Select options={PROVINCES.map((p) => ({ label: p, value: p }))} />
              </Form.Item>
            </Col>
            <Col xs={24} sm={12} lg={6}>
              <Form.Item label="年份" name="year" rules={[{ required: true }]}>
                <Select options={[2024, 2023, 2022].map((y) => ({ label: `${y} 年`, value: y }))} />
              </Form.Item>
            </Col>
            <Col xs={24} sm={12} lg={6}>
              <Form.Item label="科类" name="subjectType" rules={[{ required: true }]}>
                <Select options={SUBJECT_COMBINATIONS.map((s) => ({ label: s, value: s }))} />
              </Form.Item>
            </Col>
            <Col xs={24} sm={12} lg={6}>
              <Form.Item label="位次" name="rank" rules={[{ required: true }]}>
                <InputNumber min={1} style={{ width: '100%' }} />
              </Form.Item>
            </Col>
            <Col xs={24} lg={12}>
              <Form.Item label="专业偏好" name="preferredMajors">
                <Select mode="tags" placeholder="如：计算机、工学、医学（可输入多个）" options={MAJOR_PREFERENCES.map((m) => ({ label: m, value: m }))} />
              </Form.Item>
            </Col>
            <Col xs={24} lg={12}>
              <Form.Item label=" ">
                <Button type="primary" htmlType="submit" loading={loading} icon={<ThunderboltOutlined />}>
                  生成专业推荐
                </Button>
              </Form.Item>
            </Col>
          </Row>
        </Form>
      </Card>

      {results.length > 0 && (
        <Card
          style={{ marginBottom: 16 }}
          extra={user && <Button icon={<SaveOutlined />} onClick={handleSaveHistory}>保存推荐历史</Button>}
        >
          <Space size={24}>
            <Text>共 <Text strong>{results.length}</Text> 条专业推荐</Text>
            <Text>冲 <Text strong style={{ color: '#fa8c16' }}>{grouped('RUSH').length}</Text></Text>
            <Text>稳 <Text strong style={{ color: '#52c41a' }}>{grouped('STABLE').length}</Text></Text>
            <Text>保 <Text strong style={{ color: '#1677ff' }}>{grouped('SAFE').length}</Text></Text>
          </Space>
        </Card>
      )}

      {(['RUSH', 'STABLE', 'SAFE'] as RiskLevel[]).map((level) => {
        const list = grouped(level)
        if (list.length === 0) return null
        return (
          <div key={level} style={{ marginBottom: 16 }}>
            <Title level={5} style={{ marginBottom: 12 }}><RiskLevelTag level={level} /> {list.length} 条</Title>
            <Row gutter={[16, 16]}>
              {list.map((r) => (
                <Col xs={24} sm={12} lg={8} key={`${r.universityId}-${r.majorId}`}>
                  <Card size="small">
                    <Space direction="vertical" size={6} style={{ width: '100%' }}>
                      <Space wrap>
                        <RiskLevelTag level={r.riskLevel} />
                        <Tag>置信度 {r.confidence}</Tag>
                      </Space>
                      <Text strong style={{ fontSize: 16 }}>{r.majorName}</Text>
                      <Text type="secondary">{r.universityName}</Text>
                      <Space size={16}>
                        <Text>推荐分 <Text strong style={{ color: '#2563eb' }}>{r.recommendationScore}</Text></Text>
                        <Text>历史位次 {r.historicalAverageRank}</Text>
                      </Space>
                      <Text type="secondary" style={{ fontSize: 12 }}>
                        {r.reasons[0]?.text}
                      </Text>
                      <Button size="small" icon={<StarOutlined />} onClick={() => handleFavorite(r)}>
                        收藏专业
                      </Button>
                    </Space>
                  </Card>
                </Col>
              ))}
            </Row>
          </div>
        )
      })}

      {!loading && results.length === 0 && <Card><Empty description="填写条件后生成专业推荐" /></Card>}
    </div>
  )
}
