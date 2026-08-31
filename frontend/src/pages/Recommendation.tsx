import { useNavigate } from 'react-router-dom'
import { Button, Card, Col, Divider, Form, InputNumber, Row, Select, Space, Typography, Steps } from 'antd'
import { ThunderboltOutlined } from '@ant-design/icons'
import type { RecommendConditions } from '@/types'
import {
  PROVINCES,
  YEARS,
  SUBJECT_COMBINATIONS,
  REGION_PREFERENCES,
  MAJOR_PREFERENCES,
  LEVEL_PREFERENCES,
} from '@/constants/options'
import MockDataTag from '@/components/MockDataTag'
import PageHeader from '@/components/PageHeader'

const { Title, Text } = Typography

export default function Recommendation() {
  const navigate = useNavigate()
  const [form] = Form.useForm<RecommendConditions>()

  const onFinish = (values: RecommendConditions) => {
    navigate('/recommend/result', { state: { conditions: values } })
  }

  return (
    <div className="fade-in">
      <PageHeader
        title="智能志愿推荐"
        subtitle={
          <Space>
            <span>填写考生信息与偏好，生成可解释的冲、稳、保院校推荐</span>
            <MockDataTag />
          </Space>
        }
      />

      <Row gutter={24}>
        <Col xs={24} lg={16}>
          <Card>
            <Form
              form={form}
              layout="vertical"
              onFinish={onFinish}
              initialValues={{
                province: '四川',
                year: 2024,
                score: 606,
                rank: 9200,
                subjectCombination: '物理类',
                regionPreference: '不限',
                majorPreference: '不限',
                universityLevelPreference: '不限',
              }}
            >
              <Title level={5}>① 考生基本信息</Title>
              <Text type="secondary" style={{ fontSize: 13 }}>
                分数与位次是推荐算法的核心输入，请如实填写
              </Text>
              <Row gutter={16} style={{ marginTop: 16 }}>
                <Col xs={24} sm={12} lg={8}>
                  <Form.Item label="高考省份" name="province" rules={[{ required: true, message: '请选择省份' }]}>
                    <Select options={PROVINCES.map((p) => ({ label: p, value: p }))} placeholder="请选择省份" />
                  </Form.Item>
                </Col>
                <Col xs={24} sm={12} lg={8}>
                  <Form.Item label="高考年份" name="year" rules={[{ required: true, message: '请选择年份' }]}>
                    <Select options={YEARS.map((y) => ({ label: `${y} 年`, value: y }))} placeholder="请选择年份" />
                  </Form.Item>
                </Col>
                <Col xs={24} sm={12} lg={8}>
                  <Form.Item label="选科组合" name="subjectCombination" rules={[{ required: true, message: '请选择选科' }]}>
                    <Select options={SUBJECT_COMBINATIONS.map((s) => ({ label: s, value: s }))} placeholder="请选择选科" />
                  </Form.Item>
                </Col>
                <Col xs={24} sm={12} lg={8}>
                  <Form.Item label="高考分数" name="score" rules={[{ required: true, message: '请输入分数' }]}>
                    <InputNumber min={0} max={750} style={{ width: '100%' }} placeholder="如 606" />
                  </Form.Item>
                </Col>
                <Col xs={24} sm={12} lg={8}>
                  <Form.Item label="全省位次" name="rank" rules={[{ required: true, message: '请输入位次' }]}>
                    <InputNumber min={1} style={{ width: '100%' }} placeholder="如 9200" />
                  </Form.Item>
                </Col>
              </Row>

              <Divider style={{ margin: '8px 0 20px' }} />

              <Title level={5}>② 偏好设置（可选）</Title>
              <Text type="secondary" style={{ fontSize: 13 }}>
                偏好用于对推荐结果进行过滤与加权，留空表示不限
              </Text>
              <Row gutter={16} style={{ marginTop: 16 }}>
                <Col xs={24} sm={12} lg={8}>
                  <Form.Item label="地区偏好" name="regionPreference">
                    <Select options={REGION_PREFERENCES.map((p) => ({ label: p, value: p }))} />
                  </Form.Item>
                </Col>
                <Col xs={24} sm={12} lg={8}>
                  <Form.Item label="专业偏好" name="majorPreference">
                    <Select options={MAJOR_PREFERENCES.map((p) => ({ label: p, value: p }))} />
                  </Form.Item>
                </Col>
                <Col xs={24} sm={12} lg={8}>
                  <Form.Item label="院校层次偏好" name="universityLevelPreference">
                    <Select options={LEVEL_PREFERENCES.map((p) => ({ label: p, value: p }))} />
                  </Form.Item>
                </Col>
              </Row>

              <Form.Item style={{ marginBottom: 0, marginTop: 8 }}>
                <Button type="primary" htmlType="submit" size="large" icon={<ThunderboltOutlined />}>
                  生成智能推荐
                </Button>
              </Form.Item>
            </Form>
          </Card>
        </Col>

        <Col xs={24} lg={8}>
          <div style={{ position: 'sticky', top: 112 }}>
            <Card title="推荐流程" style={{ marginBottom: 16 }}>
              <Steps
                direction="vertical"
                size="small"
                current={-1}
                items={[
                  { title: '录入信息', description: '省份、分数、位次、选科' },
                  { title: '规则分析', description: '对比近三年录取位次与趋势' },
                  { title: '输出结果', description: '冲、稳、保分类 + 推荐理由' },
                ]}
              />
            </Card>
            <Card title="推荐说明">
              <Space direction="vertical" size={12} style={{ width: '100%' }}>
                <Text type="secondary">
                  冲、稳、保依据「考生位次」与「院校近三年最低录取位次」的对比划分，结合位次趋势与招生计划变化综合判断。
                </Text>
                <Text type="secondary">
                  本平台不提供、不虚构录取概率，每一条推荐都附带可读的推荐理由。
                </Text>
              </Space>
            </Card>
          </div>
        </Col>
      </Row>
    </div>
  )
}
