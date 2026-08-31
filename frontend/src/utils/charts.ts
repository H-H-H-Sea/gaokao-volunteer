import type { EChartsOption } from 'echarts'
import type { AdmissionRecord } from '@/types'

export function buildTrendOption(records: AdmissionRecord[]): EChartsOption {
  const years = records.map((r) => String(r.year))
  const minScore = records.map((r) => r.minScore)
  const minRank = records.map((r) => r.minRank)
  const admitCount = records.map((r) => r.admitCount)

  return {
    color: ['#2563eb', '#fa8c16', '#52c41a'],
    tooltip: { trigger: 'axis' },
    legend: { data: ['最低分', '最低位次', '录取人数'], top: 0 },
    grid: { left: 56, right: 56, top: 44, bottom: 30 },
    xAxis: { type: 'category', data: years, boundaryGap: true },
    yAxis: [
      { type: 'value', name: '分数', scale: true },
      { type: 'value', name: '位次', scale: true, inverse: true },
      { type: 'value', name: '人数', scale: true },
    ],
    series: [
      {
        name: '最低分',
        type: 'line',
        smooth: true,
        symbolSize: 8,
        data: minScore,
        markLine: { silent: true, data: [] },
      },
      {
        name: '最低位次',
        type: 'line',
        smooth: true,
        yAxisIndex: 1,
        symbolSize: 8,
        data: minRank,
      },
      {
        name: '录取人数',
        type: 'bar',
        yAxisIndex: 2,
        barWidth: 24,
        data: admitCount,
      },
    ],
  }
}
