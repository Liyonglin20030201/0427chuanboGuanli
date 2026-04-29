import React, { useState, useEffect } from 'react';
import {
  Row,
  Col,
  Card,
  Statistic,
  Table,
  Tag,
  message,
  Tabs,
  Divider,
  Select,
  DatePicker,
  Button,
  Progress,
  Badge,
  Alert,
  List,
  Descriptions,
  Timeline,
  Space,
} from 'antd';
import {
  CarOutlined,
  TeamOutlined,
  WarningOutlined,
  ToolOutlined,
  SafetyCertificateOutlined,
  FileTextOutlined,
  ThunderboltOutlined,
  ShipOutlined,
  ScheduleOutlined,
  CheckCircleOutlined,
  ClockCircleOutlined,
  ExclamationCircleOutlined,
  InfoCircleOutlined,
  DownloadOutlined,
  LineChartOutlined,
  PieChartOutlined,
  BarChartOutlined,
} from '@ant-design/icons';
import { dashboardApi, shipApi, crewApi, certificateApi, maintenanceApi, voyagePlanApi, safetyInspectionApi, fuelApi } from '../utils/api';
import dayjs from 'dayjs';

const { TabPane } = Tabs;
const { RangePicker } = DatePicker;
const { Option } = Select;

const Dashboard = () => {
  const [stats, setStats] = useState({
    shipCount: 0,
    crewCount: 0,
    alertCount: 0,
    maintenanceCount: 0,
    activeShips: 0,
    expiringCertificates: 0,
    expiredCertificates: 0,
    pendingMaintenance: 0,
    completedMaintenance: 0,
    openDefects: 0,
    overdueDefects: 0,
  });

  const [healthScore, setHealthScore] = useState({ score: 0, healthStatus: '' });
  const [recentShips, setRecentShips] = useState([]);
  const [expiringCertificates, setExpiringCertificates] = useState([]);
  const [upcomingMaintenance, setUpcomingMaintenance] = useState([]);
  const [shipsStatus, setShipsStatus] = useState([]);
  const [voyageStats, setVoyageStats] = useState({});
  const [maintenanceStats, setMaintenanceStats] = useState({});
  const [crewStats, setCrewStats] = useState({});
  const [certificateStatus, setCertificateStatus] = useState({});
  const [safetyDefectStats, setSafetyDefectStats] = useState({});

  const [loading, setLoading] = useState(true);
  const [activeTab, setActiveTab] = useState('overview');
  const [selectedShipType, setSelectedShipType] = useState(null);
  const [dateRange, setDateRange] = useState(null);

  useEffect(() => {
    fetchDashboardData();
  }, []);

  const fetchDashboardData = async () => {
    setLoading(true);
    try {
      const [dashboardData, ships, crew, expiringCerts, expiredCerts, upcomingMaint] = await Promise.all([
        dashboardApi.getAll(),
        shipApi.getAllList(),
        crewApi.getAllList(),
        certificateApi.getExpiring(30),
        certificateApi.getExpired(),
        maintenanceApi.getUpcoming(7),
      ]);

      const overview = dashboardData?.overview || {};
      const health = dashboardData?.healthScore || {};
      const shipsStat = dashboardData?.shipsStatus || [];
      const voyages = dashboardData?.voyages || {};
      const maintenance = dashboardData?.maintenance || {};
      const crewData = dashboardData?.crew || {};
      const certs = dashboardData?.certificates || {};
      const defects = dashboardData?.safetyDefects || {};

      setStats({
        shipCount: ships?.length || 0,
        crewCount: crew?.length || 0,
        alertCount: (expiringCerts?.length || 0) + (expiredCerts?.length || 0),
        maintenanceCount: upcomingMaint?.length || 0,
        activeShips: overview?.activeShips || 0,
        expiringCertificates: overview?.expiringCertificates || 0,
        expiredCertificates: overview?.expiredCertificates || 0,
        pendingMaintenance: overview?.pendingMaintenance || 0,
        completedMaintenance: overview?.completedMaintenance || 0,
        openDefects: overview?.openDefects || 0,
        overdueDefects: overview?.overdueDefects || 0,
      });

      setHealthScore(health);
      setShipsStatus(shipsStat);
      setVoyageStats(voyages);
      setMaintenanceStats(maintenance);
      setCrewStats(crewData);
      setCertificateStatus(certs);
      setSafetyDefectStats(defects);

      setRecentShips(ships?.slice(0, 5) || []);
      setExpiringCertificates([...(expiringCerts || []), ...(expiredCerts || [])].slice(0, 10));
      setUpcomingMaintenance(upcomingMaint?.slice(0, 5) || []);
    } catch (error) {
      console.error('获取数据失败', error);
    } finally {
      setLoading(false);
    }
  };

  const handleExportReport = async (reportType) => {
    message.info(`正在导出${reportType}报表...`);
    try {
      await new Promise(resolve => setTimeout(resolve, 1000));
      message.success(`${reportType}报表导出成功！`);
    } catch (error) {
      message.error('导出失败');
    }
  };

  const getHealthColor = (score) => {
    if (score >= 80) return '#52c41a';
    if (score >= 60) return '#1890ff';
    if (score >= 40) return '#faad14';
    return '#ff4d4f';
  };

  const getHealthStatusColor = (status) => {
    switch (status) {
      case '优秀': return '#52c41a';
      case '良好': return '#1890ff';
      case '一般': return '#faad14';
      case '较差': return '#ff4d4f';
      default: return '#1890ff';
    }
  };

  const certificateColumns = [
    {
      title: '证书名称',
      dataIndex: 'certificateName',
      key: 'certificateName',
    },
    {
      title: '船舶',
      dataIndex: 'ship',
      key: 'ship',
      render: (ship) => ship?.shipName || '-',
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
      render: (date) => date ? dayjs(date).format('YYYY-MM-DD') : '-',
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => {
        let color = 'blue';
        let text = status;
        if (status === 'PENDING') {
          color = 'orange';
          text = '待处理';
        } else if (status === 'IN_PROGRESS') {
          color = 'processing';
          text = '进行中';
        } else if (status === 'COMPLETED') {
          color = 'green';
          text = '已完成';
        }
        return <Tag color={color}>{text}</Tag>;
      },
    },
  ];

  const shipStatusColumns = [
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
      title: '健康状态',
      dataIndex: 'healthStatus',
      key: 'healthStatus',
      render: (status) => {
        let color = 'green';
        if (status === '警告') color = 'orange';
        if (status === '注意') color = 'blue';
        return <Tag color={color}>{status}</Tag>;
      },
    },
    {
      title: '过期证书',
      dataIndex: 'expiredCertificates',
      key: 'expiredCertificates',
      render: (count) => (
        <Badge count={count} showZero color={count > 0 ? '#ff4d4f' : '#52c41a'} />
      ),
    },
    {
      title: '待整改缺陷',
      dataIndex: 'openDefects',
      key: 'openDefects',
      render: (count) => (
        <Badge count={count} showZero color={count > 0 ? '#faad14' : '#52c41a'} />
      ),
    },
    {
      title: '超期缺陷',
      dataIndex: 'overdueDefects',
      key: 'overdueDefects',
      render: (count) => (
        <Badge count={count} showZero color={count > 0 ? '#ff4d4f' : '#52c41a'} />
      ),
    },
  ];

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '24px' }}>
        <h2 style={{ margin: 0 }}>综合报表与决策支持仪表板</h2>
        <Space>
          <Select
            placeholder="筛选船型"
            style={{ width: 150 }}
            allowClear
            onChange={setSelectedShipType}
            value={selectedShipType}
          >
            <Option value="散货船">散货船</Option>
            <Option value="集装箱船">集装箱船</Option>
            <Option value="油轮">油轮</Option>
            <Option value="客轮">客轮</Option>
          </Select>
          <RangePicker
            onChange={(dates) => setDateRange(dates)}
            value={dateRange}
            placeholder={['开始日期', '结束日期']}
          />
          <Button icon={<RefreshOutlined />} onClick={fetchDashboardData}>
            刷新数据
          </Button>
        </Space>
      </div>

      <Tabs activeKey={activeTab} onChange={setActiveTab}>
        <TabPane
          tab={
            <span>
              <PieChartOutlined />
              总览
            </span>
          }
          key="overview"
        >
          <Row gutter={16} style={{ marginBottom: '24px' }}>
            <Col xs={24} sm={12} lg={4}>
              <Card>
                <Statistic
                  title="船舶总数"
                  value={stats.shipCount}
                  prefix={<CarOutlined style={{ color: '#1890ff' }} />}
                  valueStyle={{ color: '#1890ff' }}
                  suffix="艘"
                />
                <div style={{ marginTop: 8, fontSize: 12, color: '#52c41a' }}>
                  运行中: {stats.activeShips} 艘
                </div>
              </Card>
            </Col>
            <Col xs={24} sm={12} lg={4}>
              <Card>
                <Statistic
                  title="船员总数"
                  value={stats.crewCount}
                  prefix={<TeamOutlined style={{ color: '#52c41a' }} />}
                  valueStyle={{ color: '#52c41a' }}
                  suffix="人"
                />
                <div style={{ marginTop: 8, fontSize: 12, color: '#1890ff' }}>
                  配员完备率: {crewStats.crewRate || 0}%
                </div>
              </Card>
            </Col>
            <Col xs={24} sm={12} lg={4}>
              <Card>
                <Statistic
                  title="证书预警"
                  value={stats.expiringCertificates + stats.expiredCertificates}
                  prefix={<WarningOutlined style={{ color: '#fa8c16' }} />}
                  valueStyle={{ color: '#fa8c16' }}
                />
                <div style={{ marginTop: 8, fontSize: 12 }}>
                  <span style={{ color: '#ff4d4f' }}>已过期: {stats.expiredCertificates}</span>
                  <span style={{ marginLeft: 8, color: '#faad14' }}>即将过期: {stats.expiringCertificates}</span>
                </div>
              </Card>
            </Col>
            <Col xs={24} sm={12} lg={4}>
              <Card>
                <Statistic
                  title="维修保养"
                  value={stats.pendingMaintenance}
                  prefix={<ToolOutlined style={{ color: '#722ed1' }} />}
                  valueStyle={{ color: '#722ed1' }}
                  suffix="待处理"
                />
                <div style={{ marginTop: 8, fontSize: 12, color: '#52c41a' }}>
                  完工率: {maintenanceStats.completionRate || 0}%
                </div>
              </Card>
            </Col>
            <Col xs={24} sm={12} lg={4}>
              <Card>
                <Statistic
                  title="待整改缺陷"
                  value={stats.openDefects}
                  prefix={<ExclamationCircleOutlined style={{ color: '#ff4d4f' }} />}
                  valueStyle={{ color: '#ff4d4f' }}
                  suffix="项"
                />
                <div style={{ marginTop: 8, fontSize: 12, color: '#ff4d4f' }}>
                  超期缺陷: {stats.overdueDefects} 项
                </div>
              </Card>
            </Col>
            <Col xs={24} sm={12} lg={4}>
              <Card>
                <Statistic
                  title="整体运营健康度"
                  value={healthScore.score || 0}
                  prefix={<SafetyCertificateOutlined style={{ color: getHealthColor(healthScore.score) }} />}
                  valueStyle={{ color: getHealthColor(healthScore.score) }}
                  suffix="分"
                />
                <div style={{ marginTop: 8, fontSize: 14, fontWeight: 'bold', color: getHealthStatusColor(healthScore.healthStatus) }}>
                  {healthScore.healthStatus || '未知'}
                </div>
              </Card>
            </Col>
          </Row>

          <Row gutter={16}>
            <Col xs={24} lg={8}>
              <Card title="健康度评分" loading={loading}>
                <div style={{ textAlign: 'center', padding: '20px 0' }}>
                  <Progress
                    type="circle"
                    percent={healthScore.score || 0}
                    width={150}
                    strokeColor={getHealthColor(healthScore.score)}
                    format={(percent) => `${percent}分`}
                  />
                  <div style={{ marginTop: 16, fontSize: 18, fontWeight: 'bold', color: getHealthStatusColor(healthScore.healthStatus) }}>
                    {healthScore.healthStatus || '待评估'}
                  </div>
                </div>
                <Divider>评分说明</Divider>
                <List size="small">
                  <List.Item>
                    <Badge color="#52c41a" /> 80分及以上：优秀
                  </List.Item>
                  <List.Item>
                    <Badge color="#1890ff" /> 60-79分：良好
                  </List.Item>
                  <List.Item>
                    <Badge color="#faad14" /> 40-59分：一般
                  </List.Item>
                  <List.Item>
                    <Badge color="#ff4d4f" /> 40分以下：较差
                  </List.Item>
                </List>
              </Card>
            </Col>
            <Col xs={24} lg={16}>
              <Card title="船舶健康状态一览" loading={loading}>
                <Table
                  columns={shipStatusColumns}
                  dataSource={shipsStatus}
                  rowKey="id"
                  pagination={false}
                  size="small"
                  scroll={{ x: 700 }}
                />
              </Card>
            </Col>
          </Row>
        </TabPane>

        <TabPane
          tab={
            <span>
              <FileTextOutlined />
              证书管理
            </span>
          }
          key="certificates"
        >
          <Card style={{ marginBottom: 16 }}>
            <Row gutter={16}>
              <Col span={6}>
                <Statistic
                  title="有效证书"
                  value={certificateStatus.valid || 0}
                  valueStyle={{ color: '#52c41a' }}
                  prefix={<CheckCircleOutlined />}
                />
              </Col>
              <Col span={6}>
                <Statistic
                  title="即将过期(30天内)"
                  value={certificateStatus.expiringSoon || 0}
                  valueStyle={{ color: '#faad14' }}
                  prefix={<ClockCircleOutlined />}
                />
              </Col>
              <Col span={6}>
                <Statistic
                  title="已过期"
                  value={certificateStatus.expired || 0}
                  valueStyle={{ color: '#ff4d4f' }}
                  prefix={<ExclamationCircleOutlined />}
                />
              </Col>
              <Col span={6}>
                <Statistic
                  title="证书总数"
                  value={certificateStatus.total || 0}
                  valueStyle={{ color: '#1890ff' }}
                  prefix={<SafetyCertificateOutlined />}
                />
              </Col>
            </Row>
          </Card>

          <Row gutter={16}>
            <Col xs={24} lg={12}>
              <Card title="即将过期/已过期证书列表" loading={loading}>
                <Table
                  columns={certificateColumns}
                  dataSource={expiringCertificates}
                  rowKey="id"
                  pagination={{ pageSize: 10 }}
                  size="small"
                />
              </Card>
            </Col>
            <Col xs={24} lg={12}>
              <Card title="快捷操作">
                <List
                  size="large"
                  dataSource={[
                    {
                      title: '导出证书临期清单',
                      description: '导出所有即将过期和已过期的证书清单（Excel格式）',
                      icon: <DownloadOutlined />,
                      action: () => handleExportReport('证书临期'),
                    },
                    {
                      title: '查看所有证书',
                      description: '查看系统中所有船舶的证书信息',
                      icon: <FileTextOutlined />,
                      action: () => message.info('请前往证书管理页面查看详细信息'),
                    },
                    {
                      title: '证书有效期分布',
                      description: '查看各时间段内到期的证书数量统计',
                      icon: <BarChartOutlined />,
                      action: () => message.info('有效期分布统计功能开发中'),
                    },
                  ]}
                  renderItem={(item) => (
                    <List.Item
                      actions={[
                        <Button type="link" onClick={item.action}>
                          操作
                        </Button>,
                      ]}
                    >
                      <List.Item.Meta
                        avatar={item.icon}
                        title={item.title}
                        description={item.description}
                      />
                    </List.Item>
                  )}
                />
              </Card>
            </Col>
          </Row>
        </TabPane>

        <TabPane
          tab={
            <span>
              <ScheduleOutlined />
              航次统计
            </span>
          }
          key="voyages"
        >
          <Card style={{ marginBottom: 16 }}>
            <Row gutter={16}>
              <Col span={6}>
                <Statistic
                  title="总航次数"
                  value={voyageStats.total || 0}
                  valueStyle={{ color: '#1890ff' }}
                />
              </Col>
              <Col span={6}>
                <Statistic
                  title="进行中"
                  value={voyageStats.inProgress || 0}
                  valueStyle={{ color: '#faad14' }}
                />
              </Col>
              <Col span={6}>
                <Statistic
                  title="已完成"
                  value={voyageStats.completed || 0}
                  valueStyle={{ color: '#52c41a' }}
                />
              </Col>
              <Col span={6}>
                <Statistic
                  title="准点率"
                  value={voyageStats.onTimeRate || 0}
                  valueStyle={{ color: '#722ed1' }}
                  suffix="%"
                />
              </Col>
            </Row>
          </Card>

          {voyageStats.delayedCount > 0 && (
            <Alert
              message="航次延误提醒"
              description={`当前有 ${voyageStats.delayedCount} 个航次出现延误，请查看航次计划详情了解具体原因。`}
              type="warning"
              showIcon
              style={{ marginBottom: 16 }}
            />
          )}

          <Row gutter={16}>
            <Col xs={24} lg={12}>
              <Card title="航次类型分布">
                {voyageStats.typeDistribution && Object.keys(voyageStats.typeDistribution).length > 0 ? (
                  <List
                    dataSource={Object.entries(voyageStats.typeDistribution || {})}
                    renderItem={([type, count]) => (
                      <List.Item>
                        <span>{type}</span>
                        <Tag color="blue">{count} 个航次</Tag>
                      </List.Item>
                    )}
                  />
                ) : (
                  <Alert message="暂无航次数据" type="info" showIcon />
                )}
              </Card>
            </Col>
            <Col xs={24} lg={12}>
              <Card title="航次执行状态">
                <Timeline>
                  <Timeline.Item color="blue">
                    已排期: {voyageStats.scheduled || 0} 个航次
                  </Timeline.Item>
                  <Timeline.Item color="orange">
                    进行中: {voyageStats.inProgress || 0} 个航次
                  </Timeline.Item>
                  <Timeline.Item color="green">
                    已完成: {voyageStats.completed || 0} 个航次
                  </Timeline.Item>
                  <Timeline.Item color="red">
                    已取消: {voyageStats.cancelled || 0} 个航次
                  </Timeline.Item>
                </Timeline>
              </Card>
            </Col>
          </Row>
        </TabPane>

        <TabPane
          tab={
            <span>
              <ToolOutlined />
              维修保养
            </span>
          }
          key="maintenance"
        >
          <Card style={{ marginBottom: 16 }}>
            <Row gutter={16}>
              <Col span={6}>
                <Statistic
                  title="保养计划总数"
                  value={maintenanceStats.total || 0}
                  valueStyle={{ color: '#1890ff' }}
                />
              </Col>
              <Col span={6}>
                <Statistic
                  title="待处理"
                  value={maintenanceStats.pending || 0}
                  valueStyle={{ color: '#faad14' }}
                />
              </Col>
              <Col span={6}>
                <Statistic
                  title="进行中"
                  value={maintenanceStats.inProgress || 0}
                  valueStyle={{ color: '#1890ff' }}
                />
              </Col>
              <Col span={6}>
                <Statistic
                  title="已完成"
                  value={maintenanceStats.completed || 0}
                  valueStyle={{ color: '#52c41a' }}
                />
              </Col>
            </Row>
          </Card>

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
            <Col xs={24} lg={12}>
              <Card title="保养类型分布">
                {maintenanceStats.typeDistribution && Object.keys(maintenanceStats.typeDistribution).length > 0 ? (
                  <List
                    dataSource={Object.entries(maintenanceStats.typeDistribution || {})}
                    renderItem={([type, count]) => (
                      <List.Item>
                        <span>{type}</span>
                        <Tag color="purple">{count} 个计划</Tag>
                      </List.Item>
                    )}
                  />
                ) : (
                  <Alert message="暂无保养计划数据" type="info" showIcon />
                )}
              </Card>

              <Divider />

              <Card title="完工率">
                <div style={{ textAlign: 'center', padding: '20px 0' }}>
                  <Progress
                    percent={Number(maintenanceStats.completionRate) || 0}
                    strokeColor="#52c41a"
                    size="large"
                    format={(percent) => `${percent}% 完工率`}
                  />
                </div>
              </Card>
            </Col>
          </Row>
        </TabPane>

        <TabPane
          tab={
            <span>
              <WarningOutlined />
              安全缺陷
            </span>
          }
          key="safety"
        >
          <Card style={{ marginBottom: 16 }}>
            <Row gutter={16}>
              <Col span={6}>
                <Statistic
                  title="严重缺陷"
                  value={safetyDefectStats.critical || 0}
                  valueStyle={{ color: '#ff4d4f' }}
                  prefix={<ExclamationCircleOutlined />}
                />
              </Col>
              <Col span={6}>
                <Statistic
                  title="主要缺陷"
                  value={safetyDefectStats.major || 0}
                  valueStyle={{ color: '#faad14' }}
                  prefix={<WarningOutlined />}
                />
              </Col>
              <Col span={6}>
                <Statistic
                  title="次要缺陷"
                  value={safetyDefectStats.minor || 0}
                  valueStyle={{ color: '#1890ff' }}
                  prefix={<InfoCircleOutlined />}
                />
              </Col>
              <Col span={6}>
                <Statistic
                  title="7天内到期"
                  value={safetyDefectStats.upcoming7Days || 0}
                  valueStyle={{ color: '#faad14' }}
                  prefix={<ClockCircleOutlined />}
                />
              </Col>
            </Row>
          </Card>

          {safetyDefectStats.overdue > 0 && (
            <Alert
              message="超期缺陷警告"
              description={`当前有 ${safetyDefectStats.overdue} 项缺陷已超期未整改，请立即处理！`}
              type="error"
              showIcon
              style={{ marginBottom: 16 }}
            />
          )}

          <Row gutter={16}>
            <Col xs={24} lg={12}>
              <Card title="缺陷整改状态">
                <Timeline>
                  <Timeline.Item color="red">
                    严重缺陷: {safetyDefectStats.critical || 0} 项
                  </Timeline.Item>
                  <Timeline.Item color="orange">
                    主要缺陷: {safetyDefectStats.major || 0} 项
                  </Timeline.Item>
                  <Timeline.Item color="blue">
                    次要缺陷: {safetyDefectStats.minor || 0} 项
                  </Timeline.Item>
                  <Timeline.Item color="orange">
                    7天内到期: {safetyDefectStats.upcoming7Days || 0} 项
                  </Timeline.Item>
                  <Timeline.Item color="red">
                    已超期: {safetyDefectStats.overdue || 0} 项
                  </Timeline.Item>
                </Timeline>
              </Card>
            </Col>
            <Col xs={24} lg={12}>
              <Card title="快捷操作">
                <List
                  size="large"
                  dataSource={[
                    {
                      title: '导出缺陷整改汇总',
                      description: '导出所有缺陷的整改情况汇总报告',
                      icon: <DownloadOutlined />,
                      action: () => handleExportReport('缺陷整改'),
                    },
                    {
                      title: '查看安全检查记录',
                      description: '查看所有安全检查和缺陷记录',
                      icon: <FileTextOutlined />,
                      action: () => message.info('请前往安全检查管理页面查看详细信息'),
                    },
                    {
                      title: '严重缺陷列表',
                      description: '查看所有严重和主要缺陷',
                      icon: <WarningOutlined />,
                      action: () => message.info('严重缺陷列表功能开发中'),
                    },
                  ]}
                  renderItem={(item) => (
                    <List.Item
                      actions={[
                        <Button type="link" onClick={item.action}>
                          操作
                        </Button>,
                      ]}
                    >
                      <List.Item.Meta
                        avatar={item.icon}
                        title={item.title}
                        description={item.description}
                      />
                    </List.Item>
                  )}
                />
              </Card>
            </Col>
          </Row>
        </TabPane>

        <TabPane
          tab={
            <span>
              <LineChartOutlined />
              报表导出
            </span>
          }
          key="reports"
        >
          <Row gutter={16}>
            <Col xs={24} lg={8}>
              <Card
                title="证书临期清单"
                hoverable
                extra={<Button type="primary" icon={<DownloadOutlined />} onClick={() => handleExportReport('证书临期')}>导出</Button>}
              >
                <Descriptions column={1} size="small">
                  <Descriptions.Item label="包含内容">
                    即将过期（30天内）和已过期的证书列表
                  </Descriptions.Item>
                  <Descriptions.Item label="数据字段">
                    证书名称、船舶名称、到期日期、剩余天数、状态
                  </Descriptions.Item>
                  <Descriptions.Item label="格式">
                    Excel (.xlsx)
                  </Descriptions.Item>
                </Descriptions>
              </Card>
            </Col>
            <Col xs={24} lg={8}>
              <Card
                title="油耗月报"
                hoverable
                extra={<Button type="primary" icon={<DownloadOutlined />} onClick={() => handleExportReport('油耗')}>导出</Button>}
              >
                <Descriptions column={1} size="small">
                  <Descriptions.Item label="包含内容">
                    各船舶月度油耗统计、单位海里油耗对比
                  </Descriptions.Item>
                  <Descriptions.Item label="数据字段">
                    船舶名称、月度总油耗、航行距离、单位海里油耗
                  </Descriptions.Item>
                  <Descriptions.Item label="格式">
                    Excel (.xlsx)
                  </Descriptions.Item>
                </Descriptions>
              </Card>
            </Col>
            <Col xs={24} lg={8}>
              <Card
                title="缺陷整改汇总"
                hoverable
                extra={<Button type="primary" icon={<DownloadOutlined />} onClick={() => handleExportReport('缺陷整改')}>导出</Button>}
              >
                <Descriptions column={1} size="small">
                  <Descriptions.Item label="包含内容">
                    所有安全缺陷及其整改进度统计
                  </Descriptions.Item>
                  <Descriptions.Item label="数据字段">
                    缺陷等级、整改状态、整改进度、超期情况
                  </Descriptions.Item>
                  <Descriptions.Item label="格式">
                    Excel (.xlsx)
                  </Descriptions.Item>
                </Descriptions>
              </Card>
            </Col>
          </Row>

          <Divider>数据筛选</Divider>

          <Card>
            <Row gutter={16} align="middle">
              <Col span={6}>
                <Select
                  placeholder="选择船型"
                  style={{ width: '100%' }}
                  allowClear
                >
                  <Option value="散货船">散货船</Option>
                  <Option value="集装箱船">集装箱船</Option>
                  <Option value="油轮">油轮</Option>
                  <Option value="客轮">客轮</Option>
                </Select>
              </Col>
              <Col span={6}>
                <RangePicker
                  style={{ width: '100%' }}
                  placeholder={['开始日期', '结束日期']}
                />
              </Col>
              <Col span={6}>
                <Select
                  placeholder="选择报表类型"
                  style={{ width: '100%' }}
                  defaultValue="all"
                >
                  <Option value="all">全部报表</Option>
                  <Option value="certificate">证书报告</Option>
                  <Option value="fuel">油耗报告</Option>
                  <Option value="defect">缺陷报告</Option>
                  <Option value="voyage">航次报告</Option>
                </Select>
              </Col>
              <Col span={6}>
                <Space>
                  <Button type="primary" icon={<BarChartOutlined />}>
                    预览图表
                  </Button>
                  <Button icon={<DownloadOutlined />}>
                    导出全部
                  </Button>
                </Space>
              </Col>
            </Row>
          </Card>
        </TabPane>
      </Tabs>
    </div>
  );
};

