package remindview;

import java.io.IOException;
import remindview.controller.NotificationApi;
import remindview.controller.NetworkNotificationApi;
import remindview.controller.NotificationController;
import java.util.function.LongConsumer;
import java.util.function.LongSupplier;

import remindview.controller.FollowApi;
import remindview.controller.NetworkFollowApi;
import remindview.controller.UserApi;
import remindview.controller.UserProfileController;
import remindview.controller.NetworkUserApi;
import remindview.controller.MyPageController;

import remindview.controller.CommentApi;
import remindview.controller.NetworkCommentApi;
import remindview.controller.ReactionApi;
import remindview.controller.NetworkReactionApi;
import remindview.controller.RecordDetailController;

import remindview.controller.MainRecordController;
import remindview.controller.RecordApi;
import remindview.controller.NetworkRecordApi;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import remindview.client.NetworkClient;
import remindview.controller.AuthApi;
import remindview.controller.AuthController;
import remindview.controller.LoginController;
import remindview.controller.NetworkAuthApi;
import remindview.controller.SignupController;
import remindview.protocol.Response;
import remindview.view.MainFrame;
import remindview.controller.RecordFormController;
import remindview.domain.User;
import java.util.function.LongSupplier;

public class Main {

    public static void main(String[] args) {
        // 서버 연결은 Swing 화면 스레드 밖에서 시도
        Thread connectThread = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    final NetworkClient client =new NetworkClient("127.0.0.1", 9999);

                    // 창 생성과 버튼 연결은 Swing 화면 스레드에서 실행(연결 성공)
                    SwingUtilities.invokeLater(new Runnable() {
                        @Override
                        public void run() {
                        	createAndShowGui(client);
                        }
                    });
                }  //서버 연결 실패시
                	catch (IOException e) {
                    SwingUtilities.invokeLater(new Runnable() {
                        @Override
                        public void run() {
                            JOptionPane.showMessageDialog(null, "서버에 연결할 수 없습니다. 서버 실행 상태를 확인해 주세요.", "연결 오류", JOptionPane.ERROR_MESSAGE);
                        }
                    });
                }
            }
        }, "server-connect");

        connectThread.start();
    }
    
    //Swing창 생성 및 버튼 연결
    private static void createAndShowGui(final NetworkClient client) {
        final MainFrame mainFrame = new MainFrame();
        
        //로그인,회원가입 요청 보낼 객체 생성
        AuthApi authApi = new NetworkAuthApi(client);

        // 서버 요청은 화면을 멈추지 않도록 다른 스레드에서 실행
        Executor networkExecutor = new Executor() {
            @Override
            public void execute(Runnable task) {
                Thread thread = new Thread(task, "auth-request");
                thread.start();
            }
        };

        // 서버 응답에 따른 팝업·화면 변경은 Swing 스레드에서 실행
        Executor guiExecutor = new Executor() {
            @Override
            public void execute(Runnable task) {
                SwingUtilities.invokeLater(task);
            }
        };

        // 기존 AuthController에는 두 화면 전환만 남겨둠
        new AuthController(mainFrame);
        RecordApi recordApi = new NetworkRecordApi(client);
        
        //
        final long[] loggedInUserId = {0L};
        final RecordDetailController[] detailControllerHolder = new RecordDetailController[1];
        
        //ui-03 메인기록용 통신 객체 및 컨트롤러 생성
        MainRecordController mainRecordController = new MainRecordController(mainFrame.getMainRecordPanel(),recordApi,networkExecutor,guiExecutor, new LongConsumer() {
            @Override
            public void accept(long recordId) {
                detailControllerHolder[0].open(recordId);
            }
        });
        
        //ui-04 기록 작성 및 수정 컨트롤러
        RecordFormController recordFormController = new RecordFormController(mainFrame.getRecordFormPanel(),recordApi,networkExecutor,guiExecutor,
                new LongSupplier() {
                    @Override
                    public long getAsLong() {
                        return loggedInUserId[0];
                    }
                },

                new Runnable() {
                    @Override
                    public void run() {
                        mainFrame.showRecordForm();
                    }
                },
                //저장 후 메인 화면으로 이동 및 기록 갱신
                new Runnable() {
                    @Override
                    public void run() {
                        mainFrame.showMain();
                        mainRecordController.loadRecords();
                    }
                },
                //작성 혹은 수정 취소 시 메인 화면으로 이동
                new Runnable() {
                    @Override
                    public void run() {
                        mainFrame.showMain();
                    }
                }
        );
        
        CommentApi commentApi =new NetworkCommentApi(client);

        ReactionApi reactionApi =new NetworkReactionApi(client);
        
        //ui-05 기록 상세 컨트롤러
        detailControllerHolder[0] = new RecordDetailController(
                        mainFrame.getRecordDetailPanel(),
                        recordApi,
                        commentApi,
                        reactionApi,
                        networkExecutor,
                        guiExecutor,

                        new LongSupplier() {
                            @Override
                            public long getAsLong() {
                                return loggedInUserId[0];
                            }
                        },

                        new LongConsumer() {
                            @Override
                            public void accept(long recordId) {
                                recordFormController.beginEdit(
                                        recordId);
                            }
                        },

                        new Runnable() {
                            @Override
                            public void run() {
                                mainFrame.showRecordDetail();
                            }
                        },

                        new Runnable() {
                            @Override
                            public void run() {
                                mainFrame.showMain();
                                mainRecordController.loadRecords();
                            }
                        }
                );
        
        FollowApi followApi =new NetworkFollowApi(client);

        UserApi userApi =new NetworkUserApi(client);
        
        final UserProfileController[] profileControllerHolder = new UserProfileController[1];
        //ui-06 마이페이지 컨트롤러
        final MyPageController myPageController = new MyPageController(
                        mainFrame.getMyPagePanel(),
                        recordApi,
                        reactionApi,
                        followApi,
                        userApi,
                        networkExecutor,
                        guiExecutor,

                        new LongSupplier() {
                            @Override
                            public long getAsLong() {
                                return loggedInUserId[0];
                            }
                        },

                        new LongConsumer() {
                            @Override
                            public void accept(
                                    long recordId) {
                                detailControllerHolder[0]
                                        .open(recordId);
                            }
                        },

                        new LongConsumer() {
                            @Override
                            public void accept(long userId) {
                                profileControllerHolder[0].open(userId);
                            }
                        },

                        new Runnable() {
                            @Override
                            public void run() {
                                mainFrame.showMyPage();
                            }
                        },

                        new Runnable() {
                            @Override
                            public void run() {
                                mainFrame.showMain();
                                mainRecordController.loadRecords();
                            }
                        }
                );
        
        //ui-07 사용자 프로필 컨트롤러
        profileControllerHolder[0] =
                new UserProfileController(
                        mainFrame.getUserProfilePanel(),
                        userApi,
                        recordApi,
                        followApi,
                        networkExecutor,
                        guiExecutor,

                        new LongSupplier() {
                            @Override
                            public long getAsLong() {
                                return loggedInUserId[0];
                            }
                        },

                        new LongConsumer() {
                            @Override
                            public void accept(
                                    long recordId) {
                                detailControllerHolder[0]
                                        .open(recordId);
                            }
                        },

                        new Runnable() {
                            @Override
                            public void run() {
                                mainFrame.showUserProfile();
                            }
                        },

                        new Runnable() {
                            @Override
                            public void run() {
                                mainFrame.showMain();
                                mainRecordController.loadRecords();
                            }
                        }
                );
        
// 기록 상세 화면의 작성자 프로필·메인 이동 연결
detailControllerHolder[0].setNavigationActions(
        new LongConsumer() {
            @Override
            public void accept(long authorId) {
                profileControllerHolder[0].open(authorId);
            }
        },

        new Runnable() {
            @Override
            public void run() {
                mainFrame.showMain();
                mainRecordController.loadRecords();
            }
        }
);

// UI-08 알림 컨트롤러
NotificationApi notificationApi =
        new NetworkNotificationApi(client);

final NotificationController notificationController =
        new NotificationController(
                mainFrame.getNotificationPanel(),
                notificationApi,
                networkExecutor,
                guiExecutor,

                new LongSupplier() {
                    @Override
                    public long getAsLong() {
                        return loggedInUserId[0];
                    }
                },

                new LongConsumer() {
                    @Override
                    public void accept(long recordId) {
                        detailControllerHolder[0].open(recordId);
                    }
                },

                new LongConsumer() {
                    @Override
                    public void accept(long senderId) {
                        profileControllerHolder[0].open(senderId);
                    }
                },

                new Runnable() {
                    @Override
                    public void run() {
                        mainFrame.showNotification();
                    }
                },

                new Runnable() {
                    @Override
                    public void run() {
                        mainFrame.showMain();
                        mainRecordController.loadRecords();
                    }
                }
        );
        
        
        //패널 이동(UI-03의 글쓰기, 마이페이지, 알림 버튼)
        mainFrame.getMainRecordPanel().setWriteAction(
                recordFormController::beginCreate);
        mainFrame.getMainRecordPanel().setMyPageAction(
                new Runnable() {
                    @Override
                    public void run() {
                        myPageController.open();
                    }
                });
        mainFrame.getMainRecordPanel().setNotificationAction(
                new Runnable() {
                    @Override
                    public void run() {
                        notificationController.open();
                    }
                });
        
        
        // 로그인 버튼 -> 로그인 요청
        new LoginController(mainFrame.getLoginPanel(),authApi,networkExecutor,guiExecutor,new Consumer<Response>() {
        	@Override
        	public void accept(Response response) {
        	    User user = (User) response.getData();
        	    loggedInUserId[0] = user.getUserId();

        	    mainFrame.showMain();
        	    mainRecordController.loadRecords();
        	}
          }
        );

        // 가입하기 버튼 -> 회원가입 요청
        new SignupController(mainFrame.getSignupPanel(),authApi,networkExecutor,guiExecutor,new Runnable() {
                    @Override
                    public void run() {
                        mainFrame.showLogin();
                    }
                }
        );

        // 창을 닫을 때 서버 연결 종료
        mainFrame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                try {
                    client.close();
                } catch (IOException ex) {
                    System.err.println("서버 연결 종료 중 오류가 발생했습니다.");
                }
            }
        });

        mainFrame.setVisible(true);
    }
}