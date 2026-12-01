package remindview.view;

import java.awt.CardLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.function.LongConsumer;

import javax.swing.JOptionPane;

import remindview.domain.ContentRecord;
import remindview.domain.User;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.LineBorder;

public class MyPagePanel extends JPanel implements MyPageView{

    private static final long serialVersionUID = 1L;
    private JLabel nicknameLabel;
    private JLabel myRecordsCountLabel;
    private JLabel scrapsCountLabel;
    private JLabel followingCountLabel;

    private JButton backToMainButton;
    private JPanel myRecordsListPanel;
    private JPanel scrapsListPanel;
    private JPanel followingListPanel;

    private LongConsumer recordSelectedAction;
    private LongConsumer userSelectedAction;
    private LongConsumer unscrapAction;
    private LongConsumer unfollowAction;

    public MyPagePanel() {
        setLayout(null);
        setBackground(Color.WHITE);

        // 프로필
        JPanel profilePanel = new JPanel();
        profilePanel.setLayout(null);
        profilePanel.setBackground(Color.WHITE);
        profilePanel.setBounds(32, 27, 634, 52);
        add(profilePanel);

        JLabel profileImagePanel = new JLabel("프로필 사진");
        profileImagePanel.setBounds(0, 7, 90, 32);
        profilePanel.add(profileImagePanel);

        nicknameLabel = new JLabel("서연");
        nicknameLabel.setFont(new Font("Dialog", Font.BOLD, 16));
        nicknameLabel.setBounds(94, 7, 160, 32);
        profilePanel.add(nicknameLabel);

        // 탭 버튼
        JPanel tabPanel = new JPanel();
        tabPanel.setLayout(null);
        tabPanel.setBackground(Color.WHITE);
        tabPanel.setBounds(32, 87, 634, 40);
        add(tabPanel);

        JButton myRecordsButton = new JButton("내 기록");
        myRecordsButton.setBounds(0, 0, 85, 34);
        tabPanel.add(myRecordsButton);

        JButton scrapsButton = new JButton("스크랩");
        scrapsButton.setBounds(94, 0, 85, 34);
        tabPanel.add(scrapsButton);

        JButton followingButton = new JButton("팔로우");
        followingButton.setBounds(188, 0, 85, 34);
        tabPanel.add(followingButton);

        // 탭에 따라 아래 내용만 교체
        CardLayout cards = new CardLayout();
        JPanel listContentPanel = new JPanel(cards);
        listContentPanel.setBounds(32, 137, 634, 268);
        add(listContentPanel);

        //내 기록 탭
        JPanel myRecordsPanel = new JPanel();
        myRecordsPanel.setLayout(null);
        myRecordsPanel.setBackground(Color.WHITE);
        listContentPanel.add(myRecordsPanel, "MY_RECORDS");

        myRecordsCountLabel = new JLabel("내 기록(0)");
        myRecordsCountLabel.setFont(new Font("Dialog", Font.BOLD, 17));
        myRecordsCountLabel.setBounds(0, 0, 230, 28);
        myRecordsPanel.add(myRecordsCountLabel);

        JScrollPane myRecordsScrollPane = new JScrollPane();
        myRecordsScrollPane.setBounds(0, 37, 634, 230);
        myRecordsPanel.add(myRecordsScrollPane);

        myRecordsListPanel = new JPanel();
        myRecordsListPanel.setLayout(
                new BoxLayout(myRecordsListPanel, BoxLayout.Y_AXIS));
        myRecordsListPanel.setBackground(Color.WHITE);
        myRecordsScrollPane.setViewportView(myRecordsListPanel);


        //스크랩 탭
        JPanel scrapsPanel = new JPanel();
        scrapsPanel.setLayout(null);
        scrapsPanel.setBackground(Color.WHITE);
        listContentPanel.add(scrapsPanel, "SCRAPS");

        scrapsCountLabel = new JLabel("스크랩한 기록(1)");
        scrapsCountLabel.setFont(new Font("Dialog", Font.BOLD, 17));
        scrapsCountLabel.setBounds(0, 0, 250, 28);
        scrapsPanel.add(scrapsCountLabel);

        JScrollPane scrpasScrollPane = new JScrollPane();
        scrpasScrollPane.setBounds(0, 37, 634, 230);
        scrapsPanel.add(scrpasScrollPane);

        scrapsListPanel = new JPanel();
        scrapsListPanel.setLayout(
                new BoxLayout(scrapsListPanel, BoxLayout.Y_AXIS));
        scrapsListPanel.setBackground(Color.WHITE);
        scrpasScrollPane.setViewportView(scrapsListPanel);


        //팔로우 탭
        JPanel followingPanel = new JPanel();
        followingPanel.setLayout(null);
        followingPanel.setBackground(Color.WHITE);
        listContentPanel.add(followingPanel, "FOLLOWING");

        followingCountLabel = new JLabel("팔로우 중인 사용자(0)");
        followingCountLabel.setFont(new Font("Dialog", Font.BOLD, 17));
        followingCountLabel.setBounds(0, 0, 280, 28);
        followingPanel.add(followingCountLabel);

        JScrollPane followingScrollPane = new JScrollPane();
        followingScrollPane.setBounds(0, 37, 634, 230);
        followingPanel.add(followingScrollPane);

        followingListPanel = new JPanel();
        followingListPanel.setLayout(
                new BoxLayout(followingListPanel, BoxLayout.Y_AXIS));
        followingListPanel.setBackground(Color.WHITE);
        followingScrollPane.setViewportView(followingListPanel);

        backToMainButton = new JButton("메인으로");
        backToMainButton.setBounds(32, 420, 95, 34);
        add(backToMainButton);

        //기존 세 버튼으로 카드 전환
        myRecordsButton.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent event) {
                        cards.show(listContentPanel, "MY_RECORDS");
                    }
                });

        scrapsButton.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent event) {
                        cards.show(listContentPanel, "SCRAPS");
                    }
                });

        followingButton.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent event) {
                        cards.show(listContentPanel, "FOLLOWING");
                    }
                });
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
    public void setRecordSelectedAction(
            LongConsumer action) {
        recordSelectedAction = action;
    }

    @Override
    public void setUserSelectedAction(
            LongConsumer action) {
        userSelectedAction = action;
    }

    @Override
    public void setUnscrapAction(
            LongConsumer action) {
        unscrapAction = action;
    }

    @Override
    public void setUnfollowAction(
            LongConsumer action) {
        unfollowAction = action;
    }

    @Override
    public void showNickname(String nickname) {
        nicknameLabel.setText(nickname);
    }

    @Override
    public void showMyRecords(
            List<ContentRecord> records) {

        myRecordsListPanel.removeAll();
        myRecordsCountLabel.setText(
                "내 기록(" + records.size() + ")");

        for (ContentRecord record : records) {
            final long recordId = record.getRecordId();

            JPanel item = new JPanel();
            setItemStyle(item, 75);

            JLabel titleLabel =
                    new JLabel(record.getTitle());
            titleLabel.setFont(
                    new Font("Dialog", Font.BOLD, 16));
            titleLabel.setBounds(16, 10, 500, 25);
            item.add(titleLabel);

            String visibility;

            if (record.getIsShared()) {
                visibility = "공개";
            } else {
                visibility = "비공개";
            }

            JLabel visibilityLabel =
                    new JLabel(visibility);
            visibilityLabel.setBounds(
                    16, 42, 60, 20);
            item.add(visibilityLabel);

            JLabel dateLabel =
                    new JLabel(formatDate(record));
            dateLabel.setBounds(
                    85, 42, 150, 20);
            item.add(dateLabel);

            MouseAdapter openDetail =
                    new MouseAdapter() {
                        @Override
                        public void mouseClicked(
                                MouseEvent event) {
                            recordSelectedAction.accept(
                                    recordId);
                        }
                    };

            item.addMouseListener(openDetail);
            titleLabel.addMouseListener(openDetail);
            visibilityLabel.addMouseListener(
                    openDetail);
            dateLabel.addMouseListener(openDetail);

            myRecordsListPanel.add(item);
        }

        if (records.isEmpty()) {
            myRecordsListPanel.add(
                    new JLabel("작성한 기록이 없습니다."));
        }

        myRecordsListPanel.revalidate();
        myRecordsListPanel.repaint();
    }

    @Override
    public void showScraps(
            List<ContentRecord> records) {

        scrapsListPanel.removeAll();
        scrapsCountLabel.setText(
                "스크랩한 기록(" + records.size() + ")");

        for (ContentRecord record : records) {
            final long recordId = record.getRecordId();

            JPanel item = new JPanel();
            setItemStyle(item, 105);

            JLabel titleLabel =
                    new JLabel(record.getTitle());
            titleLabel.setFont(
                    new Font("Dialog", Font.BOLD, 16));
            titleLabel.setBounds(16, 10, 500, 25);
            item.add(titleLabel);

            JLabel authorLabel =
                    new JLabel(
                            "작성자 ID "
                            + record.getUserId());
            authorLabel.setBounds(
                    16, 40, 150, 20);
            item.add(authorLabel);

            JLabel dateLabel =
                    new JLabel(formatDate(record));
            dateLabel.setBounds(
                    180, 40, 150, 20);
            item.add(dateLabel);

            JButton cancelButton =
                    new JButton("스크랩 취소");
            cancelButton.setBounds(
                    16, 68, 110, 29);
            cancelButton.addActionListener(
                    new ActionListener() {
                        @Override
                        public void actionPerformed(
                                ActionEvent event) {
                            unscrapAction.accept(
                                    recordId);
                        }
                    });
            item.add(cancelButton);

            MouseAdapter openDetail =
                    new MouseAdapter() {
                        @Override
                        public void mouseClicked(
                                MouseEvent event) {
                            recordSelectedAction.accept(
                                    recordId);
                        }
                    };

            item.addMouseListener(openDetail);
            titleLabel.addMouseListener(openDetail);
            authorLabel.addMouseListener(openDetail);
            dateLabel.addMouseListener(openDetail);

            scrapsListPanel.add(item);
        }

        if (records.isEmpty()) {
            scrapsListPanel.add(
                    new JLabel("스크랩한 기록이 없습니다."));
        }

        scrapsListPanel.revalidate();
        scrapsListPanel.repaint();
    }

    @Override
    public void showFollowing(List<User> users) {
        followingListPanel.removeAll();
        followingCountLabel.setText(
                "팔로우 중인 사용자("
                + users.size() + ")");

        for (User user : users) {
            final long followingId =
                    user.getUserId();

            JPanel item = new JPanel();
            setItemStyle(item, 100);

            JLabel imageLabel =
                    new JLabel("프로필 사진");
            imageLabel.setBounds(
                    16, 12, 90, 30);
            item.add(imageLabel);

            JLabel nameLabel =
                    new JLabel(user.getNickname());
            nameLabel.setFont(
                    new Font("Dialog", Font.BOLD, 15));
            nameLabel.setBounds(
                    110, 12, 180, 30);
            item.add(nameLabel);

            JButton cancelButton =
                    new JButton("팔로우 취소");
            cancelButton.setBounds(
                    16, 56, 115, 30);
            cancelButton.addActionListener(
                    new ActionListener() {
                        @Override
                        public void actionPerformed(
                                ActionEvent event) {
                            unfollowAction.accept(
                                    followingId);
                        }
                    });
            item.add(cancelButton);

            MouseAdapter openProfile =
                    new MouseAdapter() {
                        @Override
                        public void mouseClicked(
                                MouseEvent event) {
                            userSelectedAction.accept(
                                    followingId);
                        }
                    };

            item.addMouseListener(openProfile);
            imageLabel.addMouseListener(openProfile);
            nameLabel.addMouseListener(openProfile);

            followingListPanel.add(item);
        }

        if (users.isEmpty()) {
            followingListPanel.add(
                    new JLabel("팔로우 중인 사용자가 없습니다."));
        }

        followingListPanel.revalidate();
        followingListPanel.repaint();
    }

    private String formatDate(
            ContentRecord record) {
        if (record.getCreatedAt() == null) {
            return "";
        }

        return record.getCreatedAt()
                .toLocalDate().toString();
    }

    @Override
    public void setBusy(boolean busy) {
        setListButtonsEnabled(
                scrapsListPanel, !busy);
        setListButtonsEnabled(
                followingListPanel, !busy);
    }

    private void setListButtonsEnabled(
            JPanel listPanel, boolean enabled) {

        for (Component item :
                listPanel.getComponents()) {
            if (item instanceof JPanel) {
                for (Component child :
                        ((JPanel) item).getComponents()) {
                    if (child instanceof JButton) {
                        child.setEnabled(enabled);
                    }
                }
            }
        }
    }

    @Override
    public void showMessage(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "안내",
                JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    public void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "오류",
                JOptionPane.ERROR_MESSAGE);
    }

    private void setItemStyle(JPanel item, int height) {
        item.setLayout(null);
        item.setBackground(Color.WHITE);
        item.setAlignmentX(Component.LEFT_ALIGNMENT);
        item.setPreferredSize(new Dimension(600, height));
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        item.setBorder(new LineBorder(new Color(220, 220, 220)));
    }
} 