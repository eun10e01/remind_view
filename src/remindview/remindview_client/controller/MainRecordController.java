package remindview.remindview_client.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.function.LongConsumer;

import remindview.remindview_client.api.RecordApi;
import remindview.remindview_client.view.MainRecordView;
import remindview.remindview_common.domain.ContentRecord;
import remindview.remindview_common.protocol.Response;

public class MainRecordController {
    private final MainRecordView view;
    private final RecordApi recordApi;
    private final Executor networkExecutor;
    private final Executor viewExecutor;

    public MainRecordController(MainRecordView view,RecordApi recordApi,Executor networkExecutor,Executor viewExecutor,LongConsumer onRecordSelected) {
    	this.view = view;
        this.recordApi = recordApi;
        this.networkExecutor = networkExecutor;
        this.viewExecutor = viewExecutor;
        
        //검색버튼 혹은 콘솔의 검색 메뉴 실행 시 화면에서 검색어를 읽음
        view.setSearchAction(new Runnable() {
            @Override
            public void run() {
                search(view.getKeyword());
            }
        });
        
        //기록 클릭시 recordId를 넘김
        view.setRecordSelectedAction(onRecordSelected);
    }
    
    //전체 공개 기록 요청
    public void loadRecords() {
        requestRecords(null);
    }
    
    //입력값의 앞뒤 공백 제거
    private void search(String keyword) {
        String trimmed = keyword == null ? "" : keyword.trim();
        
        if (trimmed.isEmpty()) {
            loadRecords();
            return;
        }
        
        requestRecords(trimmed);
    }
    
    private void requestRecords(final String keyword) {
    	//서버 요청
        networkExecutor.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    final Response response;
                    
                    //검색어가 공백이면 공개 목록 불러오기, 검색어가 있으면 해당 기록 불러오기
                    if (keyword == null) {
                        response = recordApi.getSharedRecords();
                    }
                    else {
                        response = recordApi.searchSharedRecords(keyword);
                    }

                    viewExecutor.execute(new Runnable() {
                        @Override
                        public void run() {
                            displayResponse(response, keyword);
                        }
                    });

                }
                catch (IOException e) {
                    viewExecutor.execute(new Runnable() {
                        @Override
                        public void run() {
                            view.showError("서버와 통신할 수 없습니다.");
                        }
                    });
                }
            }
        });
    }

    private void displayResponse(Response response, String keyword) {
        if (response == null || !response.isSuccess()) {
            view.showError(response == null ? "서버 응답이 없습니다." : response.getMessage());
            
            return;
        }

        if (!(response.getData() instanceof List<?>)) {
            view.showError("서버의 기록 목록 응답 형식이 올바르지 않습니다.");
            
            return;
        }

        List<ContentRecord> records = new ArrayList<ContentRecord>();

        for (Object item : (List<?>) response.getData()) {
            if (!(item instanceof ContentRecord)) {
                view.showError("서버의 기록 데이터 형식이 올바르지 않습니다.");
                
                return;
            }

            records.add((ContentRecord) item);
        }

        if (records.isEmpty()) {
            if (keyword == null) {
                view.showEmptyMessage("아직 공개된 기록이 없습니다.");
            }
            else {
                view.showEmptyMessage("검색 결과가 없습니다.");
            }
        }
        else {
            view.showRecords(records);
        }
    }
}