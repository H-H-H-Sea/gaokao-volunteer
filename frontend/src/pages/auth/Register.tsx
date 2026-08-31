import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { Button, Card, Form, Input, message, Typography } from 'antd'
import { LockOutlined, SmileOutlined, UserOutlined } from '@ant-design/icons'
import { useAuth } from '@/context/AuthContext'

const { Title } = Typography

export default function Register() {
  const { register } = useAuth()
  const navigate = useNavigate()
  const [loading, setLoading] = useState(false)

  const onFinish = async (values: {
    username: string
    password: string
    confirmPassword: string
    nickname?: string
  }) => {
    setLoading(true)
    try {
      await register(values.username, values.password, values.confirmPassword, values.nickname)
      message.success('注册成功，请登录')
      navigate('/login')
    } catch (e) {
      message.error((e as Error).message)
    } finally {
      setLoading(false)
    }
  }

  return (
    <Card style={{ maxWidth: 420, margin: '48px auto' }}>
      <Title level={3} style={{ textAlign: 'center', marginBottom: 24 }}>
        注册
      </Title>
      <Form onFinish={onFinish} layout="vertical" size="large">
        <Form.Item
          name="username"
          rules={[
            { required: true, message: '请输入用户名' },
            { min: 3, max: 30, message: '用户名长度 3~30' },
            { pattern: /^[a-zA-Z0-9_]+$/, message: '仅限字母、数字、下划线' },
          ]}
        >
          <Input prefix={<UserOutlined />} placeholder="用户名（3~30 位字母/数字/下划线）" />
        </Form.Item>
        <Form.Item name="password" rules={[{ required: true, message: '请输入密码' }, { min: 6, max: 32, message: '密码长度 6~32' }]}>
          <Input.Password prefix={<LockOutlined />} placeholder="密码（6~32 位）" />
        </Form.Item>
        <Form.Item
          name="confirmPassword"
          dependencies={['password']}
          rules={[
            { required: true, message: '请再次输入密码' },
            ({ getFieldValue }) => ({
              validator(_, value) {
                if (!value || getFieldValue('password') === value) return Promise.resolve()
                return Promise.reject(new Error('两次输入的密码不一致'))
              },
            }),
          ]}
        >
          <Input.Password prefix={<LockOutlined />} placeholder="确认密码" />
        </Form.Item>
        <Form.Item name="nickname">
          <Input prefix={<SmileOutlined />} placeholder="昵称（可选）" />
        </Form.Item>
        <Form.Item>
          <Button type="primary" htmlType="submit" block loading={loading}>
            注册
          </Button>
        </Form.Item>
      </Form>
      <div style={{ textAlign: 'center', color: '#6b7280' }}>
        已有账号？<Link to="/login">去登录</Link>
      </div>
    </Card>
  )
}
