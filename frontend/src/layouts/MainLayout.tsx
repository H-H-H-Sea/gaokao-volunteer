import { useMemo } from 'react'
import { Link, Outlet, useLocation, useNavigate } from 'react-router-dom'
import { Layout, Menu, Alert, Tag, Button, Space } from 'antd'
import { ReadOutlined, StarOutlined, UserOutlined, LogoutOutlined } from '@ant-design/icons'
import { useAuth } from '@/context/AuthContext'

const { Header, Content, Footer } = Layout

const navItems = [
  { key: '/', label: <Link to="/">首页</Link> },
  { key: '/recommend', label: <Link to="/recommend">智能推荐</Link> },
  { key: '/major-recommend', label: <Link to="/major-recommend">专业推荐</Link> },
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
  const navigate = useNavigate()
  const { user, logout } = useAuth()
  const selectedKey = useMemo(() => resolveSelectedKey(location.pathname), [location.pathname])

  const handleLogout = () => {
    logout()
    navigate('/')
  }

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
          style={{ display: 'flex', alignItems: 'center', gap: 10, marginRight: 32, whiteSpace: 'nowrap' }}
        >
          <ReadOutlined style={{ fontSize: 26, color: '#2563eb' }} />
          <span style={{ fontSize: 18, fontWeight: 700, color: '#111827' }}>高考志愿助手</span>
        </Link>
        <Menu
          mode="horizontal"
          selectedKeys={[selectedKey]}
          items={navItems}
          style={{ flex: 1, minWidth: 0, borderBottom: 'none', background: 'transparent' }}
        />
        {user ? (
          <Space size={8} style={{ marginLeft: 16 }}>
            <Link to="/favorites">
              <Button type="text" icon={<StarOutlined />} size="small">
                我的收藏
              </Button>
            </Link>
            <Tag color="blue" icon={<UserOutlined />} style={{ marginInlineEnd: 0 }}>
              {user.nickname || user.username}
            </Tag>
            <Button type="text" icon={<LogoutOutlined />} size="small" onClick={handleLogout}>
              退出
            </Button>
          </Space>
        ) : (
          <Space size={8} style={{ marginLeft: 16 }}>
            <Link to="/login">
              <Button type="text" size="small">
                登录
              </Button>
            </Link>
            <Link to="/register">
              <Button type="primary" size="small">
                注册
              </Button>
            </Link>
          </Space>
        )}
      </Header>

      <Alert banner type="warning" showIcon message="模拟数据，仅用于系统功能演示" style={{ borderRadius: 0, textAlign: 'center' }} />

      <Content style={{ padding: '24px 16px 40px' }}>
        <div className="container">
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
        <div style={{ fontSize: 14, fontWeight: 500, color: '#6b7280', marginBottom: 4 }}>
          高考志愿智能推荐与数据分析平台 · Gaokao Volunteer Assistant
        </div>
        <div style={{ fontSize: 13 }}>模拟数据演示项目，仅供学习参考，不构成任何志愿填报建议</div>
      </Footer>
    </Layout>
  )
}
