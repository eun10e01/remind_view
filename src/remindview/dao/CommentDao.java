package remindview.dao;

import remindview.config.DBConfig;
import remindview.domain.Comment;
import remindview.repository.CommentRepository;
import remindview.util.DaoException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * CommentRepository의 JDBC 구현. comments 테이블에 SQL을 실행한다.
 * 메소드를 부를 때마다 Connection을 새로 열고 닫는다 (멀티스레드에서 안전).
 *
 * created_at / updated_at은 DB가 채운다 (updated_at은 UPDATE 때마다 자동 갱신).
 */
public class CommentDao implements CommentRepository {

	private static final String SELECT_COLUMNS =
	        "SELECT comment_id, record_id, user_id, "
	        + "content, created_at, updated_at, "
	        + "(SELECT u.nickname FROM users u "
	        + "WHERE u.user_id = comments.user_id) "
	        + "AS author_nickname "
	        + "FROM comments ";

    /** 댓글 1개 조회. 없으면 Optional.empty() */
    @Override
    public Optional<Comment> findById(long commentId) {
        String sql = SELECT_COLUMNS + "WHERE comment_id = ?";
        try (Connection conn = DBConfig.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, commentId);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("댓글 조회 실패", e);
        }
    }

    /** 특정 기록의 모든 댓글. 오래된 댓글이 위로 (작성 순서대로) */
    @Override
    public List<Comment> findByRecordId(long recordId) {
        String sql = SELECT_COLUMNS + "WHERE record_id = ? ORDER BY created_at ASC, comment_id ASC";
        try (Connection conn = DBConfig.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, recordId);
            try (ResultSet rs = pstmt.executeQuery()) {
                List<Comment> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DaoException("기록별 댓글 조회 실패", e);
        }
    }

    /** 새 댓글 저장. comment_id, created_at, updated_at은 DB가 채운다. */
    @Override
    public void save(Comment comment) {
        String sql = "INSERT INTO comments (record_id, user_id, content) VALUES (?, ?, ?)";
        try (Connection conn = DBConfig.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, comment.getRecordId());
            pstmt.setLong(2, comment.getUserId());
            pstmt.setString(3, comment.getContent());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("댓글 저장 실패", e);
        }
    }

    /** 댓글 내용 수정. 작성자와 기록은 바꾸지 않는다. */
    @Override
    public void update(Comment comment) {
        String sql = "UPDATE comments SET content = ? WHERE comment_id = ?";
        try (Connection conn = DBConfig.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, comment.getContent());
            pstmt.setLong(2, comment.getCommentId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("댓글 수정 실패", e);
        }
    }

    /** 댓글 1개 삭제 */
    @Override
    public void delete(long commentId) {
        executeDelete("DELETE FROM comments WHERE comment_id = ?", commentId, "댓글 삭제 실패");
    }

    /** 기록에 달린 댓글 전부 삭제 */
    @Override
    public void deleteByRecordId(long recordId) {
        executeDelete("DELETE FROM comments WHERE record_id = ?", recordId, "기록별 댓글 삭제 실패");
    }

    private void executeDelete(String sql, long id, String errorMessage) {
        try (Connection conn = DBConfig.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException(errorMessage, e);
        }
    }

    /** ResultSet의 현재 행 → Comment (DB 조회용 생성자 사용) */
    private Comment mapRow(ResultSet rs)
            throws SQLException {

        Comment comment = new Comment(
                rs.getLong("comment_id"),
                rs.getLong("record_id"),
                rs.getLong("user_id"),
                rs.getString("content"),
                toLocalDateTime(rs.getTimestamp("created_at")),
                toLocalDateTime(rs.getTimestamp("updated_at")));

        comment.setAuthorNickname(
                rs.getString("author_nickname"));

        return comment;
    }

    private LocalDateTime toLocalDateTime(Timestamp ts) {
        return ts == null ? null : ts.toLocalDateTime();
    }
}
