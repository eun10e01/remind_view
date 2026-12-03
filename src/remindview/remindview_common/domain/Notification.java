package remindview.remindview_common.domain;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Notification implements Serializable{

	private long notificationId; //long으로 타입 변경
	private long receiverId;
	private long senderId;
	private long postId;
	private String message;
	private boolean isRead;
	private LocalDateTime createdAt; //알림 생성 시각 (DB의 created_at)

	//읽음 상태 변경 메소드
	public void markAsRead() {
		this.isRead = true;
	}
	
	//알림 생성할 때 사용
	public Notification(long notificationId, long receiverId, long senderId, String message, boolean isRead) {
		this.notificationId = notificationId;
		this.receiverId = receiverId;
		this.senderId = senderId;
		this.message = message;
		this.isRead = isRead;
	}

	public Notification(long notificationId, long receiverId, long senderId, long postId, String message, boolean isRead) {
		this.notificationId = notificationId;
		this.receiverId = receiverId;
		this.senderId = senderId;
		this.postId = postId;
		this.message = message;
		this.isRead = isRead;
	}

	//DB에서 조회할 때 사용 (날짜 포함)
	public Notification(long notificationId, long receiverId, long senderId, long postId, String message, boolean isRead, LocalDateTime createdAt) {
		this(notificationId, receiverId, senderId, postId, message, isRead);
		this.createdAt = createdAt;
	}

	//알림 생성할 때를 제외한 상황에 사용
	public Notification(long notificationId) {
		this.notificationId = notificationId;
	}

	//getter
	public long getNotificationId() {
		return notificationId;
	}

	public long getReceiverId() {
		return receiverId;
	}

	public long getSenderId() {
		return senderId;
	}

	public long getPostId() {
		return postId;
	}

	public String getMessage() {
		return message;
	}

	public boolean getIsRead() {
		return isRead;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}
}