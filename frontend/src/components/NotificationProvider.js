import React, { useEffect, useRef, useState, useCallback } from 'react';
import { Modal, message, Badge, Button, Space, Tag, Popover, List } from 'antd';
import {
  BellOutlined,
  WarningOutlined,
  ExclamationCircleOutlined,
  ClockCircleOutlined,
  CheckCircleOutlined,
} from '@ant-design/icons';
import dayjs from 'dayjs';

let stompClient = null;
let isConnected = false;

const NotificationProvider = ({ children }) => {
  const [notifications, setNotifications] = useState([]);
  const [unreadCount, setUnreadCount] = useState(0);
  const [notificationModalVisible, setNotificationModalVisible] = useState(false);
  const [currentNotification, setCurrentNotification] = useState(null);
  const [popoverVisible, setPopoverVisible] = useState(false);

  const showNotificationModal = useCallback((notification) => {
    setCurrentNotification(notification);
    setNotificationModalVisible(true);
  }, []);

  const handleModalClose = useCallback(() => {
    setNotificationModalVisible(false);
    setCurrentNotification(null);
  }, []);

  const handleModalConfirm = useCallback(() => {
    handleModalClose();
    message.info('已确认收到通知');
  }, [handleModalClose]);

  useEffect(() => {
    const token = localStorage.getItem('token');
    if (!token) {
      return;
    }

    const connectWebSocket = async () => {
      try {
        const SockJS = (await import('sockjs-client')).default;
        const { over } = await import('stompjs');
        
        const socket = new SockJS('http://localhost:8080/ws');
        stompClient = over(socket);

        stompClient.connect(
          { Authorization: `Bearer ${token}` },
          (frame) => {
            console.log('WebSocket连接成功:', frame);
            isConnected = true;

            stompClient.subscribe('/topic/notifications', (message) => {
              try {
                const notification = JSON.parse(message.body);
                console.log('收到通知:', notification);
                
                setNotifications(prev => [
                  {
                    ...notification,
                    id: notification.id || Date.now(),
                    read: false,
                    time: dayjs().format('YYYY-MM-DD HH:mm:ss'),
                  },
                  ...prev,
                ]);
                
                setUnreadCount(prev => prev + 1);
                
                showNotificationModal(notification);
              } catch (error) {
                console.error('解析通知消息失败:', error);
              }
            });

            stompClient.subscribe('/topic/defect-reminders', (message) => {
              try {
                const notification = JSON.parse(message.body);
                console.log('收到缺陷提醒:', notification);
                
                const fullNotification = {
                  ...notification,
                  id: notification.id || Date.now(),
                  type: 'DEFECT_REMINDER',
                  read: false,
                  time: dayjs().format('YYYY-MM-DD HH:mm:ss'),
                };
                
                setNotifications(prev => [fullNotification, ...prev]);
                setUnreadCount(prev => prev + 1);
                
                showNotificationModal(fullNotification);
              } catch (error) {
                console.error('解析缺陷提醒失败:', error);
              }
            });

            stompClient.subscribe('/topic/certificate-alerts', (message) => {
              try {
                const notification = JSON.parse(message.body);
                console.log('收到证书提醒:', notification);
                
                const fullNotification = {
                  ...notification,
                  id: notification.id || Date.now(),
                  type: 'CERTIFICATE_ALERT',
                  read: false,
                  time: dayjs().format('YYYY-MM-DD HH:mm:ss'),
                };
                
                setNotifications(prev => [fullNotification, ...prev]);
                setUnreadCount(prev => prev + 1);
                
                showNotificationModal(fullNotification);
              } catch (error) {
                console.error('解析证书提醒失败:', error);
              }
            });
          },
          (error) => {
            console.error('WebSocket连接失败:', error);
            isConnected = false;
          }
        );
      } catch (error) {
        console.error('加载WebSocket库失败:', error);
      }
    };

    connectWebSocket();

    return () => {
      if (stompClient && stompClient.connected) {
        stompClient.disconnect(() => {
          console.log('WebSocket已断开连接');
          isConnected = false;
        });
      }
    };
  }, [showNotificationModal]);

  const markAsRead = (notificationId) => {
    setNotifications(prev =>
      prev.map(n =>
        n.id === notificationId ? { ...n, read: true } : n
      )
    );
    setUnreadCount(prev => Math.max(0, prev - 1));
  };

  const markAllAsRead = () => {
    setNotifications(prev =>
      prev.map(n => ({ ...n, read: true }))
    );
    setUnreadCount(0);
  };

  const clearAll = () => {
    setNotifications([]);
    setUnreadCount(0);
  };

  const getNotificationIcon = (type) => {
    switch (type) {
      case 'DEFECT_REMINDER':
        return <WarningOutlined style={{ color: '#ff4d4f' }} />;
      case 'CERTIFICATE_ALERT':
        return <ClockCircleOutlined style={{ color: '#faad14' }} />;
      default:
        return <BellOutlined style={{ color: '#1890ff' }} />;
    }
  };

  const getNotificationTagColor = (type) => {
    switch (type) {
      case 'DEFECT_REMINDER':
        return 'red';
      case 'CERTIFICATE_ALERT':
        return 'orange';
      default:
        return 'blue';
    }
  };

  const getNotificationTypeText = (type) => {
    switch (type) {
      case 'DEFECT_REMINDER':
        return '缺陷提醒';
      case 'CERTIFICATE_ALERT':
        return '证书提醒';
      default:
        return '系统通知';
    }
  };

  const getModalTitle = (notification) => {
    if (!notification) return '系统通知';
    
    const reminderType = notification.reminderType;
    if (reminderType === 'THREE_DAYS_BEFORE') {
      return (
        <span>
          <ClockCircleOutlined style={{ color: '#faad14', marginRight: 8 }} />
          整改到期提醒（3天后到期）
        </span>
      );
    } else if (reminderType === 'TODAY') {
      return (
        <span>
          <ExclamationCircleOutlined style={{ color: '#ff4d4f', marginRight: 8 }} />
          整改到期提醒（今天到期）
        </span>
      );
    } else if (reminderType === 'OVERDUE') {
      return (
        <span>
          <WarningOutlined style={{ color: '#ff4d4f', marginRight: 8 }} />
          整改超期警告
        </span>
      );
    }
    
    return (
      <span>
        {getNotificationIcon(notification.type)}
        {getNotificationTypeText(notification.type)}
      </span>
    );
  };

  const notificationList = (
    <div style={{ width: 380, maxHeight: 400, overflow: 'auto' }}>
      <div style={{ padding: '8px 12px', borderBottom: '1px solid #f0f0f0', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <span style={{ fontWeight: 'bold' }}>通知消息</span>
        <Space>
          <Button type="link" size="small" onClick={markAllAsRead}>
            全部已读
          </Button>
          <Button type="link" size="small" danger onClick={clearAll}>
            清空
          </Button>
        </Space>
      </div>
      {notifications.length === 0 ? (
        <div style={{ padding: 24, textAlign: 'center', color: '#999' }}>
          暂无通知消息
        </div>
      ) : (
        <List
          size="small"
          dataSource={notifications.slice(0, 50)}
          renderItem={item => (
            <List.Item
              style={{
                background: item.read ? '#fff' : '#f6ffed',
                borderBottom: '1px solid #f0f0f0',
                padding: '8px 12px',
                cursor: 'pointer',
              }}
              onClick={() => {
                markAsRead(item.id);
                showNotificationModal(item);
                setPopoverVisible(false);
              }}
            >
              <List.Item.Meta
                avatar={getNotificationIcon(item.type)}
                title={
                  <Space>
                    <Tag color={getNotificationTagColor(item.type)} size="small">
                      {getNotificationTypeText(item.type)}
                    </Tag>
                    <span style={{ fontWeight: item.read ? 'normal' : 'bold' }}>
                      {item.title || item.message || '新消息'}
                    </span>
                    {!item.read && (
                      <Badge dot color="#ff4d4f" />
                    )}
                  </Space>
                }
                description={
                  <Space split={<span style={{ color: '#999' }}>|</span>}>
                    <span style={{ color: '#666', fontSize: 12 }}>
                      {item.shipName || '系统'}
                    </span>
                    <span style={{ color: '#999', fontSize: 12 }}>
                      {item.time}
                    </span>
                  </Space>
                }
              />
            </List.Item>
          )}
        />
      )}
    </div>
  );

  const BellButton = (
    <Popover
      content={notificationList}
      title={null}
      trigger="click"
      open={popoverVisible}
      onOpenChange={setPopoverVisible}
      placement="bottomRight"
    >
      <Badge count={unreadCount} size="small">
        <Button type="text" icon={<BellOutlined style={{ fontSize: 18 }} />} />
      </Badge>
    </Popover>
  );

  return (
    <>
      {React.Children.map(children, child => {
        if (React.isValidElement(child)) {
          return React.cloneElement(child, { notificationBell: BellButton });
        }
        return child;
      })}

      <Modal
        title={getModalTitle(currentNotification)}
        open={notificationModalVisible}
        onCancel={handleModalClose}
        footer={[
          <Button key="confirm" type="primary" onClick={handleModalConfirm}>
            我知道了
          </Button>,
        ]}
        width={550}
        maskClosable={false}
        closable={true}
      >
        {currentNotification && (
          <div>
            <Divider style={{ margin: '8px 0 16px 0' }} />
            
            <Descriptions column={1} bordered size="small">
              {currentNotification.shipName && (
                <Descriptions.Item label="船舶名称">
                  <Tag color="blue">{currentNotification.shipName}</Tag>
                </Descriptions.Item>
              )}
              {currentNotification.defectCode && (
                <Descriptions.Item label="缺陷编号">
                  {currentNotification.defectCode}
                </Descriptions.Item>
              )}
              {currentNotification.defectDescription && (
                <Descriptions.Item label="缺陷描述">
                  {currentNotification.defectDescription}
                </Descriptions.Item>
              )}
              {currentNotification.rectificationDeadline && (
                <Descriptions.Item label="整改期限">
                  <span style={{ 
                    color: currentNotification.reminderType === 'OVERDUE' ? '#ff4d4f' : 
                           currentNotification.reminderType === 'TODAY' ? '#ff4d4f' : '#faad14',
                    fontWeight: 'bold'
                  }}>
                    {dayjs(currentNotification.rectificationDeadline).format('YYYY-MM-DD')}
                  </span>
                </Descriptions.Item>
              )}
              {currentNotification.daysRemaining !== null && currentNotification.daysRemaining !== undefined && (
                <Descriptions.Item label="剩余天数">
                  {currentNotification.reminderType === 'OVERDUE' ? (
                    <Tag color="red">已超期 {Math.abs(currentNotification.daysRemaining)} 天</Tag>
                  ) : currentNotification.reminderType === 'TODAY' ? (
                    <Tag color="orange">今天到期</Tag>
                  ) : (
                    <Tag color="blue">{currentNotification.daysRemaining} 天</Tag>
                  )}
                </Descriptions.Item>
              )}
              {currentNotification.defectSeverity && (
                <Descriptions.Item label="严重程度">
                  <Tag color={
                    currentNotification.defectSeverity === 'CRITICAL' ? 'red' :
                    currentNotification.defectSeverity === 'MAJOR' ? 'orange' : 'blue'
                  }>
                    {currentNotification.defectSeverity === 'CRITICAL' ? '严重' :
                     currentNotification.defectSeverity === 'MAJOR' ? '主要' : '次要'}
                  </Tag>
                </Descriptions.Item>
              )}
            </Descriptions>

            {currentNotification.reminderType && (
              <Alert
                style={{ marginTop: 16 }}
                message={
                  currentNotification.reminderType === 'THREE_DAYS_BEFORE'
                    ? '该缺陷将在3天后到期，请及时安排整改工作。'
                    : currentNotification.reminderType === 'TODAY'
                    ? '该缺陷今天到期，请立即完成整改并提交验证。'
                    : '该缺陷已超期，请立即采取措施完成整改，避免进一步影响。'
                }
                type={
                  currentNotification.reminderType === 'OVERDUE' ? 'error' :
                  currentNotification.reminderType === 'TODAY' ? 'warning' : 'warning'
                }
                showIcon
              />
            )}

            {currentNotification.certificateName && (
              <Descriptions column={1} bordered size="small" style={{ marginTop: 16 }}>
                <Descriptions.Item label="证书名称">
                  {currentNotification.certificateName}
                </Descriptions.Item>
                <Descriptions.Item label="有效期至">
                  {currentNotification.expiryDate ? dayjs(currentNotification.expiryDate).format('YYYY-MM-DD') : '-'}
                </Descriptions.Item>
              </Descriptions>
            )}

            {currentNotification.message && (
              <div style={{ marginTop: 16, padding: 12, background: '#f5f5f5', borderRadius: 4 }}>
                <p style={{ margin: 0 }}>{currentNotification.message}</p>
              </div>
            )}
          </div>
        )}
      </Modal>
    </>
  );
};

export default NotificationProvider;
