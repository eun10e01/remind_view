package remindview.remindview_server.service;

import java.util.Objects;

import remindview.remindview_common.domain.Notification;
import remindview.remindview_common.domain.User;
import remindview.remindview_server.repository.NotificationRepository;
import remindview.remindview_server.repository.UserRepository;
import remindview.remindview_server.util.ServiceException;

public class CommentNService extends NotificationService {
    private final UserRepository userRepository;

    public CommentNService(NotificationRepository notificationRepository, UserRepository userRepository) {
        super(notificationRepository);
        this.userRepository = Objects.requireNonNull(
                userRepository, "userRepository는 null일 수 없습니다.");
    }
    
    //createNotification 오버로딩 - postId 추가
    public void createNotification(long notificationId, long senderId, long receiverId, long postId, String message) {
    	if (message == null || message.isBlank()) {
            throw new ServiceException("댓글 알림을 생성해주세요.");
        }
    	
    	Notification notification = new Notification(notificationId, receiverId, senderId, postId, message, false);
    	notificationRepository.notify(notification);
    }
    
    //댓글 알림 생성하기 (ex."지훈님이 내 기록에 댓글을 남겼습니다.")
    public void createCommentNotification(long notificationId, long senderId, long receiverId, long postId) {
        User sender = userRepository.findByUserId(senderId);
        String nickname = sender.getNickname();
        String message = nickname + "님이 내 기록에 댓글을 남겼습니다.";
        createNotification(notificationId, senderId, receiverId, postId, message);
    }

    //댓글 화면으로 이동 (알림 읽음 처리 후 대상 Notification 반환)
    public Notification moveToCommentView(long notificationId) {
        Notification notification = readAndNavigate(notificationId);
        
        if (notification.getNotificationId() <= 0) {
            throw new ServiceException("유효하지 않은 알림 정보입니다.");
        }
        
        return notification;
    }
}