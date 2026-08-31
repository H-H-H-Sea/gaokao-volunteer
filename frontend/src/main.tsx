import React from 'react'
import ReactDOM from 'react-dom/client'
import { BrowserRouter } from 'react-router-dom'
import { ConfigProvider } from 'antd'
import zhCN from 'antd/locale/zh_CN'
import dayjs from 'dayjs'
import 'dayjs/locale/zh-cn'
import App from './App'
import { AuthProvider } from './context/AuthContext'
import './index.css'

dayjs.locale('zh-cn')

ReactDOM.createRoot(document.getElementById('root')!).render(
  <React.StrictMode>
    <ConfigProvider
      locale={zhCN}
      theme={{
        token: {
          colorPrimary: '#2563eb',
          colorInfo: '#2563eb',
          colorLink: '#2563eb',
          colorSuccess: '#16a34a',
          colorWarning: '#f59e0b',
          colorError: '#dc2626',
          colorTextBase: '#111827',
          colorTextSecondary: '#4b5563',
          colorBgLayout: '#f5f7fa',
          borderRadius: 8,
          fontSize: 14,
        },
        components: {
          Card: { paddingLG: 24 },
          Table: { headerBg: '#f8fafc', headerColor: '#4b5563', headerSplitColor: 'transparent' },
          Menu: { horizontalItemSelectedColor: '#2563eb', itemSelectedColor: '#2563eb' },
        },
      }}
    >
      <BrowserRouter>
        <AuthProvider>
          <App />
        </AuthProvider>
      </BrowserRouter>
    </ConfigProvider>
  </React.StrictMode>,
)
