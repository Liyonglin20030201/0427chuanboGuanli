import React, { useState, useEffect } from 'react';
import {
  Table,
  Button,
  Modal,
  Form,
  Input,
  InputNumber,
  Select,
  DatePicker,
  message,
  Space,
  Popconfirm,
  Card,
  Tabs,
  Tag,
  Upload,
} from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, UploadOutlined } from '@ant-design/icons';
import { shipApi, certificateApi } from '../utils/api';
import dayjs from 'dayjs';

const { TabPane } = Tabs;
const { TextArea } = Input;
const { Option } = Select;

const ShipManagement = () => {
  const [ships, setShips] = useState([]);
  const [loading, setLoading] = useState(false);
  const [modalVisible, setModalVisible] = useState(false);
  const [certModalVisible, setCertModalVisible] = useState(false);
  const [editShip, setEditShip] = useState(null);
  const [selectedShip, setSelectedShip] = useState(null);
  const [certificates, setCertificates] = useState([]);
  const [editCertificate, setEditCertificate] = useState(null);
  const [form] = Form.useForm();
  const [certForm] = Form.useForm();
  const [pagination, setPagination] = useState({ current: 1, pageSize: 10, total: 0 });

  useEffect(() => {
    fetchShips();
  }, [pagination.current, pagination.pageSize]);

  const fetchShips = async () => {
    setLoading(true);
    try {
      const params = {
        page: pagination.current - 1,
        size: pagination.pageSize,
      };
      const response = await shipApi.getAll(params);
      setShips(response.ships || []);
      setPagination({
        ...pagination,
        total: response.totalItems || 0,
      });
    } catch (error) {
      message.error('获取船舶列表失败');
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

  const handleAdd = () => {
    setEditShip(null);
    form.resetFields();
    setModalVisible(true);
  };

  const handleEdit = (record) => {
    setEditShip(record);
    form.setFieldsValue({
      ...record,
      buildDate: record.buildDate ? dayjs(record.buildDate) : null,
    });
    setModalVisible(true);
  };

  const handleDelete = async (id) => {
    try {
      await shipApi.delete(id);
      message.success('删除成功');
      fetchShips();
    } catch (error) {
      message.error('删除失败');
    }
  };

  const handleSubmit = async (values) => {
    try {
      const submitData = {
        ...values,
        buildDate: values.buildDate ? values.buildDate.toISOString() : null,
      };
      
      if (editShip) {
        await shipApi.update(editShip.id, submitData);
        message.success('更新成功');
      } else {
        await shipApi.create(submitData);
        message.success('添加成功');
      }
      setModalVisible(false);
      fetchShips();
    } catch (error) {
      message.error('保存失败');
    }
  };

  const handleShipSelect = (ship) => {
    setSelectedShip(ship);
    fetchCertificates(ship.id);
  };

  const handleAddCertificate = () => {
    setEditCertificate(null);
    certForm.resetFields();
    setCertModalVisible(true);
  };

  const handleEditCertificate = (record) => {
    setEditCertificate(record);
    certForm.setFieldsValue({
      ...record,
      issueDate: record.issueDate ? dayjs(record.issueDate) : null,
      expiryDate: record.expiryDate ? dayjs(record.expiryDate) : null,
    });
    setCertModalVisible(true);
  };

  const handleDeleteCertificate = async (id) => {
    try {
      await certificateApi.delete(id);
      message.success('删除成功');
      fetchCertificates(selectedShip.id);
    } catch (error) {
      message.error('删除失败');
    }
  };

  const handleCertificateSubmit = async (values) => {
    try {
      const submitData = {
        ...values,
        issueDate: values.issueDate ? values.issueDate.toISOString().split('T')[0] : null,
        expiryDate: values.expiryDate ? values.expiryDate.toISOString().split('T')[0] : null,
      };
      
      if (editCertificate) {
        await certificateApi.update(editCertificate.id, submitData);
        message.success('更新成功');
      } else {
        await certificateApi.create(selectedShip.id, submitData);
        message.success('添加成功');
      }
      setCertModalVisible(false);
      fetchCertificates(selectedShip.id);
    } catch (error) {
      message.error('保存失败');
    }
  };

  const columns = [
    {
      title: '船舶编号',
      dataIndex: 'shipNumber',
      key: 'shipNumber',
    },
    {
      title: '船舶名称',
      dataIndex: 'shipName',
      key: 'shipName',
    },
    {
      title: 'IMO编号',
      dataIndex: 'imoNumber',
      key: 'imoNumber',
    },
    {
      title: '船舶类型',
      dataIndex: 'shipType',
      key: 'shipType',
    },
    {
      title: '总吨位',
      dataIndex: 'tonnage',
      key: 'tonnage',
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
          <Button
            type="link"
            onClick={() => handleShipSelect(record)}
          >
            详情
          </Button>
          <Popconfirm
            title="确定要删除这艘船舶吗？"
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

  const certColumns = [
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
            onClick={() => handleEditCertificate(record)}
          >
            编辑
          </Button>
          <Popconfirm
            title="确定要删除这个证书吗？"
            onConfirm={() => handleDeleteCertificate(record.id)}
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

  if (selectedShip) {
    return (
      <div>
        <Button
          type="link"
          onClick={() => setSelectedShip(null)}
          style={{ marginBottom: '16px' }}
        >
          ← 返回列表
        </Button>
        <Card title={`船舶详情 - ${selectedShip.shipName}`} style={{ marginBottom: '16px' }}>
          <div className="detail-info-item">
            <span className="detail-info-label">船舶编号：</span>
            <span className="detail-info-value">{selectedShip.shipNumber}</span>
          </div>
          <div className="detail-info-item">
            <span className="detail-info-label">船舶名称：</span>
            <span className="detail-info-value">{selectedShip.shipName}</span>
          </div>
          <div className="detail-info-item">
            <span className="detail-info-label">IMO编号：</span>
            <span className="detail-info-value">{selectedShip.imoNumber || '-'}</span>
          </div>
          <div className="detail-info-item">
            <span className="detail-info-label">船舶类型：</span>
            <span className="detail-info-value">{selectedShip.shipType || '-'}</span>
          </div>
          <div className="detail-info-item">
            <span className="detail-info-label">总吨位：</span>
            <span className="detail-info-value">{selectedShip.tonnage || '-'}</span>
          </div>
          <div className="detail-info-item">
            <span className="detail-info-label">船长：</span>
            <span className="detail-info-value">{selectedShip.length || '-'}</span>
          </div>
          <div className="detail-info-item">
            <span className="detail-info-label">船宽：</span>
            <span className="detail-info-value">{selectedShip.width || '-'}</span>
          </div>
          <div className="detail-info-item">
            <span className="detail-info-label">吃水：</span>
            <span className="detail-info-value">{selectedShip.draft || '-'}</span>
          </div>
          <div className="detail-info-item">
            <span className="detail-info-label">船籍港：</span>
            <span className="detail-info-value">{selectedShip.homePort || '-'}</span>
          </div>
          <div className="detail-info-item">
            <span className="detail-info-label">船公司：</span>
            <span className="detail-info-value">{selectedShip.shippingCompany || '-'}</span>
          </div>
        </Card>

        <Tabs defaultActiveKey="1">
          <TabPane tab="证书管理" key="1">
            <div className="table-header">
              <span>证书列表</span>
              <Button type="primary" icon={<PlusOutlined />} onClick={handleAddCertificate}>
                添加证书
              </Button>
            </div>
            <Table
              columns={certColumns}
              dataSource={certificates}
              rowKey="id"
              loading={loading}
              pagination={false}
            />
          </TabPane>
        </Tabs>

        <Modal
          title={editCertificate ? '编辑证书' : '添加证书'}
          open={certModalVisible}
          onCancel={() => setCertModalVisible(false)}
          footer={null}
          width={600}
        >
          <Form
            form={certForm}
            layout="vertical"
            onFinish={handleCertificateSubmit}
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
                <Button onClick={() => setCertModalVisible(false)}>
                  取消
                </Button>
              </Space>
            </Form.Item>
          </Form>
        </Modal>
      </div>
    );
  }

  return (
    <div>
      <h2 style={{ marginBottom: '24px' }}>船舶档案管理</h2>
      <Card>
        <div className="table-header">
          <span>船舶列表</span>
          <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>
            添加船舶
          </Button>
        </div>
        <Table
          columns={columns}
          dataSource={ships}
          rowKey="id"
          loading={loading}
          pagination={{
            ...pagination,
            showSizeChanger: true,
            showTotal: (total) => `共 ${total} 条记录`,
            onChange: (page, pageSize) => setPagination({ ...pagination, current: page, pageSize }),
          }}
        />
      </Card>

      <Modal
        title={editShip ? '编辑船舶' : '添加船舶'}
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
          <Form.Item
            name="shipNumber"
            label="船舶编号"
            rules={[{ required: true, message: '请输入船舶编号' }]}
          >
            <Input placeholder="请输入船舶编号" />
          </Form.Item>
          <Form.Item
            name="shipName"
            label="船舶名称"
            rules={[{ required: true, message: '请输入船舶名称' }]}
          >
            <Input placeholder="请输入船舶名称" />
          </Form.Item>
          <Form.Item
            name="imoNumber"
            label="IMO编号"
          >
            <Input placeholder="请输入IMO编号" />
          </Form.Item>
          <Form.Item
            name="callSign"
            label="呼号"
          >
            <Input placeholder="请输入呼号" />
          </Form.Item>
          <Form.Item
            name="shipType"
            label="船舶类型"
          >
            <Select placeholder="请选择船舶类型">
              <Option value="集装箱船">集装箱船</Option>
              <Option value="散货船">散货船</Option>
              <Option value="油轮">油轮</Option>
              <Option value="杂货船">杂货船</Option>
              <Option value="客船">客船</Option>
              <Option value="其他">其他</Option>
            </Select>
          </Form.Item>
          <Form.Item
            name="tonnage"
            label="总吨位"
          >
            <InputNumber style={{ width: '100%' }} placeholder="请输入总吨位" />
          </Form.Item>
          <Form.Item
            name="length"
            label="船长 (米)"
          >
            <InputNumber style={{ width: '100%' }} placeholder="请输入船长" />
          </Form.Item>
          <Form.Item
            name="width"
            label="船宽 (米)"
          >
            <InputNumber style={{ width: '100%' }} placeholder="请输入船宽" />
          </Form.Item>
          <Form.Item
            name="draft"
            label="吃水 (米)"
          >
            <InputNumber style={{ width: '100%' }} placeholder="请输入吃水" />
          </Form.Item>
          <Form.Item
            name="flag"
            label="船旗"
          >
            <Input placeholder="请输入船旗" />
          </Form.Item>
          <Form.Item
            name="homePort"
            label="船籍港"
          >
            <Input placeholder="请输入船籍港" />
          </Form.Item>
          <Form.Item
            name="buildDate"
            label="建造日期"
          >
            <DatePicker style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item
            name="shippingCompany"
            label="船公司"
          >
            <Input placeholder="请输入船公司" />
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

export default ShipManagement;