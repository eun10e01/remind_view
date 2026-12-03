package remindview.remindview_server.util;

//입력받은 아이디나 비밀번호의 형태가 적합한지 판단
public class ValidateFormat { 
    // 공백 없이 영문 알파벳(대소문자)과 숫자만 1~30자 허용
    private static final String ALLOWED_PATTERN = "^[a-zA-Z0-9]{1,30}$";
    private ValidateFormat() {}

    public static void validateFormat(String value, String fieldName) {
        if (value == null || value.isEmpty()) {
            throw new ServiceException(fieldName + " 입력값이 비어 있습니다.");
        }
        
        if (value.length() > 30) {
            throw new ServiceException(fieldName + " 길이 초과 (30자 이하만 가능)");
        }
        
        if (!value.matches(ALLOWED_PATTERN)) {
            throw new ServiceException(fieldName + " 형식 오류 (공백 없이 영문과 숫자만 가능)");
        }
    }
}