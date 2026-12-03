package remindview.remindview_server.repository;

import java.util.List;

import remindview.remindview_common.domain.Notification;

public interface NotificationRepository {
	void changeIsRead(Notification notification); //알림 읽음 상태 반영해 새로 저장
	void notify(Notification notification); //알림 만들어 저장
	Notification findByNId(long notificationId); //알림Id로 알림조회하기
	List<Notification> findByReceiverId(long receiverId); //알림받은user의 Id로 알림조회하기
}
