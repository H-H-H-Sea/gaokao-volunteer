import { useEffect, useState } from 'react'
import { Button, Card, Col, Empty, Form, Modal, Row, Select, Space, Spin, Statistic, Table, Tag, Typography, message } from 'antd'
import { DeleteOutlined, PlusOutlined } from '@ant-design/icons'
import type { VolunteerPlan, VolunteerItem, RiskLevel } from '@/types'
import { fetchPlans, addPlanItem, removePlanItem } from '@/mock/api'
import { universities } from '@/mock/data'
import RiskLevelTag from '@/components/RiskLevelTag'
import MockDataTag from '@/components/MockDataTag'

const { Title, Paragraph, Text } = Typography

const RISK_OPTIONS: { label: string; value: RiskLevel }[] = [
  { label: '冲', value: 'RUSH' },
  { label: '稳', value: 'STABLE' },
  { label: '保', value: 'SAFE' },
]

const RISK_META: Record<RiskLevel, { score: number; text: string }> = {
  RUSH: { score: 68, text: '冲刺院校：录取位次略高于当前考生，可作为冲刺目标。' },
  STABLE: { score: 82, text: '稳妥院校：录取位次与当前考生匹配，录取把握较大。' },
  SAFE: { score: 72, text: '保底院校：录取位次明显低于当前考生，作为保底选择。' },
}

