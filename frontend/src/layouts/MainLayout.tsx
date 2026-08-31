import { useMemo } from 'react'
import { Link, Outlet, useLocation } from 'react-router-dom'
import { Layout, Menu, Alert, Space } from 'antd'
import { ReadOutlined } from '@ant-design/icons'

const { Header, Content, Footer } = Layout

const navItems = [
  { key: '/', label: <Link to="/">首页</Link> },
  { key: '/recommend', label: <Link to="/recommend">智能推荐</Link> },
  { key: '/universities', label: <Link to="/universities">院校库</Link> },
  { key: '/majors', label: <Link to="/majors">专业库</Link> },
  { key: '/compare', label: <Link to="/compare">院校对比</Link> },
  { key: '/plan', label: <Link to="/plan">我的志愿</Link> },
]

function resolveSelectedKey(pathname: string): string {
  if (pathname === '/') return '/'
  if (pathname.startsWith('/recommend')) return '/recommend'
  if (pathname.startsWith('/universities')) return '/universities'
  if (pathname.startsWith('/majors')) return '/majors'
  if (pathname.startsWith('/compare')) return '/compare'
  if (pathname.startsWith('/plan')) return '/plan'
  return '/'
}

export default function MainLayout() {
  const location = useLocation()
  const selectedKey = useMemo(
    () => resolveSelectedKey(location.pathname),
    [location.pathname],
  )

  return (
    <Layout style={{ minHeight: '100vh' }}>
      <Header
        style={{
          position: 'sticky',
          top: 0,
          zIndex: 100,
          background: '#fff',
          borderBottom: '1px solid #eef0f3',
          display: 'flex',
          alignItems: 'center',
          paddingInline: 24,
          height: 64,
          lineHeight: 'normal',
        }}
      >
        <Link
          to="/"
          style={{ display: 'flex', alignItems: 'center', gap: 10, marginRight: 40, whiteSpace: 'nowrap' }}
        >
          <ReadOutlined style={{ fontSize: 28, color: '#2563eb' }} />
          <span style={{ fontSize: 18, fontWeight: 700, color: '#111827' }}>高考志愿助手</span>
          <span style={{ fontSize: 12, color: '#9ca3af', marginLeft: 4 }}>Gaokao Assistant</span>
        </Link>
        <Menu
          mode="horizontal"
          selectedKeys={[selectedKey]}
          items={navItems}
          style={{ flex: 1, minWidth: 0, borderBottom: 'none', background: 'transparent' }}
        />
      </Header>

      <Alert
        banner
        type="warning"
        showIcon
        message="模拟数据，仅用于系统功能演示"
        style={{ borderRadius: 0 }}
      />

      <Content style={{ padding: '24px 16px' }}>
        <div style={{ maxWidth: 1200, margin: '0 auto' }}>
          <Outlet />
        </div>
      </Content>

      <Footer
        style={{
          textAlign: 'center',
          color: '#9ca3af',
          background: '#fff',
          borderTop: '1px solid #eef0f3',
          padding: '20px 50px',
        }}
      >
        <Space direction="vertical" size={4}>
          <span style={{ fontWeight: 500, color: '#6b7280' }}>
            高考志愿智能推荐与数据分析平台 · Gaokao Volunteer Assistant
          </span>
          <span>模拟数据演示项目，仅供学习参考，不构成任何志愿填报建议</span>
        </Space>
      </Footer>
    </Layout>
  )
}
