package remindview.remindview_server.service;

import java.util.Objects;

import remindview.remindview_common.domain.Notification;
import remindview.remindview_common.domain.User;
import remindview.remindview_server.repository.NotificationRepository;
import remindview.remindview_server.repository.UserRepository;

public class FollowNService extends NotificationService {
    private final UserRepository userRepository;

    public FollowNService(NotificationRepository notificationRepository, UserRepository userRepository) {
        super(notificationRepository);
        this.userRepository = Objects.requireNonNull(userRepository, "userRepository는 null일 수 없습니다.");
    }

    // 팔로우 알림 생성하기 (ex."하늘님이 나를 팔로우하기 시작했습니다.")
    public void createFollowNotification(long notificationId, long senderId, long receiverId) {
        User sender = userRepository.findByUserId(senderId);
        String nickname = sender.getNickname();
        String message = nickname + "님이 나를 팔로우하기 시작했습니다.";
        createNotification(notificationId, senderId, receiverId, message);
    }

    // receiver 화면으로 이동 (알림 읽음 처리 후 대상 수신자 Id 반환) 
    public long moveToReceiverView(long notificationId) {
        Notification notification = readAndNavigate(notificationId);
        return notification.getSenderId();
    }
}