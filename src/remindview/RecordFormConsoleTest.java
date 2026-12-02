package remindview;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.Executor;
import java.util.function.LongConsumer;
import java.util.function.LongSupplier;

import remindview.client.NetworkClient;
import remindview.controller.AuthApi;
import remindview.controller.NetworkAuthApi;
import remindview.controller.NetworkRecordApi;
import remindview.controller.RecordApi;
import remindview.controller.RecordFormController;
import remindview.domain.ContentRecord;
import remindview.domain.User;
import remindview.protocol.Response;
import remindview.view.RecordFormConsoleView;

public class RecordFormConsoleTest {

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in);
             NetworkClient client = new NetworkClient("127.0.0.1", 9999)) {

            // 1. 실제 서버에 로그인해 회원 ID를 받는다.
            AuthApi authApi = new NetworkAuthApi(client);

            System.out.print("로그인 아이디: ");
            String loginId = scanner.nextLine();

            System.out.print("비밀번호: ");
            String password = scanner.nextLine();

            Response loginResponse = authApi.login(loginId, password);

            if (!loginResponse.isSuccess()) {
                System.out.println("[로그인 실패] "
                        + loginResponse.getMessage());
                return;
            }

            if (!(loginResponse.getData() instanceof User)) {
                System.out.println("[오류] 로그인 응답에 회원 정보가 없습니다.");
                return;
            }

            User user = (User) loginResponse.getData();
            final long userId = user.getUserId();

            System.out.println("[로그인 성공] 회원 ID: " + userId);

            // 2. 가짜 API가 아닌 실제 서버 요청용 API
            final RecordApi recordApi = new NetworkRecordApi(client);
            final RecordFormConsoleView view =
                    new RecordFormConsoleView(scanner);

            // 콘솔에서는 요청을 순서대로 바로 실행한다.
            Executor directExecutor = new Executor() {
                @Override
                public void execute(Runnable task) {
                    task.run();
                }
            };

            // 3. 콘솔뷰와 기록 컨트롤러 연결
            final RecordFormController controller =
                    new RecordFormController(
                            view,
                            recordApi,
                            directExecutor,
                            directExecutor,

                            new LongSupplier() {
                                @Override
                                public long getAsLong() {
                                    return userId;
                                }
                            },

                            new Runnable() {
                                @Override
                                public void run() {
                                    view.inputAndSubmit();
                                }
                            },

                            new Runnable() {
                                @Override
                                public void run() {
                                    System.out.println(
                                            "\n저장 완료. 공개 기록 목록을 확인합니다.");

                                    try {
                                        Response response =
                                                recordApi.getSharedRecords();

                                        if (!response.isSuccess()) {
                                            view.showError(
                                                    response.getMessage());
                                            return;
                                        }

                                        if (response.getData()
                                                instanceof List<?>) {
                                            for (Object item :
                                                    (List<?>) response.getData()) {
                                                if (item instanceof ContentRecord) {
                                                    ContentRecord record =
                                                            (ContentRecord) item;

                                                    System.out.println(
                                                            "기록 ID "
                                                            + record.getRecordId()
                                                            + " | "
                                                            + record.getTitle());
                                                }
                                            }
                                        }
                                    } catch (IOException e) {
                                        view.showError(
                                                "기록 목록을 불러오지 못했습니다.");
                                    }
                                }
                            },

                            new Runnable() {
                                @Override
                                public void run() {
                                    System.out.println(
                                            "취소했습니다. 메뉴로 돌아갑니다.");
                                }
                            }
                    );

            view.setBeginCreateAction(new Runnable() {
                @Override
                public void run() {
                    controller.beginCreate();
                }
            });

            view.setBeginEditAction(new LongConsumer() {
                @Override
                public void accept(long recordId) {
                    controller.beginEdit(recordId);
                }
            });

            // 4. 모든 동작을 연결한 다음 콘솔 메뉴 시작
            view.start();

        } catch (IOException e) {
            System.out.println(
                    "[연결 오류] 서버에 연결할 수 없거나 통신이 끊어졌습니다.");
            System.out.println(e.getMessage());
        }
    }
}