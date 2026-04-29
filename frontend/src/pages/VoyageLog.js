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
  Descriptions,
} from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, BookOutlined, CarOutlined } from '@ant-design/icons';
import { voyageLogApi, shipApi } from '../utils/api';
import dayjs from 'dayjs';

const { TabPane } = Tabs;
const { TextArea } = Input;
const { Option } = Select;
const { RangePicker } = DatePicker;

const VoyageLog = () => {
  const [logs, setLogs] = useState([]);
  const [ships, setShips] = useState([]);
  const [loading, setLoading] = useState(false);
  const [modalVisible, setModalVisible] = useState(false);
  const [editLog, setEditLog] = useState(null);
  const [selectedShip, setSelectedShip] = useState(null);
  const [form] = Form.useForm();

  useEffect(() => {
    fetchData();
  }, []);

  const fetchData = async () => {
    setLoading(true);
    try {
      const shipList = await shipApi.getAllList();
      setShips(shipList || []);
    } catch (error) {
      message.error('获取数据失败');
    } finally {
      setLoading(false);
    }
  };

  const fetchLogs = async (shipId) => {
    try {
      const response = await voyageLogApi.getByShipId(shipId);
      setLogs(response || []);
    } catch (error) {
      message.error('获取航行日志失败');
    }
  };

  const handleAdd = () => {
    setEditLog(null);
    form.resetFields();
    setModalVisible(true);
  };

  const handleEdit = (record) => {
    setEditLog(record);
    form.setFieldsValue({
      ...record,
      departureTime: record.departureTime ? dayjs(record.departureTime) : null,
      arrivalTime: record.arrivalTime ? dayjs(record.arrivalTime) : null,
      eventTime: record.eventTime ? dayjs(record.eventTime) : null,
    });
    setModalVisible(true);
  };

  const handleDelete = async (id) => {
    try {
      await voyageLogApi.delete(id);
      message.success('删除成功');
      if (selectedShip) {
        fetchLogs(selectedShip);
      }
    } catch (error) {
      message.error('删除失败');
    }
  };

  const handleSubmit = async (values) => {
    try {
      const submitData = {
        ...values,
        departureTime: values.departureTime ? values.departureTime.toISOString() : null,
        arrivalTime: values.arrivalTime ? values.arrivalTime.toISOString() : null,
        eventTime: values.eventTime ? values.eventTime.toISOString() : null,
      };
      
      if (editLog) {
        await voyageLogApi.update(editLog.id, submitData);
        message.success('更新成功');
      } else {
        await voyageLogApi.create(selectedShip, submitData);
        message.success('添加成功');
      }
      setModalVisible(false);
      if (selectedShip) {
        fetchLogs(selectedShip);
      }
    } catch (error) {
      message.error('保存失败');
    }
  };

  const handleShipChange = (shipId) => {
    setSelectedShip(shipId);
    fetchLogs(shipId);
  };

  const getShipName = (ship) => {
    return ship?.shipName || '-';
  };

  const columns = [
    {
      title: '航次编号',
      dataIndex: 'voyageNumber',
      key: 'voyageNumber',
    },
    {
      title: '航次类型',
      dataIndex: 'voyageType',
      key: 'voyageType',
      render: (type) => <Tag>{type || '-'}</Tag>,
    },
    {
      title: '出发港口',
      dataIndex: 'departurePort',
      key: 'departurePort',
    },
    {
      title: '出发时间',
      dataIndex: 'departureTime',
      key: 'departureTime',
      render: (time) => time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '-',
    },
    {
      title: '到达港口',
      dataIndex: 'arrivalPort',
      key: 'arrivalPort',
    },
    {
      title: '到达时间',
      dataIndex: 'arrivalTime',
      key: 'arrivalTime',
      render: (time) => time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '-',
    },
    {
      title: '货物类型',
      dataIndex: 'cargoType',
      key: 'cargoType',
    },
    {
      title: '货物重量',
      dataIndex: 'cargoWeight',
      key: 'cargoWeight',
      render: (weight) => weight ? `${weight} 吨` : '-',
    },
    {
      title: '事件类型',
      dataIndex: 'eventType',
      key: 'eventType',
      render: (type) => type ? <Tag color="blue">{type}</Tag> : '-',
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => {
        let color = 'default';
        if (status === 'COMPLETED') color = 'green';
        if (status === 'IN_PROGRESS') color = 'orange';
        return <Tag color={color}>{status || '-'}</Tag>;
      },
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Space size="small">
          <Button
            type="link"
            icon={<EditOutlined />}
            onClick={() => handleEdit(record)}
          >
            编辑
          </Button>
          <Popconfirm
            title="确定要删除这条航行日志吗？"
            onConfirm={() => handleDelete(record.id)}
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
      <h2 style={{ marginBottom: '24px' }}>航行日志</h2>
      
      <Tabs defaultActiveKey="1">
        <TabPane tab="航行日志列表" key="1">
          <Card>
            <div style={{ marginBottom: '16px' }}>
              <Select
                placeholder="请选择船舶"
                style={{ width: 300, marginRight: '16px' }}
                onChange={handleShipChange}
                value={selectedShip}
              >
                {ships.map(ship => (
                  <Option key={ship.id} value={ship.id}>
                    {ship.shipName} ({ship.shipNumber})
                  </Option>
                ))}
              </Select>
              <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd} disabled={!selectedShip}>
                添加航行日志
              </Button>
            </div>
            <Table
              columns={columns}
              dataSource={logs}
              rowKey="id"
              loading={loading}
              pagination={{ pageSize: 10 }}
              scroll={{ x: 1500 }}
            />
          </Card>
        </TabPane>
      </Tabs>

      <Modal
        title={editLog ? '编辑航行日志' : '添加航行日志'}
        open={modalVisible}
        onCancel={() => setModalVisible(false)}
        footer={null}
        width={700}
      >
        <Form
          form={form}
          layout="vertical"
          onFinish={handleSubmit}
        >
          <Tabs defaultActiveKey="1">
            <TabPane tab="进出港信息" key="1">
              <Form.Item
                name="voyageNumber"
                label="航次编号"
                rules={[{ required: true, message: '请输入航次编号' }]}
              >
                <Input placeholder="请输入航次编号" />
              </Form.Item>
              <Form.Item
                name="voyageType"
                label="航次类型"
              >
                <Select placeholder="请选择航次类型">
                  <Option value="国际航行">国际航行</Option>
                  <Option value="国内航行">国内航行</Option>
                  <Option value="沿海航行">沿海航行</Option>
                  <Option value="内河航行">内河航行</Option>
                </Select>
              </Form.Item>
              <Form.Item
                name="departurePort"
                label="出发港口"
              >
                <Input placeholder="请输入出发港口" />
              </Form.Item>
              <Form.Item
                name="departureTime"
                label="出发时间"
              >
                <DatePicker showTime style={{ width: '100%' }} />
              </Form.Item>
              <Form.Item
                name="arrivalPort"
                label="到达港口"
              >
                <Input placeholder="请输入到达港口" />
              </Form.Item>
              <Form.Item
                name="arrivalTime"
                label="到达时间"
              >
                <DatePicker showTime style={{ width: '100%' }} />
              </Form.Item>
            </TabPane>
            <TabPane tab="装载货物" key="2">
              <Form.Item
                name="cargoType"
                label="货物类型"
              >
                <Select placeholder="请选择货物类型">
                  <Option value="集装箱">集装箱</Option>
                  <Option value="散货">散货</Option>
                  <Option value="液体货物">液体货物</Option>
                  <Option value="干货">干货</Option>
                  <Option value="冷藏货物">冷藏货物</Option>
                  <Option value="危险品">危险品</Option>
                  <Option value="其他">其他</Option>
                </Select>
              </Form.Item>
              <Form.Item
                name="cargoWeight"
                label="货物重量 (吨)"
              >
                <InputNumber style={{ width: '100%' }} placeholder="请输入货物重量" min={0} step={0.01} />
              </Form.Item>
              <Form.Item
                name="cargoDescription"
                label="货物描述"
              >
                <TextArea rows={4} placeholder="请输入货物描述" />
              </Form.Item>
            </TabPane>
            <TabPane tab="操作事件" key="3">
              <Form.Item
                name="eventType"
                label="事件类型"
              >
                <Select placeholder="请选择事件类型">
                  <Option value="靠泊">靠泊</Option>
                  <Option value="离泊">离泊</Option>
                  <Option value="过闸">过闸</Option>
                  <Option value="锚泊">锚泊</Option>
                  <Option value="装卸货">装卸货</Option>
                  <Option value="补给">补给</Option>
                  <Option value="故障">故障</Option>
                  <Option value="事故">事故</Option>
                  <Option value="其他">其他</Option>
                </Select>
              </Form.Item>
              <Form.Item
                name="eventDescription"
                label="事件描述"
              >
                <TextArea rows={4} placeholder="请输入事件描述" />
              </Form.Item>
              <Form.Item
                name="eventTime"
                label="事件时间"
              >
                <DatePicker showTime style={{ width: '100%' }} />
              </Form.Item>
              <Form.Item
                name="recordedBy"
                label="记录人"
              >
                <Input placeholder="请输入记录人" />
              </Form.Item>
            </TabPane>
          </Tabs>
          <Form.Item
            name="status"
            label="状态"
          >
            <Select placeholder="请选择状态">
              <Option value="ACTIVE">进行中</Option>
              <Option value="COMPLETED">已完成</Option>
              <Option value="CANCELLED">已取消</Option>
            </Select>
          </Form.Item>
          <Form.Item
            name="description"
            label="备注"
          >
            <TextArea rows={3} placeholder="请输入备注" />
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

export default VoyageLog;