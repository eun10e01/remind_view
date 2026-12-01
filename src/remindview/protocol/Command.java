package remindview.protocol;

/**
 * 클라이언트가 서버에 보낼 수 있는 명령 이름 목록.
 * 클라이언트·서버 모두 이 상수를 사용해서 오타로 인한 오류를 막는다.
 *
 * 각 명령 옆에 "보내는 값(params)"과 "돌려받는 값(data)"을 적어 둔다.
 * 클라이언트는 이 설명대로 Request를 만들면 된다.
 *   예) new Request(Command.TOGGLE_LIKE).put("userId", 1L).put("recordId", 5L)
 * 숫자 값(userId, recordId, commentId)은 long(또는 숫자 문자열)으로 보낸다.
 */
public final class Command {

    private Command() { }

    /** 서버 연결 확인용. params: 없음 → message: "PONG" */
    public static final String PING = "PING";

    // ===== 회원 =====

    /** 회원가입. params: loginId, password, nickname */
    public static final String REGISTER = "REGISTER";

    /** 로그인. params: loginId, password → data: User (비밀번호는 비어 있음) */
    public static final String LOGIN = "LOGIN";

    /** 로그아웃. params: userId */
    public static final String LOGOUT = "LOGOUT";
    
    /** 사용자 정보. params: userId → data: User (비밀번호 제외) */
    public static final String GET_USER = "GET_USER";

    // ===== 기록 =====

    /** 기록 작성. params: userId, youtubeUrl, title, content, isShared(true/false) */
    public static final String CREATE_RECORD = "CREATE_RECORD";

    /** 기록 1개 조회. params: recordId → data: ContentRecord */
    public static final String GET_RECORD = "GET_RECORD";

    /** 전체 공개 기록 목록(최신순). params: 없음 → data: List<ContentRecord> */
    public static final String GET_SHARED_RECORDS = "GET_SHARED_RECORDS";
    
    /** 공개 기록 검색. params: keyword → data: List<ContentRecord> */
    public static final String SEARCH_SHARED_RECORDS = "SEARCH_SHARED_RECORDS";
    
    /** 내 기록 목록. params: userId → data: List<ContentRecord> */
    public static final String GET_MY_RECORDS = "GET_MY_RECORDS";

    /** 기록 수정(작성자만). params: recordId, userId(로그인한 회원), youtubeUrl, title, content, isShared */
    public static final String UPDATE_RECORD = "UPDATE_RECORD";

    /** 기록 삭제(작성자만). params: recordId, userId(로그인한 회원) */
    public static final String DELETE_RECORD = "DELETE_RECORD";
    
    /** 사용자 공개 기록. params: userId → data: List<ContentRecord> */
    public static final String GET_USER_SHARED_RECORDS = "GET_USER_SHARED_RECORDS";

    // ===== 댓글 =====

    /** 댓글 작성. params: userId, recordId, content */
    public static final String ADD_COMMENT = "ADD_COMMENT";

    /** 기록의 댓글 목록(작성 순서). params: recordId → data: List<Comment> */
    public static final String GET_COMMENTS = "GET_COMMENTS";

    /** 댓글 수정(작성자만). params: commentId, userId(로그인한 회원), content */
    public static final String UPDATE_COMMENT = "UPDATE_COMMENT";

    /** 댓글 삭제(작성자만). params: commentId, userId(로그인한 회원) */
    public static final String DELETE_COMMENT = "DELETE_COMMENT";

    // ===== 좋아요 =====

    /** 좋아요 토글. params: userId, recordId → data: Boolean (true=좋아요 등록, false=취소) */
    public static final String TOGGLE_LIKE = "TOGGLE_LIKE";

    /** 좋아요 개수. params: recordId → data: Integer */
    public static final String GET_LIKE_COUNT = "GET_LIKE_COUNT";
    
    /** 좋아요 여부. params: userId, recordId → data: Boolean */
    public static final String IS_LIKED = "IS_LIKED";

    // ===== 스크랩 =====

    /** 스크랩 토글. params: userId, recordId → data: Boolean (true=스크랩 등록, false=취소) */
    public static final String TOGGLE_SCRAP = "TOGGLE_SCRAP";

    /** 스크랩 여부. params: userId, recordId → data: Boolean */
    public static final String IS_SCRAPPED = "IS_SCRAPPED";

    /** 내가 스크랩한 기록 목록. params: userId → data: List<ContentRecord> */
    public static final String GET_SCRAPPED_RECORDS = "GET_SCRAPPED_RECORDS";

    // ===== 팔로우 =====

    /** 아이디로 프로필 검색. params: loginId → data: User (비밀번호는 비어 있음) */
    public static final String SEARCH_PROFILE = "SEARCH_PROFILE";

    /** 팔로우(상대에게 알림이 간다). params: followerId(나), followingId(상대) */
    public static final String FOLLOW = "FOLLOW";

    /** 언팔로우. params: followerId(나), followingId(상대) */
    public static final String UNFOLLOW = "UNFOLLOW";

    /** 내가 팔로우하는 사람 목록. params: userId → data: List<Follow> */
    public static final String GET_FOLLOWING = "GET_FOLLOWING";

    /** 나를 팔로우하는 사람 목록. params: userId → data: List<Follow> */
    public static final String GET_FOLLOWERS = "GET_FOLLOWERS";

    // ===== 알림 =====

    /** 내가 받은 알림 목록. params: userId → data: List<Notification> */
    public static final String GET_NOTIFICATIONS = "GET_NOTIFICATIONS";
}
