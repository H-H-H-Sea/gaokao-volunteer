import { useMemo, useState } from 'react'
import { useLocation } from 'react-router-dom'
import { Card, Empty, Select, Space, Table, Typography } from 'antd'
import type { University } from '@/types'
import { universities, admissionRecords, getUniversity } from '@/mock/data'
import LevelTag from '@/components/LevelTag'
import MockDataTag from '@/components/MockDataTag'

const { Title, Paragraph } = Typography

const MAX_COMPARE = 4

interface CompareRow {
  attribute: string
  values: React.ReactNode[]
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
    const n = selectedUniversities.length
    const empty = new Array(n).fill('—')

    const recordsByUni = selectedUniversities.map((u) =>
      admissionRecords
        .filter((r) => r.universityId === u.id)
        .sort((a, b) => a.year - b.year),
    )

    const yearRow = (year: number, field: 'minScore' | 'minRank') => {
      return {
        attribute: `${year} 年${field === 'minScore' ? '最低分' : '最低位次'}`,
        values: recordsByUni.map((recs) => {
          const rec = recs.find((r) => r.year === year)
          return rec ? rec[field] : '—'
        }),
      }
    }

    return [
      { attribute: '院校层次', values: selectedUniversities.map((u) => <LevelTag level={u.level} />) },
      { attribute: '院校类型', values: selectedUniversities.map((u) => u.type) },
      { attribute: '办学性质', values: selectedUniversities.map((u) => u.nature) },
      { attribute: '所在地区', values: selectedUniversities.map((u) => `${u.province} · ${u.city}`) },
      {
        attribute: '标签',
        values: selectedUniversities.map((u) => u.tags.join('、')),
      },
      yearRow(2021, 'minScore'),
      yearRow(2022, 'minScore'),
      yearRow(2023, 'minScore'),
      yearRow(2021, 'minRank'),
      yearRow(2022, 'minRank'),
      yearRow(2023, 'minRank'),
      {
        attribute: '2023 录取人数',
        values: recordsByUni.map((recs) => {
          const rec = recs.find((r) => r.year === 2023)
          return rec ? rec.admitCount : '—'
        }),
      },
    ]
  }, [selectedUniversities])

  const columns = [
    {
      title: '对比项',
      dataIndex: 'attribute',
      key: 'attribute',
      fixed: 'left' as const,
      width: 160,
    },
    ...selectedUniversities.map((u, idx) => ({
      title: u.name,
      key: String(u.id),
      render: (_: unknown, row: CompareRow) => row.values[idx],
    })),
  ]

  return (
    <div>
      <Space direction="vertical" size={8} style={{ marginBottom: 20 }}>
        <Title level={3} style={{ margin: 0 }}>
          院校对比
        </Title>
        <Space>
          <Paragraph type="secondary" style={{ marginBottom: 0 }}>
            最多选择 {MAX_COMPARE} 所院校进行并排对比
          </Paragraph>
          <MockDataTag />
        </Space>
      </Space>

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
          />
        </Card>
      )}
    </div>
  )
}
