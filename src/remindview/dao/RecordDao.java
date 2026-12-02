package remindview.dao;

import remindview.config.DBConfig;
import remindview.domain.ContentRecord;
import remindview.repository.RecordRepository;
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
 * RecordRepository의 JDBC 구현. content_records 테이블에 SQL을 실행한다.
 * 메소드를 부를 때마다 Connection을 새로 열고 닫는다 (멀티스레드에서 안전).
 *
 * 기록 삭제 시 댓글/좋아요/스크랩/알림은 DB의 ON DELETE CASCADE로 함께 지워진다.
 * updated_at은 DB가 UPDATE 때마다 자동으로 갱신한다.
 */
public class RecordDao implements RecordRepository {

	private static final String SELECT_COLUMNS =
	        "SELECT record_id, user_id, youtube_url, "
	        + "title, content, is_shared, created_at, updated_at, "
	        + "(SELECT u.nickname FROM users u "
	        + "WHERE u.user_id = content_records.user_id) "
	        + "AS author_nickname "
	        + "FROM content_records ";

    /** 기록 1개 조회. 없으면 Optional.empty() */
    @Override
    public Optional<ContentRecord> findById(long recordId) {
        String sql = SELECT_COLUMNS + "WHERE record_id = ?";
        try (Connection conn = DBConfig.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, recordId);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("기록 조회 실패", e);
        }
    }

    /** 특정 회원이 쓴 모든 기록 (공개/비공개 모두, 마이페이지용). 최신순 */
    @Override
    public List<ContentRecord> findByUserId(long userId) {
        String sql = SELECT_COLUMNS + "WHERE user_id = ? ORDER BY created_at DESC, record_id DESC";
        return queryList(sql, "회원별 기록 조회 실패", userId);
    }

    /** 특정 회원이 쓴 공개 기록만 (다른 회원 프로필용). 최신순 */
    @Override
    public List<ContentRecord> findSharedByUserId(long userId) {
        String sql = SELECT_COLUMNS
                + "WHERE user_id = ? AND is_shared = TRUE ORDER BY created_at DESC, record_id DESC";
        return queryList(sql, "회원별 공개 기록 조회 실패", userId);
    }

    /** 전체 회원의 공개 기록 (전체 기록 화면용). 최신순 */
    @Override
    public List<ContentRecord> findAllShared() {
        String sql = SELECT_COLUMNS + "WHERE is_shared = TRUE ORDER BY created_at DESC, record_id DESC";
        return queryList(sql, "전체 공개 기록 조회 실패");
    }

    /** 제목에 검색어가 들어간 공개 기록. 검색어가 비어 있으면 빈 목록 */
    @Override
    public List<ContentRecord> searchSharedByKeyword(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return new ArrayList<>();
        }
        // 검색어에 들어 있는 % _ 는 와일드카드가 아니라 글자 그대로 찾도록 ! 를 앞에 붙인다.
        String escaped = keyword.trim()
                .replace("!", "!!").replace("%", "!%").replace("_", "!_");
        String sql = SELECT_COLUMNS
                + "WHERE is_shared = TRUE AND title LIKE ? ESCAPE '!' "
                + "ORDER BY created_at DESC, record_id DESC";
        try (Connection conn = DBConfig.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, "%" + escaped + "%");
            return readAll(pstmt);
        } catch (SQLException e) {
            throw new DaoException("기록 검색 실패", e);
        }
    }

    /** 새 기록 저장. record_id, created_at, updated_at은 DB가 채운다. */
    @Override
    public void save(ContentRecord record) {
        String sql = "INSERT INTO content_records (user_id, youtube_url, title, content, is_shared) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConfig.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, record.getUserId());
            pstmt.setString(2, record.getYoutubeUrl());
            pstmt.setString(3, record.getTitle());
            pstmt.setString(4, record.getContent());
            pstmt.setBoolean(5, record.getIsShared());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("기록 저장 실패", e);
        }
    }

    /** 기록 수정 (주소/제목/내용/공개여부). 작성자(user_id)는 바꾸지 않는다. */
    @Override
    public void update(ContentRecord record) {
        String sql = "UPDATE content_records SET youtube_url = ?, title = ?, content = ?, is_shared = ? "
                + "WHERE record_id = ?";
        try (Connection conn = DBConfig.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, record.getYoutubeUrl());
            pstmt.setString(2, record.getTitle());
            pstmt.setString(3, record.getContent());
            pstmt.setBoolean(4, record.getIsShared());
            pstmt.setLong(5, record.getRecordId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("기록 수정 실패", e);
        }
    }

    /** 기록 삭제. 딸린 댓글/좋아요/스크랩/알림은 DB가 함께 지운다. */
    @Override
    public void delete(long recordId) {
        String sql = "DELETE FROM content_records WHERE record_id = ?";
        try (Connection conn = DBConfig.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, recordId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("기록 삭제 실패", e);
        }
    }

    // ---- 공통 부분 ----

    /** ? 가 하나인 SELECT 또는 없는 SELECT를 실행해 목록으로 돌려준다 */
    private List<ContentRecord> queryList(String sql, String errorMessage, long... params) {
        try (Connection conn = DBConfig.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                pstmt.setLong(i + 1, params[i]);
            }
            return readAll(pstmt);
        } catch (SQLException e) {
            throw new DaoException(errorMessage, e);
        }
    }

    private static List<ContentRecord> readAll(PreparedStatement pstmt) throws SQLException {
        List<ContentRecord> list = new ArrayList<>();
        try (ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    /** DB 한 줄 → ContentRecord (DB 조회용 생성자 사용) */
    private static ContentRecord mapRow(ResultSet rs)
            throws SQLException {

        ContentRecord record = new ContentRecord(
                rs.getLong("record_id"),
                rs.getLong("user_id"),
                rs.getString("youtube_url"),
                rs.getString("title"),
                rs.getString("content"),
                rs.getBoolean("is_shared"),
                toLocalDateTime(rs.getTimestamp("created_at")),
                toLocalDateTime(rs.getTimestamp("updated_at")));

        record.setAuthorNickname(
                rs.getString("author_nickname"));

        return record;
    }

    private static LocalDateTime toLocalDateTime(Timestamp ts) {
        return ts == null ? null : ts.toLocalDateTime();
    }
}
