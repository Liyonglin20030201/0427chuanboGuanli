import React, { useState, useEffect } from 'react';
import { Row, Col, Card, Statistic, Table, Tag, message } from 'antd';
import {
  ShipOutlined,
  TeamOutlined,
  WarningOutlined,
  ToolOutlined,
} from '@ant-design/icons';
import { shipApi, crewApi, certificateApi, maintenanceApi, shipStatusApi } from '../utils/api';
import dayjs from 'dayjs';

const Dashboard = () => {
  const [stats, setStats] = useState({
    shipCount: 0,
    crewCount: 0,
    alertCount: 0,
    maintenanceCount: 0,
  });
  const [recentShips, setRecentShips] = useState([]);
  const [expiringCertificates, setExpiringCertificates] = useState([]);
  const [upcomingMaintenance, setUpcomingMaintenance] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchDashboardData();
  }, []);

  const fetchDashboardData = async () => {
    setLoading(true);
    try {
      const [ships, crew, expiringCerts, expiredCerts, upcomingMaint] = await Promise.all([
        shipApi.getAllList(),
        crewApi.getAllList(),
        certificateApi.getExpiring(30),
        certificateApi.getExpired(),
        maintenanceApi.getUpcoming(7),
      ]);

      setStats({
        shipCount: ships.length,
        crewCount: crew.length,
        alertCount: expiringCerts.length + expiredCerts.length,
        maintenanceCount: upcomingMaint.length,
      });

      setRecentShips(ships.slice(0, 5));
      setExpiringCertificates([...expiringCerts, ...expiredCerts].slice(0, 5));
      setUpcomingMaintenance(upcomingMaint.slice(0, 5));
    } catch (error) {
      message.error('获取数据失败');
    } finally {
      setLoading(false);
    }
  };

  const certificateColumns = [
    {
      title: '证书名称',
      dataIndex: 'certificateName',
      key: 'certificateName',
    },
    {
      title: '到期日期',
      dataIndex: 'expiryDate',
      key: 'expiryDate',
      render: (date) => dayjs(date).format('YYYY-MM-DD'),
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => {
        let color = 'green';
        let text = '正常';
        if (status === 'EXPIRED') {
          color = 'red';
          text = '已过期';
        } else if (status === 'WARNING') {
          color = 'orange';
          text = '即将过期';
        }
        return <Tag color={color}>{text}</Tag>;
      },
    },
  ];

  const maintenanceColumns = [
    {
      title: '计划名称',
      dataIndex: 'planName',
      key: 'planName',
    },
    {
      title: '设备名称',
      dataIndex: 'equipmentName',
      key: 'equipmentName',
    },
    {
      title: '计划日期',
      dataIndex: 'planDate',
      key: 'planDate',
      render: (date) => dayjs(date).format('YYYY-MM-DD'),
    },
  ];

  const shipColumns = [
    {
      title: '船舶名称',
      dataIndex: 'shipName',
      key: 'shipName',
    },
    {
      title: '船舶编号',
      dataIndex: 'shipNumber',
      key: 'shipNumber',
    },
    {
      title: '船舶类型',
      dataIndex: 'shipType',
      key: 'shipType',
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => (
        <Tag color={status === 'ACTIVE' ? 'green' : 'default'}>
          {status === 'ACTIVE' ? '运行中' : status}
        </Tag>
      ),
    },
  ];

  return (
    <div>
      <h2 style={{ marginBottom: '24px' }}>系统首页</h2>
      
      <Row gutter={16} style={{ marginBottom: '24px' }}>
        <Col xs={24} sm={12} lg={6}>
          <Card>
            <Statistic
              title="船舶总数"
              value={stats.shipCount}
              prefix={<ShipOutlined style={{ color: '#1890ff' }} />}
              valueStyle={{ color: '#1890ff' }}
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card>
            <Statistic
              title="船员总数"
              value={stats.crewCount}
              prefix={<TeamOutlined style={{ color: '#52c41a' }} />}
              valueStyle={{ color: '#52c41a' }}
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card>
            <Statistic
              title="证书预警"
              value={stats.alertCount}
              prefix={<WarningOutlined style={{ color: '#fa8c16' }} />}
              valueStyle={{ color: '#fa8c16' }}
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card>
            <Statistic
              title="待处理保养"
              value={stats.maintenanceCount}
              prefix={<ToolOutlined style={{ color: '#722ed1' }} />}
              valueStyle={{ color: '#722ed1' }}
            />
          </Card>
        </Col>
      </Row>

      <Row gutter={16}>
        <Col xs={24} lg={12} style={{ marginBottom: '16px' }}>
          <Card title="最近船舶" loading={loading}>
            <Table
              columns={shipColumns}
              dataSource={recentShips}
              rowKey="id"
              pagination={false}
              size="small"
            />
          </Card>
        </Col>
        <Col xs={24} lg={12} style={{ marginBottom: '16px' }}>
          <Card title="证书预警" loading={loading}>
            <Table
              columns={certificateColumns}
              dataSource={expiringCertificates}
              rowKey="id"
              pagination={false}
              size="small"
            />
          </Card>
        </Col>
      </Row>

      <Row gutter={16}>
        <Col xs={24} lg={12}>
          <Card title="即将到期的维修保养" loading={loading}>
            <Table
              columns={maintenanceColumns}
              dataSource={upcomingMaintenance}
              rowKey="id"
              pagination={false}
              size="small"
            />
          </Card>
        </Col>
      </Row>
    </div>
  );
};

export default Dashboard;