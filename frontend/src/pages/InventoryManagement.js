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
  Statistic,
  Row,
  Col,
  Descriptions,
  List,
  Typography,
  Divider,
} from 'antd';
import {
  PlusOutlined,
  EditOutlined,
  DeleteOutlined,
  InboxOutlined,
  ExportOutlined,
  CheckCircleOutlined,
  CloseCircleOutlined,
  WarningOutlined,
  FileTextOutlined,
  SearchOutlined,
} from '@ant-design/icons';
import { inventoryApi, shipApi } from '../utils/api';
import dayjs from 'dayjs';

const { TabPane } = Tabs;
const { TextArea } = Input;
const { Option } = Select;
const { Title } = Typography;

const InventoryManagement = () => {
  const [ships, setShips] = useState([]);
  const [categories, setCategories] = useState([]);
  const [loading, setLoading] = useState(false);
  const [activeTab, setActiveTab] = useState('inventory');

  const [spareParts, setSpareParts] = useState([]);
  const [lowStockItems, setLowStockItems] = useState([]);
  const [transactions, setTransactions] = useState([]);
  const [purchaseSuggestions, setPurchaseSuggestions] = useState([]);
  const [pendingSuggestions, setPendingSuggestions] = useState([]);

  const [selectedPart, setSelectedPart] = useState(null);
  const [partTransactions, setPartTransactions] = useState([]);
  const [partCheckRecords, setPartCheckRecords] = useState([]);
  const [partUsageHistory, setPartUsageHistory] = useState([]);

  const [partModalVisible, setPartModalVisible] = useState(false);
  const [stockInModalVisible, setStockInModalVisible] = useState(false);
  const [stockOutModalVisible, setStockOutModalVisible] = useState(false);
  const [categoryModalVisible, setCategoryModalVisible] = useState(false);
  const [checkRecordModalVisible, setCheckRecordModalVisible] = useState(false);
  const [detailModalVisible, setDetailModalVisible] = useState(false);

  const [editPart, setEditPart] = useState(null);
  const [editCategory, setEditCategory] = useState(null);

  const [partForm] = Form.useForm();
  const [stockInForm] = Form.useForm();
  const [stockOutForm] = Form.useForm();
  const [categoryForm] = Form.useForm();
  const [checkRecordForm] = Form.useForm();

  useEffect(() => {
    fetchInitialData();
  }, []);

  const fetchInitialData = async () => {
    setLoading(true);
    try {
      const [shipList, categoryList, lowStock] = await Promise.all([
        shipApi.getAllList(),
        inventoryApi.getCategories(),
        inventoryApi.getLowStockItems(),
      ]);
      setShips(shipList || []);
      setCategories(categoryList || []);
      setLowStockItems(lowStock || []);
    } catch (error) {
      console.error('获取初始数据失败:', error);
    } finally {
      setLoading(false);
    }
  };

  const fetchSpareParts = async () => {
    try {
      const response = await inventoryApi.getSpareParts({ page: 0, size: 100 });
      setSpareParts(response.data || []);
    } catch (error) {
      message.error('获取备件列表失败');
    }
  };

  const fetchTransactions = async () => {
    try {
      const response = await inventoryApi.getTransactions({ page: 0, size: 100 });
      setTransactions(response.data || []);
    } catch (error) {
      message.error('获取交易记录失败');
    }
  };

  const fetchPurchaseSuggestions = async () => {
    try {
      const [allSuggestions, pendingList] = await Promise.all([
        inventoryApi.getPurchaseSuggestions({ page: 0, size: 100 }),
        inventoryApi.getPendingSuggestions(),
      ]);
      setPurchaseSuggestions(allSuggestions.data || []);
      setPendingSuggestions(pendingList || []);
    } catch (error) {
      message.error('获取采购建议失败');
    }
  };

  useEffect(() => {
    if (activeTab === 'inventory') {
      fetchSpareParts();
    } else if (activeTab === 'transactions') {
      fetchTransactions();
    } else if (activeTab === 'suggestions') {
      fetchPurchaseSuggestions();
    }
  }, [activeTab]);

  const handleAddPart = () => {
    setEditPart(null);
    partForm.resetFields();
    setPartModalVisible(true);
  };

  const handleEditPart = (record) => {
    setEditPart(record);
    partForm.setFieldsValue({
      ...record,
      categoryId: record.category?.id,
      shipId: record.ship?.id,
    });
    setPartModalVisible(true);
  };

  const handleDeletePart = async (id) => {
    try {
      await inventoryApi.deleteSparePart(id);
      message.success('删除成功');
      fetchSpareParts();
      fetchInitialData();
    } catch (error) {
      message.error('删除失败');
    }
  };

  const handlePartSubmit = async (values) => {
    try {
      const params = {};
      if (values.categoryId) params.categoryId = values.categoryId;
      if (values.shipId) params.shipId = values.shipId;

      if (editPart) {
        await inventoryApi.updateSparePart(editPart.id, values, params);
        message.success('更新成功');
      } else {
        await inventoryApi.createSparePart(values, params);
        message.success('添加成功');
      }

      setPartModalVisible(false);
      fetchSpareParts();
      fetchInitialData();
    } catch (error) {
      message.error('保存失败');
    }
  };

  const handleStockIn = (record) => {
    setSelectedPart(record);
    stockInForm.resetFields();
    setStockInModalVisible(true);
  };

  const handleStockOut = (record) => {
    setSelectedPart(record);
    stockOutForm.resetFields();
    setStockOutModalVisible(true);
  };

  const handleStockInSubmit = async (values) => {
    try {
      const params = { partId: selectedPart.id };
      if (values.shipId) params.shipId = values.shipId;

      await inventoryApi.processStockIn(values, params);
      message.success('入库成功');
      setStockInModalVisible(false);
      fetchSpareParts();
      fetchInitialData();
    } catch (error) {
      message.error('入库失败');
    }
  };

  const handleStockOutSubmit = async (values) => {
    try {
      const params = { partId: selectedPart.id };
      if (values.shipId) params.shipId = values.shipId;
      if (values.maintenancePlanId) params.maintenancePlanId = values.maintenancePlanId;

      await inventoryApi.processStockOut(values, params);
      message.success('出库成功');
      setStockOutModalVisible(false);
      fetchSpareParts();
      fetchInitialData();
    } catch (error) {
      message.error('出库失败');
    }
  };

  const handleAddCategory = () => {
    setEditCategory(null);
    categoryForm.resetFields();
    setCategoryModalVisible(true);
  };

  const handleEditCategory = (record) => {
    setEditCategory(record);
    categoryForm.setFieldsValue({
      ...record,
      parentId: record.parent?.id,
    });
    setCategoryModalVisible(true);
  };

  const handleCategorySubmit = async (values) => {
    try {
      const params = {};
      if (values.parentId) params.parentId = values.parentId;

      if (editCategory) {
        await inventoryApi.updateCategory(editCategory.id, values, params);
        message.success('更新成功');
      } else {
        await inventoryApi.createCategory(values, params);
        message.success('添加成功');
      }

      setCategoryModalVisible(false);
      fetchInitialData();
    } catch (error) {
      message.error('保存失败');
    }
  };

  const handleCheckRecord = (record) => {
    setSelectedPart(record);
    checkRecordForm.resetFields();
    checkRecordForm.setFieldsValue({
      systemQuantity: record.currentQuantity,
      actualQuantity: record.currentQuantity,
    });
    setCheckRecordModalVisible(true);
  };

  const handleCheckRecordSubmit = async (values) => {
    try {
      const params = { partId: selectedPart.id };
      await inventoryApi.createCheckRecord(values, params);
      message.success('盘点记录创建成功');
      setCheckRecordModalVisible(false);
    } catch (error) {
      message.error('创建失败');
    }
  };

  const handleApproveSuggestion = async (id) => {
    try {
      const user = JSON.parse(localStorage.getItem('user') || '{}');
      await inventoryApi.approveSuggestion(id, user.realName || '管理员');
      message.success('审批通过');
      fetchPurchaseSuggestions();
    } catch (error) {
      message.error('操作失败');
    }
  };

  const handleRejectSuggestion = async (id, reason) => {
    try {
      await inventoryApi.rejectSuggestion(id, reason || '不符合要求');
      message.success('已拒绝');
      fetchPurchaseSuggestions();
    } catch (error) {
      message.error('操作失败');
    }
  };

  const handleViewDetails = async (record) => {
    setSelectedPart(record);
    try {
      const [trans, checks, usages] = await Promise.all([
        inventoryApi.getTransactionsByPartId(record.id),
        inventoryApi.getCheckRecordsByPartId(record.id),
        inventoryApi.getUsageHistoryByPartId(record.id),
      ]);
      setPartTransactions(trans || []);
      setPartCheckRecords(checks || []);
      setPartUsageHistory(usages || []);
    } catch (error) {
      console.error('获取详情失败:', error);
    }
    setDetailModalVisible(true);
  };

  const getAlertLevelColor = (alertLevel) => {
    switch (alertLevel) {
      case 'CRITICAL': return 'red';
      case 'WARNING': return 'orange';
      default: return 'green';
    }
  };

  const getAlertLevelText = (alertLevel) => {
    switch (alertLevel) {
      case 'CRITICAL': return '断货';
      case 'WARNING': return '库存低';
      default: return '正常';
    }
  };

  const getTransactionTypeText = (type) => {
    switch (type) {
      case 'IN': return '入库';
      case 'OUT': return '出库';
      case 'ADJUSTMENT': return '调整';
      default: return type;
    }
  };

  const getTransactionTypeColor = (type) => {
    switch (type) {
      case 'IN': return 'green';
      case 'OUT': return 'red';
      case 'ADJUSTMENT': return 'blue';
      default: return 'default';
    }
  };

  const getUrgencyText = (urgency) => {
    switch (urgency) {
      case 'URGENT': return '紧急';
      case 'NORMAL': return '普通';
      default: return '普通';
    }
  };

  const getUrgencyColor = (urgency) => {
    switch (urgency) {
      case 'URGENT': return 'red';
      case 'NORMAL': return 'blue';
      default: return 'default';
    }
  };

  const sparePartColumns = [
    {
      title: '备件编码',
      dataIndex: 'partCode',
      key: 'partCode',
    },
    {
      title: '备件名称',
      dataIndex: 'partName',
      key: 'partName',
    },
    {
      title: '规格型号',
      dataIndex: 'specification',
      key: 'specification',
      ellipsis: true,
    },
    {
      title: '单位',
      dataIndex: 'unit',
      key: 'unit',
      width: 80,
    },
    {
      title: '当前库存',
      dataIndex: 'currentQuantity',
      key: 'currentQuantity',
      render: (text) => <strong>{text}</strong>,
    },
    {
      title: '可用库存',
      dataIndex: 'availableQuantity',
      key: 'availableQuantity',
    },
    {
      title: '最低库存',
      dataIndex: 'minimumStock',
      key: 'minimumStock',
    },
    {
      title: '库存状态',
      dataIndex: 'alertLevel',
      key: 'alertLevel',
      render: (alertLevel) => (
        <Tag color={getAlertLevelColor(alertLevel)}>
          {getAlertLevelText(alertLevel)}
        </Tag>
      ),
    },
    {
      title: '单价(元)',
      dataIndex: 'unitPrice',
      key: 'unitPrice',
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Space size="small" wrap>
          <Button type="link" onClick={() => handleViewDetails(record)}>
            详情
          </Button>
          <Button type="link" onClick={() => handleStockIn(record)} style={{ color: '#52c41a' }}>
            入库
          </Button>
          <Button type="link" onClick={() => handleStockOut(record)} style={{ color: '#ff4d4f' }}>
            出库
          </Button>
          <Button type="link" icon={<EditOutlined />} onClick={() => handleEditPart(record)}>
            编辑
          </Button>
          <Button type="link" onClick={() => handleCheckRecord(record)}>
            盘点
          </Button>
          <Popconfirm
            title="确定要删除这个备件吗？"
            onConfirm={() => handleDeletePart(record.id)}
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

  const transactionColumns = [
    {
      title: '交易单号',
      dataIndex: 'transactionNumber',
      key: 'transactionNumber',
    },
    {
      title: '类型',
      dataIndex: 'transactionType',
      key: 'transactionType',
      render: (type) => (
        <Tag color={getTransactionTypeColor(type)}>
          {getTransactionTypeText(type)}
        </Tag>
      ),
    },
    {
      title: '数量',
      dataIndex: 'quantity',
      key: 'quantity',
    },
    {
      title: '单价',
      dataIndex: 'unitPrice',
      key: 'unitPrice',
    },
    {
      title: '上期余额',
      dataIndex: 'previousBalance',
      key: 'previousBalance',
    },
    {
      title: '当前余额',
      dataIndex: 'currentBalance',
      key: 'currentBalance',
    },
    {
      title: '操作人',
      dataIndex: 'operator',
      key: 'operator',
    },
    {
      title: '交易时间',
      dataIndex: 'transactionTime',
      key: 'transactionTime',
      render: (date) => date ? dayjs(date).format('YYYY-MM-DD HH:mm') : '-',
    },
  ];

  const suggestionColumns = [
    {
      title: '建议单号',
      dataIndex: 'suggestionNumber',
      key: 'suggestionNumber',
    },
    {
      title: '备件',
      key: 'part',
      render: (_, record) => record.sparePart?.partName || '-',
    },
    {
      title: '建议数量',
      dataIndex: 'suggestedQuantity',
      key: 'suggestedQuantity',
    },
    {
      title: '建议原因',
      dataIndex: 'suggestedReason',
      key: 'suggestedReason',
      ellipsis: true,
    },
    {
      title: '紧急程度',
      dataIndex: 'urgency',
      key: 'urgency',
      render: (urgency) => (
        <Tag color={getUrgencyColor(urgency)}>
          {getUrgencyText(urgency)}
        </Tag>
      ),
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => {
        let color = 'blue';
        let text = '待处理';
        if (status === 'APPROVED') {
          color = 'green';
          text = '已批准';
        } else if (status === 'REJECTED') {
          color = 'red';
          text = '已拒绝';
        }
        return <Tag color={color}>{text}</Tag>;
      },
    },
    {
      title: '建议时间',
      dataIndex: 'suggestTime',
      key: 'suggestTime',
      render: (date) => date ? dayjs(date).format('YYYY-MM-DD HH:mm') : '-',
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        record.status === 'PENDING' && (
          <Space size="small">
            <Button
              type="link"
              icon={<CheckCircleOutlined />}
              onClick={() => handleApproveSuggestion(record.id)}
              style={{ color: '#52c41a' }}
            >
              批准
            </Button>
            <Popconfirm
              title="确定要拒绝这个采购建议吗？"
              onConfirm={() => handleRejectSuggestion(record.id)}
              okText="确定"
              cancelText="取消"
            >
              <Button type="link" danger icon={<CloseCircleOutlined />}>
                拒绝
              </Button>
            </Popconfirm>
          </Space>
        )
      ),
    },
  ];

  return (
    <div>
      <h2 style={{ marginBottom: '24px' }}>备件与物料库存管理</h2>

      {pendingSuggestions && pendingSuggestions.length > 0 && (
        <Card style={{ marginBottom: '16px' }}>
          <div style={{ display: 'flex', alignItems: 'center', color: '#fa8c16' }}>
            <WarningOutlined style={{ fontSize: '20px', marginRight: '8px' }} />
            <span>
              当前有 <strong>{pendingSuggestions.length}</strong> 条待处理的采购建议
            </span>
            <Button
              type="link"
              onClick={() => setActiveTab('suggestions')}
              style={{ marginLeft: '16px' }}
            >
              查看详情
            </Button>
          </div>
        </Card>
      )}

      {lowStockItems && lowStockItems.length > 0 && (
        <Card style={{ marginBottom: '16px' }}>
          <div style={{ display: 'flex', alignItems: 'center', color: '#ff4d4f' }}>
            <WarningOutlined style={{ fontSize: '20px', marginRight: '8px' }} />
            <span>
              当前有 <strong>{lowStockItems.length}</strong> 个备件库存过低
            </span>
          </div>
          <List
            size="small"
            dataSource={lowStockItems.slice(0, 5)}
            renderItem={(item) => (
              <List.Item>
                <Space>
                  <Tag color={getAlertLevelColor(item.alertLevel)}>{item.partName}</Tag>
                  <span>当前库存: {item.availableQuantity} / 最低: {item.minimumStock}</span>
                </Space>
              </List.Item>
            )}
          />
        </Card>
      )}

      <Card>
        <Tabs activeKey={activeTab} onChange={setActiveTab}>
          <TabPane tab="备件库存" key="inventory">
            <div style={{ marginBottom: '16px', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
              <Space>
                <Button type="primary" icon={<PlusOutlined />} onClick={handleAddPart}>
                  添加备件
                </Button>
                <Button onClick={handleAddCategory}>
                  备件分类管理
                </Button>
              </Space>
            </div>
            <Table
              columns={sparePartColumns}
              dataSource={spareParts}
              rowKey="id"
              loading={loading}
              scroll={{ x: 1600 }}
            />
          </TabPane>

          <TabPane tab="交易记录" key="transactions">
            <Table
              columns={transactionColumns}
              dataSource={transactions}
              rowKey="id"
              loading={loading}
              scroll={{ x: 1000 }}
            />
          </TabPane>

          <TabPane tab="采购建议" key="suggestions">
            <Table
              columns={suggestionColumns}
              dataSource={purchaseSuggestions}
              rowKey="id"
              loading={loading}
              scroll={{ x: 1200 }}
            />
          </TabPane>
        </Tabs>
      </Card>

      <Modal
        title={editPart ? '编辑备件' : '添加备件'}
        open={partModalVisible}
        onCancel={() => setPartModalVisible(false)}
        footer={null}
        width={600}
      >
        <Form
          form={partForm}
          layout="vertical"
          onFinish={handlePartSubmit}
        >
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item
                name="partCode"
                label="备件编码"
                rules={[{ required: true, message: '请输入备件编码' }]}
              >
                <Input placeholder="请输入备件编码" />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item
                name="partName"
                label="备件名称"
                rules={[{ required: true, message: '请输入备件名称' }]}
              >
                <Input placeholder="请输入备件名称" />
              </Form.Item>
            </Col>
          </Row>
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item
                name="categoryId"
                label="备件分类"
              >
                <Select placeholder="请选择备件分类" allowClear>
                  {categories.map(cat => (
                    <Option key={cat.id} value={cat.id}>
                      {cat.categoryName}
                    </Option>
                  ))}
                </Select>
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item
                name="shipId"
                label="所属船舶"
              >
                <Select placeholder="请选择所属船舶" allowClear>
                  {ships.map(ship => (
                    <Option key={ship.id} value={ship.id}>
                      {ship.shipName}
                    </Option>
                  ))}
                </Select>
              </Form.Item>
            </Col>
          </Row>
          <Row gutter={16}>
            <Col span={8}>
              <Form.Item
                name="specification"
                label="规格型号"
              >
                <Input placeholder="请输入规格型号" />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item
                name="model"
                label="型号"
              >
                <Input placeholder="请输入型号" />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item
                name="unit"
                label="单位"
              >
                <Input placeholder="如: 件、个、套" />
              </Form.Item>
            </Col>
          </Row>
          <Row gutter={16}>
            <Col span={8}>
              <Form.Item
                name="currentQuantity"
                label="当前库存"
              >
                <InputNumber style={{ width: '100%' }} min={0} precision={2} />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item
                name="minimumStock"
                label="最低库存"
              >
                <InputNumber style={{ width: '100%' }} min={0} precision={2} />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item
                name="maximumStock"
                label="最高库存"
              >
                <InputNumber style={{ width: '100%' }} min={0} precision={2} />
              </Form.Item>
            </Col>
          </Row>
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item
                name="unitPrice"
                label="单价(元)"
              >
                <InputNumber style={{ width: '100%' }} min={0} precision={2} />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item
                name="location"
                label="存放位置"
              >
                <Input placeholder="请输入存放位置" />
              </Form.Item>
            </Col>
          </Row>
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item
                name="supplier"
                label="供应商"
              >
                <Input placeholder="请输入供应商" />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item
                name="manufacturer"
                label="制造商"
              >
                <Input placeholder="请输入制造商" />
              </Form.Item>
            </Col>
          </Row>
          <Form.Item
            name="status"
            label="状态"
          >
            <Select placeholder="请选择状态">
              <Option value="ACTIVE">正常</Option>
              <Option value="INACTIVE">停用</Option>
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
              <Button onClick={() => setPartModalVisible(false)}>
                取消
              </Button>
            </Space>
          </Form.Item>
        </Form>
      </Modal>

      <Modal
        title={`入库 - ${selectedPart?.partName}`}
        open={stockInModalVisible}
        onCancel={() => setStockInModalVisible(false)}
        footer={null}
        width={500}
      >
        <Form
          form={stockInForm}
          layout="vertical"
          onFinish={handleStockInSubmit}
        >
          <Form.Item
            name="quantity"
            label="入库数量"
            rules={[{ required: true, message: '请输入入库数量' }]}
          >
            <InputNumber style={{ width: '100%' }} min={0.01} precision={2} />
          </Form.Item>
          <Form.Item
            name="unitPrice"
            label="单价(元)"
          >
            <InputNumber style={{ width: '100%' }} min={0} precision={2} />
          </Form.Item>
          <Form.Item
            name="shipId"
            label="所属船舶"
          >
            <Select placeholder="请选择所属船舶" allowClear>
              {ships.map(ship => (
                <Option key={ship.id} value={ship.id}>
                  {ship.shipName}
                </Option>
              ))}
            </Select>
          </Form.Item>
          <Form.Item
            name="operator"
            label="操作人"
          >
            <Input placeholder="请输入操作人" />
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
                确认入库
              </Button>
              <Button onClick={() => setStockInModalVisible(false)}>
                取消
              </Button>
            </Space>
          </Form.Item>
        </Form>
      </Modal>

      <Modal
        title={`出库 - ${selectedPart?.partName}`}
        open={stockOutModalVisible}
        onCancel={() => setStockOutModalVisible(false)}
        footer={null}
        width={500}
      >
        <Form
          form={stockOutForm}
          layout="vertical"
          onFinish={handleStockOutSubmit}
        >
          <Form.Item
            name="quantity"
            label="出库数量"
            rules={[{ required: true, message: '请输入出库数量' }]}
          >
            <InputNumber
              style={{ width: '100%' }}
              min={0.01}
              max={selectedPart?.availableQuantity || 0}
              precision={2}
              addonAfter={`可用: ${selectedPart?.availableQuantity || 0}`}
            />
          </Form.Item>
          <Form.Item
            name="shipId"
            label="使用船舶"
          >
            <Select placeholder="请选择使用船舶" allowClear>
              {ships.map(ship => (
                <Option key={ship.id} value={ship.id}>
                  {ship.shipName}
                </Option>
              ))}
            </Select>
          </Form.Item>
          <Form.Item
            name="operator"
            label="操作人"
          >
            <Input placeholder="请输入操作人" />
          </Form.Item>
          <Form.Item
            name="description"
            label="出库原因"
          >
            <TextArea rows={3} placeholder="请输入出库原因" />
          </Form.Item>
          <Form.Item>
            <Space>
              <Button type="primary" htmlType="submit">
                确认出库
              </Button>
              <Button onClick={() => setStockOutModalVisible(false)}>
                取消
              </Button>
            </Space>
          </Form.Item>
        </Form>
      </Modal>

      <Modal
        title={editCategory ? '编辑分类' : '添加分类'}
        open={categoryModalVisible}
        onCancel={() => setCategoryModalVisible(false)}
        footer={null}
        width={500}
      >
        <Form
          form={categoryForm}
          layout="vertical"
          onFinish={handleCategorySubmit}
        >
          <Form.Item
            name="categoryCode"
            label="分类编码"
            rules={[{ required: true, message: '请输入分类编码' }]}
          >
            <Input placeholder="请输入分类编码" />
          </Form.Item>
          <Form.Item
            name="categoryName"
            label="分类名称"
            rules={[{ required: true, message: '请输入分类名称' }]}
          >
            <Input placeholder="请输入分类名称" />
          </Form.Item>
          <Form.Item
            name="parentId"
            label="父分类"
          >
            <Select placeholder="请选择父分类(可选)" allowClear>
              {categories.map(cat => (
                <Option key={cat.id} value={cat.id}>
                  {cat.categoryName}
                </Option>
              ))}
            </Select>
          </Form.Item>
          <Form.Item
            name="sortOrder"
            label="排序"
          >
            <InputNumber style={{ width: '100%' }} min={0} />
          </Form.Item>
          <Form.Item
            name="description"
            label="描述"
          >
            <TextArea rows={3} placeholder="请输入分类描述" />
          </Form.Item>
          <Form.Item>
            <Space>
              <Button type="primary" htmlType="submit">
                保存
              </Button>
              <Button onClick={() => setCategoryModalVisible(false)}>
                取消
              </Button>
            </Space>
          </Form.Item>
        </Form>
      </Modal>

      <Modal
        title={`盘点 - ${selectedPart?.partName}`}
        open={checkRecordModalVisible}
        onCancel={() => setCheckRecordModalVisible(false)}
        footer={null}
        width={500}
      >
        <Form
          form={checkRecordForm}
          layout="vertical"
          onFinish={handleCheckRecordSubmit}
        >
          <Form.Item
            name="systemQuantity"
            label="系统库存数量"
          >
            <InputNumber style={{ width: '100%' }} disabled />
          </Form.Item>
          <Form.Item
            name="actualQuantity"
            label="实际库存数量"
            rules={[{ required: true, message: '请输入实际库存数量' }]}
          >
            <InputNumber style={{ width: '100%' }} min={0} precision={2} />
          </Form.Item>
          <Form.Item
            name="checkType"
            label="盘点类型"
          >
            <Select placeholder="请选择盘点类型">
              <Option value="日常盘点">日常盘点</Option>
              <Option value="月度盘点">月度盘点</Option>
              <Option value="年度盘点">年度盘点</Option>
            </Select>
          </Form.Item>
          <Form.Item
            name="checkPerson"
            label="盘点人"
          >
            <Input placeholder="请输入盘点人" />
          </Form.Item>
          <Form.Item
            name="differenceReason"
            label="差异原因(如有)"
          >
            <TextArea rows={3} placeholder="如果实际与系统数量有差异，请说明原因" />
          </Form.Item>
          <Form.Item>
            <Space>
              <Button type="primary" htmlType="submit">
                确认
              </Button>
              <Button onClick={() => setCheckRecordModalVisible(false)}>
                取消
              </Button>
            </Space>
          </Form.Item>
        </Form>
      </Modal>

      <Modal
        title={`备件详情 - ${selectedPart?.partName}`}
        open={detailModalVisible}
        onCancel={() => setDetailModalVisible(false)}
        footer={null}
        width={800}
      >
        {selectedPart && (
          <div>
            <Descriptions bordered size="small" column={2}>
              <Descriptions.Item label="备件编码">{selectedPart.partCode}</Descriptions.Item>
              <Descriptions.Item label="备件名称">{selectedPart.partName}</Descriptions.Item>
              <Descriptions.Item label="规格型号">{selectedPart.specification || '-'}</Descriptions.Item>
              <Descriptions.Item label="单位">{selectedPart.unit || '-'}</Descriptions.Item>
              <Descriptions.Item label="当前库存">{selectedPart.currentQuantity}</Descriptions.Item>
              <Descriptions.Item label="可用库存">{selectedPart.availableQuantity}</Descriptions.Item>
              <Descriptions.Item label="最低库存">{selectedPart.minimumStock || '-'}</Descriptions.Item>
              <Descriptions.Item label="库存状态">
                <Tag color={getAlertLevelColor(selectedPart.alertLevel)}>
                  {getAlertLevelText(selectedPart.alertLevel)}
                </Tag>
              </Descriptions.Item>
            </Descriptions>

            <Divider />

            <Title level={5}>交易记录</Title>
            <Table
              columns={transactionColumns}
              dataSource={partTransactions}
              rowKey="id"
              size="small"
              pagination={false}
              scroll={{ x: 800 }}
            />

            <Divider />

            <Title level={5}>盘点记录</Title>
            <Table
              columns={[
                { title: '盘点类型', dataIndex: 'checkType', key: 'checkType' },
                { title: '系统数量', dataIndex: 'systemQuantity', key: 'systemQuantity' },
                { title: '实际数量', dataIndex: 'actualQuantity', key: 'actualQuantity' },
                { title: '差异', dataIndex: 'difference', key: 'difference',
                  render: (val) => val && val !== 0 ? (
                    <Tag color={val > 0 ? 'green' : 'red'}>{val}</Tag>
                  ) : '-'
                },
                { title: '状态', dataIndex: 'status', key: 'status' },
                { title: '盘点时间', dataIndex: 'checkTime', key: 'checkTime',
                  render: (date) => date ? dayjs(date).format('YYYY-MM-DD HH:mm') : '-'
                },
              ]}
              dataSource={partCheckRecords}
              rowKey="id"
              size="small"
              pagination={false}
            />

            <Divider />

            <Title level={5}>使用履历</Title>
            <Table
              columns={[
                { title: '使用单号', dataIndex: 'usageNumber', key: 'usageNumber' },
                { title: '数量', dataIndex: 'quantity', key: 'quantity' },
                { title: '使用时间', dataIndex: 'usageTime', key: 'usageTime',
                  render: (date) => date ? dayjs(date).format('YYYY-MM-DD HH:mm') : '-'
                },
                { title: '操作人', dataIndex: 'operator', key: 'operator' },
                { title: '状态', dataIndex: 'status', key: 'status' },
              ]}
              dataSource={partUsageHistory}
              rowKey="id"
              size="small"
              pagination={false}
            />
          </div>
        )}
      </Modal>
    </div>
  );
};

export default InventoryManagement;