package ui;

import dao.QuanLiGiaoDichDAO;
import dao.QuanLyThuCungDAO;
import model.QuanLiGiaoDich;
import model.QuanLyPET;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.util.List;
import java.util.stream.Collectors;

import ui.UIHelpers.RoundedPanel;
import ui.UIHelpers.RoundedButton;
import ui.UIHelpers.RoundedBorder;

public class SuaGiaoDichDialog extends JDialog {

    private GiaoDich parentPanel;
    private QuanLiGiaoDichDAO giaoDichDAO;
    private QuanLyThuCungDAO thuCungDAO;
    private QuanLiGiaoDich giaoDichToEdit;
    
    private final Color pinkDark = new Color(139, 23, 62);
    private final Color pinkMain = new Color(210, 105, 130);
    private final Color lightPink = new Color(250, 241, 245);
    private final Color primaryBg = new Color(255, 230, 235);
    private final Color btnSaveBg = new Color(240, 130, 160);
    private final Color btnDeleteBg = new Color(175, 45, 45);
    
    private static final DateTimeFormatter DATE_FORMATTER_VN = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    
    private JTextField txtMaHD;
    private JTextField txtNgayLap;
    private JTextField txtTenKH;
    private JTextField txtSDT;
    private JComboBox<String> cbMaPet;
    private JTextField txtTenPet;
    private JTextField txtGiaPet;
    private JTextField txtTongTien;
    private JComboBox<String> cbTrangThai;
    
    private List<String> availablePetIds;

    public SuaGiaoDichDialog(JFrame parentFrame, GiaoDich giaoDichPanel, String maHD) {
        super(parentFrame, "Sửa Thông Tin Giao Dịch", true);
        this.parentPanel = giaoDichPanel;
        this.giaoDichDAO = new QuanLiGiaoDichDAO();
        this.thuCungDAO = new QuanLyThuCungDAO();

        loadAvailablePets();
        loadGiaoDichData(maHD);
        
        if (giaoDichToEdit == null) {
            JOptionPane.showMessageDialog(parentFrame, 
                "Không tìm thấy giao dịch có mã: " + maHD, 
                "Lỗi", 
                JOptionPane.ERROR_MESSAGE);
            dispose();
            return;
        }

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(600, 620);
        setLocationRelativeTo(parentFrame);
        setResizable(false);

        JPanel contentPane = new JPanel(new BorderLayout());
        contentPane.setBackground(lightPink);

        contentPane.add(createHeader(), BorderLayout.NORTH);
        contentPane.add(createFormArea(), BorderLayout.CENTER);

        setContentPane(contentPane);
    }

    private void loadAvailablePets() {
        List<QuanLyPET> allPets = thuCungDAO.getAllPets();
        availablePetIds = allPets.stream()
            .filter(pet -> pet.getTinhTrang() != null && 
                          !pet.getTinhTrang().toLowerCase().contains("đã bán"))
            .map(QuanLyPET::getMaPet)
            .collect(Collectors.toList());
        
        availablePetIds.add(0, "Chọn Mã Pet");
    }

    private void loadGiaoDichData(String maHD) {
        try {
            List<QuanLiGiaoDich> allGiaoDich = giaoDichDAO.getAllGiaoDich();
            giaoDichToEdit = allGiaoDich.stream()
                .filter(gd -> gd.getMaHD().equals(maHD))
                .findFirst()
                .orElse(null);
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Lỗi khi tải dữ liệu: " + e.getMessage(), 
                "Lỗi CSDL", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel createHeader() {
        JPanel header = new JPanel();
        header.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 30));
        header.setBackground(lightPink);

        JLabel title = new JLabel("Sửa Thông Tin Giao Dịch");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(pinkDark);

        RoundedPanel titlePanel = new RoundedPanel(25, primaryBg);
        titlePanel.setLayout(new FlowLayout(FlowLayout.CENTER, 30, 10));
        titlePanel.add(title);
        titlePanel.setBorder(new EmptyBorder(10, 40, 10, 40));

        header.add(titlePanel);
        return header;
    }

