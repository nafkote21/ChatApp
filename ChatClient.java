import javax.swing.*;// for GUI
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;//for socket programming

public class ChatClient extends JFrame {
    private final JPanel chatPanel = new JPanel();
    private final JTextField inputField = new JTextField();
    private Socket socket;
    private DataInputStream dis;
    private DataOutputStream dos;

    // constructor for ChatClient class user interface
    public ChatClient() {
        super("Client"); // set the title of window to client JFrame frame = new JFrame("Client");
        buildUI();
        connectToServer();
        addWindowCloseHandler();
        setVisible(true); // to appear the window
    }

    private void buildUI() { // method to all GUI component
        setSize(350, 400); // window size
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

        sendBtn.addActionListener(e -> sendMessage());// When the Send button is clicked, it calls sendMessage().
        inputField.addActionListener(e -> sendMessage());// When the user presses Enter inside the text field, it also
                                                         // calls sendMessage().

        setLocation(100, 200);

    }

    private void connectToServer() {
        Thread t = new Thread(() -> {// using thread concept to create network
            try {
                socket = new Socket("localhost", 3333);
                SwingUtilities.invokeLater(() -> addSystem("Connected to server."));
                dis = new DataInputStream(socket.getInputStream());
                dos = new DataOutputStream(socket.getOutputStream());

                // read loop
                while (!socket.isClosed()) {
                    String msg = dis.readUTF();
                    SwingUtilities.invokeLater(() -> addMessage(msg, false));
                }
            } catch (ConnectException ce) {
                SwingUtilities.invokeLater(() -> addSystem("Cannot connect to server. Start server first."));
            } catch (SocketException se) {
                SwingUtilities.invokeLater(() -> addSystem("Socket closed."));
            } catch (Exception ex) {
                ex.printStackTrace();
                SwingUtilities.invokeLater(() -> addSystem("Error: " + ex.getMessage()));
            } finally {
                closeAll();
            }
        });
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
                addMessage(msg, true);
                inputField.setText("");
            } else {
                addSystem("Not connected to server.");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            addSystem("Send failed: " + ex.getMessage());
        }
    }

    private void addMessage(String text, boolean sentByMe) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        JLabel bubble = new JLabel("<html><p style='width:180px;'>" + escapeHtml(text) + "</p></html>");
        bubble.setOpaque(true);
        bubble.setBorder(BorderFactory.createEmptyBorder(4, 6, 6, 6));

        if (sentByMe) {
            bubble.setBackground(new Color(150, 159, 237)); // lightblue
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

    private void addSystem(String s) {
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
    }

    private static String escapeHtml(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ChatClient::new);
    }
}
