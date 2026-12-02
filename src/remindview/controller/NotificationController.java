package remindview.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.function.LongConsumer;
import java.util.function.LongSupplier;

import remindview.domain.Notification;
import remindview.protocol.Response;
import remindview.view.NotificationView;

public class NotificationController {

    private final NotificationView view;
    private final NotificationApi api;
    private final Executor networkExecutor;
    private final Executor viewExecutor;
    private final LongSupplier loggedInUserId;

    private final LongConsumer openRecord;
    private final LongConsumer openUserProfile;
    private final Runnable showNotificationPage;
    private final Runnable goBack;

    private List<Notification> notifications =
            new ArrayList<Notification>();

    private boolean busy;
    private int requestVersion;

    public NotificationController(
            NotificationView view,
            NotificationApi api,
            Executor networkExecutor,
            Executor viewExecutor,
            LongSupplier loggedInUserId,
            LongConsumer openRecord,
            LongConsumer openUserProfile,
            Runnable showNotificationPage,
            Runnable goBack) {

        this.view = view;
        this.api = api;
        this.networkExecutor = networkExecutor;
        this.viewExecutor = viewExecutor;
        this.loggedInUserId = loggedInUserId;
        this.openRecord = openRecord;
        this.openUserProfile = openUserProfile;
        this.showNotificationPage = showNotificationPage;
        this.goBack = goBack;

        view.setNotificationSelectedAction(
                new LongConsumer() {
                    @Override
                    public void accept(long notificationId) {
                        selectNotification(notificationId);
                    }
                });

        view.setBackAction(new Runnable() {
            @Override
            public void run() {
                requestVersion++;
                setBusy(false);
                NotificationController.this.goBack.run();
            }
        });
    }

    public void open() {
        if (loggedInUserId.getAsLong() <= 0) {
        	view.showError("로그인 정보를 확인할 수 없습니다.");
        }

        requestVersion++;
        setBusy(false);

        notifications = new ArrayList<Notification>();
        view.showNotifications(notifications);

        showNotificationPage.run();
        load();
    }

    public void load() {
        if (busy) {
            return;
        }

        final long userId = loggedInUserId.getAsLong();

        if (userId <= 0) {
            view.showError(
                    "로그인 정보를 확인할 수 없습니다.");
            return;
        }

        final int version = ++requestVersion;
        setBusy(true);

        networkExecutor.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    final Response response =
                            api.getNotifications(userId);

                    viewExecutor.execute(new Runnable() {
                        @Override
                        public void run() {
                            if (version != requestVersion) {
                                return;
                            }

                            setBusy(false);

                            if (!checkResponse(response)) {
                                return;
                            }

                            if (!(response.getData()
                                    instanceof List<?>)) {
                                view.showError(
                                        "알림 목록 응답 형식이 올바르지 않습니다.");
                                return;
                            }

                            List<Notification> result =
                                    new ArrayList<Notification>();

                            for (Object item :
                                    (List<?>) response.getData()) {

                                if (!(item instanceof Notification)) {
                                    view.showError(
                                            "알림 데이터 형식이 올바르지 않습니다.");
                                    return;
                                }

                                Notification notification =
                                        (Notification) item;

                                if (notification.getReceiverId()
                                        != userId) {
                                    view.showError(
                                            "다른 사용자의 알림이 포함되어 있습니다.");
                                    return;
                                }

                                result.add(notification);
                            }

                            notifications = result;
                            view.showNotifications(notifications);
                        }
                    });

                } catch (IOException e) {
                    showNetworkError(version);
                }
            }
        });
    }

    private void selectNotification(
            final long notificationId) {

        if (busy) {
            return;
        }

        Notification selected = null;

        for (Notification notification : notifications) {
            if (notification.getNotificationId()
                    == notificationId) {
                selected = notification;
                break;
            }
        }

        if (selected == null) {
            view.showError(
                    "선택한 알림을 찾을 수 없습니다.");
            return;
        }

        final long userId = loggedInUserId.getAsLong();

        if (userId <= 0
                || selected.getReceiverId() != userId) {
            view.showError(
                    "본인의 알림만 확인할 수 있습니다.");
            return;
        }

        final int version = ++requestVersion;
        setBusy(true);

        networkExecutor.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    final Response response =
                            api.readNotification(
                                    notificationId, userId);

                    viewExecutor.execute(new Runnable() {
                        @Override
                        public void run() {
                            if (version != requestVersion) {
                                return;
                            }

                            setBusy(false);

                            if (!checkResponse(response)) {
                                return;
                            }

                            if (!(response.getData()
                                    instanceof Notification)) {
                                view.showError(
                                        "알림 응답 형식이 올바르지 않습니다.");
                                return;
                            }

                            Notification read =
                                    (Notification) response.getData();

                            if (read.getNotificationId()
                                    != notificationId
                                    || read.getReceiverId()
                                    != userId
                                    || !read.getIsRead()) {
                                view.showError(
                                        "읽음 처리 결과가 올바르지 않습니다.");
                                return;
                            }

                            // 현재 목록에도 읽음 상태를 반영한다.
                            for (Notification notification :
                                    notifications) {
                                if (notification.getNotificationId()
                                        == notificationId) {
                                    notification.markAsRead();
                                    break;
                                }
                            }

                            view.showNotifications(notifications);

                            if (read.getPostId() > 0) {
                                openRecord.accept(read.getPostId());
                            } else if (read.getSenderId() > 0) {
                                openUserProfile.accept(
                                        read.getSenderId());
                            } else {
                                view.showError(
                                        "이동할 사용자 정보를 확인할 수 없습니다.");
                            }
                        }
                    });

                } catch (IOException e) {
                    showNetworkError(version);
                }
            }
        });
    }

    private boolean checkResponse(Response response) {
        if (response == null) {
            view.showError("서버 응답이 없습니다.");
            return false;
        }

        if (!response.isSuccess()) {
            view.showError(response.getMessage());
            return false;
        }

        return true;
    }

    private void showNetworkError(final int version) {
        viewExecutor.execute(new Runnable() {
            @Override
            public void run() {
                if (version != requestVersion) {
                    return;
                }

                setBusy(false);
                view.showError(
                        "서버와 통신할 수 없습니다.");
            }
        });
    }

    private void setBusy(boolean value) {
        busy = value;
        view.setBusy(value);
    }
}