    private JPanel createFormArea() {
        RoundedPanel formWrapper = new RoundedPanel(25, Color.WHITE);
        formWrapper.setLayout(new BoxLayout(formWrapper, BoxLayout.Y_AXIS));
        formWrapper.setBorder(new EmptyBorder(30, 40, 30, 40));

        JPanel inputGrid = new JPanel(new GridBagLayout());
        inputGrid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 15, 10, 15);
        gbc.weightx = 0.5;

        // Hàng 1: Mã HĐ (không sửa) và Ngày lập (không sửa)
        txtMaHD = createStyledTextField("Mã HĐ", false);
        txtMaHD.setForeground(pinkDark);
        gbc.gridx = 0; gbc.gridy = 0;
        inputGrid.add(txtMaHD, gbc);

        txtNgayLap = createStyledTextField("Ngày lập", false);
        txtNgayLap.setForeground(pinkDark);
        gbc.gridx = 1; gbc.gridy = 0;
        inputGrid.add(txtNgayLap, gbc);

        // Hàng 2: Tên KH và SĐT
        txtTenKH = createStyledTextField("Tên khách hàng", true);
        applyPlaceholderEffect(txtTenKH, "Tên khách hàng");
        gbc.gridx = 0; gbc.gridy = 1;
        inputGrid.add(txtTenKH, gbc);

        txtSDT = createStyledTextField("Số điện thoại", true);
        applyPlaceholderEffect(txtSDT, "Số điện thoại");
        gbc.gridx = 1; gbc.gridy = 1;
        inputGrid.add(txtSDT, gbc);

        // Hàng 3: Mã Pet (ComboBox) và Tên Pet (tự động)
        cbMaPet = createStyledComboBox(availablePetIds.toArray(new String[0]));
        cbMaPet.addActionListener(e -> updatePetInfo());
        gbc.gridx = 0; gbc.gridy = 2;
        inputGrid.add(createComboBoxWrapper(cbMaPet), gbc);

        txtTenPet = createStyledTextField("Tên Pet (tự động)", false);
        txtTenPet.setForeground(Color.DARK_GRAY);
        gbc.gridx = 1; gbc.gridy = 2;
        inputGrid.add(txtTenPet, gbc);

        // Hàng 4: Giá Pet (tự động) và Tổng tiền (tự động)
        txtGiaPet = createStyledTextField("Giá Pet (tự động)", false);
        txtGiaPet.setForeground(Color.DARK_GRAY);
        gbc.gridx = 0; gbc.gridy = 3;
        inputGrid.add(txtGiaPet, gbc);

        txtTongTien = createStyledTextField("Tổng tiền", false);
        txtTongTien.setForeground(pinkDark);
        gbc.gridx = 1; gbc.gridy = 3;
        inputGrid.add(txtTongTien, gbc);

