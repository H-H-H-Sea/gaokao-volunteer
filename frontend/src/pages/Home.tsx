import { Link } from 'react-router-dom'
import {
  Button,
  Card,
  Col,
  Row,
  Space,
  Statistic,
  Tag,
  Typography,
  Divider,
  Alert,
} from 'antd'
import {
  ThunderboltOutlined,
  SafetyCertificateOutlined,
  ApartmentOutlined,
  LineChartOutlined,
  RightOutlined,
  SearchOutlined,
  UnorderedListOutlined,
  CheckCircleFilled,
} from '@ant-design/icons'
import type { RiskLevel } from '@/types'
import MockDataTag from '@/components/MockDataTag'
import RiskLevelTag from '@/components/RiskLevelTag'

const { Title, Paragraph, Text } = Typography

const RISK_ACCENT: Record<RiskLevel, { border: string; bg: string; name: string }> = {
  RUSH: { border: '#fa8c16', bg: '#fff7ed', name: '冲刺' },
  STABLE: { border: '#16a34a', bg: '#f0fdf4', name: '稳妥' },
  SAFE: { border: '#2563eb', bg: '#eff6ff', name: '保底' },
}

const features = [
  {
    icon: <ThunderboltOutlined style={{ fontSize: 26, color: '#2563eb' }} />,
    title: '智能志愿推荐',
    desc: '基于考生位次与近三年录取数据，输出可解释的冲、稳、保推荐。',
  },
  {
    icon: <SafetyCertificateOutlined style={{ fontSize: 26, color: '#16a34a' }} />,
    title: '冲稳保分类',
    desc: '明确区分冲刺、稳妥、保底院校，每一条推荐附带理由。',
  },
  {
    icon: <ApartmentOutlined style={{ fontSize: 26, color: '#fa8c16' }} />,
    title: '院校对比',
    desc: '多所院校并排对比，层次、位次、招生数据一目了然。',
  },
  {
    icon: <LineChartOutlined style={{ fontSize: 26, color: '#1677ff' }} />,
    title: '趋势可视化',
    desc: '历年最低分、最低位次、招生人数趋势图表直观呈现。',
  },
  {
    icon: <SearchOutlined style={{ fontSize: 26, color: '#7c3aed' }} />,
    title: '院校 / 专业查询',
    desc: '支持关键字、省份、层次、学科门类多维筛选与检索。',
  },
  {
    icon: <UnorderedListOutlined style={{ fontSize: 26, color: '#0d9488' }} />,
    title: '志愿方案管理',
    desc: '多套志愿方案并存，志愿项灵活增删与排序。',
  },
]

const steps = [
  { step: '01', title: '录入考生信息', desc: '填写省份、年份、分数、位次与选科组合，可选偏好。' },
  { step: '02', title: '生成智能推荐', desc: '规则算法分析近三年录取数据，输出冲、稳、保院校。' },
  { step: '03', title: '管理志愿方案', desc: '收藏心仪院校，组建并调整多套志愿方案。' },
]

