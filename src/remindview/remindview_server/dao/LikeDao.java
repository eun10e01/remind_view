package remindview.remindview_server.dao;

import remindview.remindview_common.domain.Like;
import remindview.remindview_server.config.DBConfig;
import remindview.remindview_server.repository.LikeRepository;
import remindview.remindview_server.util.DaoException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * LikeRepository의 JDBC 구현. likes 테이블에 SQL을 실행한다.
 * (user_id, record_id)가 기본키라서 같은 회원이 같은 기록에 좋아요를 두 번 저장할 수 없다.
 */
public class LikeDao implements LikeRepository {
    /**
     * 좋아요 등록. created_at은 DB가 채운다.
     * 이미 좋아요가 있는 경우(연타 등)는 오류 없이 그대로 둔다.
     */
    @Override
    public void save(Like like) {
        String sql = "INSERT INTO likes (user_id, record_id) VALUES (?, ?)";
        
        try (Connection conn = DBConfig.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, like.getUserId());
            pstmt.setLong(2, like.getRecordId());
            pstmt.executeUpdate();
        }
        catch (SQLException e) {
            if (DaoException.isDuplicate(e)) {
                return; // 이미 좋아요를 누른 상태
            }
            
            throw new DaoException("좋아요 저장 실패", e);
        }
    }

    /** 좋아요 취소 */
    @Override
    public void delete(long userId, long recordId) {
        String sql = "DELETE FROM likes WHERE user_id = ? AND record_id = ?";
        
        try (Connection conn = DBConfig.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, userId);
            pstmt.setLong(2, recordId);
            pstmt.executeUpdate();
        }
        catch (SQLException e) {
            throw new DaoException("좋아요 취소 실패", e);
        }
    }

    /** 이 회원이 이 기록에 좋아요를 눌렀는지 */
    @Override
    public boolean exists(long userId, long recordId) {
        String sql = "SELECT 1 FROM likes WHERE user_id = ? AND record_id = ?";
        
        try (Connection conn = DBConfig.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, userId);
            pstmt.setLong(2, recordId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        }
        catch (SQLException e) {
            throw new DaoException("좋아요 확인 실패", e);
        }
    }

    /** 기록의 좋아요 개수 */
    @Override
    public int countByRecordId(long recordId) {
        String sql = "SELECT COUNT(*) FROM likes WHERE record_id = ?";
        
        try (Connection conn = DBConfig.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, recordId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
        catch (SQLException e) {
            throw new DaoException("좋아요 개수 조회 실패", e);
        }
    }

    /** 기록에 달린 좋아요 전부 삭제 */
    @Override
    public void deleteByRecordId(long recordId) {
        String sql = "DELETE FROM likes WHERE record_id = ?";
        
        try (Connection conn = DBConfig.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, recordId);
            pstmt.executeUpdate();
        }
        catch (SQLException e) {
            throw new DaoException("기록별 좋아요 삭제 실패", e);
        }
    }
}