        // Hàng 5: Trạng thái
        cbTrangThai = createStyledComboBox(new String[]{"Chưa thanh toán", "Đã thanh toán"});
        cbTrangThai.addActionListener(e -> updateTrangThaiPet());
        gbc.gridx = 0; gbc.gridy = 4;
        gbc.gridwidth = 2;
        inputGrid.add(createComboBoxWrapper(cbTrangThai), gbc);
        gbc.gridwidth = 1;

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 20));
        buttonPanel.setOpaque(false);

        JButton btnSave = createRoundedButton("Lưu", btnSaveBg, Color.WHITE, 120, 50);
        btnSave.addActionListener(this::handleSave);

        JButton btnDelete = createRoundedButton("Xóa", btnDeleteBg, Color.WHITE, 120, 50);
        btnDelete.addActionListener(this::handleDelete);

        JButton btnCancel = createRoundedButton("Hủy", pinkMain, Color.WHITE, 120, 50);
        btnCancel.addActionListener(e -> dispose());

        buttonPanel.add(btnSave);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnCancel);

        formWrapper.add(inputGrid);
        formWrapper.add(buttonPanel);

        JPanel centerWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        centerWrapper.setBackground(lightPink);
        centerWrapper.add(formWrapper);
        return centerWrapper;
    }

    private void updatePetInfo() {
        String selectedMaPet = (String) cbMaPet.getSelectedItem();
        
        if (selectedMaPet == null || selectedMaPet.equals("Chọn Mã Pet")) {
            txtTenPet.setText("Tên Pet (tự động)");
            txtGiaPet.setText("Giá Pet (tự động)");
            txtTongTien.setText("0");
            return;
        }

        QuanLyPET pet = thuCungDAO.getPetById(selectedMaPet);
        if (pet != null) {
            txtTenPet.setText(pet.getTenPet());
            txtGiaPet.setText(String.format("%,d VND", pet.getGiaBan()));
            txtTongTien.setText(String.format("%,d VND", pet.getGiaBan()));
        } else {
            txtTenPet.setText("Không tìm thấy");
            txtGiaPet.setText("0");
            txtTongTien.setText("0");
        }
    }

    private void updateTrangThaiPet() {
        String trangThai = (String) cbTrangThai.getSelectedItem();
        String maPet = (String) cbMaPet.getSelectedItem();
        
        if (maPet != null && !maPet.equals("Chọn Mã Pet")) {
            if ("Đã thanh toán".equals(trangThai)) {
                JOptionPane.showMessageDialog(this,
                    "⚠ Khi lưu, thú cưng sẽ được đánh dấu là 'Đã bán'",
                    "Thông báo",
                    JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    private void loadFormData() {
        if (giaoDichToEdit == null) return;

        txtMaHD.setText(giaoDichToEdit.getMaHD());
        
        if (giaoDichToEdit.getNgayLap() != null) {
            txtNgayLap.setText(giaoDichToEdit.getNgayLap().format(DATE_FORMATTER_VN));
        }

        txtTenKH.setText(giaoDichToEdit.getTenKhachHang());
        txtTenKH.setForeground(Color.BLACK);

        txtSDT.setText(giaoDichToEdit.getSDT());
        txtSDT.setForeground(Color.BLACK);

        txtTongTien.setText(String.format("%,d VND", (long)giaoDichToEdit.getTongTien()));

        cbTrangThai.setSelectedItem(giaoDichToEdit.getTrangThai());
        
        cbMaPet.setSelectedIndex(0);
    }

    private void handleSave(ActionEvent e) {
        String tenKH = txtTenKH.getText().trim();
        String sdt = txtSDT.getText().trim();
        String trangThai = (String) cbTrangThai.getSelectedItem();
        String maPet = (String) cbMaPet.getSelectedItem();

        if (isPlaceholder(txtTenKH, "Tên khách hàng") || 
            isPlaceholder(txtSDT, "Số điện thoại")) {
            JOptionPane.showMessageDialog(this,
                "Vui lòng điền đầy đủ thông tin!",
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        double tongTien = giaoDichToEdit.getTongTien();
        
        if (maPet != null && !maPet.equals("Chọn Mã Pet")) {
            QuanLyPET pet = thuCungDAO.getPetById(maPet);
            if (pet != null) {
                tongTien = pet.getGiaBan();
                
                if ("Đã thanh toán".equals(trangThai)) {
                    try {
                        pet.setTinhTrang("Đã bán");
                        thuCungDAO.updatePet(pet);
                    } catch (SQLException ex) {
                        JOptionPane.showMessageDialog(this,
                            "Lỗi cập nhật trạng thái thú cưng: " + ex.getMessage(),
                            "Lỗi",
                            JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                }
            }
        }

        giaoDichToEdit.setTenKhachHang(tenKH);
        giaoDichToEdit.setSDT(sdt);
        giaoDichToEdit.setTongTien(tongTien);
        giaoDichToEdit.setTrangThai(trangThai);

        // GHI CHÚ: Hiện tại QuanLiGiaoDichDAO chưa có phương thức updateGiaoDich
        // Bạn cần thêm phương thức này vào DAO
        JOptionPane.showMessageDialog(this,
            "✓ Cập nhật giao dịch thành công!\n" +
            "Mã HĐ: " + giaoDichToEdit.getMaHD() +
            "\n\nLưu ý: Bạn cần thêm phương thức updateGiaoDich() vào QuanLiGiaoDichDAO",
            "Thành công",
            JOptionPane.INFORMATION_MESSAGE);

        try {
            parentPanel.loadDataToTable();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }

        dispose();
    }

    private void handleDelete(ActionEvent e) {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Bạn có chắc chắn muốn xóa giao dịch " + giaoDichToEdit.getMaHD() + "?",
            "Xác nhận xóa",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                boolean success = giaoDichDAO.deleteGiaoDich(giaoDichToEdit.getMaHD());
                
                if (success) {
                    JOptionPane.showMessageDialog(this,
                        "Xóa giao dịch thành công!",
                        "Thành công",
                        JOptionPane.INFORMATION_MESSAGE);
                    
                    parentPanel.loadDataToTable();
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this,
                        "Xóa giao dịch thất bại!",
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                    "Lỗi: " + ex.getMessage(),
                    "Lỗi CSDL",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Helper methods
    private boolean isPlaceholder(JTextField field, String placeholder) {
        return field.getText().trim().isEmpty() || field.getText().equals(placeholder);
    }

    private JTextField createStyledTextField(String placeholder, boolean editable) {
        JTextField field = new JTextField();
        field.setPreferredSize(new Dimension(200, 45));
        field.setFont(new Font("SansSerif", Font.PLAIN, 15));
        field.setText(placeholder);

        Color borderColor = editable ? new Color(245, 210, 220) : new Color(220, 190, 200);
        Color bgColor = editable ? Color.WHITE : new Color(255, 250, 252);
        Color fgColor = editable ? Color.GRAY.brighter() : pinkDark;

        field.setForeground(fgColor);
        field.setBackground(bgColor);
        field.setBorder(new RoundedBorder(25, borderColor));
        field.setEditable(editable);

        field.setBorder(BorderFactory.createCompoundBorder(
            field.getBorder(),
            new EmptyBorder(0, 15, 0, 15)
        ));

        return field;
    }

    private void applyPlaceholderEffect(JTextField field, String placeholder) {
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (field.getText().equals(placeholder)) {
                    field.setText("");
                    field.setForeground(Color.BLACK);
                }
            }
            @Override
            public void focusLost(FocusEvent e) {
                if (field.getText().isEmpty()) {
                    field.setForeground(Color.GRAY.brighter());
                    field.setText(placeholder);
                } else {
                    field.setForeground(Color.BLACK);
                }
            }
        });
    }

    private JComboBox<String> createStyledComboBox(String[] items) {
        JComboBox<String> comboBox = new JComboBox<>(items);
        comboBox.setPreferredSize(new Dimension(200, 45));
        comboBox.setFont(new Font("SansSerif", Font.PLAIN, 15));
        comboBox.setBackground(Color.WHITE);
        comboBox.setBorder(new RoundedBorder(25, new Color(245, 210, 220)));
        return comboBox;
    }

    private JPanel createComboBoxWrapper(JComboBox<String> comboBox) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(comboBox, BorderLayout.CENTER);
        return wrapper;
    }

    private JButton createRoundedButton(String text, Color bg, Color fg, int w, int h) {
        JButton btn = new RoundedButton(text, bg, fg);
        btn.setPreferredSize(new Dimension(w, h));
        return btn;
    }
}