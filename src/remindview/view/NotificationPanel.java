package remindview.view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.LongConsumer;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.border.LineBorder;

import remindview.domain.Notification;

public class NotificationPanel extends JPanel
        implements NotificationView {

    private static final long serialVersionUID = 1L;

    private JPanel notificationListPanel;
    private JButton backToMainButton;

    private LongConsumer notificationSelectedAction;
    private boolean busy;

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy.MM.dd HH:mm");

    public NotificationPanel() {
        setLayout(null);
        setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("알림");
        titleLabel.setFont(
                new Font("Dialog", Font.BOLD, 23));
        titleLabel.setBounds(32, 27, 200, 38);
        add(titleLabel);

        JScrollPane notificationScrollPane =
                new JScrollPane();
        notificationScrollPane.setBounds(
                32, 80, 634, 320);
        notificationScrollPane.setHorizontalScrollBarPolicy(
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        add(notificationScrollPane);

        notificationListPanel = new JPanel();
        notificationListPanel.setLayout(
                new BoxLayout(
                        notificationListPanel,
                        BoxLayout.Y_AXIS));
        notificationListPanel.setBackground(Color.WHITE);
        notificationScrollPane.setViewportView(
                notificationListPanel);

        backToMainButton = new JButton("메인으로");
        backToMainButton.setBounds(32, 415, 95, 34);
        add(backToMainButton);
    }

    @Override
    public void setBackAction(final Runnable action) {
        backToMainButton.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(
                            ActionEvent event) {
                        action.run();
                    }
                });
    }

    @Override
    public void setNotificationSelectedAction(
            LongConsumer action) {
        notificationSelectedAction = action;
    }

    @Override
    public void showNotifications(
            List<Notification> notifications) {

        notificationListPanel.removeAll();

        for (Notification notification : notifications) {
            JPanel item =
                    createNotificationItem(notification);
            notificationListPanel.add(item);
        }

        if (notifications.isEmpty()) {
            notificationListPanel.add(
                    new JLabel("받은 알림이 없습니다."));
        }

        notificationListPanel.revalidate();
        notificationListPanel.repaint();
    }

    private JPanel createNotificationItem(
            final Notification notification) {

        JPanel item = new JPanel();
        item.setLayout(null);
        item.setBackground(Color.WHITE);
        item.setAlignmentX(Component.LEFT_ALIGNMENT);
        item.setPreferredSize(new Dimension(600, 95));
        item.setMinimumSize(new Dimension(600, 95));
        item.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 95));
        item.setBorder(
                new LineBorder(new Color(220, 220, 220)));

        JLabel unreadDotLabel = new JLabel("●");
        unreadDotLabel.setForeground(
                new Color(65, 125, 220));
        unreadDotLabel.setBounds(16, 12, 20, 22);
        unreadDotLabel.setVisible(
                !notification.getIsRead());
        item.add(unreadDotLabel);

        String typeName;

        // 현재 서버는 댓글 알림에만 기록 ID를 저장한다.
        if (notification.getPostId() > 0) {
            typeName = "댓글 알림";
        } else {
            typeName = "팔로우 알림";
        }

        JLabel typeLabel = new JLabel(typeName);
        typeLabel.setFont(
                new Font("Dialog", Font.BOLD, 15));
        typeLabel.setBounds(37, 12, 250, 22);
        item.add(typeLabel);

        JLabel messageLabel =
                new JLabel(notification.getMessage());
        messageLabel.setBounds(16, 40, 590, 20);
        item.add(messageLabel);

        String dateText = "";

        if (notification.getCreatedAt() != null) {
            dateText = notification.getCreatedAt()
                    .format(DATE_FORMAT);
        }

        JLabel dateLabel = new JLabel(dateText);
        dateLabel.setFont(
                new Font("Dialog", Font.PLAIN, 12));
        dateLabel.setBounds(16, 66, 200, 18);
        item.add(dateLabel);

        MouseAdapter selectAction = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (!busy
                        && notificationSelectedAction != null) {
                    notificationSelectedAction.accept(
                            notification.getNotificationId());
                }
            }
        };

        item.addMouseListener(selectAction);

        for (Component child : item.getComponents()) {
            child.addMouseListener(selectAction);
        }

        return item;
    }

    @Override
    public void setBusy(boolean busy) {
        this.busy = busy;
    }

    @Override
    public void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "오류",
                JOptionPane.ERROR_MESSAGE);
    }
}