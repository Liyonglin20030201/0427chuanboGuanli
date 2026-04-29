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
} from 'antd';
import {
  PlusOutlined,
  EditOutlined,
  DeleteOutlined,
  ThunderboltOutlined,
  DashboardOutlined,
  FileTextOutlined,
  FireOutlined,
  WarningOutlined,
} from '@ant-design/icons';
import { fuelApi, shipApi } from '../utils/api';
import dayjs from 'dayjs';

const { TabPane } = Tabs;
const { TextArea } = Input;
const { Option } = Select;
const { RangePicker } = DatePicker;

const FuelManagement = () => {
  const [ships, setShips] = useState([]);
  const [selectedShipId, setSelectedShipId] = useState(null);
  const [loading, setLoading] = useState(false);
  const [activeTab, setActiveTab] = useState('consumption');

  const [refuels, setRefuels] = useState([]);
  const [consumptions, setConsumptions] = useState([]);
  const [runningHours, setRunningHours] = useState([]);
  const [abnormalConsumptions, setAbnormalConsumptions] = useState([]);
  const [efficiencySettings, setEfficiencySettings] = useState(null);
  const [efficiencyReport, setEfficiencyReport] = useState(null);

  const [refuelModalVisible, setRefuelModalVisible] = useState(false);
  const [consumptionModalVisible, setConsumptionModalVisible] = useState(false);
  const [runningHoursModalVisible, setRunningHoursModalVisible] = useState(false);
  const [settingsModalVisible, setSettingsModalVisible] = useState(false);

  const [editRefuel, setEditRefuel] = useState(null);
  const [editConsumption, setEditConsumption] = useState(null);
  const [editRunningHours, setEditRunningHours] = useState(null);

  const [refuelForm] = Form.useForm();
  const [consumptionForm] = Form.useForm();
  const [runningHoursForm] = Form.useForm();
  const [settingsForm] = Form.useForm();

  useEffect(() => {
    fetchShips();
    fetchAbnormalConsumptions();
  }, []);

  const fetchShips = async () => {
    try {
      const shipList = await shipApi.getAllList();
      setShips(shipList || []);
    } catch (error) {
      console.error('获取船舶列表失败:', error);
    }
  };

  const fetchAbnormalConsumptions = async () => {
    try {
      const data = await fuelApi.getAbnormalConsumptions();
      setAbnormalConsumptions(data || []);
    } catch (error) {
      console.error('获取异常油耗数据失败:', error);
    }
  };

  const fetchRefuels = async (shipId) => {
    try {
      const data = await fuelApi.getRefuelsByShipId(shipId);
      setRefuels(data || []);
    } catch (error) {
      message.error('获取燃油加注记录失败');
    }
  };

  const fetchConsumptions = async (shipId) => {
    try {
      const data = await fuelApi.getConsumptionsByShipId(shipId);
      setConsumptions(data || []);
    } catch (error) {
      message.error('获取油耗记录失败');
    }
  };

  const fetchRunningHours = async (shipId) => {
    try {
      const data = await fuelApi.getRunningHoursByShipId(shipId);
      setRunningHours(data || []);
    } catch (error) {
      message.error('获取运行小时记录失败');
    }
  };

  const fetchEfficiencySettings = async (shipId) => {
    try {
      const data = await fuelApi.getSettingsByShipId(shipId);
      setEfficiencySettings(data);
      if (data) {
        settingsForm.setFieldsValue({
          standardConsumptionPerNM: data.standardConsumptionPerNM,
          warningThresholdPercent: data.warningThresholdPercent,
          alertThresholdPercent: data.alertThresholdPercent,
          carbonEmissionFactor: data.carbonEmissionFactor,
          autoAlertEnabled: data.autoAlertEnabled,
        });
      }
    } catch (error) {
      console.error('获取能效设置失败:', error);
    }
  };

  const fetchEfficiencyReport = async (shipId) => {
    try {
      const data = await fuelApi.getEfficiencyReport(shipId);
      setEfficiencyReport(data && data.length > 0 ? data[0] : null);
    } catch (error) {
      console.error('获取能效报告失败:', error);
    }
  };

  const handleShipChange = (shipId) => {
    setSelectedShipId(shipId);
    if (shipId) {
      fetchRefuels(shipId);
      fetchConsumptions(shipId);
      fetchRunningHours(shipId);
      fetchEfficiencySettings(shipId);
      fetchEfficiencyReport(shipId);
    }
  };

  const handleAddRefuel = () => {
    setEditRefuel(null);
    refuelForm.resetFields();
    setRefuelModalVisible(true);
  };

  const handleEditRefuel = (record) => {
    setEditRefuel(record);
    refuelForm.setFieldsValue({
      ...record,
      refuelTime: record.refuelTime ? dayjs(record.refuelTime) : null,
    });
    setRefuelModalVisible(true);
  };

  const handleDeleteRefuel = async (id) => {
    try {
      await fuelApi.deleteRefuel(id);
      message.success('删除成功');
      if (selectedShipId) {
        fetchRefuels(selectedShipId);
      }
    } catch (error) {
      message.error('删除失败');
    }
  };

  const handleRefuelSubmit = async (values) => {
    try {
      const submitData = {
        ...values,
        refuelTime: values.refuelTime ? values.refuelTime.toISOString() : null,
      };

      if (editRefuel) {
        await fuelApi.updateRefuel(editRefuel.id, submitData);
        message.success('更新成功');
      } else {
        await fuelApi.createRefuel(selectedShipId, submitData);
        message.success('添加成功');
      }

      setRefuelModalVisible(false);
      if (selectedShipId) {
        fetchRefuels(selectedShipId);
      }
    } catch (error) {
      message.error('保存失败');
    }
  };

  const handleAddConsumption = () => {
    setEditConsumption(null);
    consumptionForm.resetFields();
    setConsumptionModalVisible(true);
  };

  const handleDeleteConsumption = async (id) => {
    try {
      await fuelApi.deleteConsumption(id);
      message.success('删除成功');
      if (selectedShipId) {
        fetchConsumptions(selectedShipId);
      }
      fetchAbnormalConsumptions();
    } catch (error) {
      message.error('删除失败');
    }
  };

  const handleConsumptionSubmit = async (values) => {
    try {
      const submitData = {
        ...values,
        startTime: values.startTime ? values.startTime.toISOString() : null,
        endTime: values.endTime ? values.endTime.toISOString() : null,
      };

      await fuelApi.createConsumption(selectedShipId, submitData);
      message.success('添加成功');
      setConsumptionModalVisible(false);
      if (selectedShipId) {
        fetchConsumptions(selectedShipId);
      }
      fetchAbnormalConsumptions();
    } catch (error) {
      message.error('保存失败');
    }
  };

  const handleAddRunningHours = () => {
    setEditRunningHours(null);
    runningHoursForm.resetFields();
    setRunningHoursModalVisible(true);
  };

  const handleDeleteRunningHours = async (id) => {
    try {
      await fuelApi.deleteRunningHours(id);
      message.success('删除成功');
      if (selectedShipId) {
        fetchRunningHours(selectedShipId);
      }
    } catch (error) {
      message.error('删除失败');
    }
  };

  const handleRunningHoursSubmit = async (values) => {
    try {
      const submitData = {
        ...values,
        recordTime: values.recordTime ? values.recordTime.toISOString() : null,
      };

      await fuelApi.createRunningHours(selectedShipId, submitData);
      message.success('添加成功');
      setRunningHoursModalVisible(false);
      if (selectedShipId) {
        fetchRunningHours(selectedShipId);
      }
    } catch (error) {
      message.error('保存失败');
    }
  };

  const handleOpenSettings = () => {
    setSettingsModalVisible(true);
  };

  const handleSettingsSubmit = async (values) => {
    try {
      await fuelApi.createSettings(selectedShipId, values);
      message.success('保存成功');
      setSettingsModalVisible(false);
      if (selectedShipId) {
        fetchEfficiencySettings(selectedShipId);
      }
    } catch (error) {
      message.error('保存失败');
    }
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
      case 'CRITICAL': return '偏高';
      case 'WARNING': return '预警';
      default: return '正常';
    }
  };

  const refuelColumns = [
    {
      title: '加注单号',
      dataIndex: 'refuelNumber',
      key: 'refuelNumber',
    },
    {
      title: '燃油类型',
      dataIndex: 'fuelType',
      key: 'fuelType',
    },
    {
      title: '数量(吨)',
      dataIndex: 'quantity',
      key: 'quantity',
    },
    {
      title: '单价(元)',
      dataIndex: 'unitPrice',
      key: 'unitPrice',
    },
    {
      title: '总金额(元)',
      dataIndex: 'totalAmount',
      key: 'totalAmount',
    },
    {
      title: '供应商',
      dataIndex: 'supplier',
      key: 'supplier',
    },
    {
      title: '加注时间',
      dataIndex: 'refuelTime',
      key: 'refuelTime',
      render: (date) => date ? dayjs(date).format('YYYY-MM-DD HH:mm') : '-',
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Space size="small">
          <Button type="link" icon={<EditOutlined />} onClick={() => handleEditRefuel(record)}>
            编辑
          </Button>
          <Popconfirm
            title="确定要删除这条加油记录吗？"
            onConfirm={() => handleDeleteRefuel(record.id)}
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

  const consumptionColumns = [
    {
      title: '记录编号',
      dataIndex: 'consumptionNumber',
      key: 'consumptionNumber',
    },
    {
      title: '燃油类型',
      dataIndex: 'fuelType',
      key: 'fuelType',
    },
    {
      title: '主机油耗(吨)',
      dataIndex: 'mainEngineConsumption',
      key: 'mainEngineConsumption',
    },
    {
      title: '辅机油耗(吨)',
      dataIndex: 'auxEngineConsumption',
      key: 'auxEngineConsumption',
    },
    {
      title: '总油耗(吨)',
      dataIndex: 'totalConsumption',
      key: 'totalConsumption',
      render: (text) => <strong>{text}</strong>,
    },
    {
      title: '航程(海里)',
      dataIndex: 'voyageDistance',
      key: 'voyageDistance',
    },
    {
      title: '单位海里油耗(吨)',
      dataIndex: 'consumptionPerNauticalMile',
      key: 'consumptionPerNauticalMile',
    },
    {
      title: '碳排放(吨CO2)',
      dataIndex: 'carbonEmission',
      key: 'carbonEmission',
    },
    {
      title: '状态',
      dataIndex: 'alertLevel',
      key: 'alertLevel',
      render: (alertLevel) => (
        <Tag color={getAlertLevelColor(alertLevel)}>
          {getAlertLevelText(alertLevel)}
        </Tag>
      ),
    },
    {
      title: '记录时间',
      dataIndex: 'startTime',
      key: 'startTime',
      render: (date) => date ? dayjs(date).format('YYYY-MM-DD') : '-',
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Popconfirm
          title="确定要删除这条油耗记录吗？"
          onConfirm={() => handleDeleteConsumption(record.id)}
          okText="确定"
          cancelText="取消"
        >
          <Button type="link" danger icon={<DeleteOutlined />}>
            删除
          </Button>
        </Popconfirm>
      ),
    },
  ];

  const runningHoursColumns = [
    {
      title: '记录编号',
      dataIndex: 'recordNumber',
      key: 'recordNumber',
    },
    {
      title: '发动机类型',
      dataIndex: 'engineType',
      key: 'engineType',
    },
    {
      title: '发动机名称',
      dataIndex: 'engineName',
      key: 'engineName',
    },
    {
      title: '上期读数(小时)',
      dataIndex: 'previousHours',
      key: 'previousHours',
    },
    {
      title: '当前读数(小时)',
      dataIndex: 'currentHours',
      key: 'currentHours',
    },
    {
      title: '增量(小时)',
      dataIndex: 'incrementHours',
      key: 'incrementHours',
      render: (text) => <strong style={{ color: '#1890ff' }}>+{text}</strong>,
    },
    {
      title: '记录时间',
      dataIndex: 'recordTime',
      key: 'recordTime',
      render: (date) => date ? dayjs(date).format('YYYY-MM-DD HH:mm') : '-',
    },
    {
      title: '操作人',
      dataIndex: 'operator',
      key: 'operator',
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Popconfirm
          title="确定要删除这条运行小时记录吗？"
          onConfirm={() => handleDeleteRunningHours(record.id)}
          okText="确定"
          cancelText="取消"
        >
          <Button type="link" danger icon={<DeleteOutlined />}>
            删除
          </Button>
        </Popconfirm>
      ),
    },
  ];

  return (
    <div>
      <h2 style={{ marginBottom: '24px' }}>油耗与能效管理</h2>

      {abnormalConsumptions && abnormalConsumptions.length > 0 && (
        <Card style={{ marginBottom: '16px' }}>
          <div style={{ display: 'flex', alignItems: 'center', color: '#ff4d4f' }}>
            <WarningOutlined style={{ fontSize: '20px', marginRight: '8px' }} />
            <span>
              当前有 <strong>{abnormalConsumptions.length}</strong> 条异常油耗记录需要关注
            </span>
          </div>
        </Card>
      )}

      <Card style={{ marginBottom: '16px' }}>
        <div style={{ display: 'flex', alignItems: 'center', flexWrap: 'wrap', gap: '16px' }}>
          <div style={{ flex: 1, minWidth: 200 }}>
            <Select
              placeholder="请选择船舶"
              style={{ width: '100%' }}
              onChange={handleShipChange}
              value={selectedShipId}
              allowClear
            >
              {ships.map(ship => (
                <Option key={ship.id} value={ship.id}>
                  {ship.shipName} ({ship.shipNumber})
                </Option>
              ))}
            </Select>
          </div>

          {selectedShipId && efficiencyReport && (
            <>
              <div>
                <Statistic
                  title="总油耗(吨)"
                  value={efficiencyReport.totalFuelConsumption || 0}
                  precision={2}
                  prefix={<FireOutlined style={{ color: '#fa8c16' }} />}
                />
              </div>
              <div>
                <Statistic
                  title="单位海里油耗(吨)"
                  value={efficiencyReport.averageConsumptionPerNM || 0}
                  precision={4}
                  prefix={<DashboardOutlined style={{ color: '#1890ff' }} />}
                />
              </div>
              <div>
                <Statistic
                  title="碳排放估算(吨CO2)"
                  value={efficiencyReport.totalCarbonEmission || 0}
                  precision={2}
                  prefix={<ThunderboltOutlined style={{ color: '#52c41a' }} />}
                />
              </div>
            </>
          )}
        </div>
      </Card>

      {selectedShipId ? (
        <Card>
          <Tabs activeKey={activeTab} onChange={setActiveTab}>
            <TabPane tab="油耗记录" key="consumption">
              <div style={{ marginBottom: '16px' }}>
                <Button type="primary" icon={<PlusOutlined />} onClick={handleAddConsumption}>
                  添加油耗记录
                </Button>
              </div>
              <Table
                columns={consumptionColumns}
                dataSource={consumptions}
                rowKey="id"
                loading={loading}
                scroll={{ x: 1400 }}
              />
            </TabPane>

            <TabPane tab="燃油加注" key="refuel">
              <div style={{ marginBottom: '16px' }}>
                <Button type="primary" icon={<PlusOutlined />} onClick={handleAddRefuel}>
                  添加加油记录
                </Button>
              </div>
              <Table
                columns={refuelColumns}
                dataSource={refuels}
                rowKey="id"
                loading={loading}
                scroll={{ x: 1000 }}
              />
            </TabPane>

            <TabPane tab="运行小时" key="runningHours">
              <div style={{ marginBottom: '16px' }}>
                <Button type="primary" icon={<PlusOutlined />} onClick={handleAddRunningHours}>
                  添加运行小时记录
                </Button>
              </div>
              <Table
                columns={runningHoursColumns}
                dataSource={runningHours}
                rowKey="id"
                loading={loading}
                scroll={{ x: 1000 }}
              />
            </TabPane>

            <TabPane tab="能效设置" key="settings">
              {efficiencySettings ? (
                <Descriptions bordered>
                  <Descriptions.Item label="标准单位海里油耗(吨)">
                    {efficiencySettings.standardConsumptionPerNM}
                  </Descriptions.Item>
                  <Descriptions.Item label="预警阈值(%)">
                    {efficiencySettings.warningThresholdPercent}
                  </Descriptions.Item>
                  <Descriptions.Item label="报警阈值(%)">
                    {efficiencySettings.alertThresholdPercent}
                  </Descriptions.Item>
                  <Descriptions.Item label="碳排放因子">
                    {efficiencySettings.carbonEmissionFactor}
                  </Descriptions.Item>
                  <Descriptions.Item label="自动告警">
                    {efficiencySettings.autoAlertEnabled ? '已启用' : '已禁用'}
                  </Descriptions.Item>
                </Descriptions>
              ) : (
                <p>暂无能效设置，请添加设置</p>
              )}
              <div style={{ marginTop: '16px' }}>
                <Button type="primary" onClick={handleOpenSettings}>
                  配置能效设置
                </Button>
              </div>
            </TabPane>
          </Tabs>
        </Card>
      ) : (
        <Card>
          <div style={{ textAlign: 'center', padding: '40px', color: '#999' }}>
            <FileTextOutlined style={{ fontSize: '48px', marginBottom: '16px' }} />
            <p>请先选择船舶查看相关数据</p>
          </div>
        </Card>
      )}

      <Modal
        title={editRefuel ? '编辑加油记录' : '添加加油记录'}
        open={refuelModalVisible}
        onCancel={() => setRefuelModalVisible(false)}
        footer={null}
        width={600}
      >
        <Form
          form={refuelForm}
          layout="vertical"
          onFinish={handleRefuelSubmit}
        >
          <Form.Item
            name="fuelType"
            label="燃油类型"
            rules={[{ required: true, message: '请选择燃油类型' }]}
          >
            <Select placeholder="请选择燃油类型">
              <Option value="柴油">柴油</Option>
              <Option value="重油">重油</Option>
              <Option value="润滑油">润滑油</Option>
              <Option value="其他">其他</Option>
            </Select>
          </Form.Item>
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item
                name="quantity"
                label="数量(吨)"
                rules={[{ required: true, message: '请输入数量' }]}
              >
                <InputNumber style={{ width: '100%' }} min={0} precision={2} />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item
                name="unitPrice"
                label="单价(元/吨)"
              >
                <InputNumber style={{ width: '100%' }} min={0} precision={2} />
              </Form.Item>
            </Col>
          </Row>
          <Form.Item
            name="supplier"
            label="供应商"
          >
            <Input placeholder="请输入供应商名称" />
          </Form.Item>
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item
                name="refuelTime"
                label="加注时间"
                rules={[{ required: true, message: '请选择加注时间' }]}
              >
                <DatePicker showTime style={{ width: '100%' }} />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item
                name="location"
                label="加注地点"
              >
                <Input placeholder="请输入加注地点" />
              </Form.Item>
            </Col>
          </Row>
          <Form.Item
            name="invoiceNumber"
            label="发票号"
          >
            <Input placeholder="请输入发票号" />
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
                保存
              </Button>
              <Button onClick={() => setRefuelModalVisible(false)}>
                取消
              </Button>
            </Space>
          </Form.Item>
        </Form>
      </Modal>

      <Modal
        title="添加油耗记录"
        open={consumptionModalVisible}
        onCancel={() => setConsumptionModalVisible(false)}
        footer={null}
        width={600}
      >
        <Form
          form={consumptionForm}
          layout="vertical"
          onFinish={handleConsumptionSubmit}
        >
          <Form.Item
            name="fuelType"
            label="燃油类型"
            rules={[{ required: true, message: '请选择燃油类型' }]}
          >
            <Select placeholder="请选择燃油类型">
              <Option value="柴油">柴油</Option>
              <Option value="重油">重油</Option>
              <Option value="其他">其他</Option>
            </Select>
          </Form.Item>
          <Row gutter={16}>
            <Col span={8}>
              <Form.Item
                name="mainEngineConsumption"
                label="主机油耗(吨)"
              >
                <InputNumber style={{ width: '100%' }} min={0} precision={2} />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item
                name="auxEngineConsumption"
                label="辅机油耗(吨)"
              >
                <InputNumber style={{ width: '100%' }} min={0} precision={2} />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item
                name="boilerConsumption"
                label="锅炉油耗(吨)"
              >
                <InputNumber style={{ width: '100%' }} min={0} precision={2} />
              </Form.Item>
            </Col>
          </Row>
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item
                name="voyageDistance"
                label="航程(海里)"
              >
                <InputNumber style={{ width: '100%' }} min={0} precision={2} />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item
                name="averageSpeed"
                label="平均航速(节)"
              >
                <InputNumber style={{ width: '100%' }} min={0} precision={2} />
              </Form.Item>
            </Col>
          </Row>
          <Form.Item
            name="averageDraft"
            label="平均吃水(米)"
          >
            <InputNumber style={{ width: '100%' }} min={0} precision={2} />
          </Form.Item>
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item
                name="startTime"
                label="开始时间"
              >
                <DatePicker showTime style={{ width: '100%' }} />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item
                name="endTime"
                label="结束时间"
              >
                <DatePicker showTime style={{ width: '100%' }} />
              </Form.Item>
            </Col>
          </Row>
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item
                name="weatherCondition"
                label="天气情况"
              >
                <Input placeholder="请输入天气情况" />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item
                name="seaCondition"
                label="海况"
              >
                <Input placeholder="请输入海况" />
              </Form.Item>
            </Col>
          </Row>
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
              <Button onClick={() => setConsumptionModalVisible(false)}>
                取消
              </Button>
            </Space>
          </Form.Item>
        </Form>
      </Modal>

      <Modal
        title="添加运行小时记录"
        open={runningHoursModalVisible}
        onCancel={() => setRunningHoursModalVisible(false)}
        footer={null}
        width={500}
      >
        <Form
          form={runningHoursForm}
          layout="vertical"
          onFinish={handleRunningHoursSubmit}
        >
          <Form.Item
            name="engineType"
            label="发动机类型"
            rules={[{ required: true, message: '请选择发动机类型' }]}
          >
            <Select placeholder="请选择发动机类型">
              <Option value="主发动机">主发动机</Option>
              <Option value="辅发动机">辅发动机</Option>
              <Option value="发电机">发电机</Option>
              <Option value="其他">其他</Option>
            </Select>
          </Form.Item>
          <Form.Item
            name="engineName"
            label="发动机名称"
            rules={[{ required: true, message: '请输入发动机名称' }]}
          >
            <Input placeholder="请输入发动机名称" />
          </Form.Item>
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item
                name="previousHours"
                label="上期读数(小时)"
                rules={[{ required: true, message: '请输入上期读数' }]}
              >
                <InputNumber style={{ width: '100%' }} min={0} precision={2} />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item
                name="currentHours"
                label="当前读数(小时)"
                rules={[{ required: true, message: '请输入当前读数' }]}
              >
                <InputNumber style={{ width: '100%' }} min={0} precision={2} />
              </Form.Item>
            </Col>
          </Row>
          <Form.Item
            name="recordTime"
            label="记录时间"
            rules={[{ required: true, message: '请选择记录时间' }]}
          >
            <DatePicker showTime style={{ width: '100%' }} />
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
                保存
              </Button>
              <Button onClick={() => setRunningHoursModalVisible(false)}>
                取消
              </Button>
            </Space>
          </Form.Item>
        </Form>
      </Modal>

      <Modal
        title="能效设置"
        open={settingsModalVisible}
        onCancel={() => setSettingsModalVisible(false)}
        footer={null}
        width={500}
      >
        <Form
          form={settingsForm}
          layout="vertical"
          onFinish={handleSettingsSubmit}
        >
          <Form.Item
            name="standardConsumptionPerNM"
            label="标准单位海里油耗(吨)"
            rules={[{ required: true, message: '请输入标准单位海里油耗' }]}
          >
            <InputNumber style={{ width: '100%' }} min={0} precision={4} />
          </Form.Item>
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item
                name="warningThresholdPercent"
                label="预警阈值(%)"
                rules={[{ required: true, message: '请输入预警阈值' }]}
              >
                <InputNumber style={{ width: '100%' }} min={0} precision={2} />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item
                name="alertThresholdPercent"
                label="报警阈值(%)"
                rules={[{ required: true, message: '请输入报警阈值' }]}
              >
                <InputNumber style={{ width: '100%' }} min={0} precision={2} />
              </Form.Item>
            </Col>
          </Row>
          <Form.Item
            name="carbonEmissionFactor"
            label="碳排放因子"
            rules={[{ required: true, message: '请输入碳排放因子' }]}
          >
            <InputNumber style={{ width: '100%' }} min={0} precision={4} />
          </Form.Item>
          <Form.Item
            name="autoAlertEnabled"
            label="自动告警"
            valuePropName="checked"
          >
            <Select>
              <Option value={true}>启用</Option>
              <Option value={false}>禁用</Option>
            </Select>
          </Form.Item>
          <Form.Item>
            <Space>
              <Button type="primary" htmlType="submit">
                保存
              </Button>
              <Button onClick={() => setSettingsModalVisible(false)}>
                取消
              </Button>
            </Space>
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};

export default FuelManagement;