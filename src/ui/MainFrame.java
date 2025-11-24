package ui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import javax.swing.*;

public class MainFrame extends JFrame {

    private JPanel contentPanel;
    private JPanel menuPanel;
    private String currentPanelName = "Trang chủ";

    private static final Color PINK_DARK = new Color(230, 180, 190);
    private static final Color PINK_LIGHT = new Color(255, 235, 240);
    private static final Color TEXT_NORMAL = Color.BLACK;
    private static final Color TEXT_HOVER = Color.WHITE;
    private static final Color TEXT_ACTIVE = Color.WHITE;
    private static final Color LOGO_BG_COLOR = new Color(200, 100, 120);

    public MainFrame() {
        super.setTitle("Hệ thống Quản lý Thú Cưng");
        super.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        super.setLayout(new BorderLayout());

        createMenuBar();

        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(PINK_LIGHT);
        super.add(contentPanel, BorderLayout.CENTER);

        showPanel("Trang chủ");

        super.setSize(1200, 750);
        super.setLocationRelativeTo(null);
    }

    private String getCurrentPanelName() {
        return currentPanelName;
    }

    private void createMenuBar() {
        menuPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 15));
        menuPanel.setBackground(PINK_DARK);

        BufferedImage originalImage = null;
        String path = "/resources/Logo.png";

        try {
            java.net.URL imgURL = getClass().getResource(path);

            if (imgURL != null) {
                originalImage = ImageIO.read(imgURL);
            } else {
                System.err.println("Không tìm thấy file ảnh: " + path + ". Dùng biểu tượng mặc định.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        JButton logoButton;

        final int ICON_SIZE = 98;
        final int BUTTON_SIZE = 60;

        if (originalImage != null) {
            Image scaledImg = originalImage.getScaledInstance(ICON_SIZE, ICON_SIZE, Image.SCALE_SMOOTH);
            ImageIcon scaledIcon = new ImageIcon(scaledImg);

            logoButton = new CircularButton(scaledIcon, PINK_DARK);

            logoButton.setPreferredSize(new Dimension(BUTTON_SIZE, BUTTON_SIZE));
            logoButton.setText(null);

        } else {
            logoButton = new JButton("🐾");
            logoButton.setFont(new Font("Arial", Font.BOLD, 24));
            logoButton.setBackground(PINK_DARK);
            logoButton.setOpaque(true);
            logoButton.setBorderPainted(false);
            logoButton.setPreferredSize(new Dimension(50, 50));
        }

        logoButton.setForeground(Color.WHITE);

        logoButton.addActionListener(e -> showPanel("Trang chủ"));
        menuPanel.add(logoButton);

        // ⭐ CẬP NHẬT: Thêm "Tồn kho" vào menu
        String[] menuItems = {"Quản lí thú cưng", "Quản lí giao dịch", "Nhà cung cấp", "Tồn kho", "Doanh thu"};

        for (String item : menuItems) {
            JButton btn = new JButton(item);
            btn.setFont(new Font("Arial", Font.BOLD, 18));
            btn.setBackground(PINK_DARK);
            btn.setBorderPainted(false);
            btn.setFocusPainted(false);

            btn.setForeground(TEXT_NORMAL);

            if (item.equals(currentPanelName)) {
                btn.setForeground(TEXT_ACTIVE);
            }

            btn.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    btn.setForeground(TEXT_HOVER);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    if (btn.getText().equals(getCurrentPanelName())) {
                        btn.setForeground(TEXT_ACTIVE);
                    } else {
                        btn.setForeground(TEXT_NORMAL);
                    }
                }
            });

            btn.addActionListener(e -> showPanel(item));
            menuPanel.add(btn);
        }

        super.add(menuPanel, BorderLayout.NORTH);
    }

    public void showPanel(String panelName) {
        contentPanel.removeAll();

        currentPanelName = panelName;

        if (menuPanel != null) {
            if (panelName.equals("Trang chủ")) {
                if (menuPanel.isVisible()) {
                    super.remove(menuPanel);
                    menuPanel.setVisible(false);
                }
            } else {
                if (!menuPanel.isVisible()) {
                    super.add(menuPanel, BorderLayout.NORTH);
                    menuPanel.setVisible(true);
                }
            }
        }

        JPanel newPanel = null;

        switch (panelName) {
            case "Trang chủ":
                newPanel = new Trangchu();
                break;

            case "Quản lí giao dịch":
                newPanel = new ui.GiaoDich();
                break;
                
            case "Quản lí thú cưng":
                newPanel = new QuanLyThuCung();
                break;
                
            case "Nhà cung cấp":
                newPanel = new NCC();
                break;
                
            case "Tồn kho":        // ⭐ THÊM MỚI
                newPanel = new TonKho();
                break;
                
            case "Doanh thu":
                newPanel = new DoanhThu();
                break;

            default:
                newPanel = createPlaceholderPanel("Chọn một chức năng");
                break;
        }

        if (newPanel != null) {
            contentPanel.add(newPanel, BorderLayout.CENTER);
        } else {
            contentPanel.add(createPlaceholderPanel("Lỗi tải trang: " + panelName), BorderLayout.CENTER);
        }

        if (menuPanel != null && menuPanel.isVisible()) {
            updateMenuColors(panelName);
        }

        contentPanel.revalidate();
        contentPanel.repaint();
        super.revalidate();
        super.repaint();
    }

    private void updateMenuColors(String activePanelName) {
        for (Component comp : menuPanel.getComponents()) {
            if (comp instanceof JButton btn) {
                if (btn.getText() == null || btn.getText().isEmpty()) {
                    continue;
                }

                if (btn.getText().equals(activePanelName)) {
                    btn.setForeground(TEXT_ACTIVE);
                } else {
                    btn.setForeground(TEXT_NORMAL);
                }
            }
        }
    }

    private JPanel createPlaceholderPanel(String title) {
        JPanel panel = new JPanel(new GridBagLayout());
        JLabel label = new JLabel("--- Trang " + title + " sẽ được tạo ở đây ---", SwingConstants.CENTER);
        label.setFont(new Font("Arial", Font.ITALIC, 20));
        panel.setBackground(PINK_LIGHT);
        panel.add(label);
        return panel;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MainFrame().setVisible(true);
        });
    }
}

class CircularButton extends JButton {

    private Color backgroundColor;

    public CircularButton(Icon icon, Color bgColor) {
        super(icon);
        this.backgroundColor = bgColor;
        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int diameter = Math.min(getWidth(), getHeight());
        int x = (getWidth() - diameter) / 2;
        int y = (getHeight() - diameter) / 2;

        g2.setColor(backgroundColor);
        g2.fillOval(x, y, diameter, diameter);

        if (getIcon() != null) {
            Icon icon = getIcon();
            int iconX = x + (diameter - icon.getIconWidth()) / 2;
            int iconY = y + (diameter - icon.getIconHeight()) / 2;
            icon.paintIcon(this, g2, iconX, iconY);
        }

        g2.dispose();
    }

    @Override
    public boolean contains(int x, int y) {
        int diameter = Math.min(getWidth(), getHeight());
        int radius = diameter / 2;
        int centerX = getWidth() / 2;
        int centerY = getHeight() / 2;

        return (Math.pow(x - centerX, 2) + Math.pow(y - centerY, 2)) <= Math.pow(radius, 2);
    }
}