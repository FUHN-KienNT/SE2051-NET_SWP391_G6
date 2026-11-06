package com.lms.service;

import com.lms.dao.AdminDashboardDAO;
import com.lms.dao.SettingDAO;
import com.lms.model.Setting;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Service xử lý logic nghiệp vụ cho System Settings.
 */
public class SettingService {

    public static final int PAGE_SIZE = 10;

    private final SettingDAO settingDAO;
    private final AdminDashboardDAO dashboardDAO;

    public SettingService() {
        this(new SettingDAO(), new AdminDashboardDAO());
    }

    public SettingService(SettingDAO settingDAO, AdminDashboardDAO dashboardDAO) {
        this.settingDAO = settingDAO;
        this.dashboardDAO = dashboardDAO;
    }

    public record SettingPage(List<Setting> settings, int currentPage, int totalPages, int totalCount) {}

    public SettingPage getSettingPage(String search, String type, String status, int page) throws SQLException {
        if (page < 1) {
            page = 1;
        }

        int totalCount = settingDAO.count(search, type, status);
        int totalPages = (int) Math.ceil((double) totalCount / PAGE_SIZE);
        if (totalPages < 1) {
            totalPages = 1;
        }
        if (page > totalPages) {
            page = totalPages;
        }

        int offset = (page - 1) * PAGE_SIZE;
        List<Setting> settings = settingDAO.findAll(search, type, status, offset, PAGE_SIZE);

        return new SettingPage(settings, page, totalPages, totalCount);
    }

    public List<String> getDistinctTypes() throws SQLException {
        return settingDAO.findDistinctTypes();
    }

    public Optional<Setting> getSetting(long id) throws SQLException {
        return settingDAO.findById(id);
    }

    public long createSetting(String type, String name, String description, Integer order, String status, String adminName)
            throws SQLException, IllegalArgumentException {
        if (type == null || type.trim().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng chọn hoặc nhập loại cài đặt (Setting Type).");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Tên cài đặt (Setting Name) không được để trống.");
        }

        type = type.trim().toUpperCase();
        name = name.trim();
        status = (status == null || status.trim().isEmpty()) ? "ACTIVE" : status.trim().toUpperCase();
        if (!"ACTIVE".equals(status) && !"INACTIVE".equals(status)) {
            status = "ACTIVE";
        }
        if (order == null || order < 1) {
            order = 1;
        }

        if (settingDAO.existsByTypeAndName(type, name, null)) {
            throw new IllegalArgumentException("Cài đặt với Loại '" + type + "' và Tên '" + name + "' đã tồn tại.");
        }

        Setting s = new Setting();
        s.setSettingType(type);
        s.setSettingName(name);
        s.setDescription(description != null ? description.trim() : null);
        s.setDisplayOrder(order);
        s.setStatus(status);

        long newId = settingDAO.insert(s);

        // Ghi nhật ký hệ thống
        try {
            dashboardDAO.insertSystemLog(
                adminName,
                "CREATE_SETTING",
                "Admin " + adminName + " đã tạo cài đặt mới [" + type + "] " + name
            );
        } catch (Exception ignored) {
        }

        return newId;
    }

    public boolean updateSetting(long id, String type, String name, String description, Integer order, String status, String adminName)
            throws SQLException, IllegalArgumentException {
        Optional<Setting> existingOpt = settingDAO.findById(id);
        if (existingOpt.isEmpty()) {
            throw new IllegalArgumentException("Không tìm thấy cài đặt với ID #" + id);
        }

        if (type == null || type.trim().isEmpty()) {
            throw new IllegalArgumentException("Loại cài đặt (Setting Type) không được để trống.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Tên cài đặt (Setting Name) không được để trống.");
        }

        type = type.trim().toUpperCase();
        name = name.trim();
        status = (status == null || status.trim().isEmpty()) ? "ACTIVE" : status.trim().toUpperCase();
        if (!"ACTIVE".equals(status) && !"INACTIVE".equals(status)) {
            status = "ACTIVE";
        }
        if (order == null || order < 1) {
            order = 1;
        }

        if (settingDAO.existsByTypeAndName(type, name, id)) {
            throw new IllegalArgumentException("Cài đặt với Loại '" + type + "' và Tên '" + name + "' đã tồn tại.");
        }

        Setting s = existingOpt.get();
        s.setSettingType(type);
        s.setSettingName(name);
        s.setDescription(description != null ? description.trim() : null);
        s.setDisplayOrder(order);
        s.setStatus(status);

        boolean updated = settingDAO.update(s);

        // Ghi nhật ký hệ thống
        try {
            dashboardDAO.insertSystemLog(
                adminName,
                "UPDATE_SETTING",
                "Admin " + adminName + " đã cập nhật cài đặt ID #" + id + " ([" + type + "] " + name + ")"
            );
        } catch (Exception ignored) {
        }

        return updated;
    }

    public boolean changeStatus(long id, boolean activate, String adminName) throws SQLException {
        Optional<Setting> existingOpt = settingDAO.findById(id);
        if (existingOpt.isEmpty()) {
            throw new IllegalArgumentException("Không tìm thấy cài đặt với ID #" + id);
        }

        String newStatus = activate ? "ACTIVE" : "INACTIVE";
        boolean updated = settingDAO.updateStatus(id, newStatus);

        // Ghi nhật ký hệ thống
        try {
            Setting s = existingOpt.get();
            dashboardDAO.insertSystemLog(
                adminName,
                "CHANGE_SETTING_STATUS",
                "Admin " + adminName + " đã " + (activate ? "kích hoạt" : "vô hiệu hóa")
                    + " cài đặt #" + id + " (" + s.getSettingName() + ")"
            );
        } catch (Exception ignored) {
        }

        return updated;
    }
}
