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
  Descriptions,
  Alert,
} from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, CheckCircleOutlined, InboxOutlined } from '@ant-design/icons';
import { maintenanceApi, shipApi, inventoryApi } from '../utils/api';
import dayjs from 'dayjs';

const { TabPane } = Tabs;
const { TextArea } = Input;
const { Option } = Select;

const Maintenance = () => {
  const [plans, setPlans] = useState([]);
  const [ships, setShips] = useState([]);
  const [spareParts, setSpareParts] = useState([]);
  const [loading, setLoading] = useState(false);
  const [modalVisible, setModalVisible] = useState(false);
  const [completeModalVisible, setCompleteModalVisible] = useState(false);
  const [planSparePartsModalVisible, setPlanSparePartsModalVisible] = useState(false);
  const [editPlan, setEditPlan] = useState(null);
  const [selectedPlan, setSelectedPlan] = useState(null);
  const [planSpareParts, setPlanSpareParts] = useState([]);
  const [form] = Form.useForm();
  const [completeForm] = Form.useForm();
  const [addSparePartForm] = Form.useForm();

  useEffect(() => {
    fetchData();
  }, []);

  const fetchData = async () => {
    setLoading(true);
    try {
      const [shipList, sparePartList] = await Promise.all([
        shipApi.getAllList(),
        inventoryApi.getSpareParts({ page: 0, size: 1000 }),
      ]);
      setShips(shipList || []);
      setSpareParts(sparePartList.data || []);
    } catch (error) {
      message.error('获取数据失败');
    } finally {
      setLoading(false);
    }
  };

  const fetchPlans = async (shipId) => {
    try {
      const response = await maintenanceApi.getByShipId(shipId);
      setPlans(response || []);
    } catch (error) {
      message.error('获取维修保养计划失败');
    }
  };

  const fetchPlanSpareParts = async (planId) => {
    try {
      const data = await maintenanceApi.getSpareParts(planId);
      setPlanSpareParts(data || []);
    } catch (error) {
      console.error('获取计划备件失败:', error);
      setPlanSpareParts([]);
    }
  };

  const handleAdd = () => {
    setEditPlan(null);
    form.resetFields();
    setModalVisible(true);
  };

  const handleEdit = (record) => {
    setEditPlan(record);
    form.setFieldsValue({
      ...record,
      shipId: record.ship?.id,
      planDate: record.planDate ? dayjs(record.planDate) : null,
      actualDate: record.actualDate ? dayjs(record.actualDate) : null,
      nextMaintenanceDate: record.nextMaintenanceDate ? dayjs(record.nextMaintenanceDate) : null,
    });
    setModalVisible(true);
  };

  const handleDelete = async (id) => {
    try {
      await maintenanceApi.delete(id);
      message.success('删除成功');
      if (selectedPlan) {
        fetchPlans(selectedPlan);
      }
    } catch (error) {
      message.error('删除失败');
    }
  };

  const handleSubmit = async (values) => {
    try {
      const submitData = {
        ...values,
        planDate: values.planDate ? values.planDate.toISOString().split('T')[0] : null,
        actualDate: values.actualDate ? values.actualDate.toISOString().split('T')[0] : null,
        nextMaintenanceDate: values.nextMaintenanceDate ? values.nextMaintenanceDate.toISOString().split('T')[0] : null,
      };
      
      if (editPlan) {
        await maintenanceApi.update(editPlan.id, submitData);
        message.success('更新成功');
      } else {
        await maintenanceApi.create(values.shipId, submitData);
        message.success('添加成功');
      }
      setModalVisible(false);
      if (values.shipId) {
        fetchPlans(values.shipId);
      }
    } catch (error) {
      message.error('保存失败');
    }
  };

  const handleComplete = (record) => {
    setSelectedPlan(record.id);
    completeForm.resetFields();
    fetchPlanSpareParts(record.id);
    setCompleteModalVisible(true);
  };

  const handleCompleteSubmit = async (values) => {
    try {
      await maintenanceApi.complete(selectedPlan, { result: values.result });
      message.success('完成保养计划');
      setCompleteModalVisible(false);
      fetchPlans(editPlan?.ship?.id || selectedPlan);
    } catch (error) {
      const errorMessage = error.response?.data?.message || error.message || '操作失败';
      message.error(errorMessage);
    }
  };

  const handleShipChange = (shipId) => {
    setSelectedPlan(shipId);
    fetchPlans(shipId);
  };

  const handleManageSpareParts = (record) => {
    setSelectedPlan(record.id);
    fetchPlanSpareParts(record.id);
    addSparePartForm.resetFields();
    setPlanSparePartsModalVisible(true);
  };

  const handleAddSparePart = async (values) => {
    try {
      await maintenanceApi.addSparePart(selectedPlan, {
        sparePartId: values.sparePartId,
        requiredQuantity: values.requiredQuantity,
        description: values.description,
      });
      message.success('添加备件成功');
      addSparePartForm.resetFields();
      fetchPlanSpareParts(selectedPlan);
    } catch (error) {
      message.error('添加备件失败');
    }
  };

  const handleRemoveSparePart = async (itemId) => {
    try {
      await maintenanceApi.removeSparePart(selectedPlan, itemId);
      message.success('移除备件成功');
      fetchPlanSpareParts(selectedPlan);
    } catch (error) {
      message.error('移除备件失败');
    }
  };

  const columns = [
    {
      title: '计划编号',
      dataIndex: 'planNumber',
      key: 'planNumber',
    },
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
      title: '保养类型',
      dataIndex: 'maintenanceType',
      key: 'maintenanceType',
    },
    {
      title: '计划日期',
      dataIndex: 'planDate',
      key: 'planDate',
      render: (date) => date ? dayjs(date).format('YYYY-MM-DD') : '-',
    },
    {
      title: '下次保养日期',
      dataIndex: 'nextMaintenanceDate',
      key: 'nextMaintenanceDate',
      render: (date) => date ? dayjs(date).format('YYYY-MM-DD') : '-',
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => {
        let color = 'blue';
        let text = '待执行';
        if (status === 'IN_PROGRESS') {
          color = 'orange';
          text = '进行中';
        } else if (status === 'COMPLETED') {
          color = 'green';
          text = '已完成';
        } else if (status === 'CANCELLED') {
          color = 'default';
          text = '已取消';
        }
        return <Tag color={color}>{text}</Tag>;
      },
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Space size="small" wrap>
          <Button
            type="link"
            icon={<InboxOutlined />}
            onClick={() => handleManageSpareParts(record)}
          >
            备件
          </Button>
          <Button
            type="link"
            icon={<EditOutlined />}
            onClick={() => handleEdit(record)}
          >
            编辑
          </Button>
          {record.status !== 'COMPLETED' && (
            <Button
              type="link"
              icon={<CheckCircleOutlined />}
              onClick={() => handleComplete(record)}
              style={{ color: '#52c41a' }}
            >
              完成
            </Button>
          )}
          <Popconfirm
            title="确定要删除这个保养计划吗？"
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

  const planSparePartColumns = [
    {
      title: '备件编码',
      dataIndex: 'sparePart',
      key: 'partCode',
      render: (sparePart) => sparePart?.partCode || '-',
    },
    {
      title: '备件名称',
      dataIndex: 'sparePart',
      key: 'partName',
      render: (sparePart) => sparePart?.partName || '-',
    },
    {
      title: '规格型号',
      dataIndex: 'sparePart',
      key: 'specification',
      render: (sparePart) => sparePart?.specification || '-',
    },
    {
      title: '当前可用库存',
      dataIndex: 'sparePart',
      key: 'availableQuantity',
      render: (sparePart) => (
        <span style={{
          color: sparePart?.availableQuantity < (sparePart?.minimumStock || 0) ? '#ff4d4f' : '#000'
        }}>
          {sparePart?.availableQuantity || 0}
        </span>
      ),
    },
    {
      title: '需要数量',
      dataIndex: 'requiredQuantity',
      key: 'requiredQuantity',
      render: (text) => <strong>{text}</strong>,
    },
    {
      title: '状态',
      key: 'stockStatus',
      render: (_, record) => {
        const available = record.sparePart?.availableQuantity || 0;
        const required = record.requiredQuantity || 0;
        if (available >= required) {
          return <Tag color="green">库存充足</Tag>;
        } else {
          return <Tag color="red">库存不足</Tag>;
        }
      },
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Popconfirm
          title="确定要移除这个备件吗？"
          onConfirm={() => handleRemoveSparePart(record.id)}
          okText="确定"
          cancelText="取消"
        >
          <Button type="link" danger>移除</Button>
        </Popconfirm>
      ),
    },
  ];

  return (
    <div>
      <h2 style={{ marginBottom: '24px' }}>维修保养计划</h2>
      
      <Card>
        <div style={{ marginBottom: '16px' }}>
          <Select
            placeholder="请选择船舶"
            style={{ width: 300, marginRight: '16px' }}
            onChange={handleShipChange}
            value={selectedPlan}
          >
            {ships.map(ship => (
              <Option key={ship.id} value={ship.id}>
                {ship.shipName} ({ship.shipNumber})
              </Option>
            ))}
          </Select>
          <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd} disabled={!selectedPlan}>
            添加保养计划
          </Button>
        </div>

        <Table
          columns={columns}
          dataSource={plans}
          rowKey="id"
          loading={loading}
          pagination={false}
        />
      </Card>

      <Modal
        title={editPlan ? '编辑保养计划' : '添加保养计划'}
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
          {!editPlan && (
            <Form.Item
              name="shipId"
              label="船舶"
              rules={[{ required: true, message: '请选择船舶' }]}
            >
              <Select placeholder="请选择船舶">
                {ships.map(ship => (
                  <Option key={ship.id} value={ship.id}>
                    {ship.shipName} ({ship.shipNumber})
                  </Option>
                ))}
              </Select>
            </Form.Item>
          )}
          <Form.Item
            name="planNumber"
            label="计划编号"
            rules={[{ required: true, message: '请输入计划编号' }]}
          >
            <Input placeholder="请输入计划编号" />
          </Form.Item>
          <Form.Item
            name="planName"
            label="计划名称"
            rules={[{ required: true, message: '请输入计划名称' }]}
          >
            <Input placeholder="请输入计划名称" />
          </Form.Item>
          <Form.Item
            name="equipmentName"
            label="设备名称"
          >
            <Input placeholder="请输入设备名称" />
          </Form.Item>
          <Form.Item
            name="equipmentLocation"
            label="设备位置"
          >
            <Input placeholder="请输入设备位置" />
          </Form.Item>
          <Form.Item
            name="maintenanceType"
            label="保养类型"
          >
            <Select placeholder="请选择保养类型">
              <Option value="日常保养">日常保养</Option>
              <Option value="月度保养">月度保养</Option>
              <Option value="季度保养">季度保养</Option>
              <Option value="年度保养">年度保养</Option>
              <Option value="大修">大修</Option>
              <Option value="中修">中修</Option>
              <Option value="小修">小修</Option>
            </Select>
          </Form.Item>
          <Form.Item
            name="maintenanceDescription"
            label="保养描述"
          >
            <TextArea rows={3} placeholder="请输入保养描述" />
          </Form.Item>
          <Form.Item
            name="planDate"
            label="计划日期"
            rules={[{ required: true, message: '请选择计划日期' }]}
          >
            <DatePicker style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item
            name="frequency"
            label="保养频率"
          >
            <Select placeholder="请选择保养频率">
              <Option value="一次性">一次性</Option>
              <Option value="周期">周期</Option>
            </Select>
          </Form.Item>
          <Form.Item
            name="cycleDays"
            label="周期天数"
          >
            <InputNumber style={{ width: '100%' }} placeholder="请输入周期天数" min={1} />
          </Form.Item>
          <Form.Item
            name="nextMaintenanceDate"
            label="下次保养日期"
          >
            <DatePicker style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item
            name="responsiblePerson"
            label="负责人"
          >
            <Input placeholder="请输入负责人" />
          </Form.Item>
          <Form.Item
            name="status"
            label="状态"
          >
            <Select placeholder="请选择状态">
              <Option value="PENDING">待执行</Option>
              <Option value="IN_PROGRESS">进行中</Option>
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

      <Modal
        title="管理备件清单"
        open={planSparePartsModalVisible}
        onCancel={() => setPlanSparePartsModalVisible(false)}
        footer={null}
        width={900}
      >
        <Card type="inner" title="添加备件">
          <Form
            form={addSparePartForm}
            layout="inline"
            onFinish={handleAddSparePart}
          >
            <Form.Item
              name="sparePartId"
              label="选择备件"
              rules={[{ required: true, message: '请选择备件' }]}
            >
              <Select
                placeholder="请选择备件"
                style={{ width: 250 }}
                showSearch
                optionFilterProp="children"
              >
                {spareParts.map(part => (
                  <Option key={part.id} value={part.id}>
                    {part.partName} ({part.partCode}) - 库存: {part.availableQuantity}
                  </Option>
                ))}
              </Select>
            </Form.Item>
            <Form.Item
              name="requiredQuantity"
              label="需要数量"
              rules={[{ required: true, message: '请输入数量' }]}
            >
              <InputNumber min={0.01} precision={2} />
            </Form.Item>
            <Form.Item
              name="description"
              label="备注"
            >
              <Input placeholder="备注" />
            </Form.Item>
            <Form.Item>
              <Button type="primary" htmlType="submit" icon={<PlusOutlined />}>
                添加
              </Button>
            </Form.Item>
          </Form>
        </Card>

        <Divider />

        <Table
          columns={planSparePartColumns}
          dataSource={planSpareParts}
          rowKey="id"
          pagination={false}
          size="small"
        />

        <Divider />

        <Alert
          message="提示"
          description="完成保养计划时，系统会自动检查备件库存是否充足。如果库存不足，将无法完成计划。"
          type="info"
          showIcon
        />
      </Modal>

      <Modal
        title="完成保养计划"
        open={completeModalVisible}
        onCancel={() => setCompleteModalVisible(false)}
        footer={null}
        width={800}
      >
        {planSpareParts.length > 0 && (
          <>
            <Alert
              message="该计划关联的备件清单"
              type="warning"
              showIcon
              style={{ marginBottom: '16px' }}
            />
            <Table
              columns={[
                {
                  title: '备件名称',
                  dataIndex: 'sparePart',
                  key: 'partName',
                  render: (sparePart) => sparePart?.partName || '-',
                },
                {
                  title: '可用库存',
                  dataIndex: 'sparePart',
                  key: 'availableQuantity',
                  render: (sparePart) => (
                    <span style={{
                      color: sparePart?.availableQuantity < (sparePart?.minimumStock || 0) ? '#ff4d4f' : '#000'
                    }}>
                      {sparePart?.availableQuantity || 0}
                    </span>
                  ),
                },
                {
                  title: '需要数量',
                  dataIndex: 'requiredQuantity',
                  key: 'requiredQuantity',
                },
                {
                  title: '状态',
                  key: 'status',
                  render: (_, record) => {
                    const available = record.sparePart?.availableQuantity || 0;
                    const required = record.requiredQuantity || 0;
                    if (available >= required) {
                      return <Tag color="green">库存充足</Tag>;
                    } else {
                      return <Tag color="red">库存不足</Tag>;
                    }
                  },
                },
              ]}
              dataSource={planSpareParts}
              rowKey="id"
              pagination={false}
              size="small"
            />
            <Divider />
          </>
        )}

        <Form
          form={completeForm}
          layout="vertical"
          onFinish={handleCompleteSubmit}
        >
          <Form.Item
            name="result"
            label="保养结果描述"
            rules={[{ required: true, message: '请输入保养结果描述' }]}
          >
            <TextArea rows={4} placeholder="请描述保养结果..." />
          </Form.Item>

          {planSpareParts.some(item => (item.sparePart?.availableQuantity || 0) < (item.requiredQuantity || 0)) && (
            <Alert
              message="警告：部分备件库存不足，无法完成保养计划。"
              description="请先补充备件库存，或者减少需要的数量。"
              type="error"
              showIcon
              style={{ marginBottom: '16px' }}
            />
          )}

          <Form.Item>
            <Space>
              <Button
                type="primary"
                htmlType="submit"
                disabled={planSpareParts.some(item => (item.sparePart?.availableQuantity || 0) < (item.requiredQuantity || 0))}
              >
                确认完成
              </Button>
              <Button onClick={() => setCompleteModalVisible(false)}>
                取消
              </Button>
            </Space>
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};

export default Maintenance;