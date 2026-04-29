import React, { useState, useEffect, useRef } from 'react';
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
  Progress,
  Badge,
  Statistic,
  Row,
  Col,
  Upload,
  List,
  Image,
  Popover,
  Tooltip,
} from 'antd';
import {
  PlusOutlined,
  EditOutlined,
  DeleteOutlined,
  EyeOutlined,
  WarningOutlined,
  CheckCircleOutlined,
  ClockCircleOutlined,
  ExclamationCircleOutlined,
  InfoCircleOutlined,
  UploadOutlined,
  DownloadOutlined,
  FileOutlined,
  PictureOutlined,
  FilePdfOutlined,
  FileWordOutlined,
  FileExcelOutlined,
  FileTextOutlined,
} from '@ant-design/icons';
import { safetyInspectionApi, shipApi, crewApi, fileApi } from '../utils/api';
import dayjs from 'dayjs';

const { TabPane } = Tabs;
const { TextArea } = Input;
const { Option } = Select;

const SafetyInspectionManagement = () => {
  const [inspections, setInspections] = useState([]);
  const [defects, setDefects] = useState([]);
  const [ships, setShips] = useState([]);
  const [crewMembers, setCrewMembers] = useState([]);
  const [loading, setLoading] = useState(false);
  const [activeTab, setActiveTab] = useState('inspections');

  const [inspectionModalVisible, setInspectionModalVisible] = useState(false);
  const [defectModalVisible, setDefectModalVisible] = useState(false);
  const [detailModalVisible, setDetailModalVisible] = useState(false);
  const [progressModalVisible, setProgressModalVisible] = useState(false);
  const [attachmentModalVisible, setAttachmentModalVisible] = useState(false);

  const [editInspection, setEditInspection] = useState(null);
  const [editDefect, setEditDefect] = useState(null);
  const [selectedInspection, setSelectedInspection] = useState(null);
  const [selectedDefect, setSelectedDefect] = useState(null);
  const [selectedShipId, setSelectedShipId] = useState(null);
  const [currentDefectAttachments, setCurrentDefectAttachments] = useState([]);
  const [uploading, setUploading] = useState(false);

  const [inspectionForm] = Form.useForm();
  const [defectForm] = Form.useForm();
  const [progressForm] = Form.useForm();

  const [statistics, setStatistics] = useState({
    criticalDefects: 0,
    majorDefects: 0,
    minorDefects: 0,
  });

  useEffect(() => {
    fetchData();
    fetchStatistics();
  }, []);

  useEffect(() => {
    if (activeTab === 'inspections') {
      fetchInspections();
    } else if (activeTab === 'defects') {
      fetchDefects();
    }
  }, [activeTab, selectedShipId]);

  const fetchData = async () => {
    try {
      const [shipList, crewList] = await Promise.all([
        shipApi.getAllList(),
        crewApi.getAllList(),
      ]);
      setShips(shipList || []);
      setCrewMembers(crewList || []);
    } catch (error) {
      message.error('获取数据失败');
    }
  };

  const fetchStatistics = async () => {
    try {
      const data = await safetyInspectionApi.getStatistics();
      setStatistics(data || {
        criticalDefects: 0,
        majorDefects: 0,
        minorDefects: 0,
      });
    } catch (error) {
      console.error('获取统计数据失败');
    }
  };

  const fetchInspections = async () => {
    setLoading(true);
    try {
      let data;
      if (selectedShipId) {
        data = await safetyInspectionApi.getByShipId(selectedShipId);
      } else {
        data = await safetyInspectionApi.getAll();
      }
      setInspections(data || []);
    } catch (error) {
      message.error('获取安全检查记录失败');
    } finally {
      setLoading(false);
    }
  };

  const fetchDefects = async () => {
    setLoading(true);
    try {
      let data = [];
      if (selectedShipId) {
        data = await safetyInspectionApi.getOpenDefectsByShip(selectedShipId);
      } else {
        const overdueData = await safetyInspectionApi.getOverdueDefects();
        const upcomingData = await safetyInspectionApi.getUpcomingDeadlines(30);
        data = [...(overdueData || []), ...(upcomingData || [])];
        const seen = new Set();
        data = data.filter(item => {
          if (seen.has(item.id)) return false;
          seen.add(item.id);
          return true;
        });
      }
      setDefects(data || []);
    } catch (error) {
      message.error('获取缺陷记录失败');
    } finally {
      setLoading(false);
    }
  };

  const fetchDefectAttachments = async (defectId) => {
    try {
      const data = await fileApi.getDefectAttachments(defectId);
      setCurrentDefectAttachments(data || []);
    } catch (error) {
      message.error('获取附件列表失败');
    }
  };

  const handleAddInspection = () => {
    if (!selectedShipId) {
      message.warning('请先选择船舶');
      return;
    }
    setEditInspection(null);
    inspectionForm.resetFields();
    setInspectionModalVisible(true);
  };

  const handleEditInspection = (record) => {
    setEditInspection(record);
    inspectionForm.setFieldsValue({
      ...record,
      inspectionDate: record.inspectionDate ? dayjs(record.inspectionDate) : null,
      nextInspectionDate: record.nextInspectionDate ? dayjs(record.nextInspectionDate) : null,
      issueDate: record.issueDate ? dayjs(record.issueDate) : null,
      expiryDate: record.expiryDate ? dayjs(record.expiryDate) : null,
      assignedToId: record.assignedTo?.id,
    });
    setInspectionModalVisible(true);
  };

  const handleViewInspection = async (record) => {
    setSelectedInspection(record);
    try {
      const defectList = await safetyInspectionApi.getDefects(record.id);
      setDefects(defectList || []);
    } catch (error) {
      console.error('获取缺陷列表失败');
    }
    setDetailModalVisible(true);
  };

  const handleDeleteInspection = async (id) => {
    try {
      await safetyInspectionApi.delete(id);
      message.success('删除成功');
      fetchInspections();
    } catch (error) {
      message.error('删除失败');
    }
  };

  const handleSubmitInspection = async (values) => {
    try {
      const submitData = {
        ...values,
        inspectionDate: values.inspectionDate ? values.inspectionDate.format('YYYY-MM-DD') : null,
        nextInspectionDate: values.nextInspectionDate ? values.nextInspectionDate.format('YYYY-MM-DD') : null,
        issueDate: values.issueDate ? values.issueDate.format('YYYY-MM-DD') : null,
        expiryDate: values.expiryDate ? values.expiryDate.format('YYYY-MM-DD') : null,
      };

      if (editInspection) {
        await safetyInspectionApi.update(editInspection.id, submitData);
        message.success('更新成功');
      } else {
        await safetyInspectionApi.create(selectedShipId, submitData);
        message.success('添加成功');
      }
      setInspectionModalVisible(false);
      fetchInspections();
      fetchStatistics();
    } catch (error) {
      message.error('保存失败');
    }
  };

  const handleAddDefect = (inspectionId) => {
    setEditDefect(null);
    setSelectedInspection({ id: inspectionId });
    defectForm.resetFields();
    setDefectModalVisible(true);
  };

  const handleEditDefect = (record) => {
    setEditDefect(record);
    defectForm.setFieldsValue({
      ...record,
      rectificationDeadline: record.rectificationDeadline ? dayjs(record.rectificationDeadline) : null,
      discoveryDate: record.discoveryDate ? dayjs(record.discoveryDate) : null,
      rectificationDate: record.rectificationDate ? dayjs(record.rectificationDate) : null,
      verifyDate: record.verifyDate ? dayjs(record.verifyDate) : null,
      assignedToId: record.assignedTo?.id,
    });
    setDefectModalVisible(true);
  };

  const handleDeleteDefect = async (defectId) => {
    try {
      await safetyInspectionApi.deleteDefect(defectId);
      message.success('删除成功');
      fetchDefects();
      fetchStatistics();
    } catch (error) {
      message.error('删除失败');
    }
  };

  const handleSubmitDefect = async (values) => {
    try {
      const submitData = {
        ...values,
        rectificationDeadline: values.rectificationDeadline ? values.rectificationDeadline.format('YYYY-MM-DD') : null,
        discoveryDate: values.discoveryDate ? values.discoveryDate.format('YYYY-MM-DD') : null,
        rectificationDate: values.rectificationDate ? values.rectificationDate.format('YYYY-MM-DD') : null,
        verifyDate: values.verifyDate ? values.verifyDate.format('YYYY-MM-DD') : null,
      };

      if (editDefect) {
        await safetyInspectionApi.updateDefect(editDefect.id, submitData);
        message.success('更新成功');
      } else {
        await safetyInspectionApi.addDefect(selectedInspection.id, submitData);
        message.success('添加成功');
      }
      setDefectModalVisible(false);
      fetchDefects();
      fetchStatistics();
    } catch (error) {
      message.error('保存失败');
    }
  };

  const handleUpdateProgress = (record) => {
    setSelectedDefect(record);
    progressForm.setFieldsValue({
      progressPercent: record.progressPercent || 0,
      content: '',
      actionTaken: '',
    });
    setProgressModalVisible(true);
  };

  const handleSubmitProgress = async (values) => {
    try {
      await safetyInspectionApi.updateDefectProgress(selectedDefect.id, {
        progressPercent: values.progressPercent,
        content: values.content,
        actionTaken: values.actionTaken,
      });
      message.success('进度更新成功');
      setProgressModalVisible(false);
      fetchDefects();
      fetchStatistics();
    } catch (error) {
      message.error('更新失败');
    }
  };

  const handleVerifyDefect = async (defectId, verifyResult) => {
    try {
      await safetyInspectionApi.verifyDefect(defectId, {
        verifyResult,
        verifyRemark: verifyResult === 'PASS' ? '验证通过' : '验证不通过，需重新整改',
      });
      message.success(verifyResult === 'PASS' ? '验证通过' : '验证不通过');
      fetchDefects();
      fetchStatistics();
    } catch (error) {
      message.error('操作失败');
    }
  };

  const handleViewAttachments = (record) => {
    setSelectedDefect(record);
    fetchDefectAttachments(record.id);
    setAttachmentModalVisible(true);
  };

  const handleUploadFile = async (info) => {
    const { file } = info;
    
    if (file.status === 'uploading') {
      setUploading(true);
      return;
    }

    if (file.status === 'done') {
      setUploading(false);
      message.success('文件上传成功');
      fetchDefectAttachments(selectedDefect.id);
    } else if (file.status === 'error') {
      setUploading(false);
      message.error('文件上传失败');
    }
  };

  const uploadProps = {
    name: 'files',
    multiple: true,
    action: `http://localhost:8080/api/files/defect/${selectedDefect?.id || 0}/upload`,
    headers: {
      'Authorization': `Bearer ${localStorage.getItem('token')}`,
    },
    onChange: handleUploadFile,
    showUploadList: {
      showDownloadIcon: false,
      showRemoveIcon: false,
    },
    beforeUpload: (file) => {
      const isLt10M = file.size / 1024 / 1024 < 10;
      if (!isLt10M) {
        message.error('文件大小不能超过10MB');
        return false;
      }
      return true;
    },
  };

  const handleDeleteAttachment = async (attachmentId) => {
    try {
      await fileApi.deleteAttachment(attachmentId);
      message.success('文件删除成功');
      fetchDefectAttachments(selectedDefect.id);
    } catch (error) {
      message.error('文件删除失败');
    }
  };

  const getFileIcon = (file) => {
    if (file.isImage) {
      return <PictureOutlined style={{ color: '#1890ff' }} />;
    }
    const fileName = file.originalFileName || file.fileName || '';
    const ext = fileName.toLowerCase().substring(fileName.lastIndexOf('.') + 1);
    
    if (ext === 'pdf') return <FilePdfOutlined style={{ color: '#ff4d4f' }} />;
    if (['doc', 'docx'].includes(ext)) return <FileWordOutlined style={{ color: '#1890ff' }} />;
    if (['xls', 'xlsx'].includes(ext)) return <FileExcelOutlined style={{ color: '#52c41a' }} />;
    if (['txt'].includes(ext)) return <FileTextOutlined style={{ color: '#8c8c8c' }} />;
    return <FileOutlined style={{ color: '#8c8c8c' }} />;
  };

  const getInspectionTypeColor = (type) => {
    switch (type) {
      case '港口国检查':
      case 'PSC':
        return 'red';
      case '船旗国检查':
      case 'FSC':
        return 'orange';
      case '公司内审':
        return 'blue';
      case '年度检验':
        return 'green';
      default:
        return 'default';
    }
  };

  const getDefectSeverityColor = (severity) => {
    switch (severity) {
      case 'CRITICAL':
      case '严重':
        return 'red';
      case 'MAJOR':
      case '主要':
        return 'orange';
      case 'MINOR':
      case '次要':
        return 'blue';
      default:
        return 'default';
    }
  };

  const getDefectStatusColor = (status) => {
    switch (status) {
      case 'OPEN':
        return 'red';
      case 'IN_PROGRESS':
        return 'orange';
      case 'COMPLETED':
        return 'blue';
      case 'VERIFIED':
        return 'green';
      default:
        return 'default';
    }
  };

  const getStatusText = (status) => {
    switch (status) {
      case 'OPEN': return '待整改';
      case 'IN_PROGRESS': return '整改中';
      case 'COMPLETED': return '已完成';
      case 'VERIFIED': return '已验证';
      default: return status;
    }
  };

  const inspectionColumns = [
    {
      title: '检查编号',
      dataIndex: 'inspectionNumber',
      key: 'inspectionNumber',
    },
    {
      title: '检查类型',
      dataIndex: 'inspectionType',
      key: 'inspectionType',
      render: (type) => <Tag color={getInspectionTypeColor(type)}>{type}</Tag>,
    },
    {
      title: '检查日期',
      dataIndex: 'inspectionDate',
      key: 'inspectionDate',
      render: (date) => date ? dayjs(date).format('YYYY-MM-DD') : '-',
    },
    {
      title: '检查机构',
      dataIndex: 'inspectionAgency',
      key: 'inspectionAgency',
    },
    {
      title: '总体结果',
      dataIndex: 'overallResult',
      key: 'overallResult',
      render: (result) => {
        if (result === '通过' || result === 'PASS') return <Tag color="green">通过</Tag>;
        if (result === '有缺陷' || result === 'WITH_DEFECTS') return <Tag color="orange">有缺陷</Tag>;
        return <Tag>{result}</Tag>;
      },
    },
    {
      title: '缺陷统计',
      key: 'defectStats',
      render: (_, record) => (
        <Space>
          <Tag color="red">{record.criticalDefects || 0} 严重</Tag>
          <Tag color="orange">{record.majorDefects || 0} 主要</Tag>
          <Tag color="blue">{record.minorDefects || 0} 次要</Tag>
        </Space>
      ),
    },
    {
      title: '下次检查',
      dataIndex: 'nextInspectionDate',
      key: 'nextInspectionDate',
      render: (date) => {
        if (!date) return '-';
        const diffDays = dayjs(date).diff(dayjs(), 'day');
        return (
          <Badge status={diffDays <= 30 ? 'warning' : 'default'}>
            {dayjs(date).format('YYYY-MM-DD')}
            {diffDays <= 30 && diffDays > 0 && ` (${diffDays}天后)`}
            {diffDays < 0 && ' (已过期)'}
          </Badge>
        );
      },
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Space size="small" wrap>
          <Button
            type="link"
            icon={<EyeOutlined />}
            onClick={() => handleViewInspection(record)}
          >
            查看
          </Button>
          <Button
            type="link"
            icon={<EditOutlined />}
            onClick={() => handleEditInspection(record)}
          >
            编辑
          </Button>
          <Popconfirm
            title="确定要删除这个检查记录吗？"
            onConfirm={() => handleDeleteInspection(record.id)}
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

  const defectColumns = [
    {
      title: '缺陷编号',
      dataIndex: 'defectCode',
      key: 'defectCode',
    },
    {
      title: '严重程度',
      dataIndex: 'defectSeverity',
      key: 'defectSeverity',
      render: (severity) => (
        <Tag color={getDefectSeverityColor(severity)}>
          {severity === 'CRITICAL' ? '严重' : 
           severity === 'MAJOR' ? '主要' : 
           severity === 'MINOR' ? '次要' : severity}
        </Tag>
      ),
    },
    {
      title: '缺陷描述',
      dataIndex: 'defectDescription',
      key: 'defectDescription',
      ellipsis: true,
    },
    {
      title: '整改期限',
      dataIndex: 'rectificationDeadline',
      key: 'rectificationDeadline',
      render: (date, record) => {
        if (!date) return '-';
        const isOverdue = record.isOverdue;
        const diffDays = record.daysRemaining;
        return (
          <Badge status={isOverdue ? 'error' : diffDays <= 7 ? 'warning' : 'default'}>
            <span style={{ color: isOverdue ? '#ff4d4f' : diffDays <= 7 ? '#faad14' : 'inherit', fontWeight: isOverdue ? 'bold' : 'normal' }}>
              {dayjs(date).format('YYYY-MM-DD')}
              {isOverdue && ' (已超期)'}
              {!isOverdue && diffDays !== null && diffDays >= 0 && ` (${diffDays}天)`}
            </span>
          </Badge>
        );
      },
    },
    {
      title: '整改进度',
      dataIndex: 'progressPercent',
      key: 'progressPercent',
      render: (percent) => (
        <Progress
          percent={percent || 0}
          size="small"
          status={percent === 100 ? 'success' : 'active'}
        />
      ),
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => (
        <Tag color={getDefectStatusColor(status)}>
          {getStatusText(status)}
        </Tag>
      ),
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Space size="small" wrap>
          <Button
            type="link"
            size="small"
            icon={<UploadOutlined />}
            onClick={() => handleViewAttachments(record)}
          >
            附件
          </Button>
          <Button
            type="link"
            size="small"
            onClick={() => handleUpdateProgress(record)}
          >
            更新进度
          </Button>
          {record.status === 'COMPLETED' && (
            <>
              <Button
                type="link"
                size="small"
                style={{ color: '#52c41a' }}
                onClick={() => handleVerifyDefect(record.id, 'PASS')}
              >
                验证通过
              </Button>
              <Button
                type="link"
                size="small"
                style={{ color: '#ff4d4f' }}
                onClick={() => handleVerifyDefect(record.id, 'FAIL')}
              >
                验证不通过
              </Button>
            </>
          )}
          <Button
            type="link"
            size="small"
            icon={<EditOutlined />}
            onClick={() => handleEditDefect(record)}
          >
            编辑
          </Button>
          <Popconfirm
            title="确定要删除这个缺陷记录吗？"
            onConfirm={() => handleDeleteDefect(record.id)}
            okText="确定"
            cancelText="取消"
          >
            <Button type="link" danger size="small" icon={<DeleteOutlined />}>
              删除
            </Button>
          </Popconfirm>
        </Space>
      ),
    },
  ];

  return (
    <div>
      <h2 style={{ marginBottom: '24px' }}>安全检查与缺陷整改管理</h2>

      <Card style={{ marginBottom: '16px' }}>
        <Row gutter={16}>
          <Col span={6}>
            <Statistic
              title="严重缺陷"
              value={statistics.criticalDefects || 0}
              valueStyle={{ color: '#ff4d4f' }}
              prefix={<ExclamationCircleOutlined />}
            />
          </Col>
          <Col span={6}>
            <Statistic
              title="主要缺陷"
              value={statistics.majorDefects || 0}
              valueStyle={{ color: '#faad14' }}
              prefix={<WarningOutlined />}
            />
          </Col>
          <Col span={6}>
            <Statistic
              title="次要缺陷"
              value={statistics.minorDefects || 0}
              valueStyle={{ color: '#1890ff' }}
              prefix={<InfoCircleOutlined />}
            />
          </Col>
          <Col span={6}>
            <Statistic
              title="待整改项"
              value={inspections.filter(i => i.status === 'OPEN').length || 0}
              valueStyle={{ color: '#fa8c16' }}
              prefix={<ClockCircleOutlined />}
            />
          </Col>
        </Row>
      </Card>

      <Card>
        <div style={{ marginBottom: '16px' }}>
          <Space size="middle" wrap>
            <Select
              placeholder="选择船舶"
              style={{ width: 250 }}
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
            {activeTab === 'inspections' && (
              <Button
                type="primary"
                icon={<PlusOutlined />}
                onClick={handleAddInspection}
                disabled={!selectedShipId}
              >
                添加检查记录
              </Button>
            )}
          </Space>
        </div>

        <Tabs activeKey={activeTab} onChange={setActiveTab}>
          <TabPane
            tab={
              <span>
                <FileTextOutlined />
                检查记录
              </span>
            }
            key="inspections"
          >
            <Table
              columns={inspectionColumns}
              dataSource={inspections}
              rowKey="id"
              loading={loading}
              pagination={{ pageSize: 10 }}
              scroll={{ x: 1400 }}
            />
          </TabPane>
          <TabPane
            tab={
              <span>
                <WarningOutlined />
                缺陷整改
                <Badge
                  count={
                    defects.filter(d => d.isOverdue || d.daysRemaining <= 7).length
                  }
                  style={{ marginLeft: 8 }}
                />
              </span>
            }
            key="defects"
          >
            <Table
              columns={defectColumns}
              dataSource={defects}
              rowKey="id"
              loading={loading}
              pagination={{ pageSize: 10 }}
              scroll={{ x: 1600 }}
            />
          </TabPane>
        </Tabs>
      </Card>

      <Modal
        title={editInspection ? '编辑检查记录' : '添加检查记录'}
        open={inspectionModalVisible}
        onCancel={() => setInspectionModalVisible(false)}
        footer={null}
        width={700}
      >
        <Form
          form={inspectionForm}
          layout="vertical"
          onFinish={handleSubmitInspection}
        >
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item
                name="inspectionNumber"
                label="检查编号"
                rules={[{ required: true, message: '请输入检查编号' }]}
              >
                <Input placeholder="请输入检查编号" />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item
                name="inspectionType"
                label="检查类型"
                rules={[{ required: true, message: '请选择检查类型' }]}
              >
                <Select placeholder="请选择检查类型">
                  <Option value="港口国检查">港口国检查(PSC)</Option>
                  <Option value="船旗国检查">船旗国检查(FSC)</Option>
                  <Option value="公司内审">公司内审</Option>
                  <Option value="年度检验">年度检验</Option>
                  <Option value="中间检验">中间检验</Option>
                  <Option value="特别检验">特别检验</Option>
                </Select>
              </Form.Item>
            </Col>
          </Row>
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item
                name="inspectionDate"
                label="检查日期"
                rules={[{ required: true, message: '请选择检查日期' }]}
              >
                <DatePicker style={{ width: '100%' }} placeholder="请选择检查日期" />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item
                name="inspectionAgency"
                label="检查机构"
              >
                <Input placeholder="请输入检查机构" />
              </Form.Item>
            </Col>
          </Row>
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item
                name="inspectionLocation"
                label="检查地点"
              >
                <Input placeholder="请输入检查地点" />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item
                name="inspectorName"
                label="检查员"
              >
                <Input placeholder="请输入检查员姓名" />
              </Form.Item>
            </Col>
          </Row>
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item
                name="overallResult"
                label="总体结果"
              >
                <Select placeholder="请选择总体结果">
                  <Option value="通过">通过</Option>
                  <Option value="有缺陷">有缺陷</Option>
                  <Option value="滞留">滞留</Option>
                </Select>
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item
                name="nextInspectionDate"
                label="下次检查日期"
              >
                <DatePicker style={{ width: '100%' }} placeholder="请选择下次检查日期" />
              </Form.Item>
            </Col>
          </Row>
          <Divider>证书信息</Divider>
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item
                name="certificateNumber"
                label="证书编号"
              >
                <Input placeholder="请输入证书编号" />
              </Form.Item>
            </Col>
            <Col span={6}>
              <Form.Item
                name="issueDate"
                label="签发日期"
              >
                <DatePicker style={{ width: '100%' }} placeholder="签发日期" />
              </Form.Item>
            </Col>
            <Col span={6}>
              <Form.Item
                name="expiryDate"
                label="有效期至"
              >
                <DatePicker style={{ width: '100%' }} placeholder="有效期至" />
              </Form.Item>
            </Col>
          </Row>
          <Form.Item
            name="description"
            label="备注说明"
          >
            <TextArea rows={3} placeholder="请输入备注说明" />
          </Form.Item>
          <Form.Item>
            <Space>
              <Button type="primary" htmlType="submit">
                保存
              </Button>
              <Button onClick={() => setInspectionModalVisible(false)}>
                取消
              </Button>
            </Space>
          </Form.Item>
        </Form>
      </Modal>

      <Modal
        title={editDefect ? '编辑缺陷记录' : '添加缺陷记录'}
        open={defectModalVisible}
        onCancel={() => setDefectModalVisible(false)}
        footer={null}
        width={700}
      >
        <Form
          form={defectForm}
          layout="vertical"
          onFinish={handleSubmitDefect}
        >
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item
                name="defectSeverity"
                label="严重程度"
                rules={[{ required: true, message: '请选择严重程度' }]}
              >
                <Select placeholder="请选择严重程度">
                  <Option value="CRITICAL">严重</Option>
                  <Option value="MAJOR">主要</Option>
                  <Option value="MINOR">次要</Option>
                </Select>
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item
                name="defectCategory"
                label="缺陷类别"
              >
                <Select placeholder="请选择缺陷类别">
                  <Option value="船体结构">船体结构</Option>
                  <Option value="机械设备">机械设备</Option>
                  <Option value="电气设备">电气设备</Option>
                  <Option value="消防设备">消防设备</Option>
                  <Option value="救生设备">救生设备</Option>
                  <Option value="航行设备">航行设备</Option>
                  <Option value="信号设备">信号设备</Option>
                  <Option value="防污染设备">防污染设备</Option>
                  <Option value="其他">其他</Option>
                </Select>
              </Form.Item>
            </Col>
          </Row>
          <Form.Item
            name="defectLocation"
            label="缺陷位置"
          >
            <Input placeholder="请输入缺陷位置" />
          </Form.Item>
          <Form.Item
            name="defectDescription"
            label="缺陷描述"
            rules={[{ required: true, message: '请输入缺陷描述' }]}
          >
            <TextArea rows={3} placeholder="请详细描述缺陷" />
          </Form.Item>
          <Form.Item
            name="requirement"
            label="整改要求"
          >
            <TextArea rows={2} placeholder="请输入整改要求" />
          </Form.Item>
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item
                name="rectificationDeadline"
                label="整改期限"
                rules={[{ required: true, message: '请选择整改期限' }]}
              >
                <DatePicker style={{ width: '100%' }} placeholder="请选择整改期限" />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item
                name="status"
                label="状态"
              >
                <Select placeholder="请选择状态">
                  <Option value="OPEN">待整改</Option>
                  <Option value="IN_PROGRESS">整改中</Option>
                  <Option value="COMPLETED">已完成</Option>
                  <Option value="VERIFIED">已验证</Option>
                </Select>
              </Form.Item>
            </Col>
          </Row>
          <Form.Item
            name="rectificationMethod"
            label="整改方法"
          >
            <TextArea rows={2} placeholder="请输入整改方法" />
          </Form.Item>
          <Form.Item
            name="remark"
            label="备注"
          >
            <TextArea rows={2} placeholder="请输入备注" />
          </Form.Item>
          <Form.Item>
            <Space>
              <Button type="primary" htmlType="submit">
                保存
              </Button>
              <Button onClick={() => setDefectModalVisible(false)}>
                取消
              </Button>
            </Space>
          </Form.Item>
        </Form>
      </Modal>

      <Modal
        title="查看检查详情"
        open={detailModalVisible}
        onCancel={() => setDetailModalVisible(false)}
        footer={[
          <Button key="add" type="primary" icon={<PlusOutlined />} onClick={() => handleAddDefect(selectedInspection?.id)}>
            添加缺陷
          </Button>,
          <Button key="close" onClick={() => setDetailModalVisible(false)}>
            关闭
          </Button>,
        ]}
        width={900}
      >
        {selectedInspection && (
          <div>
            <Descriptions bordered column={2} size="small">
              <Descriptions.Item label="检查编号">{selectedInspection.inspectionNumber}</Descriptions.Item>
              <Descriptions.Item label="检查类型">
                <Tag color={getInspectionTypeColor(selectedInspection.inspectionType)}>
                  {selectedInspection.inspectionType}
                </Tag>
              </Descriptions.Item>
              <Descriptions.Item label="检查日期">
                {selectedInspection.inspectionDate ? dayjs(selectedInspection.inspectionDate).format('YYYY-MM-DD') : '-'}
              </Descriptions.Item>
              <Descriptions.Item label="检查机构">{selectedInspection.inspectionAgency || '-'}</Descriptions.Item>
              <Descriptions.Item label="总体结果">
                {selectedInspection.overallResult || '-'}
              </Descriptions.Item>
              <Descriptions.Item label="下次检查">
                {selectedInspection.nextInspectionDate ? dayjs(selectedInspection.nextInspectionDate).format('YYYY-MM-DD') : '-'}
              </Descriptions.Item>
            </Descriptions>

            <Divider>缺陷列表</Divider>

            {defects.length > 0 ? (
              <Table
                columns={[
                  {
                    title: '严重程度',
                    dataIndex: 'defectSeverity',
                    key: 'defectSeverity',
                    render: (severity) => (
                      <Tag color={getDefectSeverityColor(severity)}>
                        {severity === 'CRITICAL' ? '严重' : 
                         severity === 'MAJOR' ? '主要' : 
                         severity === 'MINOR' ? '次要' : severity}
                      </Tag>
                    ),
                  },
                  {
                    title: '缺陷描述',
                    dataIndex: 'defectDescription',
                    key: 'defectDescription',
                  },
                  {
                    title: '整改期限',
                    dataIndex: 'rectificationDeadline',
                    key: 'rectificationDeadline',
                    render: (date, record) => {
                      if (!date) return '-';
                      const isOverdue = record.isOverdue;
                      return (
                        <span style={{ color: isOverdue ? '#ff4d4f' : 'inherit', fontWeight: isOverdue ? 'bold' : 'normal' }}>
                          {dayjs(date).format('YYYY-MM-DD')}
                          {isOverdue && ' (已超期)'}
                        </span>
                      );
                    },
                  },
                  {
                    title: '进度',
                    dataIndex: 'progressPercent',
                    key: 'progressPercent',
                    render: (percent) => (
                      <Progress percent={percent || 0} size="small" />
                    ),
                  },
                  {
                    title: '状态',
                    dataIndex: 'status',
                    key: 'status',
                    render: (status) => (
                      <Tag color={getDefectStatusColor(status)}>
                        {getStatusText(status)}
                      </Tag>
                    ),
                  },
                  {
                    title: '操作',
                    key: 'action',
                    render: (_, record) => (
                      <Space>
                        <Button
                          type="link"
                          size="small"
                          icon={<UploadOutlined />}
                          onClick={() => handleViewAttachments(record)}
                        >
                          附件
                        </Button>
                        <Button
                          type="link"
                          size="small"
                          onClick={() => handleUpdateProgress(record)}
                        >
                          更新进度
                        </Button>
                        <Button
                          type="link"
                          size="small"
                          onClick={() => handleEditDefect(record)}
                        >
                          编辑
                        </Button>
                      </Space>
                    ),
                  },
                ]}
                dataSource={defects}
                rowKey="id"
                pagination={false}
                size="small"
              />
            ) : (
              <Alert message="该检查记录暂无缺陷" type="info" showIcon />
            )}
          </div>
        )}
      </Modal>

      <Modal
        title="更新整改进度"
        open={progressModalVisible}
        onCancel={() => setProgressModalVisible(false)}
        footer={null}
        width={500}
      >
        <Form
          form={progressForm}
          layout="vertical"
          onFinish={handleSubmitProgress}
        >
          <Form.Item
            name="progressPercent"
            label="整改进度(%)"
            rules={[{ required: true, message: '请输入进度' }]}
          >
            <InputNumber
              min={0}
              max={100}
              style={{ width: '100%' }}
              placeholder="请输入进度百分比"
            />
          </Form.Item>
          <Form.Item
            name="content"
            label="进度说明"
          >
            <TextArea rows={3} placeholder="请描述当前整改进展" />
          </Form.Item>
          <Form.Item
            name="actionTaken"
            label="已采取的措施"
          >
            <TextArea rows={2} placeholder="请描述已采取的整改措施" />
          </Form.Item>
          <Form.Item>
            <Space>
              <Button type="primary" htmlType="submit">
                确认
              </Button>
              <Button onClick={() => setProgressModalVisible(false)}>
                取消
              </Button>
            </Space>
          </Form.Item>
        </Form>
      </Modal>

      <Modal
        title={
          <span>
            <UploadOutlined style={{ marginRight: 8 }} />
            缺陷附件管理
            {selectedDefect && ` - ${selectedDefect.defectCode}`}
          </span>
        }
        open={attachmentModalVisible}
        onCancel={() => setAttachmentModalVisible(false)}
        footer={[
          <Button key="close" onClick={() => setAttachmentModalVisible(false)}>
            关闭
          </Button>,
        ]}
        width={800}
      >
        <Divider>上传文件</Divider>
        <Card size="small" style={{ marginBottom: 16 }}>
          <Upload
            {...uploadProps}
            action={`/api/files/defect/${selectedDefect?.id || 0}/upload`}
            withCredentials={true}
          >
            <Button icon={<UploadOutlined />} loading={uploading}>
              点击上传文件
            </Button>
            <Alert
              style={{ marginTop: 12 }}
              message="支持上传图片、PDF、Word、Excel、文本文件等，单个文件大小不超过10MB"
              type="info"
              showIcon
            />
          </Upload>
        </Card>

        <Divider>附件列表 ({currentDefectAttachments.length} 个文件)</Divider>
        
        {currentDefectAttachments.length > 0 ? (
          <List
            dataSource={currentDefectAttachments}
            renderItem={(item) => (
              <List.Item
                actions={[
                  <Tooltip title="下载文件">
                    <Button
                      type="link"
                      size="small"
                      icon={<DownloadOutlined />}
                      onClick={() => {
                        const link = document.createElement('a');
                        link.href = fileApi.downloadAttachment(item.id);
                        link.target = '_blank';
                        link.click();
                      }}
                    >
                      下载
                    </Button>
                  </Tooltip>,
                  <Popconfirm
                    title="确定要删除这个文件吗？"
                    onConfirm={() => handleDeleteAttachment(item.id)}
                    okText="确定"
                    cancelText="取消"
                  >
                    <Button
                      type="link"
                      danger
                      size="small"
                      icon={<DeleteOutlined />}
                    >
                      删除
                    </Button>
                  </Popconfirm>,
                ]}
              >
                <List.Item.Meta
                  avatar={
                    <div style={{ fontSize: 32 }}>
                      {getFileIcon(item)}
                    </div>
                  }
                  title={
                    <Space>
                      {item.originalFileName || item.fileName}
                      {item.isImage && (
                        <Popover
                          content={
                            <Image
                              width={300}
                              src={fileApi.previewAttachment(item.id)}
                              fallback="图片加载失败"
                            />
                          }
                          trigger="click"
                        >
                          <Button type="link" size="small" icon={<EyeOutlined />}>
                            预览
                          </Button>
                        </Popover>
                      )}
                    </Space>
                  }
                  description={
                    <Space split={<Divider type="vertical" />}>
                      <span style={{ color: '#8c8c8c' }}>
                        {item.fileSizeDisplay || (item.fileSize ? `${(item.fileSize / 1024).toFixed(2)} KB` : '')}
                      </span>
                      <span style={{ color: '#8c8c8c' }}>
                        {item.fileType || '文件'}
                      </span>
                      <span style={{ color: '#8c8c8c' }}>
                        {item.uploadedAt ? dayjs(item.uploadedAt).format('YYYY-MM-DD HH:mm') : ''}
                      </span>
                    </Space>
                  }
                />
              </List.Item>
            )}
          />
        ) : (
          <Alert message="该缺陷暂无附件，请上传相关文件" type="info" showIcon />
        )}
      </Modal>
    </div>
  );
};

export default SafetyInspectionManagement;
