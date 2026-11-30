package remindview.view;

import javax.swing.JPanel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JOptionPane;
import java.awt.Color;
import java.awt.Font;
import javax.swing.ButtonGroup;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JButton;

public class RecordFormPanel extends JPanel implements RecordFormView {

	private static final long serialVersionUID = 1L;
	private JTextField youtubeUrlField;
	private JTextField recordTitleField;
	private JTextArea recordFormTextArea;
	private JRadioButton publicRadioButton;
	private JRadioButton privateRadioButton;
	private JButton saveButton;
	private JButton cancelButton;
	
	
	/**
	 * Create the panel.
	 */
	public RecordFormPanel() {
	    setLayout(null);
	    setBackground(Color.WHITE);

	    JLabel titleLabel = new JLabel("기록 작성 · 수정");
	    titleLabel.setFont(new Font("Dialog", Font.BOLD, 23));
	    titleLabel.setBounds(32, 27, 300, 38);
	    add(titleLabel);

	    JLabel urlLabel = new JLabel("YouTube URL");
	    urlLabel.setFont(new Font("Dialog", Font.BOLD, 13));
	    urlLabel.setBounds(32, 78, 150, 20);
	    add(urlLabel);

	    youtubeUrlField = new JTextField();
	    youtubeUrlField.setBounds(32, 103, 634, 34);
	    add(youtubeUrlField);

	    JLabel recordTitleLabel = new JLabel("제목");
	    recordTitleLabel.setFont(new Font("Dialog", Font.BOLD, 13));
	    recordTitleLabel.setBounds(32, 151, 150, 20);
	    add(recordTitleLabel);

	    recordTitleField = new JTextField();
	    recordTitleField.setBounds(32, 176, 634, 34);
	    add(recordTitleField);

	    JLabel recordFormLabel = new JLabel("내용");
	    recordFormLabel.setFont(new Font("Dialog", Font.BOLD, 13));
	    recordFormLabel.setBounds(32, 224, 150, 20);
	    add(recordFormLabel);

	    JScrollPane scrollPane = new JScrollPane();
	    scrollPane.setBounds(32, 249, 634, 166);
	    add(scrollPane);

	    recordFormTextArea = new JTextArea();
	    recordFormTextArea.setLineWrap(true);
	    recordFormTextArea.setWrapStyleWord(true);
	    recordFormTextArea.setMargin(new java.awt.Insets(10, 10, 10, 10));
	    scrollPane.setViewportView(recordFormTextArea);

	    JLabel visibilityLabel = new JLabel("공개 설정");
	    visibilityLabel.setFont(new Font("Dialog", Font.BOLD, 13));
	    visibilityLabel.setBounds(32, 428, 150, 20);
	    add(visibilityLabel);

	    publicRadioButton = new JRadioButton("공개");
	    publicRadioButton.setBackground(Color.WHITE);
	    publicRadioButton.setBounds(28, 451, 80, 26);
	    add(publicRadioButton);

	    privateRadioButton = new JRadioButton("비공개");
	    privateRadioButton.setBackground(Color.WHITE);
	    privateRadioButton.setBounds(110, 451, 90, 26);
	    add(privateRadioButton);

	    ButtonGroup visibilityGroup = new ButtonGroup();
	    visibilityGroup.add(publicRadioButton);
	    visibilityGroup.add(privateRadioButton);
	    publicRadioButton.setSelected(true);

	    saveButton = new JButton("저장");
	    saveButton.setBounds(32, 488, 70, 34);
	    add(saveButton);

	    cancelButton = new JButton("취소");
	    cancelButton.setBounds(112, 488, 70, 34);
	    add(cancelButton);
	}
	
	@Override
	public String getYoutubeUrl() {
	    return youtubeUrlField.getText();
	}

	@Override
	public String getRecordTitle() {
	    return recordTitleField.getText();
	}

	@Override
	public String getRecordContent() {
	    return recordFormTextArea.getText();
	}

	@Override
	public boolean isShared() {
	    return publicRadioButton.isSelected();
	}

	@Override
	public void setSaveAction(final Runnable action) {
	    saveButton.addActionListener(new ActionListener() {
	        @Override
	        public void actionPerformed(ActionEvent e) {
	            action.run();
	        }
	    });
	}

	@Override
	public void setCancelAction(final Runnable action) {
	    cancelButton.addActionListener(new ActionListener() {
	        @Override
	        public void actionPerformed(ActionEvent e) {
	            action.run();
	        }
	    });
	}

	@Override
	public void clearForm() {
	    youtubeUrlField.setText("");
	    recordTitleField.setText("");
	    recordFormTextArea.setText("");
	    publicRadioButton.setSelected(true);
	    recordFormTextArea.setCaretPosition(0);
	}

	@Override
	public void setFormData(String youtubeUrl, String title,String content, boolean shared) {
	    youtubeUrlField.setText(youtubeUrl == null ? "" : youtubeUrl);
	    recordTitleField.setText(title == null ? "" : title);
	    recordFormTextArea.setText(content == null ? "" : content);

	    if (shared) {
	        publicRadioButton.setSelected(true);
	    } else {
	        privateRadioButton.setSelected(true);
	    }

	    recordFormTextArea.setCaretPosition(0);
	}

	@Override
	public void showMessage(String message) {
	    JOptionPane.showMessageDialog(
	            this, message, "안내", JOptionPane.INFORMATION_MESSAGE);
	}

	@Override
	public void showError(String message) {
	    JOptionPane.showMessageDialog(
	            this, message, "오류", JOptionPane.ERROR_MESSAGE);
	}
	
	public void setBusy(boolean busy) {
	    saveButton.setEnabled(!busy);
	    cancelButton.setEnabled(!busy);
	}
}
