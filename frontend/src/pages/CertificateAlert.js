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
  Select,
  DatePicker,
  message,
  Space,
  Popconfirm,
  Tabs,
} from 'antd';
import { EditOutlined, DeleteOutlined, WarningOutlined, AlertOutlined, CheckCircleOutlined } from '@ant-design/icons';
import { certificateApi, shipApi } from '../utils/api';
import dayjs from 'dayjs';

const { TabPane } = Tabs;
const { TextArea } = Input;
const { Option } = Select;

const CertificateAlert = () => {
  const [certificates, setCertificates] = useState([]);
  const [expiringCertificates, setExpiringCertificates] = useState([]);
  const [expiredCertificates, setExpiredCertificates] = useState([]);
  const [ships, setShips] = useState([]);
  const [loading, setLoading] = useState(false);
  const [modalVisible, setModalVisible] = useState(false);
  const [editCertificate, setEditCertificate] = useState(null);
  const [selectedShip, setSelectedShip] = useState(null);
  const [form] = Form.useForm();

  useEffect(() => {
    fetchData();
  }, []);

  const fetchData = async () => {
    setLoading(true);
    try {
      const [shipList, expiring, expired] = await Promise.all([
        shipApi.getAllList(),
        certificateApi.getExpiring(30),
        certificateApi.getExpired(),
      ]);
      setShips(shipList || []);
      setExpiringCertificates(expiring || []);
      setExpiredCertificates(expired || []);
    } catch (error) {
      message.error('获取数据失败');
    } finally {
      setLoading(false);
    }
  };

  const fetchCertificates = async (shipId) => {
    try {
      const response = await certificateApi.getByShipId(shipId);
      setCertificates(response || []);
    } catch (error) {
      message.error('获取证书列表失败');
    }
  };

  const handleEdit = (record) => {
    setEditCertificate(record);
    form.setFieldsValue({
      ...record,
      issueDate: record.issueDate ? dayjs(record.issueDate) : null,
      expiryDate: record.expiryDate ? dayjs(record.expiryDate) : null,
    });
    setModalVisible(true);
  };

  const handleDelete = async (id) => {
    try {
      await certificateApi.delete(id);
      message.success('删除成功');
      fetchData();
      if (selectedShip) {
        fetchCertificates(selectedShip);
      }
    } catch (error) {
      message.error('删除失败');
    }
  };

  const handleSubmit = async (values) => {
    try {
      const submitData = {
        ...values,
        issueDate: values.issueDate ? values.issueDate.toISOString().split('T')[0] : null,
        expiryDate: values.expiryDate ? values.expiryDate.toISOString().split('T')[0] : null,
      };
      
      await certificateApi.update(editCertificate.id, submitData);
      message.success('更新成功');
      setModalVisible(false);
      fetchData();
      if (selectedShip) {
        fetchCertificates(selectedShip);
      }
    } catch (error) {
      message.error('保存失败');
    }
  };

  const handleShipChange = (shipId) => {
    setSelectedShip(shipId);
    fetchCertificates(shipId);
  };

  const getDaysUntilExpiry = (expiryDate) => {
    if (!expiryDate) return null;
    const today = dayjs();
    const expiry = dayjs(expiryDate);
    return expiry.diff(today, 'day');
  };

  const columns = [
    {
      title: '证书编号',
      dataIndex: 'certificateNumber',
      key: 'certificateNumber',
    },
    {
      title: '证书名称',
      dataIndex: 'certificateName',
      key: 'certificateName',
    },
    {
      title: '证书类型',
      dataIndex: 'certificateType',
      key: 'certificateType',
    },
    {
      title: '签发日期',
      dataIndex: 'issueDate',
      key: 'issueDate',
      render: (date) => date ? dayjs(date).format('YYYY-MM-DD') : '-',
    },
    {
      title: '到期日期',
      dataIndex: 'expiryDate',
      key: 'expiryDate',
      render: (date) => date ? dayjs(date).format('YYYY-MM-DD') : '-',
    },
    {
      title: '剩余天数',
      key: 'daysRemaining',
      render: (_, record) => {
        const days = getDaysUntilExpiry(record.expiryDate);
        if (days === null) return <Tag>-</Tag>;
        if (days < 0) return <Tag color="red">已过期 {Math.abs(days)} 天</Tag>;
        if (days <= 30) return <Tag color="orange">{days} 天</Tag>;
        return <Tag color="green">{days} 天</Tag>;
      },
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => {
        let color = 'green';
        let text = '有效';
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
            title="确定要删除这个证书吗？"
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
      <h2 style={{ marginBottom: '24px' }}>证书预警</h2>
      
      <Row gutter={16} style={{ marginBottom: '24px' }}>
        <Col xs={24} sm={8}>
          <Card>
            <Statistic
              title="有效证书"
              value={certificates.filter(c => c.status === 'VALID').length}
              prefix={<CheckCircleOutlined style={{ color: '#52c41a' }} />}
              valueStyle={{ color: '#52c41a' }}
            />
          </Card>
        </Col>
        <Col xs={24} sm={8}>
          <Card>
            <Statistic
              title="即将过期"
              value={expiringCertificates.length}
              prefix={<WarningOutlined style={{ color: '#fa8c16' }} />}
              valueStyle={{ color: '#fa8c16' }}
            />
          </Card>
        </Col>
        <Col xs={24} sm={8}>
          <Card>
            <Statistic
              title="已过期"
              value={expiredCertificates.length}
              prefix={<AlertOutlined style={{ color: '#f5222d' }} />}
              valueStyle={{ color: '#f5222d' }}
            />
          </Card>
        </Col>
      </Row>

      <Tabs defaultActiveKey="1">
        <TabPane tab="即将过期证书" key="1">
          <Card>
            <Table
              columns={columns}
              dataSource={expiringCertificates}
              rowKey="id"
              loading={loading}
              pagination={false}
            />
          </Card>
        </TabPane>
        <TabPane tab="已过期证书" key="2">
          <Card>
            <Table
              columns={columns}
              dataSource={expiredCertificates}
              rowKey="id"
              loading={loading}
              pagination={false}
            />
          </Card>
        </TabPane>
        <TabPane tab="所有证书" key="3">
          <Card>
            <div style={{ marginBottom: '16px' }}>
              <Select
                placeholder="请选择船舶"
                style={{ width: 300 }}
                onChange={handleShipChange}
                value={selectedShip}
                allowClear
              >
                {ships.map(ship => (
                  <Option key={ship.id} value={ship.id}>
                    {ship.shipName} ({ship.shipNumber})
                  </Option>
                ))}
              </Select>
            </div>
            <Table
              columns={columns}
              dataSource={certificates}
              rowKey="id"
              loading={loading}
              pagination={false}
            />
          </Card>
        </TabPane>
      </Tabs>

      <Modal
        title="编辑证书"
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
          <Form.Item
            name="certificateNumber"
            label="证书编号"
            rules={[{ required: true, message: '请输入证书编号' }]}
          >
            <Input placeholder="请输入证书编号" />
          </Form.Item>
          <Form.Item
            name="certificateName"
            label="证书名称"
            rules={[{ required: true, message: '请输入证书名称' }]}
          >
            <Input placeholder="请输入证书名称" />
          </Form.Item>
          <Form.Item
            name="certificateType"
            label="证书类型"
          >
            <Select placeholder="请选择证书类型">
              <Option value="国籍证书">国籍证书</Option>
              <Option value="检验证书">检验证书</Option>
              <Option value="安全证书">安全证书</Option>
              <Option value="环保证书">环保证书</Option>
              <Option value="其他">其他</Option>
            </Select>
          </Form.Item>
          <Form.Item
            name="issueDate"
            label="签发日期"
          >
            <DatePicker style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item
            name="expiryDate"
            label="到期日期"
            rules={[{ required: true, message: '请选择到期日期' }]}
          >
            <DatePicker style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item
            name="issuingAuthority"
            label="签发机关"
          >
            <Input placeholder="请输入签发机关" />
          </Form.Item>
          <Form.Item
            name="status"
            label="状态"
          >
            <Select placeholder="请选择状态">
              <Option value="VALID">有效</Option>
              <Option value="WARNING">即将过期</Option>
              <Option value="EXPIRED">已过期</Option>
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

export default CertificateAlert;