import React, { useState, useEffect } from 'react';
import {
  Table,
  Button,
  Modal,
  Form,
  Input,
  Select,
  DatePicker,
  message,
  Space,
  Popconfirm,
  Card,
  Tag,
  Tabs,
  Descriptions,
} from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, UserOutlined } from '@ant-design/icons';
import { crewApi, assignmentApi, shipApi } from '../utils/api';
import dayjs from 'dayjs';

const { TabPane } = Tabs;
const { TextArea } = Input;
const { Option } = Select;

const CrewAssignment = () => {
  const [crew, setCrew] = useState([]);
  const [ships, setShips] = useState([]);
  const [assignments, setAssignments] = useState([]);
  const [activeAssignments, setActiveAssignments] = useState([]);
  const [loading, setLoading] = useState(false);
  const [modalVisible, setModalVisible] = useState(false);
  const [editAssignment, setEditAssignment] = useState(null);
  const [selectedShip, setSelectedShip] = useState(null);
  const [form] = Form.useForm();

  useEffect(() => {
    fetchData();
  }, []);

  const fetchData = async () => {
    setLoading(true);
    try {
      const [crewList, shipList] = await Promise.all([
        crewApi.getAllList(),
        shipApi.getAllList(),
      ]);
      setCrew(crewList || []);
      setShips(shipList || []);
    } catch (error) {
      message.error('获取数据失败');
    } finally {
      setLoading(false);
    }
  };

  const fetchAssignments = async (shipId) => {
    try {
      const [all, active] = await Promise.all([
        assignmentApi.getByShipId(shipId),
        assignmentApi.getActiveByShipId(shipId),
      ]);
      setAssignments(all || []);
      setActiveAssignments(active || []);
    } catch (error) {
      message.error('获取指派记录失败');
    }
  };

  const handleAdd = () => {
    setEditAssignment(null);
    form.resetFields();
    setModalVisible(true);
  };

  const handleEdit = (record) => {
    setEditAssignment(record);
    form.setFieldsValue({
      ...record,
      onboardDate: record.onboardDate ? dayjs(record.onboardDate) : null,
      offboardDate: record.offboardDate ? dayjs(record.offboardDate) : null,
      shipId: selectedShip,
      crewMemberId: record.crewMember?.id,
    });
    setModalVisible(true);
  };

  const handleDelete = async (id) => {
    try {
      await assignmentApi.delete(id);
      message.success('删除成功');
      if (selectedShip) {
        fetchAssignments(selectedShip);
      }
    } catch (error) {
      message.error('删除失败');
    }
  };

  const handleSubmit = async (values) => {
    try {
      const submitData = {
        ...values,
        onboardDate: values.onboardDate ? values.onboardDate.toISOString().split('T')[0] : null,
        offboardDate: values.offboardDate ? values.offboardDate.toISOString().split('T')[0] : null,
      };
      
      if (editAssignment) {
        await assignmentApi.update(editAssignment.id, submitData);
        message.success('更新成功');
      } else {
        const params = {
          shipId: values.shipId,
          crewMemberId: values.crewMemberId,
        };
        await assignmentApi.create(params, submitData);
        message.success('添加成功');
      }
      setModalVisible(false);
      if (selectedShip) {
        fetchAssignments(selectedShip);
      }
    } catch (error) {
      message.error('保存失败');
    }
  };

  const handleShipChange = (shipId) => {
    setSelectedShip(shipId);
    fetchAssignments(shipId);
  };

  const getCrewName = (crewMember) => {
    return crewMember?.name || '-';
  };

  const getCrewPosition = (crewMember) => {
    return crewMember?.position || '-';
  };

  const columns = [
    {
      title: '船员姓名',
      key: 'crewName',
      render: (_, record) => getCrewName(record.crewMember),
    },
    {
      title: '职务',
      key: 'position',
      render: (_, record) => record.position || getCrewPosition(record.crewMember),
    },
    {
      title: '职级',
      dataIndex: 'rank',
      key: 'rank',
    },
    {
      title: '上船日期',
      dataIndex: 'onboardDate',
      key: 'onboardDate',
      render: (date) => date ? dayjs(date).format('YYYY-MM-DD') : '-',
    },
    {
      title: '下船日期',
      dataIndex: 'offboardDate',
      key: 'offboardDate',
      render: (date) => date ? dayjs(date).format('YYYY-MM-DD') : '-',
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => (
        <Tag color={status === 'ACTIVE' ? 'green' : 'default'}>
          {status === 'ACTIVE' ? '在船' : status === 'COMPLETED' ? '已下船' : status}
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
          <Popconfirm
            title="确定要删除这个指派记录吗？"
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
      <h2 style={{ marginBottom: '24px' }}>船员指派</h2>
      
      <Tabs defaultActiveKey="1">
        <TabPane tab="当前在船船员" key="1">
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
                指派船员
              </Button>
            </div>
            <Table
              columns={columns}
              dataSource={activeAssignments}
              rowKey="id"
              loading={loading}
              pagination={false}
            />
          </Card>
        </TabPane>
        <TabPane tab="所有指派记录" key="2">
          <Card>
            <Table
              columns={columns}
              dataSource={assignments}
              rowKey="id"
              loading={loading}
              pagination={false}
            />
          </Card>
        </TabPane>
        <TabPane tab="船员库" key="3">
          <Card>
            <Table
              rowKey="id"
              dataSource={crew}
              loading={loading}
              pagination={false}
              columns={[
                {
                  title: '员工编号',
                  dataIndex: 'employeeNumber',
                  key: 'employeeNumber',
                },
                {
                  title: '姓名',
                  dataIndex: 'name',
                  key: 'name',
                },
                {
                  title: '性别',
                  dataIndex: 'gender',
                  key: 'gender',
                },
                {
                  title: '职务',
                  dataIndex: 'position',
                  key: 'position',
                },
                {
                  title: '职级',
                  dataIndex: 'rank',
                  key: 'rank',
                },
                {
                  title: '联系电话',
                  dataIndex: 'phone',
                  key: 'phone',
                },
                {
                  title: '状态',
                  dataIndex: 'status',
                  key: 'status',
                  render: (status) => (
                    <Tag color={status === 'AVAILABLE' ? 'green' : 'orange'}>
                      {status === 'AVAILABLE' ? '可用' : status === 'ASSIGNED' ? '已指派' : status}
                    </Tag>
                  ),
                },
              ]}
            />
          </Card>
        </TabPane>
      </Tabs>

      <Modal
        title={editAssignment ? '编辑船员指派' : '指派船员'}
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
          {!editAssignment && (
            <>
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
              <Form.Item
                name="crewMemberId"
                label="船员"
                rules={[{ required: true, message: '请选择船员' }]}
              >
                <Select placeholder="请选择船员">
                  {crew.map(c => (
                    <Option key={c.id} value={c.id}>
                      {c.name} - {c.position || '无职务'}
                    </Option>
                  ))}
                </Select>
              </Form.Item>
            </>
          )}
          <Form.Item
            name="position"
            label="职务"
          >
            <Input placeholder="请输入职务" />
          </Form.Item>
          <Form.Item
            name="rank"
            label="职级"
          >
            <Select placeholder="请选择职级">
              <Option value="高级">高级</Option>
              <Option value="中级">中级</Option>
              <Option value="初级">初级</Option>
              <Option value="实习生">实习生</Option>
            </Select>
          </Form.Item>
          <Form.Item
            name="onboardDate"
            label="上船日期"
            rules={[{ required: true, message: '请选择上船日期' }]}
          >
            <DatePicker style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item
            name="offboardDate"
            label="预计下船日期"
          >
            <DatePicker style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item
            name="status"
            label="状态"
          >
            <Select placeholder="请选择状态">
              <Option value="ACTIVE">在船</Option>
              <Option value="COMPLETED">已下船</Option>
              <Option value="PENDING">待上船</Option>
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

export default CrewAssignment;