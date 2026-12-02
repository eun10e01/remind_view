package remindview.view;

import java.awt.Color;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ScrollPaneConstants;
import javax.swing.border.MatteBorder;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.LongConsumer;

import javax.swing.JOptionPane;

import remindview.domain.Comment;
import remindview.domain.ContentRecord;
import java.awt.Cursor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class RecordDetailPanel extends JPanel implements RecordDetailView {

    private static final long serialVersionUID = 1L;
    private JPanel panel;
    private JPanel detailContentPanel;
    private JPanel commentSectionPanel;
    private JPanel commentListPanel;
    private JPanel commentInputPanel;

    private JLabel recordTitleLabel;
    private JLabel authorNameLabel;
    private JLabel youtubeUrlLabel;
    private JLabel commentCountLabel;

    private JTextArea contentTextArea;
    private JTextArea commentWriteTextArea;

    private JButton editButton;
    private JButton deleteButton;
    private JButton likeButton;
    private JButton scrapButton;
    private JButton commentRegisterButton;

    private LongConsumer editCommentAction;
    private LongConsumer deleteCommentAction;
    
    private JButton backToMainButton;
    
    private boolean myRecord;
    private boolean busy;

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy.MM.dd HH:mm");

    public RecordDetailPanel() {
        setLayout(null);
        setBackground(Color.WHITE);

        // 상세 화면 전체를 스크롤
        JScrollPane detailScrollPane = new JScrollPane();
        detailScrollPane.setBounds(0, 0, 700, 490);
        detailScrollPane.setBorder(null);
        detailScrollPane.setHorizontalScrollBarPolicy(
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        add(detailScrollPane);

        detailContentPanel = new JPanel();
        detailContentPanel.setLayout(
                new BoxLayout(detailContentPanel, BoxLayout.Y_AXIS));
        detailContentPanel.setBackground(Color.WHITE);
        detailScrollPane.setViewportView(detailContentPanel);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(Color.WHITE);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setPreferredSize(new Dimension(670, 540));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 540));
        detailContentPanel.add(panel);

        recordTitleLabel = new JLabel("기록 제목");
        recordTitleLabel.setFont(new Font("Dialog", Font.BOLD, 20));
        recordTitleLabel.setBounds(32, 24, 425, 32);
        panel.add(recordTitleLabel);

        editButton = new JButton("수정");
        editButton.setBounds(511, 25, 66, 32);
        panel.add(editButton);

        deleteButton = new JButton("삭제");
        deleteButton.setBounds(587, 25, 66, 32);
        panel.add(deleteButton);

        // 작성자와 YouTube URL
        JPanel panel_1 = new JPanel();
        panel_1.setLayout(null);
        panel_1.setBackground(Color.WHITE);
        panel_1.setBounds(32, 66, 621, 77);
        panel_1.setBorder(new MatteBorder(
                0, 0, 1, 0, new Color(220, 220, 220)));
        panel.add(panel_1);

        JLabel authorAvatarLabel = new DefaultProfileImage();
        authorAvatarLabel.setBounds(0, 8, 86, 30);
        panel_1.add(authorAvatarLabel);

        authorNameLabel = new JLabel("작성자 닉네임");
        authorNameLabel.setFont(new Font("Dialog", Font.BOLD, 14));
        authorNameLabel.setBounds(94, 8, 160, 30);
        panel_1.add(authorNameLabel);

        youtubeUrlLabel = new JLabel("유튜브 영상 링크");
        youtubeUrlLabel.setBounds(0, 43, 600, 22);
        panel_1.add(youtubeUrlLabel);

        // 기록 내용과 좋아요·스크랩
        JPanel panel_2 = new JPanel();
        panel_2.setLayout(null);
        panel_2.setBackground(Color.WHITE);
        panel_2.setBounds(32, 150, 621, 147);
        panel_2.setBorder(new MatteBorder(
                0, 0, 1, 0, new Color(220, 220, 220)));
        panel.add(panel_2);

        JLabel contentLabel = new JLabel("내용");
        contentLabel.setFont(new Font("Dialog", Font.BOLD, 15));
        contentLabel.setBounds(0, 0, 100, 24);
        panel_2.add(contentLabel);

        contentTextArea = new JTextArea();
        contentTextArea.setEditable(false);
        contentTextArea.setLineWrap(true);
        contentTextArea.setWrapStyleWord(true);
        contentTextArea.setFont(new Font("Dialog", Font.PLAIN, 13));
        contentTextArea.setBackground(Color.WHITE);
        contentTextArea.setBounds(0, 32, 610, 56);
        panel_2.add(contentTextArea);

        likeButton = new JButton("좋아요");
        likeButton.setBounds(0, 99, 180, 32);
        panel_2.add(likeButton);

        scrapButton = new JButton("스크랩");
        scrapButton.setBounds(190, 99, 140, 32);
        panel_2.add(scrapButton);

        // 댓글 영역
        commentSectionPanel = new JPanel();
        commentSectionPanel.setLayout(null);
        commentSectionPanel.setBackground(Color.WHITE);
        commentSectionPanel.setBounds(32, 309, 621, 177);
        panel.add(commentSectionPanel);

        commentCountLabel = new JLabel("댓글(1)");
        commentCountLabel.setFont(new Font("Dialog", Font.BOLD, 15));
        commentCountLabel.setBounds(0, 0, 160, 25);
        commentSectionPanel.add(commentCountLabel);

        commentListPanel = new JPanel();
        commentListPanel.setLayout(
                new BoxLayout(commentListPanel, BoxLayout.Y_AXIS));
        commentListPanel.setBackground(Color.WHITE);
        commentListPanel.setBounds(0, 34, 621, 76);
        commentSectionPanel.add(commentListPanel);

        commentInputPanel = new JPanel();
        commentInputPanel.setLayout(null);
        commentInputPanel.setBackground(Color.WHITE);
        commentInputPanel.setBounds(0, 122, 621, 42);
        commentSectionPanel.add(commentInputPanel);

        commentWriteTextArea = new JTextArea();
        commentWriteTextArea.setBounds(0, 5, 535, 32);
        commentWriteTextArea.setBorder(new MatteBorder(
                1, 1, 1, 1, new Color(210, 210, 210)));
        commentInputPanel.add(commentWriteTextArea);

        commentRegisterButton = new JButton("등록");
        commentRegisterButton.setBounds(547, 5, 67, 32);
        commentInputPanel.add(commentRegisterButton);
        
        backToMainButton = new JButton("메인으로");
        backToMainButton.setBounds(32, 500, 100, 34);
        add(backToMainButton);
    }
    
    @Override
    public void setEditRecordAction(final Runnable action) {
        editButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                action.run();
            }
        });
    }

    @Override
    public void setDeleteRecordAction(final Runnable action) {
        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                action.run();
            }
        });
    }

    @Override
    public void setLikeAction(final Runnable action) {
        likeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                action.run();
            }
        });
    }

    @Override
    public void setScrapAction(final Runnable action) {
        scrapButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                action.run();
            }
        });
    }

    @Override
    public void setAddCommentAction(final Runnable action) {
        commentRegisterButton.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent event) {
                        action.run();
                    }
                });
    }

    @Override
    public void setEditCommentAction(
            LongConsumer action) {
        editCommentAction = action;
    }

    @Override
    public void setDeleteCommentAction(
            LongConsumer action) {
        deleteCommentAction = action;
    }

    @Override
    public void showRecord(
            ContentRecord record, boolean myRecord) {
        recordTitleLabel.setText(record.getTitle());
        authorNameLabel.setText(
                record.getAuthorNickname());
        youtubeUrlLabel.setText(record.getYoutubeUrl());
        contentTextArea.setText(record.getContent());
        contentTextArea.setCaretPosition(0);

        editButton.setVisible(myRecord);
        deleteButton.setVisible(myRecord);
        
        this.myRecord = myRecord;

        if (myRecord) {
            likeButton.setToolTipText(
                    "내 기록에는 좋아요를 누를 수 없습니다.");
            scrapButton.setToolTipText(
                    "내 기록은 스크랩할 수 없습니다.");
        } else {
            likeButton.setToolTipText(null);
            scrapButton.setToolTipText(null);
        }

        updateReactionButtons();
    }

    @Override
    public void showComments(
            List<Comment> comments,
            long loggedInUserId) {

        commentListPanel.removeAll();
        commentCountLabel.setText(
                "댓글(" + comments.size() + ")");

        for (Comment comment : comments) {
            final long commentId = comment.getCommentId();

            JPanel commentItemPanel = new JPanel();
            commentItemPanel.setLayout(null);
            commentItemPanel.setBackground(Color.WHITE);
            commentItemPanel.setAlignmentX(
                    Component.LEFT_ALIGNMENT);
            commentItemPanel.setPreferredSize(
                    new Dimension(621, 76));
            commentItemPanel.setMaximumSize(
                    new Dimension(Integer.MAX_VALUE, 76));

            JLabel userLabel = new JLabel(
                    comment.getAuthorNickname());
            userLabel.setBounds(0, 5, 85, 20);
            commentItemPanel.add(userLabel);

            JTextArea contentArea = new JTextArea(
                    comment.getContent());
            contentArea.setEditable(false);
            contentArea.setLineWrap(true);
            contentArea.setWrapStyleWord(true);
            contentArea.setBackground(Color.WHITE);
            contentArea.setBounds(90, 5, 350, 55);
            commentItemPanel.add(contentArea);

            String timeText = "";
            if (comment.getCreatedAt() != null) {
                timeText = comment.getCreatedAt()
                        .format(DATE_FORMAT);
            }

            JLabel timeLabel = new JLabel(timeText);
            timeLabel.setBounds(450, 5, 165, 20);
            commentItemPanel.add(timeLabel);

            if (comment.getUserId() == loggedInUserId) {
                JButton commentEditButton =
                        new JButton("수정");
                commentEditButton.setBounds(
                        475, 35, 65, 30);
                commentEditButton.addActionListener(
                        new ActionListener() {
                            @Override
                            public void actionPerformed(
                                    ActionEvent event) {
                                editCommentAction.accept(
                                        commentId);
                            }
                        });
                commentItemPanel.add(commentEditButton);

                JButton commentDeleteButton =
                        new JButton("삭제");
                commentDeleteButton.setBounds(
                        549, 35, 65, 30);
                commentDeleteButton.addActionListener(
                        new ActionListener() {
                            @Override
                            public void actionPerformed(
                                    ActionEvent event) {
                                deleteCommentAction.accept(
                                        commentId);
                            }
                        });
                commentItemPanel.add(commentDeleteButton);
            }

            commentListPanel.add(commentItemPanel);
        }

        int listHeight = comments.size() * 76;
        int inputY = 34 + listHeight + 12;
        int sectionHeight = inputY + 50;
        int panelHeight = 309 + sectionHeight + 30;

        commentListPanel.setBounds(
                0, 34, 621, listHeight);
        commentInputPanel.setBounds(
                0, inputY, 621, 42);
        commentSectionPanel.setBounds(
                32, 309, 621, sectionHeight);

        panel.setPreferredSize(
                new Dimension(670, panelHeight));
        panel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, panelHeight));

        commentListPanel.revalidate();
        commentListPanel.repaint();
        detailContentPanel.revalidate();
        detailContentPanel.repaint();
    }

    @Override
    public void showLikeState(
            boolean liked, int count) {
        if (liked) {
            likeButton.setText("좋아요 취소 (" + count + ")");
        } else {
            likeButton.setText("좋아요 (" + count + ")");
        }
    }

    @Override
    public void showScrapState(boolean scrapped) {
        if (scrapped) {
            scrapButton.setText("스크랩 취소");
        } else {
            scrapButton.setText("스크랩");
        }
    }

    @Override
    public String getNewCommentContent() {
        return commentWriteTextArea.getText();
    }

    @Override
    public void clearNewCommentContent() {
        commentWriteTextArea.setText("");
    }

    @Override
    public String askEditedComment(
            String currentContent) {
        return JOptionPane.showInputDialog(
                this, "댓글을 수정해 주세요.",
                currentContent);
    }

    @Override
    public boolean confirmDeleteRecord() {
        int answer = JOptionPane.showConfirmDialog(
                this,
                "이 기록을 삭제하시겠습니까?",
                "기록 삭제",
                JOptionPane.YES_NO_OPTION);
        return answer == JOptionPane.YES_OPTION;
    }

    @Override
    public boolean confirmDeleteComment() {
        int answer = JOptionPane.showConfirmDialog(
                this,
                "이 댓글을 삭제하시겠습니까?",
                "댓글 삭제",
                JOptionPane.YES_NO_OPTION);
        return answer == JOptionPane.YES_OPTION;
    }

    @Override
    public void setBusy(boolean busy) {
        editButton.setEnabled(!busy);
        deleteButton.setEnabled(!busy);
        this.busy = busy;
        updateReactionButtons();
        commentRegisterButton.setEnabled(!busy);
        commentWriteTextArea.setEnabled(!busy);

        for (Component item :
                commentListPanel.getComponents()) {
            if (item instanceof JPanel) {
                for (Component child :
                        ((JPanel) item).getComponents()) {
                    if (child instanceof JButton) {
                        child.setEnabled(!busy);
                    }
                }
            }
        }
        
        backToMainButton.setEnabled(!busy);
    }
    

    @Override
    public void showMessage(String message) {
        JOptionPane.showMessageDialog(
                this, message, "안내",
                JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    public void showError(String message) {
        JOptionPane.showMessageDialog(
                this, message, "오류",
                JOptionPane.ERROR_MESSAGE);
    }
    
    @Override
    public void setAuthorAction(final Runnable action) {
        authorNameLabel.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR));

        authorNameLabel.setToolTipText(
                "작성자 프로필 보기");

        authorNameLabel.addMouseListener(
                new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent event) {
                        action.run();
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
    
    private void updateReactionButtons() {
        boolean enabled = !busy && !myRecord;

        likeButton.setEnabled(enabled);
        scrapButton.setEnabled(enabled);
    }
}