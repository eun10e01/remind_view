package remindview;

import java.io.IOException;
import java.util.Scanner;
import java.util.concurrent.Executor;
import java.util.function.LongConsumer;
import java.util.function.LongSupplier;

import remindview.client.NetworkClient;
import remindview.controller.AuthApi;
import remindview.controller.CommentApi;
import remindview.controller.NetworkAuthApi;
import remindview.controller.NetworkCommentApi;
import remindview.controller.NetworkReactionApi;
import remindview.controller.NetworkRecordApi;
import remindview.controller.ReactionApi;
import remindview.controller.RecordApi;
import remindview.controller.RecordDetailController;
import remindview.domain.ContentRecord;
import remindview.domain.User;
import remindview.protocol.Response;
import remindview.view.RecordDetailConsoleView;

public class RecordDetailConsoleTest {

    public static void main(String[] args) {
        final Scanner scanner = new Scanner(System.in);

        try (NetworkClient client =
                new NetworkClient("127.0.0.1", 9999)) {

            AuthApi authApi = new NetworkAuthApi(client);

            System.out.print("로그인 ID: ");
            String loginId = scanner.nextLine().trim();

            System.out.print("비밀번호: ");
            String password = scanner.nextLine();

            Response loginResponse =
                    authApi.login(loginId, password);

            if (loginResponse == null
                    || !loginResponse.isSuccess()) {
                if (loginResponse == null) {
                    System.out.println(
                            "[오류] 서버 응답이 없습니다.");
                } else {
                    System.out.println(
                            "[오류] " + loginResponse.getMessage());
                }
                return;
            }

            if (!(loginResponse.getData()
                    instanceof User)) {
                System.out.println(
                        "[오류] 로그인 응답 형식이 올바르지 않습니다.");
                return;
            }

            User user = (User) loginResponse.getData();
            final long userId = user.getUserId();

            System.out.println(
                    "[안내] " + user.getNickname()
                    + "님으로 로그인했습니다.");

            final RecordApi recordApi =
                    new NetworkRecordApi(client);

            CommentApi commentApi =
                    new NetworkCommentApi(client);

            ReactionApi reactionApi =
                    new NetworkReactionApi(client);

            final RecordDetailConsoleView view =
                    new RecordDetailConsoleView(scanner);

            /*
             * 콘솔에서는 요청 결과를 출력한 뒤 다음 입력을 받아야 하므로
             * 전달받은 작업을 그 자리에서 순서대로 실행한다.
             */
            Executor directExecutor = new Executor() {
                @Override
                public void execute(Runnable task) {
                    task.run();
                }
            };

            final RecordDetailController[] controllerHolder =
                    new RecordDetailController[1];

            controllerHolder[0] =
                    new RecordDetailController(
                            view,
                            recordApi,
                            commentApi,
                            reactionApi,
                            directExecutor,
                            directExecutor,

                            new LongSupplier() {
                                @Override
                                public long getAsLong() {
                                    return userId;
                                }
                            },

                            new LongConsumer() {
                                @Override
                                public void accept(
                                        long recordId) {
                                    editRecordForTest(
                                            scanner,
                                            recordApi,
                                            controllerHolder[0],
                                            recordId,
                                            userId);
                                }
                            },

                            new Runnable() {
                                @Override
                                public void run() {
                                    // 콘솔에는 전환할 화면이 없다.
                                }
                            },

                            new Runnable() {
                                @Override
                                public void run() {
                                    System.out.println(
                                            "[안내] 기록이 삭제되었습니다.");
                                    System.out.println(
                                            "다른 기록 ID를 입력해 조회할 수 있습니다.");
                                }
                            }
                    );

            view.setOpenRecordAction(
                    new LongConsumer() {
                        @Override
                        public void accept(long recordId) {
                            controllerHolder[0].open(recordId);
                        }
                    });

            view.start();

        } catch (IOException e) {
            System.out.println(
                    "[오류] 서버에 연결하거나 통신할 수 없습니다.");
            System.out.println(
                    "서버 실행 상태와 주소·포트를 확인해 주세요.");
        }
    }

    /*
     * 실제 Swing 프로그램에서는 수정 버튼을 누르면 UI-04로 이동한다.
     * 이 테스트에서는 UI-04 대신 콘솔에서 값을 입력받아
     * 동일한 UPDATE_RECORD 요청을 보내도록 한다.
     */
    private static void editRecordForTest(
            Scanner scanner,
            RecordApi recordApi,
            RecordDetailController controller,
            long recordId,
            long userId) {

        try {
            Response getResponse =
                    recordApi.getRecord(recordId);

            if (getResponse == null
                    || !getResponse.isSuccess()
                    || !(getResponse.getData()
                            instanceof ContentRecord)) {
                System.out.println(
                        "[오류] 수정할 기록을 조회하지 못했습니다.");
                return;
            }

            ContentRecord record =
                    (ContentRecord) getResponse.getData();

            if (record.getUserId() != userId) {
                System.out.println(
                        "[오류] 내 기록만 수정할 수 있습니다.");
                return;
            }

            System.out.println(
                    "빈칸으로 두면 기존 값을 유지합니다.");

            System.out.print(
                    "YouTube URL ["
                    + record.getYoutubeUrl() + "]: ");
            String youtubeUrl = scanner.nextLine().trim();

            if (youtubeUrl.isEmpty()) {
                youtubeUrl = record.getYoutubeUrl();
            }

            System.out.print(
                    "제목 [" + record.getTitle() + "]: ");
            String title = scanner.nextLine().trim();

            if (title.isEmpty()) {
                title = record.getTitle();
            }

            System.out.print(
                    "내용 [" + record.getContent() + "]: ");
            String content = scanner.nextLine().trim();

            if (content.isEmpty()) {
                content = record.getContent();
            }

            String currentShared;

            if (record.getIsShared()) {
                currentShared = "공개";
            } else {
                currentShared = "비공개";
            }

            System.out.print(
                    "공개 설정 (1. 공개 / 2. 비공개)"
                    + " [현재: " + currentShared + "]: ");

            String choice = scanner.nextLine().trim();
            boolean shared = record.getIsShared();

            if ("1".equals(choice)) {
                shared = true;
            } else if ("2".equals(choice)) {
                shared = false;
            } else if (!choice.isEmpty()) {
                System.out.println(
                        "[오류] 공개 설정은 1, 2 또는 빈칸을 입력해 주세요.");
                return;
            }

            Response updateResponse =
                    recordApi.updateRecord(
                            recordId,
                            userId,
                            youtubeUrl,
                            title,
                            content,
                            shared);

            if (updateResponse == null
                    || !updateResponse.isSuccess()) {
                if (updateResponse == null) {
                    System.out.println(
                            "[오류] 서버 응답이 없습니다.");
                } else {
                    System.out.println(
                            "[오류] "
                            + updateResponse.getMessage());
                }
                return;
            }

            System.out.println(
                    "[안내] " + updateResponse.getMessage());
            controller.open(recordId);

        } catch (IOException e) {
            System.out.println(
                    "[오류] 기록 수정 중 서버와 통신할 수 없습니다.");
        }
    }
}