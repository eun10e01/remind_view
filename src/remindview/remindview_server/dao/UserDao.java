package remindview.remindview_server.dao;

import remindview.remindview_common.domain.User;
import remindview.remindview_server.config.DBConfig;
import remindview.remindview_server.repository.UserRepository;
import remindview.remindview_server.util.DaoException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * UserRepository의 JDBC 구현. users 테이블에 SQL을 실행한다.
 * 메소드를 부를 때마다 Connection을 새로 열고 닫는다 (멀티스레드에서 안전).
 *
 * User의 password 값은 가공 없이 password_hash 컬럼에 그대로 저장/조회한다.
 * (비밀번호를 해시로 바꾸는 일은 서비스에서 한다.)
 */
public class UserDao implements UserRepository {
    private static final String SELECT_COLUMNS = "SELECT user_id, login_id, password_hash, nickname FROM users ";

    /** 회원 저장. user_id, created_at은 DB가 채운다. 로그인 아이디/닉네임이 중복이면 DaoException */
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

    /** 로그인 아이디로 회원 찾기. 없으면 null */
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

    /** 회원 번호로 회원 찾기. 없으면 null */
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

    /** 이미 쓰고 있는 로그인 아이디인지 */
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
