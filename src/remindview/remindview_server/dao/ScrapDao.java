package remindview.remindview_server.dao;

import remindview.remindview_common.domain.Scrap;
import remindview.remindview_server.config.DBConfig;
import remindview.remindview_server.repository.ScrapRepository;
import remindview.remindview_server.util.DaoException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * ScrapRepository의 JDBC 구현. scraps 테이블에 SQL을 실행한다.
 * (user_id, record_id)가 기본키라서 같은 회원이 같은 기록을 두 번 스크랩할 수 없다.
 */
public class ScrapDao implements ScrapRepository {
    /**
     * 스크랩 등록. created_at은 DB가 채운다.
     * 이미 스크랩한 경우(연타 등)는 오류 없이 그대로 둔다.
     */
    @Override
    public void save(Scrap scrap) {
        String sql = "INSERT INTO scraps (user_id, record_id) VALUES (?, ?)";
        
        try (Connection conn = DBConfig.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, scrap.getUserId());
            pstmt.setLong(2, scrap.getRecordId());
            pstmt.executeUpdate();
        }
        catch (SQLException e) {
            if (DaoException.isDuplicate(e)) {
                return; // 이미 스크랩한 상태
            }
            
            throw new DaoException("스크랩 저장 실패", e);
        }
    }

    /** 스크랩 취소 */
    @Override
    public void delete(long userId, long recordId) {
        String sql = "DELETE FROM scraps WHERE user_id = ? AND record_id = ?";
        
        try (Connection conn = DBConfig.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, userId);
            pstmt.setLong(2, recordId);
            pstmt.executeUpdate();
        }
        catch (SQLException e) {
            throw new DaoException("스크랩 취소 실패", e);
        }
    }

    /** 이 회원이 이 기록을 스크랩했는지 */
    @Override
    public boolean exists(long userId, long recordId) {
        String sql = "SELECT 1 FROM scraps WHERE user_id = ? AND record_id = ?";
        
        try (Connection conn = DBConfig.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, userId);
            pstmt.setLong(2, recordId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        }
        catch (SQLException e) {
            throw new DaoException("스크랩 확인 실패", e);
        }
    }

    /** 이 회원이 스크랩한 목록 (마이페이지용). 최근에 스크랩한 것이 위로 */
    @Override
    public List<Scrap> findByUserId(long userId) {
        String sql = "SELECT user_id, record_id, created_at FROM scraps WHERE user_id = ? ORDER BY created_at DESC, record_id DESC";
        
        try (Connection conn = DBConfig.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, userId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                List<Scrap> list = new ArrayList<>();
                
                while (rs.next()) {
                    list.add(new Scrap(rs.getLong("user_id"), rs.getLong("record_id"), toLocalDateTime(rs.getTimestamp("created_at"))));
                }
                
                return list;
            }
        }
        catch (SQLException e) {
            throw new DaoException("스크랩 목록 조회 실패", e);
        }
    }

    /** 기록에 걸린 스크랩 전부 삭제 */
    @Override
    public void deleteByRecordId(long recordId) {
        String sql = "DELETE FROM scraps WHERE record_id = ?";
        
        try (Connection conn = DBConfig.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, recordId);
            pstmt.executeUpdate();
        }
        catch (SQLException e) {
            throw new DaoException("기록별 스크랩 삭제 실패", e);
        }
    }

    private LocalDateTime toLocalDateTime(Timestamp ts) {
        return ts == null ? null : ts.toLocalDateTime();
    }
}
