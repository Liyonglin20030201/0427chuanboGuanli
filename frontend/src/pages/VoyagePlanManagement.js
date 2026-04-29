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
  Typography,
} from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, PlayCircleOutlined, CheckCircleOutlined, StopOutlined, BookOutlined, InfoCircleOutlined } from '@ant-design/icons';
import { voyagePlanApi, shipApi, crewApi, voyageLogApi } from '../utils/api';
import dayjs from 'dayjs';

const { TabPane } = Tabs;
const { TextArea } = Input;
const { Option } = Select;
const { RangePicker } = DatePicker;
const { Text } = Typography;

const VoyagePlanManagement = () => {
  const [plans, setPlans] = useState([]);
  const [ships, setShips] = useState([]);
  const [crewMembers, setCrewMembers] = useState([]);
  const [loading, setLoading] = useState(false);
  const [modalVisible, setModalVisible] = useState(false);
  const [detailModalVisible, setDetailModalVisible] = useState(false);
  const [editPlan, setEditPlan] = useState(null);
  const [selectedPlan, setSelectedPlan] = useState(null);
  const [selectedShipId, setSelectedShipId] = useState(null);
  const [selectedStatus, setSelectedStatus] = useState(null);
  const [form] = Form.useForm();

  useEffect(() => {
    fetchData();
  }, []);

  const fetchData = async () => {
    setLoading(true);
    try {
      const [shipList, crewList] = await Promise.all([
        shipApi.getAllList(),
        crewApi.getAllList(),
      ]);
      setShips(shipList || []);
      setCrewMembers(crewList || []);
    } catch (error) {
      message.error('获取数据失败');
    } finally {
      setLoading(false);
    }
  };

  const fetchPlans = async () => {
    try {
      let data;
      if (selectedShipId && selectedStatus) {
        data = await voyagePlanApi.getByShipIdAndStatus(selectedShipId, selectedStatus);
      } else if (selectedShipId) {
        data = await voyagePlanApi.getByShipId(selectedShipId);
      } else if (selectedStatus) {
        data = await voyagePlanApi.getByStatus(selectedStatus);
      } else {
        const response = await voyagePlanApi.getAll({ page: 0, size: 1000 });
        data = response.plans || [];
      }
      setPlans(data || []);
    } catch (error) {
      message.error('获取航次计划失败');
    }
  };

  useEffect(() => {
    fetchPlans();
  }, [selectedShipId, selectedStatus]);

  const handleAdd = () => {
    if (!selectedShipId) {
      message.warning('请先选择船舶');
      return;
    }
    setEditPlan(null);
    form.resetFields();
    setModalVisible(true);
  };

  const handleEdit = (record) => {
    setEditPlan(record);
    form.setFieldsValue({
      ...record,
      shipId: record.ship?.id,
      captainId: record.captain?.id,
      plannedDepartureTime: record.plannedDepartureTime ? dayjs(record.plannedDepartureTime) : null,
      plannedArrivalTime: record.plannedArrivalTime ? dayjs(record.plannedArrivalTime) : null,
      actualDepartureTime: record.actualDepartureTime ? dayjs(record.actualDepartureTime) : null,
      actualArrivalTime: record.actualArrivalTime ? dayjs(record.actualArrivalTime) : null,
    });
    setModalVisible(true);
  };

  const handleDelete = async (id) => {
    try {
      await voyagePlanApi.delete(id);
      message.success('删除成功');
      fetchPlans();
    } catch (error) {
      message.error('删除失败');
    }
  };

  const handleSubmit = async (values) => {
    try {
      const submitData = {
        ...values,
        plannedDepartureTime: values.plannedDepartureTime ? values.plannedDepartureTime.toISOString() : null,
        plannedArrivalTime: values.plannedArrivalTime ? values.plannedArrivalTime.toISOString() : null,
        actualDepartureTime: values.actualDepartureTime ? values.actualDepartureTime.toISOString() : null,
        actualArrivalTime: values.actualArrivalTime ? values.actualArrivalTime.toISOString() : null,
      };

      if (editPlan) {
        await voyagePlanApi.update(editPlan.id, submitData);
        message.success('更新成功');
      } else {
        await voyagePlanApi.create(selectedShipId, submitData);
        message.success('添加成功');
      }
      setModalVisible(false);
      fetchPlans();
    } catch (error) {
      message.error('保存失败');
    }
  };

  const handleStart = async (record) => {
    try {
      await voyagePlanApi.start(record.id, { actualDepartureTime: new Date().toISOString() });
      message.success('航次已开始');
      fetchPlans();
    } catch (error) {
      message.error('操作失败');
    }
  };

  const handleComplete = (record) => {
    setSelectedPlan(record);
    setDetailModalVisible(true);
  };

  const handleCompleteSubmit = async () => {
    try {
      message.loading({ content: '正在执行航次分析，请稍候...', key: 'analysis' });
      
      const result = await voyagePlanApi.complete(selectedPlan.id);
      
      message.success({ content: '航次已完成，系统已自动生成延误分析报告', key: 'analysis' });
      setDetailModalVisible(false);
      fetchPlans();
      
      if (result && result.delayAnalysis) {
        setTimeout(() => {
          Modal.info({
            title: '航次分析报告',
            content: (
              <div>
                <Alert
                  message="系统已自动完成以下分析"
                  description={
                    <div>
                      <p>• 航线偏差分析（对比计划航线与实际航线）</p>
                      <p>• 航次轨迹记录（从动态监控模块获取）</p>
                      <p>• 航速分析（最低/最高/平均航速）</p>
                      <p>• 时间偏差分析（延误/提前）</p>
                      <p>• 航行日志统计</p>
                    </div>
                  }
                  type="success"
                  showIcon
                  style={{ marginBottom: 16 }}
                />
                <Card size="small" title="延误分析结果">
                  <pre style={{ whiteSpace: 'pre-wrap', fontSize: 12, margin: 0 }}>
                    {result.delayAnalysis}
                  </pre>
                </Card>
              </div>
            ),
            width: 600,
            okText: '确定',
          });
        }, 500);
      }
    } catch (error) {
      message.error({ content: '操作失败', key: 'analysis' });
    }
  };

  const handleCancel = async (record) => {
    try {
      await voyagePlanApi.cancel(record.id, { reason: '用户取消' });
      message.success('航次已取消');
      fetchPlans();
    } catch (error) {
      message.error('操作失败');
    }
  };

  const getStatusColor = (status) => {
    switch (status) {
      case 'DRAFT': return 'default';
      case 'SCHEDULED': return 'blue';
      case 'IN_PROGRESS': return 'orange';
      case 'COMPLETED': return 'green';
      case 'CANCELLED': return 'red';
      default: return 'default';
    }
  };

  const getStatusText = (status) => {
    switch (status) {
      case 'DRAFT': return '草稿';
      case 'SCHEDULED': return '已排期';
      case 'IN_PROGRESS': return '进行中';
      case 'COMPLETED': return '已完成';
      case 'CANCELLED': return '已取消';
      default: return status;
    }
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
    },
    {
      title: '出发港',
      dataIndex: 'departurePort',
      key: 'departurePort',
    },
    {
      title: '目的港',
      dataIndex: 'arrivalPort',
      key: 'arrivalPort',
    },
    {
      title: '计划出发时间',
      dataIndex: 'plannedDepartureTime',
      key: 'plannedDepartureTime',
      render: (time) => time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '-',
    },
    {
      title: '计划到达时间',
      dataIndex: 'plannedArrivalTime',
      key: 'plannedArrivalTime',
      render: (time) => time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '-',
    },
    {
      title: '实际出发时间',
      dataIndex: 'actualDepartureTime',
      key: 'actualDepartureTime',
      render: (time) => time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '-',
    },
    {
      title: '实际到达时间',
      dataIndex: 'actualArrivalTime',
      key: 'actualArrivalTime',
      render: (time) => time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '-',
    },
    {
      title: '延误时间(小时)',
      dataIndex: 'delayHours',
      key: 'delayHours',
      render: (hours) => hours !== null && hours !== undefined ? (
        <span style={{ color: hours > 0 ? '#ff4d4f' : '#52c41a' }}>
          {hours > 0 ? `+${hours}` : hours}
        </span>
      ) : '-',
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => <Tag color={getStatusColor(status)}>{getStatusText(status)}</Tag>,
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Space size="small" wrap>
          <Button
            type="link"
            icon={<EditOutlined />}
            onClick={() => handleEdit(record)}
          >
            编辑
          </Button>
          {(record.status === 'DRAFT' || record.status === 'SCHEDULED') && (
            <Button
              type="link"
              icon={<PlayCircleOutlined />}
              onClick={() => handleStart(record)}
              style={{ color: '#1890ff' }}
            >
              开始
            </Button>
          )}
          {record.status === 'IN_PROGRESS' && (
            <Button
              type="link"
              icon={<CheckCircleOutlined />}
              onClick={() => handleComplete(record)}
              style={{ color: '#52c41a' }}
            >
              完成
            </Button>
          )}
          {(record.status === 'DRAFT' || record.status === 'SCHEDULED') && (
            <Popconfirm
              title="确定要取消这个航次吗？"
              onConfirm={() => handleCancel(record)}
              okText="确定"
              cancelText="取消"
            >
              <Button
                type="link"
                icon={<StopOutlined />}
                style={{ color: '#ff4d4f' }}
              >
                取消
              </Button>
            </Popconfirm>
          )}
          {(record.status === 'DRAFT') && (
            <Popconfirm
              title="确定要删除这个航次计划吗？"
              onConfirm={() => handleDelete(record.id)}
              okText="确定"
              cancelText="取消"
            >
              <Button type="link" danger icon={<DeleteOutlined />}>
                删除
              </Button>
            </Popconfirm>
          )}
        </Space>
      ),
    },
  ];

  return (
    <div>
      <h2 style={{ marginBottom: '24px' }}>航次计划与运营管理</h2>

      <Card>
        <div style={{ marginBottom: '16px' }}>
          <Space size="middle" wrap>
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
            <Select
              placeholder="选择状态"
              style={{ width: 150 }}
              allowClear
              onChange={setSelectedStatus}
              value={selectedStatus}
            >
              <Option value="DRAFT">草稿</Option>
              <Option value="SCHEDULED">已排期</Option>
              <Option value="IN_PROGRESS">进行中</Option>
              <Option value="COMPLETED">已完成</Option>
              <Option value="CANCELLED">已取消</Option>
            </Select>
            <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd} disabled={!selectedShipId}>
              添加航次计划
            </Button>
          </Space>
        </div>

        <Table
          columns={columns}
          dataSource={plans}
          rowKey="id"
          loading={loading}
          pagination={{ pageSize: 10 }}
          scroll={{ x: 2000 }}
        />
      </Card>

      <Modal
        title={editPlan ? '编辑航次计划' : '添加航次计划'}
        open={modalVisible}
        onCancel={() => setModalVisible(false)}
        footer={null}
        width={800}
      >
        <Form
          form={form}
          layout="vertical"
          onFinish={handleSubmit}
        >
          <Tabs defaultActiveKey="1">
            <TabPane tab="基本信息" key="1">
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
                  <Option value="沿海">沿海</Option>
                  <Option value="近海">近海</Option>
                  <Option value="远洋">远洋</Option>
                  <Option value="内河">内河</Option>
                </Select>
              </Form.Item>
              <Form.Item
                name="captainId"
                label="船长"
              >
                <Select placeholder="请选择船长">
                  {crewMembers.map(crew => (
                    <Option key={crew.id} value={crew.id}>
                      {crew.name} - {crew.position || crew.rank}
                    </Option>
                  ))}
                </Select>
              </Form.Item>
            </TabPane>
            <TabPane tab="港口与时间" key="2">
              <Form.Item
                name="departurePort"
                label="出发港"
              >
                <Input placeholder="请输入出发港" />
              </Form.Item>
              <Form.Item
                name="arrivalPort"
                label="目的港"
              >
                <Input placeholder="请输入目的港" />
              </Form.Item>
              <Form.Item
                name="plannedDepartureTime"
                label="计划出发时间"
              >
                <DatePicker showTime style={{ width: '100%' }} />
              </Form.Item>
              <Form.Item
                name="plannedArrivalTime"
                label="计划到达时间"
              >
                <DatePicker showTime style={{ width: '100%' }} />
              </Form.Item>
              {editPlan && (
                <>
                  <Form.Item
                    name="actualDepartureTime"
                    label="实际出发时间"
                  >
                    <DatePicker showTime style={{ width: '100%' }} />
                  </Form.Item>
                  <Form.Item
                    name="actualArrivalTime"
                    label="实际到达时间"
                  >
                    <DatePicker showTime style={{ width: '100%' }} />
                  </Form.Item>
                </>
              )}
            </TabPane>
            <TabPane tab="装卸货与载货" key="3">
              <Form.Item
                name="cargoType"
                label="载货种类"
              >
                <Select placeholder="请选择载货种类">
                  <Option value="集装箱">集装箱</Option>
                  <Option value="散货">散货</Option>
                  <Option value="液体">液体</Option>
                  <Option value="冷藏">冷藏</Option>
                  <Option value="危险品">危险品</Option>
                  <Option value="客船">客船</Option>
                </Select>
              </Form.Item>
              <Form.Item
                name="cargoWeight"
                label="载货吨位(吨)"
              >
                <InputNumber style={{ width: '100%' }} placeholder="请输入载货吨位" min={0} />
              </Form.Item>
              <Form.Item
                name="cargoDescription"
                label="货物描述"
              >
                <TextArea rows={3} placeholder="请输入货物描述" />
              </Form.Item>
              <Form.Item
                name="plannedLoadingStartTime"
                label="计划装货开始时间"
              >
                <Input placeholder="例如: 2024-01-01 08:00" />
              </Form.Item>
              <Form.Item
                name="plannedLoadingEndTime"
                label="计划装货结束时间"
              >
                <Input placeholder="例如: 2024-01-01 18:00" />
              </Form.Item>
              <Form.Item
                name="plannedUnloadingStartTime"
                label="计划卸货开始时间"
              >
                <Input placeholder="例如: 2024-01-05 08:00" />
              </Form.Item>
              <Form.Item
                name="plannedUnloadingEndTime"
                label="计划卸货结束时间"
              >
                <Input placeholder="例如: 2024-01-05 18:00" />
              </Form.Item>
            </TabPane>
            <TabPane tab="航线与其他" key="4">
              <Form.Item
                name="plannedRoute"
                label="计划航线"
              >
                <TextArea rows={4} placeholder="请描述计划航线" />
              </Form.Item>
              {editPlan && (
                <Form.Item
                  name="actualRoute"
                  label="实际航线"
                >
                  <TextArea rows={4} placeholder="请描述实际航线" />
                </Form.Item>
              )}
              {editPlan && (
                <>
                  <Alert
                    message="延误分析说明"
                    description="延误原因和延误分析将在航次完成时由系统自动生成，无需手动填写。系统会自动对比计划航线与实际航线的差异，从动态监控模块拉取船舶位置和航速记录进行分析。"
                    type="info"
                    showIcon
                    icon={<InfoCircleOutlined />}
                    style={{ marginBottom: 16 }}
                  />
                  <Form.Item
                    label="延误原因（系统自动生成）"
                  >
                    <TextArea
                      rows={3}
                      placeholder="航次完成后由系统自动生成"
                      disabled
                      value={editPlan.delayReason || ''}
                    />
                  </Form.Item>
                  <Form.Item
                    label="延误分析（系统自动生成）"
                  >
                    <TextArea
                      rows={5}
                      placeholder="航次完成后由系统自动生成"
                      disabled
                      value={editPlan.delayAnalysis || ''}
                    />
                  </Form.Item>
                </>
              )}
              <Form.Item
                name="status"
                label="状态"
              >
                <Select placeholder="请选择状态">
                  <Option value="DRAFT">草稿</Option>
                  <Option value="SCHEDULED">已排期</Option>
                </Select>
              </Form.Item>
              <Form.Item
                name="description"
                label="备注"
              >
                <TextArea rows={3} placeholder="请输入备注" />
              </Form.Item>
            </TabPane>
          </Tabs>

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
        title="完成航次"
        open={detailModalVisible}
        onCancel={() => setDetailModalVisible(false)}
        footer={[
          <Button key="cancel" onClick={() => setDetailModalVisible(false)}>
            取消
          </Button>,
          <Button key="complete" type="primary" onClick={handleCompleteSubmit}>
            确认完成航次
          </Button>,
        ]}
        width={600}
      >
        <Alert
          message="系统将自动执行以下分析"
          description={
            <div>
              <p>1. 对比计划航线与实际航线的差异，计算航程偏差和路径偏离量</p>
              <p>2. 从动态监控模块拉取该航次期间的船舶位置和航速记录</p>
              <p>3. 提取最低航速、偏离计划航线的时间和次数</p>
              <p>4. 自动生成延误原因分析报告</p>
            </div>
          }
          type="info"
          showIcon
          style={{ marginBottom: 16 }}
        />
        
        {selectedPlan && (
          <Descriptions bordered column={1} size="small">
            <Descriptions.Item label="航次编号">{selectedPlan.voyageNumber}</Descriptions.Item>
            <Descriptions.Item label="出发港 -> 目的港">
              {selectedPlan.departurePort} -> {selectedPlan.arrivalPort}
            </Descriptions.Item>
            <Descriptions.Item label="计划到达时间">
              {selectedPlan.plannedArrivalTime ? dayjs(selectedPlan.plannedArrivalTime).format('YYYY-MM-DD HH:mm') : '-'}
            </Descriptions.Item>
            <Descriptions.Item label="当前状态">
              <Tag color={getStatusColor(selectedPlan.status)}>{getStatusText(selectedPlan.status)}</Tag>
            </Descriptions.Item>
          </Descriptions>
        )}
        
        <Divider />
        
        <Alert
          message="注意"
          description="延误原因和延误分析将由系统自动生成，无需手动输入。系统会从动态监控模块获取船舶轨迹数据进行分析。"
          type="warning"
          showIcon
        />
      </Modal>
    </div>
  );
};

export default VoyagePlanManagement;
