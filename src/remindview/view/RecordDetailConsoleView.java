package remindview.view;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;
import java.util.function.LongConsumer;

import remindview.domain.Comment;
import remindview.domain.ContentRecord;

public class RecordDetailConsoleView implements RecordDetailView {

    private final Scanner scanner;

    private LongConsumer openRecordAction;
    private Runnable editRecordAction;
    private Runnable deleteRecordAction;
    private Runnable likeAction;
    private Runnable scrapAction;
    private Runnable addCommentAction;
    private LongConsumer editCommentAction;
    private LongConsumer deleteCommentAction;
    private Runnable authorAction;
    private Runnable backAction;

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy.MM.dd HH:mm");

    public RecordDetailConsoleView(Scanner scanner) {
        this.scanner = scanner;
    }

    public void setOpenRecordAction(LongConsumer action) {
        this.openRecordAction = action;
    }

    public void start() {
        if (openRecordAction == null
                || editRecordAction == null
                || deleteRecordAction == null
                || likeAction == null
                || scrapAction == null
                || addCommentAction == null
                || editCommentAction == null
                || deleteCommentAction == null) {
            throw new IllegalStateException(
                    "Controller와 메뉴 동작을 연결한 후 start()를 호출해 주세요.");
        }

        while (true) {
            System.out.println();
            System.out.println("=== UI-05 기록 상세 통합 테스트 ===");
            System.out.println("1. 기록 ID로 상세 조회");
            System.out.println("2. 좋아요 누르기 / 취소");
            System.out.println("3. 스크랩하기 / 취소");
            System.out.println("4. 댓글 등록");
            System.out.println("5. 내 댓글 수정");
            System.out.println("6. 내 댓글 삭제");
            System.out.println("7. 내 기록 수정");
            System.out.println("8. 내 기록 삭제");
            System.out.println("9. 작성자 프로필 보기");
            System.out.println("10. 메인으로");
            System.out.println("0. 종료");
            System.out.print("선택: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1": {
                    long recordId = readPositiveId("조회할 기록 ID: ");
                    if (recordId > 0) {
                        openRecordAction.accept(recordId);
                    }
                    break;
                }

                case "2":
                    likeAction.run();
                    break;

                case "3":
                    scrapAction.run();
                    break;

                case "4":
                    addCommentAction.run();
                    break;

                case "5": {
                    long commentId = readPositiveId("수정할 댓글 ID: ");
                    if (commentId > 0) {
                        editCommentAction.accept(commentId);
                    }
                    break;
                }

                case "6": {
                    long commentId = readPositiveId("삭제할 댓글 ID: ");
                    if (commentId > 0) {
                        deleteCommentAction.accept(commentId);
                    }
                    break;
                }

                case "7":
                    editRecordAction.run();
                    break;

                case "8":
                    deleteRecordAction.run();
                    break;
                    
                case "9":
                    if (authorAction != null) {
                        authorAction.run();
                    } else {
                        showMessage(
                                "콘솔 테스트에는 프로필 화면 이동이 연결되지 않았습니다.");
                    }
                    break;

                case "10":
                    if (backAction != null) {
                        backAction.run();
                    } else {
                        showMessage(
                                "콘솔 테스트에는 메인 화면 이동이 연결되지 않았습니다.");
                    }
                    break;

                case "0":
                    return;

                default:
                    showError("메뉴 번호를 다시 입력해 주세요.");
            }
        }
    }

    private long readPositiveId(String prompt) {
        System.out.print(prompt);

        try {
            long id = Long.parseLong(scanner.nextLine().trim());

            if (id <= 0) {
                showError("0보다 큰 ID를 입력해 주세요.");
                return -1;
            }

            return id;
        } catch (NumberFormatException e) {
            showError("숫자로 된 ID를 입력해 주세요.");
            return -1;
        }
    }

    @Override
    public void setEditRecordAction(Runnable action) {
        editRecordAction = action;
    }

    @Override
    public void setDeleteRecordAction(Runnable action) {
        deleteRecordAction = action;
    }

    @Override
    public void setLikeAction(Runnable action) {
        likeAction = action;
    }

    @Override
    public void setScrapAction(Runnable action) {
        scrapAction = action;
    }

