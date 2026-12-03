package remindview.remindview_server.util;

//규칙을 어겼을 때 Service가 던지는 예외. 메시지는 사용자에게 그대로 보여준다
public class ServiceException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public ServiceException(String message) {
        super(message);
    }
}
