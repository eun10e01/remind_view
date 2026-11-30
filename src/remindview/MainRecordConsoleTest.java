package remindview;

import java.io.IOException;
import java.util.Scanner;
import java.util.concurrent.Executor;
import java.util.function.LongConsumer;

import remindview.client.NetworkClient;
import remindview.controller.MainRecordController;
import remindview.controller.NetworkRecordApi;
import remindview.controller.RecordApi;
import remindview.view.MainRecordConsoleView;

public class MainRecordConsoleTest {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        MainRecordConsoleView view = new MainRecordConsoleView(scanner);

        try (NetworkClient client = new NetworkClient("127.0.0.1", 9999)) {
            RecordApi recordApi = new NetworkRecordApi(client);

            // 콘솔에서는 요청과 결과 출력을 순서대로 실행
            Executor directExecutor = new Executor() {
                @Override
                public void execute(Runnable task) {
                    task.run();
                }
            };

            MainRecordController controller = new MainRecordController(view,recordApi,directExecutor,directExecutor,
                    new LongConsumer() {
                        @Override
                        public void accept(long recordId) {
                            System.out.println("[선택한 기록 ID] " + recordId);
                        }
                    }
            );

            // 메뉴 1을 선택하면 controller.loadRecords() 실행
            view.start(new Runnable() {
                @Override
                public void run() {
                    controller.loadRecords();
                }
            });

        } catch (IOException e) {
            view.showError("서버에 연결할 수 없거나 통신 중 오류가 발생했습니다.");
        }
    }
}