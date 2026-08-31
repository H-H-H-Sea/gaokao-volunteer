import { useEffect, useState } from 'react'
import {
  Button,
  Card,
  Col,
  Empty,
  Form,
  Input,
  InputNumber,
  Modal,
  Row,
  Select,
  Space,
  Spin,
  Table,
  Tag,
  Typography,
  message,
} from 'antd'
import {
  ArrowDownOutlined,
  ArrowUpOutlined,
  DeleteOutlined,
  EditOutlined,
  PlusOutlined,
} from '@ant-design/icons'
import type { VolunteerPlan, VolunteerItem, RiskLevel } from '@/types'
import * as planApi from '@/api/volunteerPlan'
import { universities, majors } from '@/mock/data'
import RiskLevelTag from '@/components/RiskLevelTag'
import MockDataTag from '@/components/MockDataTag'
import PageHeader from '@/components/PageHeader'

const { Title, Text } = Typography

const RISK_OPTIONS: { label: string; value: RiskLevel }[] = [
  { label: '冲', value: 'RUSH' },
  { label: '稳', value: 'STABLE' },
  { label: '保', value: 'SAFE' },
]

export default function MyPlan() {
  const [plans, setPlans] = useState<VolunteerPlan[]>([])
  const [loading, setLoading] = useState(true)
  const [planModalOpen, setPlanModalOpen] = useState(false)
  const [editingPlan, setEditingPlan] = useState<VolunteerPlan | null>(null)
  const [itemModalOpen, setItemModalOpen] = useState(false)
  const [activePlanId, setActivePlanId] = useState<number | null>(null)
  const [planForm] = Form.useForm()
  const [itemForm] = Form.useForm()

  const load = async () => {
    setLoading(true)
    try {
      const data = await planApi.listPlans()
      setPlans(data)
    } catch (e) {
      message.error((e as Error).message)
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    load()
  }, [])

  const openCreatePlan = () => {
    setEditingPlan(null)
    planForm.resetFields()
    setPlanModalOpen(true)
  }

  const openEditPlan = (plan: VolunteerPlan) => {
    setEditingPlan(plan)
    planForm.setFieldsValue(plan)
    setPlanModalOpen(true)
  }

  const handlePlanSubmit = async () => {
    const values = await planForm.validateFields()
    try {
      if (editingPlan) {
        await planApi.updatePlan(editingPlan.id, values)
        message.success('方案已更新')
      } else {
        await planApi.createPlan(values)
        message.success('方案已创建')
      }
      setPlanModalOpen(false)
      load()
    } catch (e) {
      message.error((e as Error).message)
    }
  }

  const handleDeletePlan = async (id: number) => {
    try {
      await planApi.deletePlan(id)
      message.success('方案已删除')
      load()
    } catch (e) {
      message.error((e as Error).message)
    }
  }

  const openAddItem = (planId: number) => {
    setActivePlanId(planId)
    itemForm.resetFields()
    setItemModalOpen(true)
  }

  const handleAddItem = async () => {
    const values = await itemForm.validateFields()
    try {
      await planApi.addItem(activePlanId!, values)
      message.success('已添加志愿')
      setItemModalOpen(false)
      load()
    } catch (e) {
      message.error((e as Error).message)
    }
  }

  const handleRemoveItem = async (planId: number, itemId: number) => {
    try {
      await planApi.removeItem(planId, itemId)
      message.success('已删除志愿')
      load()
    } catch (e) {
      message.error((e as Error).message)
    }
  }

  const handleMove = async (plan: VolunteerPlan, index: number, direction: -1 | 1) => {
    const items = [...plan.items].sort((a, b) => a.sortOrder - b.sortOrder)
    const current = items[index]
    const target = items[index + direction]
    if (!current || !target) return
    try {
      await planApi.updateItem(plan.id, current.id, { sortOrder: target.sortOrder })
      await planApi.updateItem(plan.id, target.id, { sortOrder: current.sortOrder })
      load()
    } catch (e) {
      message.error((e as Error).message)
    }
  }

  const itemColumns = (plan: VolunteerPlan) => {
    const sorted = [...plan.items].sort((a, b) => a.sortOrder - b.sortOrder)
    return [
      {
        title: '序号',
        key: 'idx',
        width: 60,
        render: (_: unknown, item: VolunteerItem) => sorted.findIndex((i) => i.id === item.id) + 1,
      },
      {
        title: '院校',
        key: 'university',
        render: (_: unknown, item: VolunteerItem) => (
          <Space direction="vertical" size={0}>
            <Text strong>{item.universityName}</Text>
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
        render: (v?: number | null) => (v != null ? <Text strong style={{ color: '#2563eb' }}>{v}</Text> : '—'),
      },
      {
        title: '操作',
        key: 'action',
        width: 140,
        render: (_: unknown, item: VolunteerItem, index: number) => (
          <Space size={4}>
            <Button size="small" icon={<ArrowUpOutlined />} disabled={index === 0} onClick={() => handleMove(plan, index, -1)} />
            <Button size="small" icon={<ArrowDownOutlined />} disabled={index === sorted.length - 1} onClick={() => handleMove(plan, index, 1)} />
            <Button size="small" danger icon={<DeleteOutlined />} onClick={() => handleRemoveItem(plan.id, item.id)} />
          </Space>
        ),
      },
    ]
  }

  return (
    <div className="fade-in">
      <PageHeader
        title="我的志愿"
        subtitle={<Space><span>管理志愿方案与志愿项（真实后端数据）</span><MockDataTag /></Space>}
        extra={<Button type="primary" icon={<PlusOutlined />} onClick={openCreatePlan}>新建方案</Button>}
      />

      {loading ? (
        <div style={{ textAlign: 'center', padding: 80 }}>
          <Spin size="large" />
        </div>
      ) : plans.length === 0 ? (
        <Card>
          <Empty description="暂无志愿方案，点击右上角「新建方案」开始" />
        </Card>
      ) : (
        plans.map((plan) => {
          const rush = plan.items.filter((i) => i.riskLevel === 'RUSH').length
          const stable = plan.items.filter((i) => i.riskLevel === 'STABLE').length
          const safe = plan.items.filter((i) => i.riskLevel === 'SAFE').length

          return (
            <Card key={plan.id} style={{ marginBottom: 24 }}>
              <Row gutter={[16, 16]} align="middle" style={{ marginBottom: 16 }}>
                <Col flex="auto">
                  <Space direction="vertical" size={4}>
                    <Space wrap>
                      <Title level={4} style={{ margin: 0 }}>{plan.name}</Title>
                      <Button size="small" icon={<EditOutlined />} onClick={() => openEditPlan(plan)}>重命名</Button>
                      <Button size="small" danger icon={<DeleteOutlined />} onClick={() => handleDeletePlan(plan.id)}>删除</Button>
                    </Space>
                    <Text type="secondary">
                      {[plan.province, plan.year && `${plan.year} 年`, plan.subjectType, plan.candidateScore && `分数 ${plan.candidateScore}`, plan.candidateRank && `位次 ${plan.candidateRank}`]
                        .filter(Boolean)
                        .join(' · ') || '未填写考生信息'}
                    </Text>
                  </Space>
                </Col>
                <Col>
                  <Space size={24}>
                    <Text>冲 <Text strong style={{ color: '#fa8c16' }}>{rush}</Text></Text>
                    <Text>稳 <Text strong style={{ color: '#52c41a' }}>{stable}</Text></Text>
                    <Text>保 <Text strong style={{ color: '#1677ff' }}>{safe}</Text></Text>
                    <Button type="primary" icon={<PlusOutlined />} onClick={() => openAddItem(plan.id)}>添加志愿</Button>
                  </Space>
                </Col>
              </Row>
              <Table
                rowKey="id"
                columns={itemColumns(plan)}
                dataSource={[...plan.items].sort((a, b) => a.sortOrder - b.sortOrder)}
                pagination={false}
                size="middle"
                scroll={{ x: 'max-content' }}
              />
            </Card>
          )
        })
      )}

      {/* 新建/编辑方案 */}
      <Modal
        title={editingPlan ? '编辑方案' : '新建方案'}
        open={planModalOpen}
        onOk={handlePlanSubmit}
        onCancel={() => setPlanModalOpen(false)}
        okText="保存"
        cancelText="取消"
      >
        <Form form={planForm} layout="vertical" style={{ marginTop: 16 }}>
          <Form.Item name="name" label="方案名称" rules={[{ required: true, message: '请输入方案名称' }]}>
            <Input placeholder="如：我的第一套志愿方案" />
          </Form.Item>
          <Row gutter={12}>
            <Col span={12}>
              <Form.Item name="province" label="省份">
                <Select allowClear placeholder="选择省份" options={['四川', '北京', '上海', '广东', '江苏', '浙江', '湖北'].map((p) => ({ label: p, value: p }))} />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item name="year" label="年份">
                <InputNumber min={2020} max={2030} style={{ width: '100%' }} placeholder="如 2024" />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item name="subjectType" label="科类">
                <Select allowClear placeholder="选择科类" options={['物理类', '历史类'].map((s) => ({ label: s, value: s }))} />
              </Form.Item>
            </Col>
            <Col span={6}>
              <Form.Item name="candidateScore" label="分数">
                <InputNumber min={0} max={750} style={{ width: '100%' }} placeholder="分数" />
              </Form.Item>
            </Col>
            <Col span={6}>
              <Form.Item name="candidateRank" label="位次">
                <InputNumber min={1} style={{ width: '100%' }} placeholder="位次" />
              </Form.Item>
            </Col>
          </Row>
        </Form>
      </Modal>

      {/* 添加志愿项 */}
      <Modal
        title="添加志愿项"
        open={itemModalOpen}
        onOk={handleAddItem}
        onCancel={() => setItemModalOpen(false)}
        okText="确认添加"
        cancelText="取消"
      >
        <Form form={itemForm} layout="vertical" style={{ marginTop: 16 }}>
          <Form.Item name="universityId" label="选择院校" rules={[{ required: true, message: '请选择院校' }]}>
            <Select
              showSearch
              optionFilterProp="label"
              placeholder="搜索并选择院校"
              options={universities.map((u) => ({ label: `${u.name}（${u.province} · ${u.level}）`, value: u.id }))}
            />
          </Form.Item>
          <Form.Item name="majorId" label="意向专业（可选）">
            <Select
              allowClear
              showSearch
              optionFilterProp="label"
              placeholder="选择专业"
              options={majors.map((m) => ({ label: m.name, value: m.id }))}
            />
          </Form.Item>
          <Form.Item name="riskLevel" label="冲/稳/保" rules={[{ required: true, message: '请选择类型' }]}>
            <Select options={RISK_OPTIONS} placeholder="选择冲、稳或保" />
          </Form.Item>
          <Form.Item name="recommendationScore" label="推荐分（可选）">
            <InputNumber min={0} max={100} style={{ width: '100%' }} placeholder="0-100" />
          </Form.Item>
          <Form.Item name="reason" label="推荐理由（可选）">
            <Input.TextArea rows={2} placeholder="推荐理由快照" />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  )
}
