package remindview.view;

import java.util.Scanner;
import java.util.function.LongConsumer;

public class RecordFormConsoleView implements RecordFormView {

    private final Scanner scanner;

    private String youtubeUrl = "";
    private String recordTitle = "";
    private String recordContent = "";
    private boolean shared = true;

    private Runnable saveAction;
    private Runnable cancelAction;
    private Runnable beginCreateAction;
    private LongConsumer beginEditAction;

    public RecordFormConsoleView(Scanner scanner) {
        this.scanner = scanner;
    }

    // 콘솔 메뉴에서 새 기록 작성을 선택했을 때 실행할 동작
    public void setBeginCreateAction(Runnable action) {
        beginCreateAction = action;
    }

    // 콘솔 메뉴에서 수정할 기록 ID를 입력했을 때 실행할 동작
    public void setBeginEditAction(LongConsumer action) {
        beginEditAction = action;
    }

    public void start() {
        if (saveAction == null || cancelAction == null
                || beginCreateAction == null || beginEditAction == null) {
            throw new IllegalStateException(
                    "Controller와 콘솔 메뉴 동작을 연결한 후 start()를 호출해 주세요.");
        }

        while (true) {
            System.out.println("\n=== 기록 작성 · 수정 테스트 ===");
            System.out.println("1. 새 기록 작성");
            System.out.println("2. 기존 기록 수정");
            System.out.println("0. 종료");
            System.out.print("선택: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    beginCreateAction.run();
                    break;

                case "2":
                    System.out.print("수정할 기록 ID: ");
                    try {
                        long recordId =Long.parseLong(scanner.nextLine().trim());

                        if (recordId <= 0) {
                            showError("0보다 큰 기록 ID를 입력해 주세요.");
                            break;
                        }

                        beginEditAction.accept(recordId);
                    } catch (NumberFormatException e) {
                        showError("숫자로 된 기록 ID를 입력해 주세요.");
                    }
                    break;

                case "0":
                    return;

                default:
                    showError("메뉴 번호를 다시 입력해 주세요.");
            }
        }
    }

    /*
     * 작성 준비 또는 기존 기록 조회가 끝난 후 호출한다.
     * 입력을 마치면 Controller가 연결한 saveAction을 실행한다.
     */
    public void inputAndSubmit() {
        System.out.println("\n값을 입력해 주세요.");
        System.out.println("수정할 때 빈칸으로 두면 기존 값을 유지합니다.");

        System.out.print("YouTube URL [" + youtubeUrl + "]: ");
        String input = scanner.nextLine();
        if (!input.trim().isEmpty()) {
            youtubeUrl = input.trim();
        }

        System.out.print("제목 [" + recordTitle + "]: ");
        input = scanner.nextLine();
        if (!input.trim().isEmpty()) {
            recordTitle = input.trim();
        }

        System.out.print("내용 [" + recordContent + "]: ");
        input = scanner.nextLine();
        if (!input.trim().isEmpty()) {
            recordContent = input;
        }

        while (true) {
            System.out.print("공개 설정 (1. 공개 / 2. 비공개)" + " [현재: " + (shared ? "공개" : "비공개") + "]: ");
            input = scanner.nextLine().trim();

            if (input.isEmpty()) {
                break;
            } else if ("1".equals(input)) {
                shared = true;
                break;
            } else if ("2".equals(input)) {
                shared = false;
                break;
            } else {
                showError("1 또는 2를 입력해 주세요.");
            }
        }

        while (true) {
            System.out.print("1. 저장 / 0. 취소: ");
            String choice = scanner.nextLine().trim();

            if ("1".equals(choice)) {
                saveAction.run();
                return;
            } else if ("0".equals(choice)) {
                cancelAction.run();
                return;
            } else {
                showError("1 또는 0을 입력해 주세요.");
            }
        }
    }

    @Override
    public String getYoutubeUrl() {
        return youtubeUrl;
    }

    @Override
    public String getRecordTitle() {
        return recordTitle;
    }

    @Override
    public String getRecordContent() {
        return recordContent;
    }

    @Override
    public boolean isShared() {
        return shared;
    }

    @Override
    public void setSaveAction(Runnable action) {
        saveAction = action;
    }

    @Override
    public void setCancelAction(Runnable action) {
        cancelAction = action;
    }

    @Override
    public void clearForm() {
        youtubeUrl = "";
        recordTitle = "";
        recordContent = "";
        shared = true;
    }

    @Override
    public void setFormData(String youtubeUrl, String title,String content, boolean shared) {
        this.youtubeUrl = youtubeUrl == null ? "" : youtubeUrl;
        this.recordTitle = title == null ? "" : title;
        this.recordContent = content == null ? "" : content;
        this.shared = shared;
    }
    
    @Override
    public void setBusy(boolean busy) {
        // 콘솔에는 비활성화할 버튼이 없음
    }
    
    @Override
    public void showMessage(String message) {
        System.out.println("[안내] " + message);
    }

    @Override
    public void showError(String message) {
        System.out.println("[오류] " + message);
    }
}