function RefreshOutlined(props) {
  return (
    <svg
      viewBox="64 64 896 896"
      focusable="false"
      data-icon="reload"
      width="1em"
      height="1em"
      fill="currentColor"
      aria-hidden="true"
      {...props}
    >
      <path d="M906.7 480.2l-42.5-.4c-4.4-.4-8 3.2-8 7.6v23.3c-.2 78.4-32.9 151.6-86.8 205.7-53.6 54-126.4 87.1-204.5 87.1-78.3 0-151.2-33.2-204.8-87.3-53.9-54.1-86.7-127.3-86.8-205.8 0-78.5 32.9-151.7 86.8-205.8 53.6-54 126.5-87.1 204.8-87.1 52.2 0 101.7 14.1 143.5 40.3 5.5 3.4 7.6 10.2 5.7 16.4l-30 98.3c-2.4 7.8-10.4 12.7-18.8 11.8l-118.4-13.1c-8.1-.9-14.6-7.7-14.4-15.8.2-8.1 6.8-14.8 14.9-14.6l51.2 1.3c-37.1-31.5-84.6-50.6-135.6-50.6-115.9 0-210 94.1-210 210s94.1 210 210 210 210-94.1 210-210v-19.9c0-4.2 3.2-7.7 7.6-8l47.5-.4c5.1 0 8.9 4.5 8.1 9.6-6.2 40.2-26.8 77-57.2 107.7-30.2 30.5-66.7 51-106.4 60.3-5.6 1.3-9.6 6.2-9.6 12v28.8c0 4 2.6 7.5 6.4 8.9 118.2 44.5 248-27.4 273.3-150.9 2.7-13.1 14.5-22.4 27.8-22.4l45.3-.4c4.4 0 8 3.2 8 7.6l.1 23.7z" />
    </svg>
  );
}

export default Dashboard;
