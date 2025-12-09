import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;

public class ChatServer extends JFrame {
    private final JPanel chatPanel = new JPanel();
    private final JTextField inputField = new JTextField();
    private ServerSocket serverSocket;
    private Socket socket;
    private DataInputStream dis;
    private DataOutputStream dos;

    public ChatServer() {
        super("Server");
        buildUI();
        startServer();
        addWindowCloseHandler();
    }

    private void buildUI() {
        setSize(350, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        chatPanel.setLayout(new BoxLayout(chatPanel, BoxLayout.Y_AXIS));
        JScrollPane scroll = new JScrollPane(chatPanel);
        add(scroll, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        JButton sendBtn = new JButton("Send");
        bottom.add(inputField, BorderLayout.CENTER);
        bottom.add(sendBtn, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);

        sendBtn.addActionListener(e -> sendMessage());
        inputField.addActionListener(e -> sendMessage());

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void startServer() {//chat app functionalities  by using socket programming and thread
        Thread t = new Thread(() -> {
            try {
                serverSocket = new ServerSocket(3333);
                appendSystem("Server started on port 3333. Waiting for client...");
                socket = serverSocket.accept();
                appendSystem("Client connected: " + socket.getRemoteSocketAddress());

                dis = new DataInputStream(socket.getInputStream());
                dos = new DataOutputStream(socket.getOutputStream());

                // read loop
                while (!socket.isClosed()) {
                    String msg = dis.readUTF();
                    SwingUtilities.invokeLater(() -> addMessage(msg, false));
                }
            } catch (SocketException se) {
                appendSystem("Socket closed.");
            } catch (Exception ex) {
                ex.printStackTrace();
                appendSystem("Error: " + ex.getMessage());
            } finally {
                closeAll();
            }
        });//we can also create other users by another thread to create multi chat
        t.start();
    }

    private void sendMessage() {
        try {
            String msg = inputField.getText().trim();
            if (msg.isEmpty())
                return;

            if (dos != null) {
                dos.writeUTF(msg);
                dos.flush();
                addMessage(msg, true); // show on server UI as sent
                inputField.setText("");
            } else {
                appendSystem("No client connected yet.");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            appendSystem("Send failed: " + ex.getMessage());
        }
    }

    private void addMessage(String text, boolean sentByMe) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        JLabel bubble = new JLabel("<html><p style='width:220px;'>" + escapeHtml(text) + "</p></html>");
        bubble.setOpaque(true);
        bubble.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        if (sentByMe) {
            bubble.setBackground(new Color(100, 149, 237)); // blue
            bubble.setForeground(Color.WHITE);
            wrapper.add(bubble, BorderLayout.EAST);
        } else {
            bubble.setBackground(Color.LIGHT_GRAY);
            bubble.setForeground(Color.BLACK);
            wrapper.add(bubble, BorderLayout.WEST);
        }

        wrapper.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        chatPanel.add(wrapper);
        chatPanel.revalidate();
        // auto-scroll
        SwingUtilities.invokeLater(() -> {
            JScrollBar vert = ((JScrollPane) chatPanel.getParent().getParent()).getVerticalScrollBar();
            vert.setValue(vert.getMaximum());
        });
    }

    private void appendSystem(String s) {
        addMessage("[SYSTEM] " + s, false);
    }

    private void addWindowCloseHandler() {
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                closeAll();
                System.exit(0);
            }
        });
    }

    private void closeAll() {
        try {
            if (dis != null)
                dis.close();
        } catch (Exception ignored) {
        }
        try {
            if (dos != null)
                dos.close();
        } catch (Exception ignored) {
        }
        try {
            if (socket != null && !socket.isClosed())
                socket.close();
        } catch (Exception ignored) {
        }
        try {
            if (serverSocket != null && !serverSocket.isClosed())
                serverSocket.close();
        } catch (Exception ignored) {
        }
    }

    private static String escapeHtml(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ChatServer::new);
    }
}
