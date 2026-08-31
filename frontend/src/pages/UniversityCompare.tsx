import { useMemo, useState } from 'react'
import type { ReactNode } from 'react'
import { useLocation } from 'react-router-dom'
import { Card, Empty, Select, Space, Table, Typography } from 'antd'
import type { University } from '@/types'
import { universities, admissionRecords, getUniversity } from '@/mock/data'
import LevelTag from '@/components/LevelTag'
import MockDataTag from '@/components/MockDataTag'
import PageHeader from '@/components/PageHeader'

const { Text } = Typography
const MAX_COMPARE = 4

interface CompareRow {
  attribute: string
  values: ReactNode[]
}

// 高亮最优（绿）与最差（红）值
function highlight(values: (number | string)[], better: 'high' | 'low'): ReactNode[] {
  const nums = values.map((v) => (typeof v === 'number' ? v : null))
  const valid = nums.filter((v): v is number => v !== null)
  if (valid.length === 0) return values.map((v, i) => <Text key={i}>{v}</Text>)

  const best = better === 'high' ? Math.max(...valid) : Math.min(...valid)
  const worst = better === 'high' ? Math.min(...valid) : Math.max(...valid)

  return nums.map((v, i) => {
    if (v === null) return <Text key={i}>—</Text>
    if (v === best && best !== worst) {
      return (
        <Text key={i} strong style={{ color: '#16a34a' }}>
          {v} <span style={{ fontSize: 12 }}>最佳</span>
        </Text>
      )
    }
    if (v === worst && best !== worst) {
      return (
        <Text key={i} style={{ color: '#dc2626' }}>
          {v}
        </Text>
      )
    }
    return <Text key={i}>{v}</Text>
  })
}

export default function UniversityCompare() {
  const location = useLocation()
  const initIds = (location.state as { initIds?: number[] } | null)?.initIds ?? []
  const [selectedIds, setSelectedIds] = useState<number[]>(initIds.slice(0, MAX_COMPARE))

  const selectedUniversities = useMemo(
    () => selectedIds.map((id) => getUniversity(id)).filter(Boolean) as University[],
    [selectedIds],
  )

  const rows = useMemo<CompareRow[]>(() => {
    if (selectedUniversities.length === 0) return []
    const recordsByUni = selectedUniversities.map((u) =>
      admissionRecords.filter((r) => r.universityId === u.id).sort((a, b) => a.year - b.year),
    )

    const yearRow = (year: number, field: 'minScore' | 'minRank' | 'admitCount') => {
      const label = field === 'minScore' ? '最低分' : field === 'minRank' ? '最低位次' : '录取人数'
      const raw = recordsByUni.map((recs) => {
        const rec = recs.find((r) => r.year === year)
        return rec ? rec[field] : '—'
      })
      const better = field === 'minRank' ? 'low' : 'high'
      return {
        attribute: `${year} 年${label}`,
        values: highlight(raw, better),
      }
    }

    return [
      {
        attribute: '院校层次',
        values: selectedUniversities.map((u) => <LevelTag level={u.level} />),
      },
      { attribute: '院校类型', values: selectedUniversities.map((u) => u.type) },
      { attribute: '办学性质', values: selectedUniversities.map((u) => u.nature) },
      { attribute: '所在地区', values: selectedUniversities.map((u) => `${u.province} · ${u.city}`) },
      { attribute: '标签', values: selectedUniversities.map((u) => u.tags.join('、')) },
      yearRow(2021, 'minScore'),
      yearRow(2022, 'minScore'),
      yearRow(2023, 'minScore'),
      yearRow(2021, 'minRank'),
      yearRow(2022, 'minRank'),
      yearRow(2023, 'minRank'),
      yearRow(2023, 'admitCount'),
    ]
  }, [selectedUniversities])

  const columns = [
    { title: '对比项', dataIndex: 'attribute', key: 'attribute', fixed: 'left' as const, width: 160 },
    ...selectedUniversities.map((u, idx) => ({
      title: u.name,
      key: String(u.id),
      render: (_: unknown, row: CompareRow) => row.values[idx],
    })),
  ]

  return (
    <div className="fade-in">
      <PageHeader
        title="院校对比"
        subtitle={
          <Space>
            <span>最多选择 {MAX_COMPARE} 所院校进行并排对比</span>
            <MockDataTag />
          </Space>
        }
      />

      <Card style={{ marginBottom: 16 }}>
        <Select
          mode="multiple"
          allowClear
          placeholder="搜索并选择要对比的院校"
          style={{ width: '100%' }}
          maxCount={MAX_COMPARE}
          value={selectedIds}
          onChange={setSelectedIds}
          options={universities.map((u) => ({
            label: `${u.name}（${u.province} · ${u.level}）`,
            value: u.id,
          }))}
        />
        <Text type="secondary" style={{ fontSize: 12, display: 'block', marginTop: 8 }}>
          说明：数值列中 <Text strong style={{ color: '#16a34a' }}>绿色「最佳」</Text> 表示该列对考生最有利的院校；
          最低位次越低、最低分与录取人数越高越有利。
        </Text>
      </Card>

      {selectedUniversities.length === 0 ? (
        <Card>
          <Empty description="请先选择要对比的院校" />
        </Card>
      ) : (
        <Card>
          <Table
            rowKey="attribute"
            columns={columns}
            dataSource={rows}
            pagination={false}
            scroll={{ x: 'max-content' }}
            size="middle"
            bordered
          />
        </Card>
      )}
    </div>
  )
}
