import { Link } from 'react-router-dom'
import { Button, Card, Col, Row, Space, Statistic, Tag, Typography, Alert } from 'antd'
import {
  ThunderboltOutlined,
  FundOutlined,
  ApartmentOutlined,
  LineChartOutlined,
  RightOutlined,
  SafetyCertificateOutlined,
} from '@ant-design/icons'
import MockDataTag from '@/components/MockDataTag'

const { Title, Paragraph, Text } = Typography

const features = [
  {
    icon: <ThunderboltOutlined style={{ fontSize: 28, color: '#2563eb' }} />,
    title: '智能志愿推荐',
    desc: '基于位次与近三年录取数据，输出可解释的冲、稳、保推荐。',
  },
  {
    icon: <SafetyCertificateOutlined style={{ fontSize: 28, color: '#52c41a' }} />,
    title: '冲稳保分类',
    desc: '明确区分冲刺、稳妥、保底院校，每一条推荐附带理由。',
  },
  {
    icon: <ApartmentOutlined style={{ fontSize: 28, color: '#fa8c16' }} />,
    title: '院校对比',
    desc: '多所院校并排对比，层次、位次、招生数据一目了然。',
  },
  {
    icon: <LineChartOutlined style={{ fontSize: 28, color: '#1677ff' }} />,
    title: '趋势可视化',
    desc: '历年最低分、最低位次、招生人数趋势图表直观呈现。',
  },
]

export default function Home() {
  return (
    <div>
      {/* Hero */}
      <Card
        style={{
          background: 'linear-gradient(135deg, #1e3a8a 0%, #2563eb 60%, #3b82f6 100%)',
          border: 'none',
          borderRadius: 16,
          marginBottom: 24,
        }}
        styles={{ body: { padding: '48px 40px' } }}
      >
        <Space direction="vertical" size={20} style={{ width: '100%' }}>
          <div>
            <Tag color="#ffffff20" style={{ color: '#fff', border: '1px solid rgba(255,255,255,0.4)' }}>
              规则推荐 · 可解释 · 非概率预测
            </Tag>
          </div>
          <Title level={1} style={{ color: '#fff', margin: 0, fontWeight: 700 }}>
            智能志愿填报，让每一分都更有价值
          </Title>
          <Paragraph style={{ color: 'rgba(255,255,255,0.85)', fontSize: 16, maxWidth: 640, marginBottom: 0 }}>
            基于考生位次与院校近三年录取数据，通过可解释的规则算法，为你生成冲、稳、保院校推荐，
            并清晰说明推荐理由，辅助你做出更理性的志愿选择。
          </Paragraph>
          <Space size={16} wrap>
            <Link to="/recommend">
              <Button type="primary" size="large" style={{ background: '#fff', color: '#2563eb', fontWeight: 600 }}>
                开始智能推荐 <RightOutlined />
              </Button>
            </Link>
            <Link to="/universities">
              <Button size="large" ghost style={{ borderColor: 'rgba(255,255,255,0.7)', color: '#fff' }}>
                浏览院校库
              </Button>
            </Link>
          </Space>
        </Space>
      </Card>

      {/* 数据统计 */}
      <Row gutter={[16, 16]} style={{ marginBottom: 24 }}>
        <Col xs={12} lg={6}>
          <Card>
            <Statistic title="收录院校" value={19} suffix="所" />
          </Card>
        </Col>
        <Col xs={12} lg={6}>
          <Card>
            <Statistic title="覆盖专业" value={15} suffix="个" />
          </Card>
        </Col>
        <Col xs={12} lg={6}>
          <Card>
            <Statistic title="录取数据" value={3} suffix="年" />
          </Card>
        </Col>
        <Col xs={12} lg={6}>
          <Card>
            <Statistic title="数据来源" value="模拟" />
          </Card>
        </Col>
      </Row>

      {/* 核心功能 */}
      <Title level={3} style={{ marginTop: 8 }}>
        核心功能
      </Title>
      <Row gutter={[16, 16]}>
        {features.map((f) => (
          <Col xs={24} sm={12} lg={6} key={f.title}>
            <Card hoverable style={{ height: '100%' }}>
              <Space direction="vertical" size={12}>
                {f.icon}
                <Text strong style={{ fontSize: 16 }}>
                  {f.title}
                </Text>
                <Paragraph type="secondary" style={{ marginBottom: 0 }}>
                  {f.desc}
                </Paragraph>
              </Space>
            </Card>
          </Col>
        ))}
      </Row>

      {/* 推荐原理说明 */}
      <Card style={{ marginTop: 24 }}>
        <Space direction="vertical" size={12} style={{ width: '100%' }}>
          <Space align="center">
            <FundOutlined style={{ color: '#2563eb', fontSize: 18 }} />
            <Text strong style={{ fontSize: 16 }}>
              推荐原理（规则模型 · 可解释）
            </Text>
            <MockDataTag />
          </Space>
          <Paragraph type="secondary" style={{ marginBottom: 0 }}>
            本平台不使用机器学习或虚构的录取概率，而是基于「考生位次」与「院校近三年最低录取位次」的对比，
            结合位次变化趋势、招生计划变化与个人偏好，通过透明的规则判断院校属于冲、稳还是保，
            并为每一条推荐生成可读的推荐理由。
          </Paragraph>
          <Alert
            type="warning"
            showIcon
            message="当前展示数据均为模拟数据，仅用于系统功能演示"
          />
        </Space>
      </Card>
    </div>
  )
}
