import { useEffect, useMemo, useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import {
  Button,
  Card,
  Col,
  Empty,
  Progress,
  Row,
  Space,
  Spin,
  Tag,
  Typography,
} from 'antd'
import {
  ArrowLeftOutlined,
  RiseOutlined,
  FallOutlined,
  BarChartOutlined,
  CheckCircleFilled,
} from '@ant-design/icons'
import type { RecommendConditions, RecommendationResultVO, RiskLevel, AdmissionRecord } from '@/types'
import { fetchRecommendations, fetchAdmissionRecords } from '@/mock/api'
import RiskLevelTag from '@/components/RiskLevelTag'
import LevelTag from '@/components/LevelTag'
import MockDataTag from '@/components/MockDataTag'
import EChart from '@/components/EChart'
import { buildTrendOption } from '@/utils/charts'
import { fmtSignedPct } from '@/utils/format'
import { getUniversity } from '@/mock/data'

const { Title, Text, Paragraph } = Typography

const RISK_ORDER: RiskLevel[] = ['RUSH', 'STABLE', 'SAFE']

const RISK_ACCENT: Record<RiskLevel, { color: string; bg: string; border: string }> = {
  RUSH: { color: '#fa8c16', bg: '#fff7ed', border: '#fdba74' },
  STABLE: { color: '#16a34a', bg: '#f0fdf4', border: '#86efac' },
  SAFE: { color: '#2563eb', bg: '#eff6ff', border: '#93c5fd' },
}

const RISK_TITLE: Record<RiskLevel, string> = {
  RUSH: '冲刺院校',
  STABLE: '稳妥院校',
  SAFE: '保底院校',
}
const RISK_DESC: Record<RiskLevel, string> = {
  RUSH: '录取位次略高于当前考生，可作为冲刺目标',
  STABLE: '录取位次与当前考生匹配，录取把握较大',
  SAFE: '录取位次明显低于当前考生，作为保底选择',
}

function TrendStat({ label, value, color }: { label: string; value: string; color?: string }) {
  return (
    <div style={{ textAlign: 'center' }}>
      <div style={{ fontSize: 12, color: '#9ca3af' }}>{label}</div>
      <div style={{ fontSize: 18, fontWeight: 600, color: color ?? '#1f2937', marginTop: 2 }}>{value}</div>
    </div>
  )
}

function ResultCard({ item }: { item: RecommendationResultVO }) {
  const [showTrend, setShowTrend] = useState(false)
  const [records, setRecords] = useState<AdmissionRecord[]>([])
  const [loadingTrend, setLoadingTrend] = useState(false)
  const uni = getUniversity(item.universityId)
  const accent = RISK_ACCENT[item.riskLevel]

  const toggleTrend = async () => {
    const next = !showTrend
    setShowTrend(next)
    if (next && records.length === 0) {
      setLoadingTrend(true)
      const data = await fetchAdmissionRecords(item.universityId)
      setRecords(data)
      setLoadingTrend(false)
    }
  }

  return (
    <Card
      style={{ marginBottom: 16, borderLeft: `4px solid ${accent.border}` }}
      styles={{ body: { padding: 24 } }}
    >
      <Row gutter={[16, 16]} align="middle">
        {/* 院校信息 */}
        <Col xs={24} md={8}>
          <Space direction="vertical" size={6} style={{ width: '100%' }}>
            <Space wrap>
              <RiskLevelTag level={item.riskLevel} />
              {uni && <LevelTag level={uni.level} />}
              {uni && <Tag color="default">{uni.province} · {uni.city}</Tag>}
            </Space>
            <Link to={`/universities/${item.universityId}`}>
              <Title level={4} style={{ margin: 0, color: '#2563eb' }}>
                {item.universityName}
              </Title>
            </Link>
            {uni && (
              <Space size={4} wrap>
                {uni.tags.map((t) => (
                  <Tag key={t} style={{ fontSize: 12 }}>{t}</Tag>
                ))}
              </Space>
            )}
          </Space>
        </Col>

        {/* 推荐分 */}
        <Col xs={12} md={6}>
          <div style={{ textAlign: 'center' }}>
            <Progress
              type="circle"
              percent={item.recommendationScore}
              size={92}
              strokeColor={{ '0%': '#2563eb', '100%': '#16a34a' }}
              format={(p) => <span style={{ fontSize: 22, fontWeight: 700 }}>{p}</span>}
            />
            <div style={{ marginTop: 4, color: '#6b7280', fontSize: 13 }}>推荐分</div>
          </div>
        </Col>

        {/* 关键指标 */}
        <Col xs={12} md={10}>
          <Row gutter={[8, 14]}>
            <Col span={8}>
              <TrendStat label="历史平均位次" value={`${item.historicalAverageRank}`} />
            </Col>
            <Col span={8}>
              <TrendStat
                label="位次差距"
                value={`${item.rankGap >= 0 ? '+' : ''}${item.rankGap}`}
                color={item.rankGap >= 0 ? '#16a34a' : '#fa8c16'}
              />
            </Col>
            <Col span={8}>
              <TrendStat
                label="相对位次差"
                value={fmtSignedPct(item.rankGapRate)}
                color={item.rankGapRate >= 0 ? '#16a34a' : '#fa8c16'}
              />
            </Col>
            <Col span={8}>
              <TrendStat
                label="位次趋势"
                value={item.rankTrend === 0 ? '平稳' : fmtSignedPct(item.rankTrend)}
                color={item.rankTrend >= 0 ? '#16a34a' : '#fa8c16'}
              />
            </Col>
            <Col span={8}>
              <TrendStat
                label="招生趋势"
                value={item.enrollmentTrend === 0 ? '平稳' : fmtSignedPct(item.enrollmentTrend)}
                color={item.enrollmentTrend >= 0 ? '#16a34a' : '#fa8c16'}
              />
            </Col>
            <Col span={8}>
              <TrendStat label="数据来源" value="MOCK" color="#fa8c16" />
            </Col>
          </Row>
        </Col>
      </Row>

      {/* 推荐理由 */}
      <div style={{ marginTop: 20, background: '#f9fafb', borderRadius: 8, padding: '14px 18px' }}>
        <Space direction="vertical" size={6} style={{ width: '100%' }}>
          {item.reasons.map((r, idx) => (
            <div key={idx} style={{ display: 'flex', gap: 8, alignItems: 'flex-start' }}>
              {r.type === 'RISK_LEVEL' ? (
                <RiseOutlined style={{ color: '#fa8c16', marginTop: 3 }} />
              ) : r.type === 'DATA_MISSING' ? (
                <FallOutlined style={{ color: '#9ca3af', marginTop: 3 }} />
              ) : (
                <CheckCircleFilled style={{ color: '#16a34a', marginTop: 3 }} />
              )}
              <Text style={{ lineHeight: 1.6 }}>{r.text}</Text>
            </div>
          ))}
          <Text strong style={{ color: '#111827' }}>
            {item.summary}
          </Text>
        </Space>
      </div>

      <div style={{ marginTop: 12, textAlign: 'right' }}>
        <Button size="small" icon={<BarChartOutlined />} onClick={toggleTrend}>
          {showTrend ? '收起趋势' : '查看录取趋势'}
        </Button>
      </div>

      {showTrend && (
        <div style={{ marginTop: 12 }}>
          {loadingTrend ? (
            <div style={{ textAlign: 'center', padding: 40 }}>
              <Spin />
            </div>
          ) : (
            <EChart option={buildTrendOption(records)} height={300} />
          )}
        </div>
      )}
    </Card>
  )
}

export default function RecommendResult() {
  const location = useLocation()
  const navigate = useNavigate()
  const conditions = (location.state as { conditions?: RecommendConditions } | null)?.conditions

  const [loading, setLoading] = useState(true)
  const [results, setResults] = useState<RecommendationResultVO[]>([])
  const [excludedCount, setExcludedCount] = useState(0)

  useEffect(() => {
    if (!conditions) {
      navigate('/recommend', { replace: true })
      return
    }
    let mounted = true
    fetchRecommendations(conditions).then((resp) => {
      if (!mounted) return
      setResults(resp.results)
      setExcludedCount(resp.excludedCount)
      setLoading(false)
    })
    return () => {
      mounted = false
    }
  }, [conditions, navigate])

  const grouped = useMemo(() => {
    const map: Record<RiskLevel, RecommendationResultVO[]> = {
      RUSH: [],
      STABLE: [],
      SAFE: [],
    }
    results.forEach((r) => map[r.riskLevel].push(r))
    return map
  }, [results])

  if (!conditions) return null

  if (loading) {
    return (
      <div style={{ textAlign: 'center', padding: 80 }}>
        <Spin size="large" tip="正在生成推荐…">
          <div style={{ height: 120 }} />
        </Spin>
      </div>
    )
  }

  return (
    <div className="fade-in">
      <Button
        icon={<ArrowLeftOutlined />}
        onClick={() => navigate('/recommend')}
        type="text"
        style={{ marginBottom: 16, paddingLeft: 0 }}
      >
        重新填写条件
      </Button>

      <Card style={{ marginBottom: 24 }}>
        <Row gutter={16} align="middle">
          <Col flex="auto">
            <Space size="large" wrap>
              <Text>省份：<Text strong>{conditions.province}</Text></Text>
              <Text>年份：<Text strong>{conditions.year}</Text></Text>
              <Text>选科：<Text strong>{conditions.subjectCombination}</Text></Text>
              <Text>分数：<Text strong>{conditions.score}</Text></Text>
              <Text>
                位次：<Text strong style={{ color: '#2563eb', fontSize: 18 }}>{conditions.rank}</Text>
              </Text>
            </Space>
          </Col>
          <Col>
            <MockDataTag />
          </Col>
        </Row>
      </Card>

      {results.length === 0 ? (
        <Card>
          <Empty description="当前条件下暂无匹配的推荐院校，请调整条件后重试" />
        </Card>
      ) : (
        <>
          {excludedCount > 0 && (
            <Paragraph type="secondary" style={{ marginBottom: 16 }}>
              另有 {excludedCount} 所院校因位次差距过大未纳入推荐。
            </Paragraph>
          )}

          {RISK_ORDER.map((level) => {
            const accent = RISK_ACCENT[level]
            const list = grouped[level]
            return (
              <div key={level} style={{ marginBottom: 24 }}>
                <div
                  className="risk-section-title"
                  style={{ background: accent.bg, border: `1px solid ${accent.border}`, borderLeft: `4px solid ${accent.color}` }}
                >
                  <RiskLevelTag level={level} />
                  <span style={{ color: accent.color }}>{RISK_TITLE[level]}</span>
                  <span style={{ fontWeight: 400, color: '#6b7280', marginLeft: 4 }}>
                    {list.length} 所 · {RISK_DESC[level]}
                  </span>
                </div>
                {list.length === 0 ? (
                  <Card>
                    <Empty image={Empty.PRESENTED_IMAGE_SIMPLE} description="暂无该类别院校" />
                  </Card>
                ) : (
                  list.map((item) => <ResultCard key={item.universityId} item={item} />)
                )}
              </div>
            )
          })}
        </>
      )}
    </div>
  )
}
