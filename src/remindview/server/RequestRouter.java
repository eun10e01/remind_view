package remindview.server;

import java.util.ArrayList;

import remindview.domain.Notification;
import remindview.domain.User;
import remindview.protocol.Command;
import remindview.protocol.Request;
import remindview.protocol.Response;
import remindview.service.CommentNService;
import remindview.service.CommentService;
import remindview.service.FollowNService;
import remindview.service.FollowService;
import remindview.service.NotificationService;
import remindview.service.LikeService;
import remindview.service.RecordService;
import remindview.service.ScrapService;
import remindview.service.UserService;
import remindview.util.DaoException;
import remindview.util.ServiceException;

/*
요청의 command를 보고 알맞은 처리로 넘겨 주는 분배기.
모든 ClientHandler 스레드가 하나를 같이 쓰므로, 상태를 필드에 저장하지 않는다.(아래 서비스 필드는 한 번 만들어 두고 읽기만 하는 객체들이다.)
명령 이름과 보내는 값(params)은 Command.java 설명을 참고한다.
기능을 추가할 때는 Command에 이름을 추가하고, 아래 switch에 case를 한 줄 추가하면 된다.
 */
public class RequestRouter {

    private final UserService userService;
    private final RecordService recordService;
    private final CommentService commentService;
    private final LikeService likeService;
    private final ScrapService scrapService;
    private final FollowService followService;
    private final FollowNService followNService;
    private final NotificationService notificationService;
    private final CommentNService commentNService;

    public RequestRouter(UserService userService, RecordService recordService,
                         CommentService commentService, LikeService likeService,
                         ScrapService scrapService, FollowService followService,
                         FollowNService followNService, NotificationService notificationService,
                         CommentNService commentNService) {
        this.userService = userService;
        this.recordService = recordService;
        this.commentService = commentService;
        this.likeService = likeService;
        this.scrapService = scrapService;
        this.followService = followService;
        this.followNService = followNService;
        this.notificationService = notificationService;
        this.commentNService = commentNService;
    }

