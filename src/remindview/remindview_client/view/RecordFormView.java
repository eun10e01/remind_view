package remindview.remindview_client.view;

public interface RecordFormView {
    // 사용자가 입력한 값 읽기
    String getYoutubeUrl();
    String getRecordTitle();
    String getRecordContent();
    boolean isShared();

    // 버튼을 눌렀을 때 실행할 동작 연결
    void setSaveAction(Runnable action);
    void setCancelAction(Runnable action);

    // 작성 화면을 열 때 입력칸 비우기
    void clearForm();

    // 수정 화면을 열 때 기존 기록 채우기
    void setFormData(String youtubeUrl, String title,String content, boolean shared);
    
    void setBusy(boolean busy);

    // 처리 결과 표시
    void showMessage(String message);
    void showError(String message);
}