// 首页 Hero 右侧的产品效果预览（静态示意）
function HeroPreview() {
  const preview: { level: RiskLevel; university: string; score: number }[] = [
    { level: 'RUSH', university: '中山大学', score: 78 },
    { level: 'STABLE', university: '四川大学', score: 86 },
    { level: 'SAFE', university: '重庆大学', score: 74 },
  ]
  return (
    <Card
      style={{ borderRadius: 12, boxShadow: '0 8px 24px rgba(17,24,39,0.08)' }}
      styles={{ body: { padding: 20 } }}
    >
      <Space direction="vertical" size={12} style={{ width: '100%' }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          <Text strong>推荐结果预览</Text>
          <MockDataTag />
        </div>
        {preview.map((p) => {
          const accent = RISK_ACCENT[p.level]
          return (
            <div
              key={p.level}
              style={{
                borderLeft: `4px solid ${accent.border}`,
                background: accent.bg,
                borderRadius: 8,
                padding: '12px 16px',
                display: 'flex',
                justifyContent: 'space-between',
                alignItems: 'center',
              }}
            >
              <Space size={8}>
                <RiskLevelTag level={p.level} />
                <Text strong>{p.university}</Text>
              </Space>
              <Text strong style={{ color: '#2563eb' }}>
                {p.score} 分
              </Text>
            </div>
          )
        })}
      </Space>
    </Card>
  )
}

export default function Home() {
  return (
    <div className="fade-in">
      {/* Hero */}
      <Card
        style={{
          background: '#f0f5ff',
          border: '1px solid #e0eaff',
          borderRadius: 16,
          marginBottom: 24,
        }}
        styles={{ body: { padding: '44px 44px' } }}
      >
        <Row gutter={[32, 24]} align="middle">
          <Col xs={24} lg={13}>
            <Space direction="vertical" size={20} style={{ width: '100%' }}>
              <div>
                <Tag color="blue" style={{ fontWeight: 500 }}>
                  规则推荐 · 可解释 · 非概率预测
                </Tag>
              </div>
              <div>
                <Title level={1} style={{ margin: 0, fontWeight: 700, color: '#111827', fontSize: 40, lineHeight: 1.25 }}>
                  智能志愿填报
                  <br />
                  让每一分都更有价值
                </Title>
              </div>
              <Paragraph style={{ color: '#4b5563', fontSize: 16, maxWidth: 560, marginBottom: 0 }}>
                基于考生位次与院校近三年录取数据，通过可解释的规则算法，为你生成冲、稳、保院校推荐，
                并清晰说明每一条推荐理由，辅助你做出更理性的志愿选择。
              </Paragraph>
              <Space size={16} wrap>
                <Link to="/recommend">
                  <Button type="primary" size="large">
                    开始智能推荐 <RightOutlined />
                  </Button>
                </Link>
                <Link to="/universities">
                  <Button size="large">浏览院校库</Button>
                </Link>
              </Space>
              <Space size={24} wrap style={{ color: '#6b7280' }}>
                <Space size={6}>
                  <CheckCircleFilled style={{ color: '#16a34a' }} />
                  <Text type="secondary">位次可追溯</Text>
                </Space>
                <Space size={6}>
                  <CheckCircleFilled style={{ color: '#16a34a' }} />
                  <Text type="secondary">理由可解释</Text>
                </Space>
                <Space size={6}>
                  <CheckCircleFilled style={{ color: '#16a34a' }} />
                  <Text type="secondary">数据可校验</Text>
                </Space>
              </Space>
            </Space>
          </Col>
          <Col xs={24} lg={11}>
            <HeroPreview />
          </Col>
        </Row>
      </Card>

      {/* 数据统计 */}
      <Row gutter={[16, 16]} style={{ marginBottom: 32 }}>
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
            <Statistic title="推荐规则" value={3} suffix="类" />
          </Card>
        </Col>
      </Row>

      {/* 核心功能 */}
      <Title level={3} style={{ fontWeight: 700 }}>
        核心功能
      </Title>
      <Paragraph type="secondary" style={{ marginTop: -8 }}>
        覆盖志愿填报从查询、推荐到方案管理的完整流程
      </Paragraph>
      <Row gutter={[16, 16]} style={{ marginBottom: 32 }}>
        {features.map((f) => (
          <Col xs={24} sm={12} lg={8} key={f.title}>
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

      {/* 冲稳保说明 */}
      <Title level={3} style={{ fontWeight: 700 }}>
        冲、稳、保怎么理解
      </Title>
      <Paragraph type="secondary" style={{ marginTop: -8 }}>
        三种风险等级，帮助你合理搭配志愿梯度
      </Paragraph>
      <Row gutter={[16, 16]} style={{ marginBottom: 32 }}>
        {(Object.keys(RISK_ACCENT) as RiskLevel[]).map((level) => {
          const accent = RISK_ACCENT[level]
          return (
            <Col xs={24} sm={8} key={level}>
              <Card style={{ height: '100%', borderTop: `3px solid ${accent.border}` }}>
                <Space direction="vertical" size={10}>
                  <RiskLevelTag level={level} />
                  <Text strong style={{ fontSize: 16 }}>
                    {accent.name}院校
                  </Text>
                  <Paragraph type="secondary" style={{ marginBottom: 0 }}>
                    {level === 'RUSH' && '录取位次略高于当前考生，可作为冲刺目标，录取存在一定不确定性。'}
                    {level === 'STABLE' && '录取位次与当前考生匹配，录取把握较大，是志愿方案的中坚力量。'}
                    {level === 'SAFE' && '录取位次明显低于当前考生，录取把握大，作为保底选择兜底。'}
                  </Paragraph>
                </Space>
              </Card>
            </Col>
          )
        })}
      </Row>

      {/* 推荐流程 */}
      <Title level={3} style={{ fontWeight: 700 }}>
        使用流程
      </Title>
      <Row gutter={[16, 16]} style={{ marginBottom: 32 }}>
        {steps.map((s) => (
          <Col xs={24} sm={8} key={s.step}>
            <Card style={{ height: '100%' }}>
              <Space direction="vertical" size={10}>
                <Text style={{ fontSize: 28, fontWeight: 700, color: '#c7d5f5' }}>{s.step}</Text>
                <Text strong style={{ fontSize: 16 }}>
                  {s.title}
                </Text>
                <Paragraph type="secondary" style={{ marginBottom: 0 }}>
                  {s.desc}
                </Paragraph>
              </Space>
            </Card>
          </Col>
        ))}
      </Row>

      {/* 免责声明 */}
      <Alert
        type="warning"
        showIcon
        message="数据与结果免责声明"
        description={
          <div>
            当前展示的所有院校、专业、录取数据均为模拟数据（MOCK），仅用于系统功能演示；推荐结果基于演示用规则算法，不构成任何志愿填报建议。请以各省教育考试院等官方渠道发布的权威信息为准。
          </div>
        }
      />
      <Divider />
      <div style={{ textAlign: 'center', color: '#9ca3af', fontSize: 13 }}>
        高考志愿智能推荐与数据分析平台 · 持续开发中
      </div>
    </div>
  )
}
