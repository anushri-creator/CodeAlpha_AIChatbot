
import javax.swing.*;
import java.awt.*;

public class ChatbotGUI extends JFrame {

    private ChatbotEngine chatbot;

    private JTextArea chatArea;
    private JTextField inputField;

    public ChatbotGUI() {

        chatbot = new ChatbotEngine();

        setTitle("Nova - AI Chat Assistant");
        setSize(700, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        getContentPane().setBackground(
                new Color(240, 244, 248));

        setLayout(new BorderLayout());

        add(createHeader(), BorderLayout.NORTH);
        add(createChatPanel(), BorderLayout.CENTER);
        add(createInputPanel(), BorderLayout.SOUTH);

        addMessage("Nova",
                "Hello! I am Nova. Ask me anything from my FAQ knowledge base.");

        setVisible(true);
    }

    private JPanel createHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(25, 40, 65));
        header.setBorder(
                BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JLabel title = new JLabel("NOVA  |  AI CHAT ASSISTANT");
        title.setFont(new Font("Arial", Font.BOLD, 21));
        title.setForeground(Color.WHITE);

        JLabel status = new JLabel("Online");
        status.setForeground(new Color(100, 220, 150));

        header.add(title, BorderLayout.WEST);
        header.add(status, BorderLayout.EAST);

        return header;
    }

    private JPanel createChatPanel() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15));

        chatArea = new JTextArea();

        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        chatArea.setFont(new Font("Arial", Font.PLAIN, 15));
        chatArea.setBackground(Color.WHITE);
        chatArea.setMargin(new Insets(15, 15, 15, 15));

        JScrollPane scrollPane = new JScrollPane(chatArea);

        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createInputPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setBackground(new Color(240, 244, 248));
        panel.setBorder(
                BorderFactory.createEmptyBorder(12, 15, 15, 15));

        inputField = new JTextField();
        inputField.setFont(new Font("Arial", Font.PLAIN, 15));

        JButton sendButton = new JButton("Send");
        sendButton.setBackground(new Color(25, 100, 170));
        sendButton.setForeground(Color.WHITE);
        sendButton.setFocusPainted(false);

        sendButton.addActionListener(e -> sendMessage());

        inputField.addActionListener(e -> sendMessage());

        panel.add(inputField, BorderLayout.CENTER);
        panel.add(sendButton, BorderLayout.EAST);

        return panel;
    }

    private void sendMessage() {

        String question = inputField.getText().trim();

        if (question.isEmpty()) {
            return;
        }

        addMessage("You", question);

        String response = chatbot.getResponse(question);

        addMessage("Nova", response);

        inputField.setText("");
        inputField.requestFocus();
    }

    private void addMessage(String sender, String message) {

        chatArea.append(sender + ":\n");
        chatArea.append(message + "\n\n");

        chatArea.setCaretPosition(
                chatArea.getDocument().getLength());
    }
}
