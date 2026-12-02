package remindview.controller;

import java.io.IOException;

import remindview.protocol.Response;

public interface RecordApi {
	//전체 공개 기록 목록 요청
    Response getSharedRecords() throws IOException;
    
    //검색어에 맞는 공개 기록 목록 요청
    Response searchSharedRecords(String keyword) throws IOException;
    
    //새로 작성 가능하도록 요청
    Response createRecord(long userId, String youtubeUrl, String title, String content, boolean isShared) throws IOException;
    
    //수정시 기존 기록 불러오기 요청
    Response getRecord(long recordId) throws IOException;
    
    //수정시 기존 기록 수정본으로 변경 요청
    Response updateRecord(long recordId, long userId, String youtubeUrl, String title, String content, boolean isShared) throws IOException;
    
    //기록 삭제 요청
    Response deleteRecord(long recordId, long userId) throws IOException;
    
    //사용자id로 기록 전체 목록 요청
    Response getMyRecords(long userId) throws IOException;
    
    //사용자id로 그 사람의 공개 기록 목록 조회
    Response getUserSharedRecords(long userId) throws IOException;
}