package remindview.remindview_server.dao;

import remindview.remindview_common.domain.Follow;
import remindview.remindview_server.config.DBConfig;
import remindview.remindview_server.repository.FollowRepository;
import remindview.remindview_server.util.DaoException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * FollowRepository의 JDBC 구현. follows 테이블에 SQL을 실행한다.
 * (follower_id, following_id)가 기본키라서 같은 팔로우를 두 번 저장할 수 없고,
 * 자기 자신을 팔로우하는 것은 DB의 CHECK 제약으로 막혀 DaoException이 난다.
 */
public class FollowDao implements FollowRepository {
    /** 팔로우하기. 이미 팔로우 중이면 오류 없이 그대로 둔다. */
    @Override
    public void following(Follow follow) {
        String sql = "INSERT INTO follows (follower_id, following_id) VALUES (?, ?)";
        
        try (Connection conn = DBConfig.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, follow.getFollowerId());
            pstmt.setLong(2, follow.getFollowingId());
            pstmt.executeUpdate();
        }
        catch (SQLException e) {
            if (DaoException.isDuplicate(e)) {
                return; // 이미 팔로우한 상태
            }
            
            throw new DaoException("팔로우 실패", e);
        }
    }

    /** 언팔로우하기 */
    @Override
    public void unfollowing(Follow follow) {
        String sql = "DELETE FROM follows WHERE follower_id = ? AND following_id = ?";
        
        try (Connection conn = DBConfig.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, follow.getFollowerId());
            pstmt.setLong(2, follow.getFollowingId());
            pstmt.executeUpdate();
        }
        catch (SQLException e) {
            throw new DaoException("언팔로우 실패", e);
        }
    }

    /** 나를 팔로우하는 사람들 (최근에 팔로우한 사람이 위로) */
    @Override
    public List<Follow> findFollowers(long followingId) {
        String sql = "SELECT follower_id, following_id FROM follows WHERE following_id = ? ORDER BY created_at DESC, follower_id DESC";
        
        return queryList(sql, followingId, "팔로워 조회 실패");
    }

    /** 내가 팔로우하는 사람들 (최근에 팔로우한 사람이 위로) */
    @Override
    public List<Follow> findFollowing(long followerId) {
        String sql = "SELECT follower_id, following_id FROM follows WHERE follower_id = ? ORDER BY created_at DESC, following_id DESC";
        
        return queryList(sql, followerId, "팔로잉 조회 실패");
    }

    /** followerId가 followingId를 팔로우 중인지 */
    @Override
    public boolean exists(long followerId, long followingId) {
        String sql = "SELECT 1 FROM follows WHERE follower_id = ? AND following_id = ?";
        
        try (Connection conn = DBConfig.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, followerId);
            pstmt.setLong(2, followingId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        }
        catch (SQLException e) {
            throw new DaoException("팔로우 여부 확인 실패", e);
        }
    }

    private List<Follow> queryList(String sql, long id, String errorMessage) {
        try (Connection conn = DBConfig.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, id);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                List<Follow> list = new ArrayList<>();
                
                while (rs.next()) {
                    list.add(new Follow(rs.getLong("follower_id"), rs.getLong("following_id")));
                }
                
                return list;
            }
        }
        catch (SQLException e) {
            throw new DaoException(errorMessage, e);
        }
    }
}