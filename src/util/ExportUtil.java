package util;

import model.QuanLyPET;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import javax.swing.JOptionPane;

/**
 * Tiện ích Export dữ liệu ra file CSV
 */
public class ExportUtil {
    
    /**
     * Export danh sách thú cưng đã bán ra file CSV
     * @param petList Danh sách thú cưng cần export
     * @return true nếu thành công
     */
    public static boolean exportSoldPetsToCSV(List<QuanLyPET> petList) {
        if (petList == null || petList.isEmpty()) {
            JOptionPane.showMessageDialog(null, 
                "Không có dữ liệu thú cưng đã bán để xuất!", 
                "Thông báo", 
                JOptionPane.WARNING_MESSAGE);
            return false;
        }
        
        // Tạo tên file với timestamp
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String fileName = "DanhSach_ThuCung_DaBan_" + timestamp + ".csv";
        
        try (FileWriter writer = new FileWriter(fileName)) {
            // Ghi header
            writer.append("Mã Pet,Tên Thú Cưng,Giống,Tuổi,Nhà Cung Cấp,Giá Bán (VND),Tình Trạng\n");
            
            // Ghi dữ liệu
            int count = 0;
            for (QuanLyPET pet : petList) {
                // Chỉ xuất thú đã bán
                if (pet.getTinhTrang() != null && 
                    pet.getTinhTrang().toLowerCase().contains("đã bán")) {
                    
                    writer.append(escapeCsv(pet.getMaPet()))
                          .append(",")
                          .append(escapeCsv(pet.getTenPet()))
                          .append(",")
                          .append(escapeCsv(pet.getGiong()))
                          .append(",")
                          .append(String.valueOf(pet.getTuoi()))
                          .append(",")
                          .append(escapeCsv(pet.getTenNhaCungCap()))
                          .append(",")
                          .append(String.valueOf(pet.getGiaBan()))
                          .append(",")
                          .append(escapeCsv(pet.getTinhTrang()))
                          .append("\n");
                    count++;
                }
            }
            
            writer.flush();
            
            JOptionPane.showMessageDialog(null, 
                "✓ Xuất thành công " + count + " thú cưng đã bán!\n" +
                "File: " + fileName, 
                "Thành công", 
                JOptionPane.INFORMATION_MESSAGE);
            
            return true;
            
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, 
                "Lỗi khi xuất file: " + e.getMessage(), 
                "Lỗi", 
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
    
    /**
     * Export tất cả thú cưng (dùng chung)
     */
    public static boolean exportAllPetsToCSV(List<QuanLyPET> petList) {
        if (petList == null || petList.isEmpty()) {
            JOptionPane.showMessageDialog(null, 
                "Không có dữ liệu để xuất!", 
                "Thông báo", 
                JOptionPane.WARNING_MESSAGE);
            return false;
        }
        
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String fileName = "DanhSach_TatCa_ThuCung_" + timestamp + ".csv";
        
        try (FileWriter writer = new FileWriter(fileName)) {
            writer.append("Mã Pet,Tên Thú Cưng,Giống,Tuổi,Nhà Cung Cấp,Giá Bán (VND),Tình Trạng\n");
            
            for (QuanLyPET pet : petList) {
                writer.append(escapeCsv(pet.getMaPet()))
                      .append(",")
                      .append(escapeCsv(pet.getTenPet()))
                      .append(",")
                      .append(escapeCsv(pet.getGiong()))
                      .append(",")
                      .append(String.valueOf(pet.getTuoi()))
                      .append(",")
                      .append(escapeCsv(pet.getTenNhaCungCap()))
                      .append(",")
                      .append(String.valueOf(pet.getGiaBan()))
                      .append(",")
                      .append(escapeCsv(pet.getTinhTrang()))
                      .append("\n");
            }
            
            writer.flush();
            
            JOptionPane.showMessageDialog(null, 
                "✓ Xuất thành công " + petList.size() + " thú cưng!\n" +
                "File: " + fileName, 
                "Thành công", 
                JOptionPane.INFORMATION_MESSAGE);
            
            return true;
            
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, 
                "Lỗi khi xuất file: " + e.getMessage(), 
                "Lỗi", 
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
    
    /**
     * Escape ký tự đặc biệt trong CSV
     */
    private static String escapeCsv(String value) {
        if (value == null) return "";
        
        // Nếu có dấu phẩy hoặc dấu ngoặc kép, wrap bằng dấu ngoặc kép
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            value = value.replace("\"", "\"\""); // Escape dấu ngoặc kép
            return "\"" + value + "\"";
        }
        
        return value;
    }
}