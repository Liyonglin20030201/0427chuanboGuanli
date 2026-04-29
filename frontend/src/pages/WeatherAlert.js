import React, { useState, useEffect } from 'react';
import {
  Table,
  Button,
  Modal,
  Form,
  Input,
  Select,
  DatePicker,
  InputNumber,
  message,
  Space,
  Popconfirm,
  Card,
  Tag,
  Tabs,
  Divider,
  Statistic,
  Row,
  Col,
  Alert,
  Timeline,
  Badge,
  Descriptions,
} from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, CheckCircleOutlined, EyeOutlined, BellOutlined, ThunderboltOutlined, WarningOutlined } from '@ant-design/icons';
import { weatherApi, shipApi } from '../utils/api';
import dayjs from 'dayjs';

const { TabPane } = Tabs;
const { TextArea } = Input;
const { Option } = Select;
const { RangePicker } = DatePicker;

const WeatherAlert = () => {
  const [weatherData, setWeatherData] = useState([]);
  const [notifications, setNotifications] = useState([]);
  const [alertSettings, setAlertSettings] = useState([]);
  const [ships, setShips] = useState([]);
  const [activeTab, setActiveTab] = useState('notifications');
  const [loading, setLoading] = useState(false);
  const [notificationModalVisible, setNotificationModalVisible] = useState(false);
  const [dataModalVisible, setDataModalVisible] = useState(false);
  const [settingModalVisible, setSettingModalVisible] = useState(false);
  const [selectedShipId, setSelectedShipId] = useState(null);
  const [selectedNotification, setSelectedNotification] = useState(null);
  const [editSetting, setEditSetting] = useState(null);
  const [form] = Form.useForm();
  const [dataForm] = Form.useForm();
  const [settingForm] = Form.useForm();
  const [statistics, setStatistics] = useState({
    totalRecords: 0,
    criticalCount: 0,
    warningCount: 0,
    normalCount: 0,
  });

  useEffect(() => {
    fetchData();
  }, []);

  const fetchData = async () => {
    setLoading(true);
    try {
      const [shipList, settings] = await Promise.all([
        shipApi.getAllList(),
        weatherApi.getAlertSettings(),
      ]);
      setShips(shipList || []);
      setAlertSettings(settings || []);
    } catch (error) {
      message.error('获取数据失败');
    } finally {
      setLoading(false);
    }
  };

  const fetchNotifications = async () => {
    try {
      let data;
      if (selectedShipId) {
        data = await weatherApi.getNotificationsByShipId(selectedShipId);
      } else {
        const response = await weatherApi.getNotifications({ page: 0, size: 100 });
        data = response.notifications || [];
      }
      setNotifications(data || []);
    } catch (error) {
      message.error('获取预警通知失败');
    }
  };

  const fetchWeatherData = async () => {
    try {
      let data;
      if (selectedShipId) {
        data = await weatherApi.getDataByShipId(selectedShipId);
      } else {
        const response = await weatherApi.getData({ page: 0, size: 100 });
        data = response.data || [];
      }
      setWeatherData(data || []);
    } catch (error) {
      message.error('获取气象数据失败');
    }
  };

  useEffect(() => {
    if (activeTab === 'notifications') {
      fetchNotifications();
    } else if (activeTab === 'data') {
      fetchWeatherData();
    }
  }, [activeTab, selectedShipId]);

  const getAlertLevelColor = (level) => {
    switch (level) {
      case 'CRITICAL': return 'red';
      case 'WARNING': return 'orange';
      case 'NORMAL': return 'green';
      default: return 'default';
    }
  };

  const getAlertLevelText = (level) => {
    switch (level) {
      case 'CRITICAL': return '紧急';
      case 'WARNING': return '警告';
      case 'NORMAL': return '正常';
      default: return level;
    }
  };

  const getNotifyStatusColor = (status) => {
    switch (status) {
      case 'PENDING': return 'blue';
      case 'SENT': return 'green';
      case 'READ': return 'gray';
      default: return 'default';
    }
  };

  const getNotifyStatusText = (status) => {
    switch (status) {
      case 'PENDING': return '待处理';
      case 'SENT': return '已发送';
      case 'READ': return '已读';
      default: return status;
    }
  };

  const handleViewNotification = (record) => {
    setSelectedNotification(record);
    setNotificationModalVisible(true);
    if (record.notifyStatus === 'PENDING') {
      weatherApi.markNotificationAsRead(record.id, { readBy: 'SYSTEM' })
        .then(() => {
          fetchNotifications();
        });
    }
  };

  const handleMarkAsRead = async (record) => {
    try {
      await weatherApi.markNotificationAsRead(record.id, { readBy: 'SYSTEM' });
      message.success('已标记为已读');
      fetchNotifications();
    } catch (error) {
      message.error('操作失败');
    }
  };

  const handleDismiss = async (record) => {
    try {
      await weatherApi.dismissNotification(record.id, { reason: '用户解除' });
      message.success('已解除预警');
      fetchNotifications();
    } catch (error) {
      message.error('操作失败');
    }
  };

  const handleAddData = () => {
    dataForm.resetFields();
    setDataModalVisible(true);
  };

  const handleDataSubmit = async (values) => {
    try {
      const submitData = {
        ...values,
        observationTime: values.observationTime ? values.observationTime.toISOString() : null,
      };
      await weatherApi.createData(selectedShipId, submitData);
      message.success('添加气象数据成功');
      setDataModalVisible(false);
      fetchWeatherData();
    } catch (error) {
      message.error('添加失败');
    }
  };

  const handleAddSetting = () => {
    setEditSetting(null);
    settingForm.resetFields();
    setSettingModalVisible(true);
  };

  const handleEditSetting = (record) => {
    setEditSetting(record);
    settingForm.setFieldsValue({
      ...record,
      shipId: record.ship?.id,
    });
    setSettingModalVisible(true);
  };

  const handleSettingSubmit = async (values) => {
    try {
      if (editSetting) {
        await weatherApi.updateAlertSetting(editSetting.id, values);
        message.success('更新设置成功');
      } else {
        await weatherApi.createAlertSetting(values);
        message.success('创建设置成功');
      }
      setSettingModalVisible(false);
      fetchData();
    } catch (error) {
      message.error('保存失败');
    }
  };

  const handleDeleteSetting = async (id) => {
    try {
      await weatherApi.deleteAlertSetting(id);
      message.success('删除设置成功');
      fetchData();
    } catch (error) {
      message.error('删除失败');
    }
  };

  const notificationColumns = [
    {
      title: '预警级别',
      dataIndex: 'alertLevel',
      key: 'alertLevel',
      render: (level) => (
        <Tag color={getAlertLevelColor(level)} icon={<WarningOutlined />}>
          {getAlertLevelText(level)}
        </Tag>
      ),
    },
    {
      title: '标题',
      dataIndex: 'title',
      key: 'title',
      ellipsis: true,
    },
    {
      title: '预警类型',
      dataIndex: 'alertType',
      key: 'alertType',
      render: (type) => {
        const types = type?.split(',') || [];
        return (
          <Space>
            {types.map((t, index) => (
              <Tag key={index}>{t}</Tag>
            ))}
          </Space>
        );
      },
    },
    {
      title: '风速(节)',
      dataIndex: 'windSpeed',
      key: 'windSpeed',
      render: (speed) => speed || '-',
    },
    {
      title: '浪高(米)',
      dataIndex: 'waveHeight',
      key: 'waveHeight',
      render: (height) => height || '-',
    },
    {
      title: '能见度(海里)',
      dataIndex: 'visibility',
      key: 'visibility',
      render: (vis) => vis || '-',
    },
    {
      title: '预警时间',
      dataIndex: 'alertTime',
      key: 'alertTime',
      render: (time) => time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '-',
    },
    {
      title: '状态',
      dataIndex: 'notifyStatus',
      key: 'notifyStatus',
      render: (status) => <Tag color={getNotifyStatusColor(status)}>{getNotifyStatusText(status)}</Tag>,
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Space size="small">
          <Button
            type="link"
            icon={<EyeOutlined />}
            onClick={() => handleViewNotification(record)}
          >
            查看
          </Button>
          {record.notifyStatus === 'PENDING' && (
            <Button
              type="link"
              icon={<CheckCircleOutlined />}
              onClick={() => handleMarkAsRead(record)}
            >
              标记已读
            </Button>
          )}
          {record.status === 'ACTIVE' && (
            <Popconfirm
              title="确定要解除这个预警吗？"
              onConfirm={() => handleDismiss(record)}
              okText="确定"
              cancelText="取消"
            >
              <Button type="link" danger>
                解除
              </Button>
            </Popconfirm>
          )}
        </Space>
      ),
    },
  ];

  const dataColumns = [
    {
      title: '观测时间',
      dataIndex: 'observationTime',
      key: 'observationTime',
      render: (time) => time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '-',
    },
    {
      title: '数据来源',
      dataIndex: 'dataSource',
      key: 'dataSource',
      render: (source) => source || '手动录入',
    },
    {
      title: '位置',
      key: 'location',
      render: (_, record) => (
        <span>
          {record.locationName || record.latitude && record.longitude ? 
            `${record.locationName || ''} (${record.latitude}, ${record.longitude})` : '-'
          }
        </span>
      ),
    },
    {
      title: '风速(节)',
      dataIndex: 'windSpeed',
      key: 'windSpeed',
      render: (speed) => speed || '-',
    },
    {
      title: '浪高(米)',
      dataIndex: 'waveHeight',
      key: 'waveHeight',
      render: (height) => height || '-',
    },
    {
      title: '能见度(海里)',
      dataIndex: 'visibility',
      key: 'visibility',
      render: (vis) => vis || '-',
    },
    {
      title: '气温(°C)',
      dataIndex: 'airTemperature',
      key: 'airTemperature',
      render: (temp) => temp || '-',
    },
    {
      title: '水温(°C)',
      dataIndex: 'waterTemperature',
      key: 'waterTemperature',
      render: (temp) => temp || '-',
    },
    {
      title: '台风',
      dataIndex: 'typhoonName',
      key: 'typhoonName',
      render: (name) => name ? <Tag color="red">{name}</Tag> : '-',
    },
    {
      title: '预警级别',
      dataIndex: 'alertLevel',
      key: 'alertLevel',
      render: (level) => (
        <Tag color={getAlertLevelColor(level)}>{getAlertLevelText(level)}</Tag>
      ),
    },
  ];

  const settingColumns = [
    {
      title: '设置名称',
      dataIndex: 'settingName',
      key: 'settingName',
    },
    {
      title: '风速阈值(节)',
      dataIndex: 'windSpeedThreshold',
      key: 'windSpeedThreshold',
      render: (val) => val || '-',
    },
    {
      title: '浪高阈值(米)',
      dataIndex: 'waveHeightThreshold',
      key: 'waveHeightThreshold',
      render: (val) => val || '-',
    },
    {
      title: '能见度阈值(海里)',
      dataIndex: 'visibilityThreshold',
      key: 'visibilityThreshold',
      render: (val) => val || '-',
    },
    {
      title: '台风距离阈值(海里)',
      dataIndex: 'typhoonRadiusThreshold',
      key: 'typhoonRadiusThreshold',
      render: (val) => val || '-',
    },
    {
      title: '预警级别',
      dataIndex: 'alertLevel',
      key: 'alertLevel',
      render: (level) => (
        <Tag color={getAlertLevelColor(level)}>{getAlertLevelText(level)}</Tag>
      ),
    },
    {
      title: '启用状态',
      dataIndex: 'enabled',
      key: 'enabled',
      render: (enabled) => (
        <Badge status={enabled ? 'success' : 'default'} text={enabled ? '已启用' : '已禁用'} />
      ),
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Space size="small">
          <Button
            type="link"
            icon={<EditOutlined />}
            onClick={() => handleEditSetting(record)}
          >
            编辑
          </Button>
          <Popconfirm
            title="确定要删除这个预警设置吗？"
            onConfirm={() => handleDeleteSetting(record.id)}
            okText="确定"
            cancelText="取消"
          >
            <Button type="link" danger icon={<DeleteOutlined />}>
              删除
            </Button>
          </Popconfirm>
        </Space>
      ),
    },
  ];

  return (
    <div>
      <h2 style={{ marginBottom: '24px' }}>气象与海况预警</h2>

      <Row gutter={16} style={{ marginBottom: '24px' }}>
        <Col span={6}>
          <Card>
            <Statistic
              title="紧急预警"
              value={notifications.filter(n => n.alertLevel === 'CRITICAL' && n.status === 'ACTIVE').length}
              valueStyle={{ color: '#ff4d4f' }}
              prefix={<ThunderboltOutlined />}
            />
          </Card>
        </Col>
        <Col span={6}>
          <Card>
            <Statistic
              title="警告预警"
              value={notifications.filter(n => n.alertLevel === 'WARNING' && n.status === 'ACTIVE').length}
              valueStyle={{ color: '#fa8c16' }}
              prefix={<WarningOutlined />}
            />
          </Card>
        </Col>
        <Col span={6}>
          <Card>
            <Statistic
              title="待处理通知"
              value={notifications.filter(n => n.notifyStatus === 'PENDING').length}
              valueStyle={{ color: '#1890ff' }}
              prefix={<BellOutlined />}
            />
          </Card>
        </Col>
        <Col span={6}>
          <Card>
            <Statistic
              title="预警设置"
              value={alertSettings.filter(s => s.enabled).length}
              valueStyle={{ color: '#52c41a' }}
              prefix={<CheckCircleOutlined />}
            />
          </Card>
        </Col>
      </Row>

      <Row style={{ marginBottom: '16px' }}>
        <Col>
          <Space size="middle">
            <Select
              placeholder="选择船舶"
              style={{ width: 200 }}
              allowClear
              onChange={setSelectedShipId}
              value={selectedShipId}
            >
              {ships.map(ship => (
                <Option key={ship.id} value={ship.id}>
                  {ship.shipName} ({ship.shipNumber})
                </Option>
              ))}
            </Select>
          </Space>
        </Col>
      </Row>

      <Card>
        <Tabs activeKey={activeTab} onChange={setActiveTab}>
          <TabPane tab="预警通知" key="notifications">
            <Table
              columns={notificationColumns}
              dataSource={notifications}
              rowKey="id"
              loading={loading}
              pagination={{ pageSize: 10 }}
            />
          </TabPane>
          <TabPane tab="气象数据" key="data">
            <div style={{ marginBottom: '16px' }}>
              <Button type="primary" icon={<PlusOutlined />} onClick={handleAddData}>
                录入气象数据
              </Button>
            </div>
            <Table
              columns={dataColumns}
              dataSource={weatherData}
              rowKey="id"
              loading={loading}
              pagination={{ pageSize: 10 }}
              scroll={{ x: 1500 }}
            />
          </TabPane>
          <TabPane tab="预警设置" key="settings">
            <div style={{ marginBottom: '16px' }}>
              <Button type="primary" icon={<PlusOutlined />} onClick={handleAddSetting}>
                添加预警设置
              </Button>
            </div>
            <Table
              columns={settingColumns}
              dataSource={alertSettings}
              rowKey="id"
              loading={loading}
              pagination={false}
            />
          </TabPane>
        </Tabs>
      </Card>

      <Modal
        title="预警通知详情"
        open={notificationModalVisible}
        onCancel={() => setNotificationModalVisible(false)}
        footer={null}
        width={700}
      >
        {selectedNotification && (
          <div>
            {selectedNotification.alertLevel === 'CRITICAL' && (
              <Alert
                message="紧急预警"
                description={selectedNotification.title}
                type="error"
                showIcon
                style={{ marginBottom: '16px' }}
              />
            )}
            {selectedNotification.alertLevel === 'WARNING' && (
              <Alert
                message="警告预警"
                description={selectedNotification.title}
                type="warning"
                showIcon
                style={{ marginBottom: '16px' }}
              />
            )}

            <Descriptions bordered column={2} size="small">
              <Descriptions.Item label="预警级别">
                <Tag color={getAlertLevelColor(selectedNotification.alertLevel)}>
                  {getAlertLevelText(selectedNotification.alertLevel)}
                </Tag>
              </Descriptions.Item>
              <Descriptions.Item label="预警类型">
                {selectedNotification.alertType}
              </Descriptions.Item>
              <Descriptions.Item label="预警时间">
                {selectedNotification.alertTime ? dayjs(selectedNotification.alertTime).format('YYYY-MM-DD HH:mm:ss') : '-'}
              </Descriptions.Item>
              <Descriptions.Item label="通知状态">
                <Tag color={getNotifyStatusColor(selectedNotification.notifyStatus)}>
                  {getNotifyStatusText(selectedNotification.notifyStatus)}
                </Tag>
              </Descriptions.Item>
              <Descriptions.Item label="风速(节)" span={1}>
                {selectedNotification.windSpeed || '-'}
              </Descriptions.Item>
              <Descriptions.Item label="浪高(米)" span={1}>
                {selectedNotification.waveHeight || '-'}
              </Descriptions.Item>
              <Descriptions.Item label="能见度(海里)" span={1}>
                {selectedNotification.visibility || '-'}
              </Descriptions.Item>
              <Descriptions.Item label="台风">
                {selectedNotification.typhoonName ? (
                  <Tag color="red">
                    {selectedNotification.typhoonName} (距离: {selectedNotification.typhoonDistance} 海里)
                  </Tag>
                ) : '-'}
              </Descriptions.Item>
            </Descriptions>

            <Divider>详情信息</Divider>

            <Descriptions bordered column={1} size="small">
              <Descriptions.Item label="预警消息">
                {selectedNotification.message || '-'}
              </Descriptions.Item>
              <Descriptions.Item label="建议措施">
                {selectedNotification.suggestion || '-'}
              </Descriptions.Item>
            </Descriptions>
          </div>
        )}
      </Modal>

      <Modal
        title="录入气象数据"
        open={dataModalVisible}
        onCancel={() => setDataModalVisible(false)}
        footer={null}
        width={800}
      >
        <Form
          form={dataForm}
          layout="vertical"
          onFinish={handleDataSubmit}
        >
          <Tabs defaultActiveKey="1">
            <TabPane tab="基本信息" key="1">
              <Form.Item
                name="dataSource"
                label="数据来源"
              >
                <Select placeholder="请选择数据来源">
                  <Option value="MANUAL">手动录入</Option>
                  <Option value="API">第三方接口</Option>
                  <Option value="SAT">卫星数据</Option>
                </Select>
              </Form.Item>
              <Form.Item
                name="observationTime"
                label="观测时间"
              >
                <DatePicker showTime style={{ width: '100%' }} />
              </Form.Item>
              <Row gutter={16}>
                <Col span={12}>
                  <Form.Item
                    name="latitude"
                    label="纬度"
                  >
                    <InputNumber style={{ width: '100%' }} placeholder="例如: 30.2345" min={-90} max={90} precision={6} />
                  </Form.Item>
                </Col>
                <Col span={12}>
                  <Form.Item
                    name="longitude"
                    label="经度"
                  >
                    <InputNumber style={{ width: '100%' }} placeholder="例如: 120.1234" min={-180} max={180} precision={6} />
                  </Form.Item>
                </Col>
              </Row>
              <Form.Item
                name="locationName"
                label="位置名称"
              >
                <Input placeholder="例如: 东海海域" />
              </Form.Item>
            </TabPane>
            <TabPane tab="气象参数" key="2">
              <Row gutter={16}>
                <Col span={12}>
                  <Form.Item
                    name="windSpeed"
                    label="风速(节)"
                  >
                    <InputNumber style={{ width: '100%' }} placeholder="风速" min={0} precision={2} />
                  </Form.Item>
                </Col>
                <Col span={12}>
                  <Form.Item
                    name="windDirection"
                    label="风向"
                  >
                    <Select placeholder="请选择风向">
                      <Option value="N">北</Option>
                      <Option value="NE">东北</Option>
                      <Option value="E">东</Option>
                      <Option value="SE">东南</Option>
                      <Option value="S">南</Option>
                      <Option value="SW">西南</Option>
                      <Option value="W">西</Option>
                      <Option value="NW">西北</Option>
                    </Select>
                  </Form.Item>
                </Col>
              </Row>
              <Row gutter={16}>
                <Col span={12}>
                  <Form.Item
                    name="windGust"
                    label="阵风(节)"
                  >
                    <InputNumber style={{ width: '100%' }} placeholder="阵风" min={0} precision={2} />
                  </Form.Item>
                </Col>
                <Col span={12}>
                  <Form.Item
                    name="waveHeight"
                    label="浪高(米)"
                  >
                    <InputNumber style={{ width: '100%' }} placeholder="浪高" min={0} precision={2} />
                  </Form.Item>
                </Col>
              </Row>
              <Row gutter={16}>
                <Col span={12}>
                  <Form.Item
                    name="visibility"
                    label="能见度(海里)"
                  >
                    <InputNumber style={{ width: '100%' }} placeholder="能见度" min={0} precision={2} />
                  </Form.Item>
                </Col>
                <Col span={12}>
                  <Form.Item
                    name="weatherCondition"
                    label="天气状况"
                  >
                    <Select placeholder="请选择天气状况">
                      <Option value="晴">晴</Option>
                      <Option value="多云">多云</Option>
                      <Option value="阴">阴</Option>
                      <Option value="小雨">小雨</Option>
                      <Option value="中雨">中雨</Option>
                      <Option value="大雨">大雨</Option>
                      <Option value="雷阵雨">雷阵雨</Option>
                      <Option value="雪">雪</Option>
                      <Option value="雾">雾</Option>
                    </Select>
                  </Form.Item>
                </Col>
              </Row>
              <Row gutter={16}>
                <Col span={12}>
                  <Form.Item
                    name="airTemperature"
                    label="气温(°C)"
                  >
                    <InputNumber style={{ width: '100%' }} placeholder="气温" precision={1} />
                  </Form.Item>
                </Col>
                <Col span={12}>
                  <Form.Item
                    name="waterTemperature"
                    label="水温(°C)"
                  >
                    <InputNumber style={{ width: '100%' }} placeholder="水温" precision={1} />
                  </Form.Item>
                </Col>
              </Row>
              <Form.Item
                name="pressure"
                label="气压(hPa)"
              >
                <InputNumber style={{ width: '100%' }} placeholder="气压" min={800} max={1100} precision={1} />
              </Form.Item>
            </TabPane>
            <TabPane tab="台风信息" key="3">
              <Form.Item
                name="typhoonName"
                label="台风名称"
              >
                <Input placeholder="例如: 杜苏芮" />
              </Form.Item>
              <Row gutter={16}>
                <Col span={12}>
                  <Form.Item
                    name="typhoonLatitude"
                    label="台风纬度"
                  >
                    <InputNumber style={{ width: '100%' }} placeholder="台风纬度" min={-90} max={90} precision={6} />
                  </Form.Item>
                </Col>
                <Col span={12}>
                  <Form.Item
                    name="typhoonLongitude"
                    label="台风经度"
                  >
                    <InputNumber style={{ width: '100%' }} placeholder="台风经度" min={-180} max={180} precision={6} />
                  </Form.Item>
                </Col>
              </Row>
              <Row gutter={16}>
                <Col span={12}>
                  <Form.Item
                    name="typhoonRadius"
                    label="影响半径(海里)"
                  >
                    <InputNumber style={{ width: '100%' }} placeholder="影响半径" min={0} precision={2} />
                  </Form.Item>
                </Col>
                <Col span={12}>
                  <Form.Item
                    name="typhoonWindSpeed"
                    label="中心风速(节)"
                  >
                    <InputNumber style={{ width: '100%' }} placeholder="中心风速" min={0} precision={2} />
                  </Form.Item>
                </Col>
              </Row>
              <Form.Item
                name="typhoonDirection"
                label="移动方向"
              >
                <Select placeholder="请选择移动方向">
                  <Option value="N">向北</Option>
                  <Option value="NE">向东北</Option>
                  <Option value="E">向东</Option>
                  <Option value="SE">向东南</Option>
                  <Option value="S">向南</Option>
                  <Option value="SW">向西南</Option>
                  <Option value="W">向西</Option>
                  <Option value="NW">向西北</Option>
                </Select>
              </Form.Item>
              <Form.Item
                name="typhoonForecastRadius"
                label="预报影响半径(海里)"
              >
                <InputNumber style={{ width: '100%' }} placeholder="预报影响半径" min={0} precision={2} />
              </Form.Item>
            </TabPane>
          </Tabs>
          <Form.Item>
            <Space>
              <Button type="primary" htmlType="submit">
                保存
              </Button>
              <Button onClick={() => setDataModalVisible(false)}>
                取消
              </Button>
            </Space>
          </Form.Item>
        </Form>
      </Modal>

      <Modal
        title={editSetting ? '编辑预警设置' : '添加预警设置'}
        open={settingModalVisible}
        onCancel={() => setSettingModalVisible(false)}
        footer={null}
        width={600}
      >
        <Form
          form={settingForm}
          layout="vertical"
          onFinish={handleSettingSubmit}
        >
          <Form.Item
            name="settingName"
            label="设置名称"
            rules={[{ required: true, message: '请输入设置名称' }]}
          >
            <Input placeholder="例如: 大风预警设置" />
          </Form.Item>
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item
                name="windSpeedThreshold"
                label="风速阈值(节)"
              >
                <InputNumber style={{ width: '100%' }} placeholder="超过此值触发预警" min={0} precision={2} />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item
                name="waveHeightThreshold"
                label="浪高阈值(米)"
              >
                <InputNumber style={{ width: '100%' }} placeholder="超过此值触发预警" min={0} precision={2} />
              </Form.Item>
            </Col>
          </Row>
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item
                name="visibilityThreshold"
                label="能见度阈值(海里)"
              >
                <InputNumber style={{ width: '100%' }} placeholder="低于此值触发预警" min={0} precision={2} />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item
                name="typhoonRadiusThreshold"
                label="台风距离阈值(海里)"
              >
                <InputNumber style={{ width: '100%' }} placeholder="低于此距离触发预警" min={0} precision={2} />
              </Form.Item>
            </Col>
          </Row>
          <Form.Item
            name="alertLevel"
            label="预警级别"
          >
            <Select placeholder="请选择预警级别">
              <Option value="CRITICAL">紧急</Option>
              <Option value="WARNING">警告</Option>
            </Select>
          </Form.Item>
          <Form.Item
            name="enabled"
            label="启用状态"
            valuePropName="checked"
          >
            <Select placeholder="是否启用">
              <Option value={true}>启用</Option>
              <Option value={false}>禁用</Option>
            </Select>
          </Form.Item>
          <Form.Item
            name="description"
            label="描述"
          >
            <TextArea rows={3} placeholder="设置描述" />
          </Form.Item>
          <Form.Item>
            <Space>
              <Button type="primary" htmlType="submit">
                保存
              </Button>
              <Button onClick={() => setSettingModalVisible(false)}>
                取消
              </Button>
            </Space>
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};

export default WeatherAlert;