    @Override
    public void setAddCommentAction(Runnable action) {
        addCommentAction = action;
    }

    @Override
    public void setEditCommentAction(LongConsumer action) {
        editCommentAction = action;
    }

    @Override
    public void setDeleteCommentAction(LongConsumer action) {
        deleteCommentAction = action;
    }

    @Override
    public void showRecord(
            ContentRecord record, boolean myRecord) {
        System.out.println();
        System.out.println("----- 기록 상세 -----");
        System.out.println("기록 ID: " + record.getRecordId());
        System.out.println("제목: " + record.getTitle());
        System.out.println(
                "작성자: " + record.getAuthorNickname());
        System.out.println("YouTube URL: "
                + record.getYoutubeUrl());
        System.out.println("내용: " + record.getContent());

        if (record.getIsShared()) {
            System.out.println("공개 설정: 공개");
        } else {
            System.out.println("공개 설정: 비공개");
        }

        if (myRecord) {
            System.out.println("내 기록: 수정·삭제 가능");
        } else {
            System.out.println("다른 사람의 기록");
        }
    }

    @Override
    public void showComments(
            List<Comment> comments, long loggedInUserId) {
        System.out.println();
        System.out.println("댓글(" + comments.size() + ")");

        if (comments.isEmpty()) {
            System.out.println("아직 댓글이 없습니다.");
            return;
        }

        for (Comment comment : comments) {
            System.out.println("--------------------");
            System.out.println(
                    "댓글 ID: " + comment.getCommentId());
            System.out.println(
                    "작성자: " + comment.getAuthorNickname());
            System.out.println(
                    "내용: " + comment.getContent());

            if (comment.getCreatedAt() != null) {
                System.out.println(
                        "작성 시각: "
                        + comment.getCreatedAt()
                                .format(DATE_FORMAT));
            }

            if (comment.getUserId() == loggedInUserId) {
                System.out.println("내 댓글: 수정·삭제 가능");
            }
        }
    }

    @Override
    public void showLikeState(boolean liked, int count) {
        String state;

        if (liked) {
            state = "누른 상태";
        } else {
            state = "누르지 않은 상태";
        }

        System.out.println(
                "좋아요: " + count + "개 / " + state);
    }

    @Override
    public void showScrapState(boolean scrapped) {
        if (scrapped) {
            System.out.println("스크랩: 등록된 상태");
        } else {
            System.out.println("스크랩: 등록되지 않은 상태");
        }
    }

    @Override
    public String getNewCommentContent() {
        System.out.print("등록할 댓글 내용: ");
        return scanner.nextLine();
    }

    @Override
    public void clearNewCommentContent() {
        // 콘솔은 입력값을 따로 보관하지 않으므로 지울 내용이 없다.
    }

    @Override
    public String askEditedComment(String currentContent) {
        System.out.println("현재 댓글: " + currentContent);
        System.out.print(
                "수정할 내용 (취소하려면 /cancel): ");

        String input = scanner.nextLine();

        if ("/cancel".equals(input.trim())) {
            return null;
        }

        return input;
    }

    @Override
    public boolean confirmDeleteRecord() {
        System.out.print(
                "이 기록을 삭제할까요? (y 입력 시 삭제): ");

        String answer = scanner.nextLine().trim();
        return "y".equalsIgnoreCase(answer);
    }

    @Override
    public boolean confirmDeleteComment() {
        System.out.print(
                "이 댓글을 삭제할까요? (y 입력 시 삭제): ");

        String answer = scanner.nextLine().trim();
        return "y".equalsIgnoreCase(answer);
    }

    @Override
    public void setBusy(boolean busy) {
        // 아래 실행 클래스는 요청을 순서대로 처리한다.
        // 따라서 Swing 버튼처럼 비활성화할 대상이 없다.
    }

    @Override
    public void showMessage(String message) {
        System.out.println("[안내] " + message);
    }

    @Override
    public void showError(String message) {
        System.out.println("[오류] " + message);
    }
    
    @Override
    public void setAuthorAction(Runnable action) {
        authorAction = action;
    }

    @Override
    public void setBackAction(Runnable action) {
        backAction = action;
    }
}