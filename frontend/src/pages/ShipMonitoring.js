import React, { useState, useEffect } from 'react';
import {
  Table,
  Card,
  Row,
  Col,
  Statistic,
  Tag,
  Button,
  Modal,
  Form,
  Input,
  InputNumber,
  Select,
  message,
  Space,
  Descriptions,
} from 'antd';
import { EditOutlined, ReloadOutlined } from '@ant-design/icons';
import { shipStatusApi, shipApi } from '../utils/api';
import dayjs from 'dayjs';

const { Option } = Select;

const ShipMonitoring = () => {
  const [shipStatuses, setShipStatuses] = useState([]);
  const [ships, setShips] = useState([]);
  const [loading, setLoading] = useState(false);
  const [modalVisible, setModalVisible] = useState(false);
  const [selectedStatus, setSelectedStatus] = useState(null);
  const [form] = Form.useForm();

  useEffect(() => {
    fetchData();
    const interval = setInterval(fetchData, 30000);
    return () => clearInterval(interval);
  }, []);

  const fetchData = async () => {
    setLoading(true);
    try {
      const [statuses, shipList] = await Promise.all([
        shipStatusApi.getAll(),
        shipApi.getAllList(),
      ]);
      setShipStatuses(statuses || []);
      setShips(shipList || []);
    } catch (error) {
      message.error('获取数据失败');
    } finally {
      setLoading(false);
    }
  };

  const handleEdit = (record) => {
    setSelectedStatus(record);
    form.setFieldsValue({
      latitude: record.latitude,
      longitude: record.longitude,
      location: record.location,
      speed: record.speed,
      draft: record.draft,
      heading: record.heading,
      status: record.status,
      weather: record.weather,
      seaCondition: record.seaCondition,
    });
    setModalVisible(true);
  };

  const handleSubmit = async (values) => {
    try {
      await shipStatusApi.update(selectedStatus.ship?.id || selectedStatus.shipId, values);
      message.success('更新成功');
      setModalVisible(false);
      fetchData();
    } catch (error) {
      message.error('更新失败');
    }
  };

  const getShipName = (status) => {
    const ship = ships.find(s => s.id === status.ship?.id);
    return ship ? ship.shipName : status.ship?.shipName || '-';
  };

  const getShipNumber = (status) => {
    const ship = ships.find(s => s.id === status.ship?.id);
    return ship ? ship.shipNumber : '-';
  };

  const columns = [
    {
      title: '船舶名称',
      key: 'shipName',
      render: (_, record) => getShipName(record),
    },
    {
      title: '船舶编号',
      key: 'shipNumber',
      render: (_, record) => getShipNumber(record),
    },
    {
      title: '位置',
      dataIndex: 'location',
      key: 'location',
      render: (text, record) => (
        <span>
          {text || '-'}{' '}
          {record.latitude && record.longitude && (
            <Tag color="blue">
              {record.latitude.toFixed(4)}°, {record.longitude.toFixed(4)}°
            </Tag>
          )}
        </span>
      ),
    },
    {
      title: '航速 (节)',
      dataIndex: 'speed',
      key: 'speed',
      render: (speed) => speed !== null ? speed.toFixed(2) : '-',
    },
    {
      title: '吃水 (米)',
      dataIndex: 'draft',
      key: 'draft',
      render: (draft) => draft !== null ? draft.toFixed(2) : '-',
    },
    {
      title: '航向',
      dataIndex: 'heading',
      key: 'heading',
      render: (heading) => heading !== null ? `${heading.toFixed(0)}°` : '-',
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => {
        let color = 'green';
        if (status === 'DOCKED') color = 'blue';
        if (status === 'MAINTENANCE') color = 'orange';
        if (status === 'IDLE') color = 'default';
        return <Tag color={color}>{status || '-'}</Tag>;
      },
    },
    {
      title: '最后更新',
      dataIndex: 'lastUpdateTime',
      key: 'lastUpdateTime',
      render: (time) => time ? dayjs(time).format('YYYY-MM-DD HH:mm:ss') : '-',
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Button
          type="link"
          icon={<EditOutlined />}
          onClick={() => handleEdit(record)}
        >
          更新状态
        </Button>
      ),
    },
  ];

  const activeCount = shipStatuses.filter(s => s.status === 'ACTIVE' || s.status === 'SAILING').length;
  const dockedCount = shipStatuses.filter(s => s.status === 'DOCKED').length;
  const maintenanceCount = shipStatuses.filter(s => s.status === 'MAINTENANCE').length;

  return (
    <div>
      <h2 style={{ marginBottom: '24px' }}>动态监控</h2>
      
      <Row gutter={16} style={{ marginBottom: '24px' }}>
        <Col xs={24} sm={6}>
          <Card>
            <Statistic title="航行中" value={activeCount} valueStyle={{ color: '#52c41a' }} />
          </Card>
        </Col>
        <Col xs={24} sm={6}>
          <Card>
            <Statistic title="停靠港口" value={dockedCount} valueStyle={{ color: '#1890ff' }} />
          </Card>
        </Col>
        <Col xs={24} sm={6}>
          <Card>
            <Statistic title="维修保养" value={maintenanceCount} valueStyle={{ color: '#fa8c16' }} />
          </Card>
        </Col>
        <Col xs={24} sm={6}>
          <Card>
            <Statistic title="监控总数" value={shipStatuses.length} />
          </Card>
        </Col>
      </Row>

      <Card
        title="船舶状态列表"
        extra={
          <Button icon={<ReloadOutlined />} onClick={fetchData}>
            刷新
          </Button>
        }
      >
        <Table
          columns={columns}
          dataSource={shipStatuses}
          rowKey="id"
          loading={loading}
          pagination={false}
        />
      </Card>

      <Modal
        title="更新船舶状态"
        open={modalVisible}
        onCancel={() => setModalVisible(false)}
        footer={null}
        width={600}
      >
        <Form
          form={form}
          layout="vertical"
          onFinish={handleSubmit}
        >
          <Form.Item label="船舶信息">
            <Descriptions size="small" column={1}>
              <Descriptions.Item label="船舶名称">
                {selectedStatus ? getShipName(selectedStatus) : '-'}
              </Descriptions.Item>
            </Descriptions>
          </Form.Item>
          <Form.Item
            name="latitude"
            label="纬度"
          >
            <InputNumber style={{ width: '100%' }} placeholder="请输入纬度" min={-90} max={90} step={0.0001} />
          </Form.Item>
          <Form.Item
            name="longitude"
            label="经度"
          >
            <InputNumber style={{ width: '100%' }} placeholder="请输入经度" min={-180} max={180} step={0.0001} />
          </Form.Item>
          <Form.Item
            name="location"
            label="位置描述"
          >
            <Input placeholder="请输入位置描述，如：上海港外锚地" />
          </Form.Item>
          <Form.Item
            name="speed"
            label="航速 (节)"
          >
            <InputNumber style={{ width: '100%' }} placeholder="请输入航速" min={0} step={0.1} />
          </Form.Item>
          <Form.Item
            name="draft"
            label="吃水 (米)"
          >
            <InputNumber style={{ width: '100%' }} placeholder="请输入吃水" min={0} step={0.01} />
          </Form.Item>
          <Form.Item
            name="heading"
            label="航向 (度)"
          >
            <InputNumber style={{ width: '100%' }} placeholder="请输入航向" min={0} max={360} />
          </Form.Item>
          <Form.Item
            name="status"
            label="船舶状态"
          >
            <Select placeholder="请选择船舶状态">
              <Option value="ACTIVE">航行中</Option>
              <Option value="SAILING">航行中</Option>
              <Option value="DOCKED">停靠港口</Option>
              <Option value="MAINTENANCE">维修保养</Option>
              <Option value="IDLE">待命</Option>
            </Select>
          </Form.Item>
          <Form.Item
            name="weather"
            label="天气情况"
          >
            <Input placeholder="请输入天气情况" />
          </Form.Item>
          <Form.Item
            name="seaCondition"
            label="海况"
          >
            <Input placeholder="请输入海况" />
          </Form.Item>
          <Form.Item>
            <Space>
              <Button type="primary" htmlType="submit">
                保存
              </Button>
              <Button onClick={() => setModalVisible(false)}>
                取消
              </Button>
            </Space>
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};

export default ShipMonitoring;