package remindview.view;

import java.util.List;
import java.util.Scanner;
import java.util.function.LongConsumer;

import remindview.domain.ContentRecord;

public class MainRecordConsoleView implements MainRecordView {

    private final Scanner scanner;

    private String keyword = "";
    private Runnable searchAction;
    private LongConsumer recordSelectedAction;

    public MainRecordConsoleView(Scanner scanner) {
        this.scanner = scanner;
    }

    public void start(Runnable loadRecordsAction) {
        if (searchAction == null || recordSelectedAction == null) {
            throw new IllegalStateException(
                    "Controller를 연결한 후 start()를 호출해 주세요.");
        }

        while (true) {
            System.out.println("\n1. 공개 글 목록");
            System.out.println("2. 검색");
            System.out.println("3. 기록 ID 선택");
            System.out.println("0. 종료");
            System.out.print("선택: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                
            	case "1":
                    loadRecordsAction.run();
                    break;

                case "2":
                    System.out.print("검색어: ");
                    keyword = scanner.nextLine();
                    searchAction.run();
                    break;

                case "3":
                    System.out.print("기록 ID: ");
                    try {
                        long recordId =
                                Long.parseLong(scanner.nextLine().trim());
                        recordSelectedAction.accept(recordId);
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

    @Override
    public String getKeyword() {
        return keyword;
    }

    @Override
    public void setSearchAction(Runnable action) {
        searchAction = action;
    }

    @Override
    public void setRecordSelectedAction(LongConsumer action) {
        recordSelectedAction = action;
    }

    @Override
    public void showRecords(List<ContentRecord> records) {
        System.out.println("\n[공개 기록 목록]");
        for (ContentRecord record : records) {
            System.out.println(
                    "ID: " + record.getRecordId()
                    + " | 제목: " + record.getTitle()
                    + " | 작성자 ID: " + record.getUserId());
        }
    }

    @Override
    public void showEmptyMessage(String message) {
        System.out.println("[안내] " + message);
    }

    @Override
    public void showError(String message) {
        System.out.println("[오류] " + message);
    }
}