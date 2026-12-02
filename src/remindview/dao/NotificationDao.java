package remindview.dao;

import remindview.config.DBConfig;
import remindview.domain.Notification;
import remindview.repository.NotificationRepository;
import remindview.util.DaoException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/*
NotificationRepository의 JDBC 구현. notifications 테이블에 SQL을 실행한다.

테이블에는 message 컬럼이 없고 type(COMMENT/FOLLOW)만 있다.
저장할 때: postId가 0보다 크면 COMMENT, 아니면 FOLLOW로 type을 정하고, postId가 0이면 record_id는 NULL로 저장한다.
조회할 때: 보낸 사람 닉네임(users)을 붙여 message를 만들어 Notification에 넣는다.
예) "민수님이 댓글을 남겼습니다." / "민수님이 회원님을 팔로우했습니다."
날짜: 조회할 때 created_at을 함께 가져와 Notification의 createdAt에 넣는다.

 */
public class NotificationDao implements NotificationRepository {

    private static final String SELECT_COLUMNS =
            "SELECT n.notification_id, n.receiver_id, n.sender_id, n.record_id, n.type, n.is_read, n.created_at, u.nickname "
            + "FROM notifications n JOIN users u ON u.user_id = n.sender_id ";

    // 알림 저장. notification_id, created_at은 DB가 채운다.
    @Override
    public void notify(Notification notification) {
        String sql = "INSERT INTO notifications (receiver_id, sender_id, record_id, type, is_read) "
                + "VALUES (?, ?, ?, ?, ?)";
        boolean hasPost = notification.getPostId() > 0;
        try (Connection conn = DBConfig.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, notification.getReceiverId());
            pstmt.setLong(2, notification.getSenderId());
            if (hasPost) {
                pstmt.setLong(3, notification.getPostId());
            } else {
                pstmt.setNull(3, Types.BIGINT);
            }
            pstmt.setString(4, hasPost ? "COMMENT" : "FOLLOW");
            pstmt.setBoolean(5, notification.getIsRead());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("알림 저장 실패", e);
        }
    }

    // 알림 번호로 알림 1개 조회. 없으면 null
    @Override
    public Notification findByNId(long notificationId) {
        String sql = SELECT_COLUMNS + "WHERE n.notification_id = ?";
        try (Connection conn = DBConfig.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, notificationId);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new DaoException("알림 조회 실패", e);
        }
    }

    // 알림을 받은 회원의 알림 목록. 최신순
    @Override
    public List<Notification> findByReceiverId(long receiverId) {
        String sql = SELECT_COLUMNS
                + "WHERE n.receiver_id = ? ORDER BY n.created_at DESC, n.notification_id DESC";
        try (Connection conn = DBConfig.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, receiverId);
            try (ResultSet rs = pstmt.executeQuery()) {
                List<Notification> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DaoException("알림 목록 조회 실패", e);
        }
    }

    // 알림의 읽음 상태를 DB에 반영. 받은 사람(receiver_id)의 알림만 바꾼다. 
    @Override
    public void changeIsRead(Notification notification) {
        String sql = "UPDATE notifications SET is_read = ? "
                + "WHERE notification_id = ? AND receiver_id = ?";
        try (Connection conn = DBConfig.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setBoolean(1, notification.getIsRead());
            pstmt.setLong(2, notification.getNotificationId());
            pstmt.setLong(3, notification.getReceiverId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("알림 읽음 처리 실패", e);
        }
    }

    private Notification mapRow(ResultSet rs) throws SQLException {
        long recordId = rs.getLong("record_id"); // NULL이면 0
        String nickname = rs.getString("nickname");
        String message = "COMMENT".equals(rs.getString("type"))
                ? nickname + "님이 댓글을 남겼습니다."
                : nickname + "님이 회원님을 팔로우했습니다.";
        Timestamp ts = rs.getTimestamp("created_at");
        LocalDateTime createdAt = (ts == null) ? null : ts.toLocalDateTime();
        return new Notification(
                rs.getLong("notification_id"),
                rs.getLong("receiver_id"),
                rs.getLong("sender_id"),
                recordId,
                message,
                rs.getBoolean("is_read"),
                createdAt);
    }
}