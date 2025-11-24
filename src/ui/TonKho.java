package ui;

import dao.QuanLyThuCungDAO;
import model.QuanLyPET;
import ui.UIHelpers.*;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.*;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class TonKho extends JPanel {
    
    private QuanLyThuCungDAO petDAO;
    private final Color pinkDark = new Color(139, 23, 62);
    private final Color pinkMain = new Color(210, 105, 130);
    private final Color bg = new Color(250, 241, 245);
    private final Color statCardBg = new Color(255, 230, 235);
    
    private DefaultTableModel tableModel;
    private StatCard totalPetsCard;
    private StatCard totalValueCard;
    private StatCard speciesCountCard;
    
    public TonKho() {
        petDAO = new QuanLyThuCungDAO();
        
        super.setLayout(new BorderLayout());
        super.setBackground(bg);
        
        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setOpaque(false);
        center.setBorder(BorderFactory.createEmptyBorder(12, 25, 12, 25));
        
        center.add(createTitle());
        center.add(Box.createRigidArea(new Dimension(0, 16)));
        center.add(createStatPanel());
        center.add(Box.createRigidArea(new Dimension(0, 20)));
        center.add(createTablePanel());
        
        super.add(center, BorderLayout.CENTER);
        
        loadInventoryData();
    }
    
    private JLabel createTitle() {
        JLabel title = createLabel("TỒN KHO THÚ CƯNG", 26, pinkDark, true);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        return title;
    }
    
    private JLabel createLabel(String text, int size, Color fg, boolean bold) {
        JLabel lbl = new JLabel(text, SwingConstants.CENTER);
        lbl.setFont(new Font("SansSerif", bold ? Font.BOLD : Font.PLAIN, size));
        lbl.setForeground(fg);
        return lbl;
    }
    
    private JPanel createStatPanel() {
        JPanel statPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        statPanel.setOpaque(false);
        statPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        
        totalPetsCard = new StatCard("Tổng số thú tồn", "---", statCardBg, pinkDark, pinkDark);
        totalValueCard = new StatCard("Tổng giá trị tồn", "---", statCardBg, pinkDark, pinkDark);
        speciesCountCard = new StatCard("Số loại giống", "---", statCardBg, pinkDark, pinkDark);
        
        statPanel.add(totalPetsCard);
        statPanel.add(totalValueCard);
        statPanel.add(speciesCountCard);
        
        return statPanel;
    }
    
    private JPanel createTablePanel() {
        String[] cols = {"Giống", "Số lượng tồn", "Giá trị tồn (VND)", "Giá TB (VND)"};
        
        tableModel = new DefaultTableModel(new Object[][]{}, cols) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        
        JTable table = new JTable(tableModel);
        table.setRowHeight(48);
        table.setFont(new Font("SansSerif", Font.PLAIN, 15));
        table.setShowGrid(true);
        table.setGridColor(new Color(240, 240, 240));
        table.setFillsViewportHeight(true);
        table.setBackground(new Color(255, 250, 252));
        
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 15));
        table.getTableHeader().setBackground(new Color(255, 240, 245));
        table.getTableHeader().setForeground(pinkDark.darker());
        table.getTableHeader().setPreferredSize(new Dimension(0, 40));
        
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        
        for (int i = 0; i < cols.length; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
        
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230), 1));
        scroll.setPreferredSize(new Dimension(1050, 380));
        scroll.getViewport().setBackground(new Color(255, 250, 252));
        
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.add(scroll);
        panel.setAlignmentX(Component.CENTER_ALIGNMENT);
        return panel;
    }
    
    private void loadInventoryData() {
        List<QuanLyPET> allPets = petDAO.getAllPets();
        
        List<QuanLyPET> inventoryPets = allPets.stream()
            .filter(pet -> pet.getTinhTrang() != null && 
                          !pet.getTinhTrang().toLowerCase().contains("đã bán"))
            .collect(Collectors.toList());
        
        int totalPets = inventoryPets.size();
        long totalValue = inventoryPets.stream()
            .mapToLong(QuanLyPET::getGiaBan)
            .sum();
        
        Map<String, List<QuanLyPET>> groupBySpecies = inventoryPets.stream()
            .collect(Collectors.groupingBy(QuanLyPET::getGiong));
        
        int speciesCount = groupBySpecies.size();
        
        totalPetsCard.setValue(String.valueOf(totalPets));
        totalValueCard.setValue(formatVND(totalValue) + " VND");
        speciesCountCard.setValue(String.valueOf(speciesCount));
        
        tableModel.setRowCount(0);
        
        for (Map.Entry<String, List<QuanLyPET>> entry : groupBySpecies.entrySet()) {
            String species = entry.getKey();
            List<QuanLyPET> petsBySpecies = entry.getValue();
            
            int quantity = petsBySpecies.size();
            long speciesValue = petsBySpecies.stream()
                .mapToLong(QuanLyPET::getGiaBan)
                .sum();
            long avgPrice = speciesValue / quantity;
            
            Object[] row = {
                species,
                quantity,
                formatVND(speciesValue),
                formatVND(avgPrice)
            };
            tableModel.addRow(row);
        }
    }
    
    private String formatVND(long n) {
        return NumberFormat.getInstance(new Locale("vi", "VN")).format(n);
    }
}