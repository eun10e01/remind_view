package remindview.service;

import java.util.Objects;
import remindview.domain.Notification;
import remindview.domain.User;
import remindview.repository.NotificationRepository;
import remindview.repository.UserRepository;
import remindview.util.ServiceException;

public class CommentNService extends NotificationService {

    private final UserRepository userRepository;

    public CommentNService(NotificationRepository notificationRepository, UserRepository userRepository) {
        super(notificationRepository);
        this.userRepository = Objects.requireNonNull(
                userRepository, "userRepository는 null일 수 없습니다.");
    }

    // 댓글 알림 생성하기 (ex."지훈님이 내 기록에 댓글을 남겼습니다.")
    public void createCommentNotification(long notificationId, long senderId, long receiverId) {
        User sender = userRepository.findByUserId(senderId);
        String nickname = sender.getNickname();
        String message = nickname + "님이 내 기록에 댓글을 남겼습니다.";
        createNotification(notificationId, senderId, receiverId, message);
    }

    // 댓글 화면으로 이동 (알림 읽음 처리 후 대상 Notification 반환)
    public Notification moveToCommentView(long notificationId) {
        Notification notification = readAndNavigate(notificationId);
        if (notification.getNotificationId() <= 0) {
            throw new ServiceException("유효하지 않은 알림 정보입니다.");
        }
        return notification;
    }
}