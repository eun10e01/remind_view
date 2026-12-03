package remindview.remindview_client.controller;

import java.io.IOException;
import java.util.concurrent.Executor;
import java.util.function.LongSupplier;

import remindview.remindview_client.api.RecordApi;
import remindview.remindview_client.view.RecordFormView;
import remindview.remindview_common.domain.ContentRecord;
import remindview.remindview_common.protocol.Response;

public class RecordFormController {
    private final RecordFormView view;
    private final RecordApi api;
    private final Executor networkExecutor;
    private final Executor viewExecutor;
    private final LongSupplier loggedInUserId;
    private final Runnable showForm;
    private final Runnable onSaved;
    private final Runnable onCanceled;

    //null: 새 기록 작성 / 값이 있음: 해당 ID의 기록 수정
    private Long editingRecordId;
    
    //이전 서버 응답이 늦게 도착한 경우 응답 무시를 위한 번호
    private int formVersion;
    
    //저장 요청 후 응답을 기다리는 중인지 확인.
    private boolean busy;

    public RecordFormController(RecordFormView view, RecordApi api, Executor networkExecutor, Executor viewExecutor, LongSupplier loggedInUserId, Runnable showForm, Runnable onSaved, Runnable onCanceled) {
        this.view = view;
        this.api = api;
        this.networkExecutor = networkExecutor;
        this.viewExecutor = viewExecutor;
        this.loggedInUserId = loggedInUserId;
        this.showForm = showForm;
        this.onSaved = onSaved;
        this.onCanceled = onCanceled;
        
        //저장 버튼 누르면 save()실행
        view.setSaveAction(() -> this.save());
        
        //취소 버튼 누르면 이전 요청 무시, id지움, 취소 후 화면 이동
        view.setCancelAction(() -> {
            formVersion++;
            editingRecordId = null;
            onCanceled.run();
        });
    }

    // 글 작성 버튼을 눌렀을 때
    public void beginCreate() {
    	//로그인 여부 확인
        if (loggedInUserId.getAsLong() <= 0) {
            view.showError("로그인 후 기록을 작성할 수 있습니다.");
            return;
        }

        formVersion++;
        editingRecordId = null;
        view.clearForm();
        showForm.run();
    }

    // 상세 화면의 수정 버튼을 눌렀을 때
    public void beginEdit(long recordId) {
        final long userId = loggedInUserId.getAsLong();
        
        //userId와 recordId 올바른지 확인
        if (userId <= 0 || recordId <= 0) {
            view.showError("수정할 기록이나 로그인 정보를 확인할 수 없습니다.");
            return;
        }

        final int requestedVersion = ++formVersion;

        networkExecutor.execute(() -> {
            try {
                // 서버에서 이 ID의 기존 기록을 가져온다.
                final Response response = api.getRecord(recordId);

                viewExecutor.execute(() -> {
                    if (requestedVersion != formVersion) return;

                    if (response == null || !response.isSuccess()) {
                        view.showError(response == null ? "서버 응답이 없습니다." : response.getMessage());
                        return;
                    }

                    if (!(response.getData() instanceof ContentRecord)) {
                        view.showError("기록 응답 형식이 올바르지 않습니다.");
                        return;
                    }

                    ContentRecord record = (ContentRecord) response.getData();

                    if (record.getUserId() != userId) {
                        view.showError("본인이 작성한 기록만 수정할 수 있습니다.");
                        return;
                    }

                    editingRecordId = recordId;
                    view.setFormData(record.getYoutubeUrl(),record.getTitle(), record.getContent(),record.getIsShared());
                    showForm.run();
                });

            }
            catch (IOException e) {
                viewExecutor.execute(() -> {
                    if (requestedVersion == formVersion) {
                        view.showError("서버와 통신할 수 없습니다.");
                    }
                });
            }
        });
    }

    //작성·수정 화면의 '저장' 버튼을 눌렀을 때-> 작성 및 수정 요청을 서버에 보냄
    private void save() {
        if (busy) return;

        final long userId = loggedInUserId.getAsLong();

        if (userId <= 0) {
            view.showError("다시 로그인해 주세요.");
            return;
        }

        //Swing 화면의 값은 화면 스레드에서 먼저 읽는다.
        final String youtubeUrl = view.getYoutubeUrl().trim();
        final String title = view.getRecordTitle().trim();
        final String content = view.getRecordContent().trim();
        final boolean isShared = view.isShared();

        final Long recordId = editingRecordId;
        final int requestedVersion = formVersion;

        if (youtubeUrl.isEmpty() || title.isEmpty() || content.isEmpty()) {
            view.showError("YouTube URL, 제목, 내용을 모두 입력해 주세요.");
            return;
        }

        busy = true;
        view.setBusy(true);

        networkExecutor.execute(() -> {
            try {
                final Response response;
                
                //새 기록 작성 요청
                if (recordId == null) {
                    response = api.createRecord(userId, youtubeUrl, title, content, isShared);
                } 
                //해당 id의 기록 수정 요청
                else {
                    response = api.updateRecord(recordId, userId, youtubeUrl, title, content, isShared);
                }

                viewExecutor.execute(() -> {
                    if (requestedVersion != formVersion) return;

                    busy = false;
                    view.setBusy(false);

                    if (response == null || !response.isSuccess()) {
                        view.showError(response == null ? "서버 응답이 없습니다.": response.getMessage());
                        return;
                    }

                    editingRecordId = null;
                    formVersion++;
                    view.showMessage(response.getMessage());
                    onSaved.run();
                });

            }
            catch (IOException e) {
                viewExecutor.execute(() -> {
                    if (requestedVersion != formVersion) return;

                    busy = false;
                    view.setBusy(false);
                    view.showError("서버와 통신할 수 없습니다.");
                });
            }
        });
    }
}