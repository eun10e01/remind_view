package remindview.remindview_server.dao;

import remindview.remindview_common.domain.User;
import remindview.remindview_server.config.DBConfig;
import remindview.remindview_server.repository.UserRepository;
import remindview.remindview_server.util.DaoException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

//users 테이블 JDBC 구현. 비밀번호 해시 변환은 서비스에서 한다
public class UserDao implements UserRepository {
    private static final String SELECT_COLUMNS = "SELECT user_id, login_id, password_hash, nickname FROM users ";

    //회원 저장
    @Override
    public void storeUser(User user) {
        String sql = "INSERT INTO users (login_id, password_hash, nickname) VALUES (?, ?, ?)";
        
        try (Connection conn = DBConfig.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, user.getLoginId());
            pstmt.setString(2, user.getPassword());
            pstmt.setString(3, user.getNickname());
            pstmt.executeUpdate();
        }
        catch (SQLException e) {
            throw new DaoException("회원 저장 실패", e);
        }
    }

    //로그인 아이디로 회원 찾기
    @Override
    public User findById(String loginId) {
        String sql = SELECT_COLUMNS + "WHERE login_id = ?";
        
        try (Connection conn = DBConfig.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, loginId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
        catch (SQLException e) {
            throw new DaoException("회원 조회 실패", e);
        }
    }

    //회원 번호로 회원 찾기
    @Override
    public User findByUserId(long userId) {
        String sql = SELECT_COLUMNS + "WHERE user_id = ?";
        
        try (Connection conn = DBConfig.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, userId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
        catch (SQLException e) {
            throw new DaoException("회원 조회 실패", e);
        }
    }

    //이미 쓰고 있는 로그인 아이디인지
    @Override
    public Boolean existsByLoginId(String loginId) {
        String sql = "SELECT 1 FROM users WHERE login_id = ?";
        
        try (Connection conn = DBConfig.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, loginId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        } 
        catch (SQLException e) {
            throw new DaoException("로그인 아이디 중복 확인 실패", e);
        }
    }

    private User mapRow(ResultSet rs) throws SQLException {
        return new User(rs.getLong("user_id"), rs.getString("login_id"), rs.getString("password_hash"), rs.getString("nickname"));
    }
}
