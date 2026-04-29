import React, { useState, useEffect } from 'react';
import { Layout, Menu, Dropdown, Avatar, Button, message } from 'antd';
import { useNavigate, useLocation } from 'react-router-dom';
import {
  DashboardOutlined,
  CarOutlined,
  LineChartOutlined,
  ToolOutlined,
  FileTextOutlined,
  TeamOutlined,
  BookOutlined,
  LogoutOutlined,
  UserOutlined,
  MenuUnfoldOutlined,
  MenuFoldOutlined,
  BellOutlined,
  FireOutlined,
  InboxOutlined,
  ScheduleOutlined,
  ThunderboltOutlined,
  SafetyCertificateOutlined,
  WarningOutlined,
} from '@ant-design/icons';
import { certificateApi, maintenanceApi } from '../utils/api';

const { Header, Sider, Content } = Layout;

const MainLayout = ({ children, onLogout, notificationBell }) => {
  const navigate = useNavigate();
  const location = useLocation();
  const [collapsed, setCollapsed] = useState(false);
  const [user, setUser] = useState(null);
  const [alertCount, setAlertCount] = useState(0);

  useEffect(() => {
    const userData = localStorage.getItem('user');
    if (userData) {
      setUser(JSON.parse(userData));
    }
    fetchAlertCount();
  }, []);

  const fetchAlertCount = async () => {
    try {
      const [expiringCerts, expiredCerts, upcomingMaintenance] = await Promise.all([
        certificateApi.getExpiring(30),
        certificateApi.getExpired(),
        maintenanceApi.getUpcoming(7),
      ]);
      const total = expiringCerts.length + expiredCerts.length + upcomingMaintenance.length;
      setAlertCount(total);
    } catch (error) {
      console.error('获取预警数量失败:', error);
    }
  };

  const handleLogout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    message.success('已退出登录');
    onLogout();
  };

  const userMenu = [
    {
      key: 'logout',
      icon: <LogoutOutlined />,
      label: '退出登录',
      onClick: handleLogout,
    },
  ];

  const menuItems = [
    {
      key: '/dashboard',
      icon: <DashboardOutlined />,
      label: '首页',
      onClick: () => navigate('/dashboard'),
    },
    {
      key: '/ships',
      icon: <CarOutlined />,
      label: '船舶档案管理',
      onClick: () => navigate('/ships'),
    },
    {
      key: '/monitoring',
      icon: <LineChartOutlined />,
      label: '动态监控',
      onClick: () => navigate('/monitoring'),
    },
    {
      key: '/maintenance',
      icon: <ToolOutlined />,
      label: '维修保养计划',
      onClick: () => navigate('/maintenance'),
    },
    {
      key: '/certificates',
      icon: <FileTextOutlined />,
      label: '证书预警',
      onClick: () => navigate('/certificates'),
    },
    {
      key: '/crew',
      icon: <TeamOutlined />,
      label: '船员指派',
      onClick: () => navigate('/crew'),
    },
    {
      key: '/voyage-logs',
      icon: <BookOutlined />,
      label: '航行日志',
      onClick: () => navigate('/voyage-logs'),
    },
    {
      key: '/fuel',
      icon: <FireOutlined />,
      label: '油耗与能效管理',
      onClick: () => navigate('/fuel'),
    },
    {
      key: '/inventory',
      icon: <InboxOutlined />,
      label: '备件与物料库存',
      onClick: () => navigate('/inventory'),
    },
    {
      key: '/voyage-plans',
      icon: <ScheduleOutlined />,
      label: '航次计划管理',
      onClick: () => navigate('/voyage-plans'),
    },
    {
      key: '/weather',
      icon: <ThunderboltOutlined />,
      label: '气象与海况预警',
      onClick: () => navigate('/weather'),
    },
    {
      key: '/safety-inspections',
      icon: <WarningOutlined />,
      label: '安全检查与缺陷整改',
      onClick: () => navigate('/safety-inspections'),
    },
  ];

  return (
    <Layout className="layout">
      <Sider trigger={null} collapsible collapsed={collapsed}>
        <div className="logo">
          <h1>{collapsed ? '船管' : '船舶信息管理系统'}</h1>
        </div>
        <Menu
          theme="dark"
          mode="inline"
          selectedKeys={[location.pathname]}
          items={menuItems}
        />
      </Sider>
      <Layout>
        <Header
          style={{
            padding: '0 24px',
            background: '#fff',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'space-between',
          }}
        >
          <Button
            type="text"
            icon={collapsed ? <MenuUnfoldOutlined /> : <MenuFoldOutlined />}
            onClick={() => setCollapsed(!collapsed)}
            style={{ fontSize: '16px', width: 64, height: 64 }}
          />
          <div style={{ display: 'flex', alignItems: 'center', gap: '16px' }}>
            {notificationBell || (
              <Button
                type="text"
                icon={<BellOutlined style={{ fontSize: '18px' }} />}
                onClick={() => navigate('/certificates')}
                style={{ position: 'relative' }}
              >
                {alertCount > 0 && (
                  <span
                    style={{
                      position: 'absolute',
                      top: 8,
                      right: 8,
                      background: '#ff4d4f',
                      color: '#fff',
                      borderRadius: '50%',
                      width: '18px',
                      height: '18px',
                      fontSize: '12px',
                      display: 'flex',
                      alignItems: 'center',
                      justifyContent: 'center',
                    }}
                  >
                    {alertCount}
                  </span>
                )}
              </Button>
            )}
            <Dropdown menu={{ items: userMenu }} placement="bottomRight">
              <div style={{ cursor: 'pointer', display: 'flex', alignItems: 'center', gap: '8px' }}>
                <Avatar icon={<UserOutlined />} />
                <span>{user?.realName || user?.username}</span>
              </div>
            </Dropdown>
          </div>
        </Header>
        <Content className="site-layout-content">
          {children}
        </Content>
      </Layout>
    </Layout>
  );
};

export default MainLayout;