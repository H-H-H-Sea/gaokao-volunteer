import { useNavigate } from 'react-router-dom'
import { Button, Card, Col, Form, InputNumber, Row, Select, Space, Typography, Alert } from 'antd'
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

const { Title, Paragraph } = Typography

export default function Recommendation() {
  const navigate = useNavigate()
  const [form] = Form.useForm<RecommendConditions>()

  const onFinish = (values: RecommendConditions) => {
    navigate('/recommend/result', { state: { conditions: values } })
  }

  return (
    <div>
      <Space direction="vertical" size={8} style={{ marginBottom: 20 }}>
        <Title level={3} style={{ margin: 0 }}>
          智能志愿推荐
        </Title>
        <Space>
          <Paragraph type="secondary" style={{ marginBottom: 0 }}>
            填写考生信息与偏好，生成可解释的冲、稳、保院校推荐
          </Paragraph>
          <MockDataTag />
        </Space>
      </Space>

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
              <Title level={5}>考生基本信息</Title>
              <Row gutter={16}>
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

              <Title level={5} style={{ marginTop: 8 }}>
                偏好设置（可选）
              </Title>
              <Row gutter={16}>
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
          <Card title="推荐说明" style={{ marginBottom: 16 }}>
            <Space direction="vertical" size={12} style={{ width: '100%' }}>
              <Alert
                type="info"
                showIcon
                message="冲 / 稳 / 保"
                description="系统将依据考生位次与院校近三年最低录取位次的对比，将院校分为冲刺、稳妥、保底三类。"
              />
              <Alert
                type="success"
                showIcon
                message="可解释推荐理由"
                description="每条推荐都附带位次对比、趋势、招生变化等理由，不虚构录取概率。"
              />
              <Alert
                type="warning"
                showIcon
                message="模拟数据"
                description="当前推荐基于模拟数据，仅用于功能演示。"
              />
            </Space>
          </Card>
        </Col>
      </Row>
    </div>
  )
}
