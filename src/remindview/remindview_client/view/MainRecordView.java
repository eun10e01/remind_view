package remindview.remindview_client.view;

import java.util.List;
import java.util.function.LongConsumer;

import remindview.remindview_common.domain.ContentRecord;

public interface MainRecordView {
	//검색어 읽기
    String getKeyword();
    //검색 버튼 클릭시 실행 동작을 컨트롤러에 등록
    void setSearchAction(Runnable action);
    //기록 선택시 선택한 recordId를 컨트롤러에 전달
    void setRecordSelectedAction(LongConsumer action);
    //서버에서 받은 기록 목록을 gui와 콘솔에 표시
    void showRecords(List<ContentRecord> records);
    //검색결과나 공개 기록이 없을시 안내
    void showEmptyMessage(String message);
    //오류 표시
    void showError(String message);
}