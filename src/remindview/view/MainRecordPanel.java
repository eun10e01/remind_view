package remindview.view;

import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import javax.swing.border.MatteBorder;
import java.util.List;
import java.util.function.LongConsumer;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JOptionPane;

import remindview.domain.ContentRecord;

public class MainRecordPanel extends JPanel implements MainRecordView {

    private static final long serialVersionUID = 1L;

    private JTextField searchField;
    private JPanel recordListPanel;
    
    private JButton recordButton;
    private JButton mypageButton;
    private JButton noticeButton;
    private JButton searchButton;

    private LongConsumer recordSelectedAction;

    public MainRecordPanel() {
        setLayout(null);
        setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("리마인드 뷰");
        titleLabel.setFont(new Font("Dialog", Font.BOLD, 24));
        titleLabel.setBounds(32, 32, 300, 38);
        add(titleLabel);

        recordButton = new JButton("글 작성");
        recordButton.setBounds(32, 91, 85, 36);
        add(recordButton);

        mypageButton = new JButton("마이페이지");
        mypageButton.setBounds(129, 91, 105, 36);
        add(mypageButton);

        noticeButton = new JButton("알림");
        noticeButton.setBounds(246, 91, 70, 36);
        add(noticeButton);

        searchField = new JTextField();
        searchField.setBounds(32, 145, 550, 34);
        add(searchField);

        searchButton = new JButton("검색");
        searchButton.setBounds(594, 145, 72, 34);
        add(searchButton);

        JLabel partTitleLabel = new JLabel("공개 기록 목록");
        partTitleLabel.setFont(new Font("Dialog", Font.BOLD, 18));
        partTitleLabel.setBounds(32, 192, 250, 28);
        add(partTitleLabel);

        JScrollPane scrollPane = new JScrollPane();
        scrollPane.setBounds(32, 229, 634, 280);
        scrollPane.setHorizontalScrollBarPolicy(
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        add(scrollPane);

        recordListPanel = new JPanel();
        recordListPanel.setLayout(
                new BoxLayout(recordListPanel, BoxLayout.Y_AXIS));
        recordListPanel.setBackground(Color.WHITE);
        scrollPane.setViewportView(recordListPanel);

        // 화면 배치 확인용 예시. 실제 기록을 불러올 때 교체할 부분
        recordListPanel.add(createRecordItem("자바 Swing 레이아웃 정리", "민지", "2026-11-10",
                "FlowLayout, BorderLayout, GridLayout의 차이를 정리한 기록입니다."));

        recordListPanel.add(createRecordItem("객체지향 개념 정리","지훈", "2026-11-9",
                "클래스와 객체, 상속과 다형성의 핵심 개념을 정리했습니다."));
    }

    private JPanel createRecordItem(
            String title, String writer, String date, String preview) {

        JPanel item = new JPanel();
        item.setLayout(null);
        item.setBackground(Color.WHITE);
        item.setAlignmentX(LEFT_ALIGNMENT);

        // BoxLayout 안에서도 글 하나의 높이가 유지되도록 설정
        item.setPreferredSize(new Dimension(610, 96));
        item.setMinimumSize(new Dimension(610, 96));
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));
        item.setBorder(new MatteBorder(0, 0, 1, 0,
                new Color(220, 220, 220)));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Dialog", Font.BOLD, 16));
        titleLabel.setBounds(16, 12, 590, 24);
        item.add(titleLabel);

        JLabel writerLabel = new JLabel("작성자: " + writer);
        writerLabel.setBounds(16, 43, 130, 18);
        item.add(writerLabel);

        JLabel dateLabel = new JLabel("·  " + date);
        dateLabel.setBounds(146, 43, 150, 18);
        item.add(dateLabel);

        JLabel previewLabel = new JLabel(preview);
        previewLabel.setBounds(16, 67, 590, 18);
        item.add(previewLabel);

        return item;
    }
    
    @Override
    public String getKeyword() {
        return searchField.getText();
    }

    @Override
    public void setSearchAction(Runnable action) {
        searchButton.addActionListener(e -> action.run());
        searchField.addActionListener(e -> action.run()); // Enter 키로도 검색
    }

    @Override
    public void setRecordSelectedAction(LongConsumer action) {
        recordSelectedAction = action;
    }

    public void setWriteAction(Runnable action) {
        recordButton.addActionListener(e -> action.run());
    }

    public void setMyPageAction(Runnable action) {
        mypageButton.addActionListener(e -> action.run());
    }

    public void setNotificationAction(Runnable action) {
        noticeButton.addActionListener(e -> action.run());
    }

    @Override
    public void showRecords(List<ContentRecord> records) {
        recordListPanel.removeAll();

        for (ContentRecord record : records) {
            String date = record.getCreatedAt() == null
                    ? ""
                    : record.getCreatedAt().toLocalDate().toString();

            String content = record.getContent();
            String preview = content == null ? ""
                    : content.substring(0, Math.min(content.length(), 50));

            // 현재 ContentRecord에는 작성자 닉네임이 없어 임시로 ID 표시
            JPanel item = createRecordItem(
                    record.getTitle(),
                    "ID " + record.getUserId(),
                    date,
                    preview
            );

            MouseAdapter openDetail = new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (recordSelectedAction != null) {
                        recordSelectedAction.accept(record.getRecordId());
                    }
                }
            };

            item.addMouseListener(openDetail);

            // JLabel을 눌러도 항목 클릭이 동작하도록 연결
            for (java.awt.Component child : item.getComponents()) {
                child.addMouseListener(openDetail);
            }

            recordListPanel.add(item);
        }

        recordListPanel.revalidate();
        recordListPanel.repaint();
    }

    @Override
    public void showEmptyMessage(String message) {
        recordListPanel.removeAll();
        recordListPanel.add(new JLabel(message));
        recordListPanel.revalidate();
        recordListPanel.repaint();
    }

    @Override
    public void showError(String message) {
        JOptionPane.showMessageDialog(
                this, message, "오류", JOptionPane.ERROR_MESSAGE);
    }
}