package remindview.remindview_server.service;

import java.util.List;
import java.util.Objects;

import remindview.remindview_common.domain.Notification;
import remindview.remindview_server.repository.NotificationRepository;
import remindview.remindview_server.util.ServiceException;

public class NotificationService {

    protected final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = Objects.requireNonNull(notificationRepository, "notificationRepository는 null일 수 없습니다.");
    }
    
    //알림 생성하기(receiverId 기준 알림 생성 및 저장)
    public void createNotification(long notificationId, long senderId, long receiverId, String message) {
        if (message == null || message.isBlank()) {
            throw new ServiceException("팔로우 또는 댓글 알림을 생성해주세요.");
        }

        Notification notification = new Notification(notificationId, receiverId, senderId, message, false);
        notificationRepository.notify(notification);
    }

    // 알림 읽으며 이동(알림 조회 및 읽음 처리 후 대상 Notification 반환)
    public Notification readAndNavigate(long notificationId) {
        Notification notification = notificationRepository.findByNId(notificationId);
        
        if (notification == null) {
            throw new ServiceException("존재하지 않는 알림입니다: " + notificationId);
        }
        
        notification.markAsRead();
        notificationRepository.changeIsRead(notification);
        
        return notification;
    }

    // 수신자별 알림 목록 조회
    public List<Notification> getNotificationsByReceiver(long receiverId) {
        return notificationRepository.findByReceiverId(receiverId);
    }
}