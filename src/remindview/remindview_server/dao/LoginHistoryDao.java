package remindview.remindview_server.dao;

import remindview.remindview_common.domain.LoginHistory;
import remindview.remindview_server.config.DBConfig;
import remindview.remindview_server.repository.LoginHistoryRepository;
import remindview.remindview_server.util.DaoException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;

/**
 * LoginHistoryRepository의 JDBC 구현. login_history 테이블에 SQL을 실행한다.
 *
 * 테이블은 로그인/로그아웃을 각각 한 줄(type = LOGIN / LOGOUT)로 쌓는 구조이고,
 * LoginHistory는 (loginAt, logoutAt) 한 쌍이라서 아래처럼 바꿔서 다룬다.
 *  - 저장: logoutAt이 null이면 LOGIN 한 줄, 값이 있으면 LOGOUT 한 줄을 추가한다.
 *          시각이 null이면 DB의 현재 시각을 쓴다. 로그인 아이디(login_id)는 users에서 찾아 채운다.
 *  - 조회: 그 회원의 가장 최근 LOGIN 시각을 loginAt으로, 그 이후의 가장 최근 LOGOUT 시각을 logoutAt으로 돌려준다.
 */
public class LoginHistoryDao implements LoginHistoryRepository {
    //로그인(logoutAt == null) 또는 로그아웃(logoutAt != null) 기록 추가. 존재하지 않는 회원이면 아무것도 저장하지 않는다.
    @Override
    public void storeLoginTime(LoginHistory loginHistory) {
        boolean logout = loginHistory.getLogoutAt() != null;
        LocalDateTime time = logout ? loginHistory.getLogoutAt() : loginHistory.getLoginAt();
        String sql = "INSERT INTO login_history (user_id, login_id, type, created_at) SELECT user_id, login_id, ?, COALESCE(?, CURRENT_TIMESTAMP) FROM users WHERE user_id = ?";
        
        try (Connection conn = DBConfig.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, logout ? "LOGOUT" : "LOGIN");
            
            if (time == null) {
                pstmt.setNull(2, Types.TIMESTAMP);
            }
            else {
                pstmt.setTimestamp(2, Timestamp.valueOf(time));
            }
            
            pstmt.setLong(3, loginHistory.getUserId());
            pstmt.executeUpdate();
        }
        catch (SQLException e) {
            throw new DaoException("로그인 기록 저장 실패", e);
        }
    }

    /** 이 회원의 가장 최근 로그인 기록. 로그인한 적이 없으면 null */
    @Override
    public LoginHistory findbyId(long userId) {
        String loginSql = "SELECT created_at FROM login_history WHERE user_id = ? AND type = 'LOGIN' ORDER BY created_at DESC, history_id DESC LIMIT 1";
        String logoutSql = "SELECT created_at FROM login_history WHERE user_id = ? AND type = 'LOGOUT' AND created_at >= ? ORDER BY created_at DESC, history_id DESC LIMIT 1";
        
        try (Connection conn = DBConfig.connect()) {
            Timestamp loginAt;
            
            try (PreparedStatement pstmt = conn.prepareStatement(loginSql)) {
                pstmt.setLong(1, userId);
                
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (!rs.next()) {
                        return null;
                    }
                    
                    loginAt = rs.getTimestamp("created_at");
                }
            }
            
            Timestamp logoutAt = null;
            
            try (PreparedStatement pstmt = conn.prepareStatement(logoutSql)) {
                pstmt.setLong(1, userId);
                pstmt.setTimestamp(2, loginAt);
                
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        logoutAt = rs.getTimestamp("created_at");
                    }
                }
            }
            
            return new LoginHistory(userId, loginAt.toLocalDateTime(), logoutAt == null ? null : logoutAt.toLocalDateTime());
        }
        catch (SQLException e) {
            throw new DaoException("로그인 기록 조회 실패", e);
        }
    }
}