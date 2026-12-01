package remindview.view;

import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.function.LongConsumer;

import javax.swing.JOptionPane;

import remindview.domain.ContentRecord;
import remindview.domain.User;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;

public class UserProfilePanel extends JPanel implements UserProfileView {

    private static final long serialVersionUID = 1L;
    private JLabel nicknameLabel;
    private JLabel publicRecordsCountLabel;

    private JButton followButton;
    private JButton backToMainButton;

    private JPanel publicRecordsListPanel;

    private LongConsumer recordSelectedAction;

    public UserProfilePanel() {
        setLayout(null);
        setBackground(Color.WHITE);

        JPanel profilePanel = new JPanel();
        profilePanel.setLayout(null);
        profilePanel.setBackground(Color.WHITE);
        profilePanel.setBounds(32, 28, 634, 113);
        profilePanel.setBorder(new MatteBorder(
                0, 0, 1, 0, new Color(220, 220, 220)));
        add(profilePanel);

        JLabel profileImageLabel = new DefaultProfileImage();
        profileImageLabel.setBounds(0, 2, 90, 38);
        profilePanel.add(profileImageLabel);

        nicknameLabel = new JLabel("민지");
        nicknameLabel.setFont(new Font("Dialog", Font.BOLD, 16));
        nicknameLabel.setBounds(95, 2, 150, 38);
        profilePanel.add(nicknameLabel);

        followButton = new JButton("팔로우");
        followButton.setBounds(0, 55, 85, 34);
        profilePanel.add(followButton);

        publicRecordsCountLabel = new JLabel("공개 기록 목록(1)");
        publicRecordsCountLabel.setFont(new Font("Dialog", Font.BOLD, 17));
        publicRecordsCountLabel.setBounds(32, 151, 250, 28);
        add(publicRecordsCountLabel);

        JScrollPane publicRecordsScrollPane = new JScrollPane();
        publicRecordsScrollPane.setBounds(32, 190, 634, 245);
        add(publicRecordsScrollPane);

        publicRecordsListPanel = new JPanel();
        publicRecordsListPanel.setLayout(
                new BoxLayout(publicRecordsListPanel, BoxLayout.Y_AXIS));
        publicRecordsListPanel.setBackground(Color.WHITE);
        publicRecordsScrollPane.setViewportView(publicRecordsListPanel);

        backToMainButton = new JButton("메인으로");
        backToMainButton.setBounds(32, 450, 95, 34);
        add(backToMainButton);
    }
    
    @Override
    public void setFollowAction(
            final Runnable action) {
        followButton.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(
                            ActionEvent event) {
                        action.run();
                    }
                });
    }

    @Override
    public void setBackAction(
            final Runnable action) {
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
    public void setRecordSelectedAction(
            LongConsumer action) {
        recordSelectedAction = action;
    }

    @Override
    public void showProfile(
            User user, boolean ownProfile) {
        nicknameLabel.setText(
                user.getNickname());

        // 내 프로필에서는 팔로우 버튼을 숨긴다.
        followButton.setVisible(!ownProfile);
    }

    @Override
    public void showFollowState(
            boolean following) {
        if (following) {
            followButton.setText("팔로우 취소");
            followButton.setBounds(0, 55, 110, 34);
        } else {
            followButton.setText("팔로우");
            followButton.setBounds(0, 55, 85, 34);
        }
    }

    @Override
    public void showRecords(
            List<ContentRecord> records) {

        publicRecordsListPanel.removeAll();

        publicRecordsCountLabel.setText(
                "공개 기록 목록("
                + records.size() + ")");

        for (ContentRecord record : records) {
            final long recordId = record.getRecordId();

            JPanel item = new JPanel();
            item.setLayout(null);
            item.setBackground(Color.WHITE);
            item.setAlignmentX(
                    Component.LEFT_ALIGNMENT);
            item.setPreferredSize(
                    new Dimension(600, 100));
            item.setMaximumSize(
                    new Dimension(
                            Integer.MAX_VALUE, 100));
            item.setBorder(
                    new LineBorder(
                            new Color(220, 220, 220)));

            JLabel titleLabel =
                    new JLabel(record.getTitle());
            titleLabel.setFont(
                    new Font(
                            "Dialog", Font.BOLD, 16));
            titleLabel.setBounds(
                    16, 10, 580, 25);
            item.add(titleLabel);

            String date = "";

            if (record.getCreatedAt() != null) {
                date = record.getCreatedAt()
                        .toLocalDate().toString();
            }

            JLabel dateLabel =
                    new JLabel(date);
            dateLabel.setBounds(
                    16, 40, 150, 20);
            item.add(dateLabel);

            String content =
                    record.getContent();

            String preview = "";

            if (content != null) {
                preview = content;

                if (preview.length() > 50) {
                    preview =
                            preview.substring(0, 50)
                            + "...";
                }
            }

            JLabel previewLabel =
                    new JLabel(preview);
            previewLabel.setBounds(
                    16, 68, 580, 20);
            item.add(previewLabel);

            MouseAdapter openDetail =
                    new MouseAdapter() {
                        @Override
                        public void mouseClicked(
                                MouseEvent event) {
                            if (recordSelectedAction
                                    != null) {
                                recordSelectedAction.accept(
                                        recordId);
                            }
                        }
                    };

            item.addMouseListener(openDetail);
            titleLabel.addMouseListener(
                    openDetail);
            dateLabel.addMouseListener(
                    openDetail);
            previewLabel.addMouseListener(
                    openDetail);

            publicRecordsListPanel.add(item);
        }

        if (records.isEmpty()) {
            publicRecordsListPanel.add(
                    new JLabel(
                            "공개된 기록이 없습니다."));
        }

        publicRecordsListPanel.revalidate();
        publicRecordsListPanel.repaint();
    }

    @Override
    public void setBusy(boolean busy) {
        followButton.setEnabled(!busy);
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