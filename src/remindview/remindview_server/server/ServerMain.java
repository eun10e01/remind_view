package remindview.remindview_server.server;

import remindview.remindview_server.dao.CommentDao;
import remindview.remindview_server.dao.FollowDao;
import remindview.remindview_server.dao.LikeDao;
import remindview.remindview_server.dao.LoginHistoryDao;
import remindview.remindview_server.dao.NotificationDao;
import remindview.remindview_server.dao.RecordDao;
import remindview.remindview_server.dao.ScrapDao;
import remindview.remindview_server.dao.UserDao;
import remindview.remindview_server.handler.RequestRouter;
import remindview.remindview_server.network.ClientHandler;
import remindview.remindview_server.service.CommentNService;
import remindview.remindview_server.service.CommentService;
import remindview.remindview_server.service.FollowNService;
import remindview.remindview_server.service.FollowService;
import remindview.remindview_server.service.LikeService;
import remindview.remindview_server.service.NotificationService;
import remindview.remindview_server.service.RecordService;
import remindview.remindview_server.service.ScrapService;
import remindview.remindview_server.service.UserService;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/*
서버 시작점. ServerSocket으로 접속을 기다리다가(accept),
클라이언트가 접속할 때마다 ClientHandler 스레드를 하나 만들어 시작한다.
처음에 Dao → Service → RequestRouter 순서로 객체를 한 번만 만들어 연결한다.
(Dao는 상태를 갖지 않아서 여러 서비스가 같은 Dao를 같이 써도 안전하다.)
 */
public class ServerMain {
    public static final int PORT = 9999;

    public static void main(String[] args) throws IOException {
        //Dao (DB 접근)
        UserDao userDao = new UserDao();
        LoginHistoryDao loginHistoryDao = new LoginHistoryDao();
        RecordDao recordDao = new RecordDao();
        CommentDao commentDao = new CommentDao();
        LikeDao likeDao = new LikeDao();
        ScrapDao scrapDao = new ScrapDao();
        FollowDao followDao = new FollowDao();
        NotificationDao notificationDao = new NotificationDao();

        //Service (기능 처리)
        UserService userService = new UserService(userDao, loginHistoryDao);
        RecordService recordService = new RecordService(recordDao, commentDao, likeDao, scrapDao);
        CommentService commentService = new CommentService(commentDao, recordDao);
        LikeService likeService = new LikeService(likeDao, recordDao);
        ScrapService scrapService = new ScrapService(scrapDao, recordDao);
        FollowService followService = new FollowService(userDao, followDao);
        FollowNService followNService = new FollowNService(notificationDao, userDao);
        NotificationService notificationService = new NotificationService(notificationDao);
        CommentNService commentNService = new CommentNService(notificationDao, userDao);

        //Router (요청 분배)
        RequestRouter router = new RequestRouter(userService, recordService, commentService, likeService, scrapService, followService, followNService, notificationService, commentNService);

        int count = 0;
        
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("[서버 시작] 포트 " + PORT + "에서 접속을 기다립니다.");
            
            while (true) {
                Socket socket = serverSocket.accept(); //접속이 올 때까지 여기서 멈춰 있다
                Thread thread = new Thread(new ClientHandler(socket, router), "client-" + (++count));
                thread.start();
            }
        }
    }
}