export default function MyPlan() {
  const [plans, setPlans] = useState<VolunteerPlan[]>([])
  const [loading, setLoading] = useState(true)
  const [modalOpen, setModalOpen] = useState(false)
  const [activePlanId, setActivePlanId] = useState<number | null>(null)
  const [form] = Form.useForm()

  const refresh = async () => {
    const data = await fetchPlans()
    setPlans(data)
    setLoading(false)
  }

  useEffect(() => {
    refresh()
  }, [])

  const openAddModal = (planId: number) => {
    setActivePlanId(planId)
    setModalOpen(true)
  }

  const handleAdd = async () => {
    const values = await form.validateFields()
    const uni = universities.find((u) => u.id === values.universityId)
    const meta = RISK_META[values.riskLevel as RiskLevel]
    const item: Omit<VolunteerItem, 'id'> = {
      universityId: values.universityId,
      universityName: uni?.name ?? '未知院校',
      majorName: values.majorName,
      riskLevel: values.riskLevel as RiskLevel,
      recommendationScore: meta.score,
      reason: meta.text,
      dataSource: 'MOCK',
    }
    const updated = await addPlanItem(activePlanId!, item)
    setPlans(updated)
    setModalOpen(false)
    form.resetFields()
    message.success('已添加志愿')
  }

  const handleRemove = async (planId: number, itemId: number) => {
    const updated = await removePlanItem(planId, itemId)
    setPlans(updated)
    message.success('已删除志愿')
  }

  if (loading) {
    return (
      <div style={{ textAlign: 'center', padding: 80 }}>
        <Spin size="large" />
      </div>
    )
  }

  return (
    <div>
      <Space direction="vertical" size={8} style={{ marginBottom: 20 }}>
        <Title level={3} style={{ margin: 0 }}>
          我的志愿
        </Title>
        <Space>
          <Paragraph type="secondary" style={{ marginBottom: 0 }}>
            管理志愿方案与志愿项
          </Paragraph>
          <MockDataTag />
        </Space>
      </Space>

      {plans.length === 0 ? (
        <Card>
          <Empty description="暂无志愿方案" />
        </Card>
      ) : (
        plans.map((plan) => {
          const rush = plan.items.filter((i) => i.riskLevel === 'RUSH').length
          const stable = plan.items.filter((i) => i.riskLevel === 'STABLE').length
          const safe = plan.items.filter((i) => i.riskLevel === 'SAFE').length

          const columns = [
            { title: '序号', key: 'idx', width: 60, render: (_: unknown, __: VolunteerItem, idx: number) => idx + 1 },
            {
              title: '院校',
              dataIndex: 'universityName',
              key: 'universityName',
              render: (v: string, item: VolunteerItem) => (
                <Space direction="vertical" size={0}>
                  <Text strong>{v}</Text>
                  {item.majorName && <Text type="secondary" style={{ fontSize: 12 }}>{item.majorName}</Text>}
                </Space>
              ),
            },
            {
              title: '冲/稳/保',
              dataIndex: 'riskLevel',
              key: 'riskLevel',
              width: 100,
              render: (v: RiskLevel) => <RiskLevelTag level={v} />,
            },
            {
              title: '推荐分',
              dataIndex: 'recommendationScore',
              key: 'recommendationScore',
              width: 90,
              render: (v: number) => <Text strong style={{ color: '#2563eb' }}>{v}</Text>,
            },
            { title: '推荐理由', dataIndex: 'reason', key: 'reason', ellipsis: true },
            {
              title: '操作',
              key: 'action',
              width: 90,
              render: (_: unknown, item: VolunteerItem) => (
                <Button
                  type="text"
                  danger
                  size="small"
                  icon={<DeleteOutlined />}
                  onClick={() => handleRemove(plan.id, item.id)}
                />
              ),
            },
          ]

          return (
            <Card key={plan.id} style={{ marginBottom: 24 }}>
              <Row gutter={[16, 16]} align="middle" style={{ marginBottom: 16 }}>
                <Col flex="auto">
                  <Space direction="vertical" size={4}>
                    <Space wrap>
                      <Title level={4} style={{ margin: 0 }}>
                        {plan.name}
                      </Title>
                      <Tag color="blue">默认方案</Tag>
                    </Space>
                    <Text type="secondary">
                      {plan.province} · {plan.year} 年 · 分数 {plan.score} · 位次 {plan.rank}
                    </Text>
                  </Space>
                </Col>
                <Col>
                  <Space size={24}>
                    <Statistic title="冲" value={rush} valueStyle={{ color: '#fa8c16', fontSize: 20 }} />
                    <Statistic title="稳" value={stable} valueStyle={{ color: '#52c41a', fontSize: 20 }} />
                    <Statistic title="保" value={safe} valueStyle={{ color: '#1677ff', fontSize: 20 }} />
                    <Button type="primary" icon={<PlusOutlined />} onClick={() => openAddModal(plan.id)}>
                      添加志愿
                    </Button>
                  </Space>
                </Col>
              </Row>
              <Table
                rowKey="id"
                columns={columns}
                dataSource={plan.items}
                pagination={false}
                size="middle"
                scroll={{ x: 'max-content' }}
              />
            </Card>
          )
        })
      )}

      <Modal
        title="添加志愿项"
        open={modalOpen}
        onOk={handleAdd}
        onCancel={() => setModalOpen(false)}
        okText="确认添加"
        cancelText="取消"
        destroyOnClose
      >
        <Form form={form} layout="vertical" style={{ marginTop: 16 }}>
          <Form.Item name="universityId" label="选择院校" rules={[{ required: true, message: '请选择院校' }]}>
            <Select
              showSearch
              optionFilterProp="label"
              placeholder="搜索并选择院校"
              options={universities.map((u) => ({
                label: `${u.name}（${u.province} · ${u.level}）`,
                value: u.id,
              }))}
            />
          </Form.Item>
          <Form.Item name="majorName" label="意向专业（可选）">
            <Select
              allowClear
              placeholder="如 计算机科学与技术"
              options={['计算机科学与技术', '软件工程', '人工智能', '电子信息工程', '通信工程', '临床医学', '金融学'].map((m) => ({
                label: m,
                value: m,
              }))}
            />
          </Form.Item>
          <Form.Item name="riskLevel" label="冲/稳/保" rules={[{ required: true, message: '请选择类型' }]}>
            <Select options={RISK_OPTIONS} placeholder="选择冲、稳或保" />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  )
}