    public Response route(Request request) {
        try {
            switch (request.getCommand()) {
                case Command.PING:
                    return Response.ok("PONG", null);

                //회원
                case Command.REGISTER:
                    userService.signup(new User(0,
                            request.getString("loginId"),
                            request.getString("password"),
                            request.getString("nickname")));
                    return Response.ok("회원가입이 완료되었습니다.", null);

                case Command.LOGIN: {
                    User user = userService.login(
                            request.getString("loginId"),
                            request.getString("password"));
                    //비밀번호는 클라이언트에 보내지 않는다
                    User safeUser = new User(user.getUserId(), user.getLoginId(), null, user.getNickname());
                    return Response.ok("로그인되었습니다.", safeUser);
                }

                case Command.LOGOUT:
                    userService.logout(getLong(request, "userId"));
                    return Response.ok("로그아웃되었습니다.", null);
                    
                case Command.GET_USER: {
                    User user = userService.getUser(
                            getLong(request, "userId"));

                    User safeUser = new User(
                            user.getUserId(),
                            user.getLoginId(),
                            null,
                            user.getNickname());

                    return Response.ok(safeUser);
                }

                // ===== 기록 =====
                case Command.CREATE_RECORD:
                    recordService.createRecord(
                            getLong(request, "userId"),
                            request.getString("youtubeUrl"),
                            request.getString("title"),
                            request.getString("content"),
                            getBoolean(request, "isShared"));
                    return Response.ok("기록이 저장되었습니다.", null);

                case Command.GET_RECORD:
                    return Response.ok(recordService.getRecord(getLong(request, "recordId")));

                case Command.GET_SHARED_RECORDS:
                    return Response.ok(new ArrayList<>(recordService.getSharedRecords()));
                
                case Command.SEARCH_SHARED_RECORDS:
                    return Response.ok(new ArrayList<>(
                            recordService.searchSharedRecords(request.getString("keyword"))));
                    
                case Command.GET_MY_RECORDS:
                    return Response.ok(new ArrayList<>(
                            recordService.getMyRecords(
                                    getLong(request, "userId"))));
                    
                case Command.UPDATE_RECORD:
                    recordService.updateRecord(
                            getLong(request, "recordId"),
                            getLong(request, "userId"),
                            request.getString("youtubeUrl"),
                            request.getString("title"),
                            request.getString("content"),
                            getBoolean(request, "isShared"));
                    return Response.ok("기록이 수정되었습니다.", null);

                case Command.DELETE_RECORD:
                    recordService.deleteRecord(
                            getLong(request, "recordId"),
                            getLong(request, "userId"));
                    return Response.ok("기록이 삭제되었습니다.", null);
                    
                case Command.GET_USER_SHARED_RECORDS:
                    return Response.ok(new ArrayList<>(
                            recordService.getUserSharedRecords(
                                    getLong(request, "userId"))));

                //댓글
                case Command.ADD_COMMENT: {
                    long userId = getLong(request, "userId");
                    long recordId = getLong(request, "recordId");
                    commentService.addComment(userId, recordId, request.getString("content"));
                    //댓글은 이미 저장됐으므로, 알림 저장이 실패해도 댓글 결과는 성공으로 돌려준다
                    try {
                        long ownerId = recordService.getRecord(recordId).getUserId();
                        //내 기록에 내가 단 댓글은 알림을 만들지 않는다
                        if (ownerId != userId) {
                            commentNService.createCommentNotification(0, userId, ownerId, recordId);
                        }
                    } catch (RuntimeException e) {
                        System.err.println("[알림 생성 실패] " + e.getMessage());
                    }
                    return Response.ok("댓글이 등록되었습니다.", null);
                }

                case Command.GET_COMMENTS:
                    return Response.ok(new ArrayList<>(
                            commentService.getCommentsByRecordId(getLong(request, "recordId"))));

                case Command.UPDATE_COMMENT:
                    commentService.updateComment(
                            getLong(request, "commentId"),
                            getLong(request, "userId"),
                            request.getString("content"));
                    return Response.ok("댓글이 수정되었습니다.", null);

                case Command.DELETE_COMMENT:
                    commentService.deleteComment(
                            getLong(request, "commentId"),
                            getLong(request, "userId"));
                    return Response.ok("댓글이 삭제되었습니다.", null);

                //좋아요
                case Command.TOGGLE_LIKE: {
                    boolean liked = likeService.toggleLike(
                            getLong(request, "userId"),
                            getLong(request, "recordId"));
                    return Response.ok(liked ? "좋아요를 눌렀습니다." : "좋아요를 취소했습니다.", liked);
                }

                case Command.GET_LIKE_COUNT:
                    return Response.ok(likeService.getLikeCount(getLong(request, "recordId")));

                    
                case Command.IS_LIKED:
                    return Response.ok(likeService.isLiked( getLong(request, "userId"), getLong(request, "recordId")));

                // ===== 스크랩 =====
                case Command.TOGGLE_SCRAP: {
                    boolean scrapped = scrapService.toggleScrap(
                            getLong(request, "userId"),
                            getLong(request, "recordId"));
                    return Response.ok(scrapped ? "스크랩했습니다." : "스크랩을 취소했습니다.", scrapped);
                }

                case Command.IS_SCRAPPED:
                    return Response.ok(scrapService.isScrapped(
                            getLong(request, "userId"),
                            getLong(request, "recordId")));

                case Command.GET_SCRAPPED_RECORDS:
                    return Response.ok(new ArrayList<>(
                            scrapService.getScrappedRecord(getLong(request, "userId"))));

                //팔로우
                case Command.SEARCH_PROFILE: {
                    User found = followService.searchProfile(request.getString("loginId"));
                    //비밀번호는 클라이언트에 보내지 않는다
                    return Response.ok(new User(found.getUserId(), found.getLoginId(), null, found.getNickname()));
                }

                case Command.FOLLOW: {
                    long followerId = getLong(request, "followerId");
                    long followingId = getLong(request, "followingId");
                    if (followerId == followingId) {
                        throw new ServiceException("자기 자신은 팔로우할 수 없습니다.");
                    }
                    followService.follow(followerId, followingId);
                    //팔로우는 이미 저장됐으므로, 알림 저장이 실패해도 팔로우 결과는 성공으로 돌려준다
                    try {
                        followNService.createFollowNotification(0, followerId, followingId);
                    } catch (RuntimeException e) {
                        System.err.println("[알림 생성 실패] " + e.getMessage());
                    }
                    return Response.ok("팔로우했습니다.", null);
                }

                case Command.UNFOLLOW:
                    followService.unfollow(
                            getLong(request, "followerId"),
                            getLong(request, "followingId"));
                    return Response.ok("팔로우를 취소했습니다.", null);

                case Command.GET_FOLLOWING:
                    return Response.ok(new ArrayList<>(
                            followService.searchFollowing(getLong(request, "userId"))));

                case Command.GET_FOLLOWERS:
                    return Response.ok(new ArrayList<>(
                            followService.searchFollower(getLong(request, "userId"))));

                //알림
                case Command.GET_NOTIFICATIONS:
                    return Response.ok(new ArrayList<>(
                            notificationService.getNotificationsByReceiver(getLong(request, "userId"))));

                case Command.READ_NOTIFICATION: {
                    long notificationId = getLong(request, "notificationId");
                    long userId = getLong(request, "userId");
                    //남의 알림을 읽음 처리하지 못하게, 이 회원의 알림 목록에 있는지 먼저 확인한다
                    boolean isMine = notificationService.getNotificationsByReceiver(userId)
                            .stream()
                            .anyMatch(n -> n.getNotificationId() == notificationId);
                    if (!isMine) {
                        throw new ServiceException("본인의 알림이 아닙니다.");
                    }
                    Notification read = notificationService.readAndNavigate(notificationId);
                    return Response.ok(read);
                }

                default:
                    return Response.fail("알 수 없는 요청입니다: " + request.getCommand());
            }
        } catch (ServiceException e) {
            //사용자에게 보여줘도 되는 메시지
            return Response.fail(e.getMessage());
        } catch (IllegalArgumentException e) {
            //기록·댓글 내용이 비어 있는 경우처럼 도메인 클래스가 던지는 입력 오류
            return Response.fail(e.getMessage());
        } catch (DaoException e) {
            //DB 오류 내용은 서버 로그에만 남기고, 클라이언트에는 일반 문구만 보낸다
            System.err.println("[DB 오류] " + e.getMessage());
            return Response.fail("서버에서 오류가 발생했습니다. 잠시 후 다시 시도해 주세요.");
        } catch (RuntimeException e) {
            //예상하지 못한 오류가 나도 이 클라이언트의 연결이 끊어지지 않도록 막는다
            e.printStackTrace();
            return Response.fail("서버에서 오류가 발생했습니다. 잠시 후 다시 시도해 주세요.");
        }
    }

    //요청 값을 long으로 꺼낸다. 없거나 숫자가 아니면 ServiceException
    private static long getLong(Request request, String key) {
        Object value = request.get(key);
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        try {
            return Long.parseLong(String.valueOf(value));
        } catch (NumberFormatException e) {
            throw new ServiceException("잘못된 요청입니다: " + key);
        }
    }

    //요청 값을 boolean으로 꺼낸다. 없거나 true/false가 아니면 ServiceException
    private static boolean getBoolean(Request request, String key) {
        Object value = request.get(key);
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        String text = value == null ? "" : value.toString();
        if (text.equalsIgnoreCase("true")) {
            return true;
        }
        if (text.equalsIgnoreCase("false")) {
            return false;
        }
        throw new ServiceException("잘못된 요청입니다: " + key);
    }
}