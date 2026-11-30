package remindview.controller;

import java.io.IOException;

import remindview.protocol.Response;

public interface RecordApi {
	//전체 공개 기록 목록 요청
    Response getSharedRecords() throws IOException;
    
    //검색어에 맞는 공개 기록 목록 요청
    Response searchSharedRecords(String keyword) throws IOException;
}