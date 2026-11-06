package com.lms.controller;

import com.lms.model.Setting;
import com.lms.model.User;
import com.lms.service.SettingService;
import com.lms.util.AppConstants;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Controller quản lý System Settings cho System Admin.
 */
@WebServlet("/admin/settings")
public class SettingServlet extends HttpServlet {

    private static final String VIEW_LIST = "/WEB-INF/views/admin/setting_list.jsp";
    private static final String VIEW_DETAIL = "/WEB-INF/views/admin/setting_detail.jsp";
    private static final String VIEW_CREATE = "/WEB-INF/views/admin/setting_create.jsp";
    private static final String VIEW_UPDATE = "/WEB-INF/views/admin/setting_update.jsp";

    private SettingService settingService;

    @Override
    public void init() {
        settingService = new SettingService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");
        if (action == null || action.isBlank()) {
            action = "list";
        }

        try {
            switch (action) {
                case "list", "search" -> showList(request, response);
                case "detail" -> showDetail(request, response);
                case "createForm" -> showCreateForm(request, response);
                case "create" -> createSetting(request, response);
                case "updateForm" -> showUpdateForm(request, response);
                case "update" -> updateSetting(request, response);
                case "activate" -> changeStatus(request, response, true);
                case "deactivate" -> changeStatus(request, response, false);
                default -> showList(request, response);
            }
        } catch (Exception e) {
            request.setAttribute("errorMessage", "Đã xảy ra lỗi: " + e.getMessage());
            showList(request, response);
        }
    }

    private void showList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String search = request.getParameter("search");
        String type = request.getParameter("type");
        String status = (String) request.getAttribute("status");
        if (status == null) {
            status = request.getParameter("status");
        }
        if (status == null) {
            status = "";
        }

        int page = 1;
        String pageParam = request.getParameter("page");
        if (pageParam != null && !pageParam.isBlank()) {
            try {
                page = Integer.parseInt(pageParam.trim());
            } catch (NumberFormatException ignored) {
            }
        }

        try {
            SettingService.SettingPage settingPage = settingService.getSettingPage(search, type, status, page);
            request.setAttribute("settings", settingPage.settings());
            request.setAttribute("currentPage", settingPage.currentPage());
            request.setAttribute("totalPages", settingPage.totalPages());
            request.setAttribute("totalCount", settingPage.totalCount());
            request.setAttribute("types", settingService.getDistinctTypes());
        } catch (SQLException e) {
            request.setAttribute("errorMessage", "Không thể tải danh sách cấu hình: " + e.getMessage());
        }

        request.setAttribute("search", search);
        request.setAttribute("type", type);
        request.setAttribute("status", status);

        request.getRequestDispatcher(VIEW_LIST).forward(request, response);
    }

    private void showDetail(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        long id = parseLong(request.getParameter("id"), -1);
        if (id <= 0) {
            request.setAttribute("errorMessage", "Mã cài đặt (Setting ID) không hợp lệ.");
            showList(request, response);
            return;
        }

        try {
            Optional<Setting> opt = settingService.getSetting(id);
            if (opt.isEmpty()) {
                request.setAttribute("errorMessage", "Không tìm thấy cài đặt #" + id);
                showList(request, response);
                return;
            }
            request.setAttribute("setting", opt.get());
            request.getRequestDispatcher(VIEW_DETAIL).forward(request, response);
        } catch (SQLException e) {
            request.setAttribute("errorMessage", "Lỗi khi tải chi tiết: " + e.getMessage());
            showList(request, response);
        }
    }

    private void showCreateForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("types", settingService.getDistinctTypes());
        } catch (SQLException ignored) {
        }
        request.getRequestDispatcher(VIEW_CREATE).forward(request, response);
    }

    private void createSetting(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String type = request.getParameter("settingType");
        String name = request.getParameter("settingName");
        String description = request.getParameter("description");
        String status = request.getParameter("status");
        int order = parseInt(request.getParameter("displayOrder"), 1);

        try {
            settingService.createSetting(type, name, description, order, status, currentAdminName(request));
            request.setAttribute("successMessage", "Tạo cấu hình [" + type + "] " + name + " thành công!");
            showList(request, response);
        } catch (IllegalArgumentException e) {
            request.setAttribute("errorMessage", e.getMessage());
            request.setAttribute("settingType", type);
            request.setAttribute("settingName", name);
            request.setAttribute("description", description);
            request.setAttribute("displayOrder", order);
            request.setAttribute("status", status);
            showCreateForm(request, response);
        } catch (SQLException e) {
            request.setAttribute("errorMessage", "Lỗi cơ sở dữ liệu: " + e.getMessage());
            showCreateForm(request, response);
        }
    }

    private void showUpdateForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        long id = parseLong(request.getParameter("id"), -1);
        if (id <= 0) {
            request.setAttribute("errorMessage", "Mã cài đặt không hợp lệ.");
            showList(request, response);
            return;
        }

        try {
            Optional<Setting> opt = settingService.getSetting(id);
            if (opt.isEmpty()) {
                request.setAttribute("errorMessage", "Không tìm thấy cài đặt #" + id);
                showList(request, response);
                return;
            }
            request.setAttribute("setting", opt.get());
            request.setAttribute("types", settingService.getDistinctTypes());
            request.getRequestDispatcher(VIEW_UPDATE).forward(request, response);
        } catch (SQLException e) {
            request.setAttribute("errorMessage", "Lỗi khi tải thông tin: " + e.getMessage());
            showList(request, response);
        }
    }

    private void updateSetting(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        long id = parseLong(request.getParameter("settingId"), -1);
        String type = request.getParameter("settingType");
        String name = request.getParameter("settingName");
        String description = request.getParameter("description");
        String status = request.getParameter("status");
        int order = parseInt(request.getParameter("displayOrder"), 1);

        if (id <= 0) {
            request.setAttribute("errorMessage", "Mã cài đặt không hợp lệ.");
            showList(request, response);
            return;
        }

        try {
            settingService.updateSetting(id, type, name, description, order, status, currentAdminName(request));
            request.setAttribute("successMessage", "Cập nhật cấu hình ID #" + id + " thành công!");
            showList(request, response);
        } catch (IllegalArgumentException e) {
            request.setAttribute("errorMessage", e.getMessage());
            try {
                request.setAttribute("types", settingService.getDistinctTypes());
                Setting s = new Setting();
                s.setSettingId(id);
                s.setSettingType(type);
                s.setSettingName(name);
                s.setDescription(description);
                s.setDisplayOrder(order);
                s.setStatus(status);
                request.setAttribute("setting", s);
                request.getRequestDispatcher(VIEW_UPDATE).forward(request, response);
            } catch (SQLException ignored) {
                showList(request, response);
            }
        } catch (SQLException e) {
            request.setAttribute("errorMessage", "Lỗi cơ sở dữ liệu: " + e.getMessage());
            showList(request, response);
        }
    }

    private void changeStatus(HttpServletRequest request, HttpServletResponse response, boolean activate)
            throws ServletException, IOException {
        long id = parseLong(request.getParameter("id"), -1);
        if (id <= 0) {
            request.setAttribute("errorMessage", "Mã cài đặt không hợp lệ.");
            showList(request, response);
            return;
        }

        try {
            settingService.changeStatus(id, activate, currentAdminName(request));
            request.setAttribute("successMessage", (activate ? "Kích hoạt" : "Vô hiệu hóa") + " cài đặt #" + id + " thành công!");
        } catch (Exception e) {
            request.setAttribute("errorMessage", "Lỗi khi đổi trạng thái: " + e.getMessage());
        }

        // Sau khi đổi trạng thái, hiển thị tất cả trạng thái để bản ghi vừa đổi vẫn hiển thị trên danh sách
        request.setAttribute("status", "");
        showList(request, response);
    }

    private String currentAdminName(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute(AppConstants.AUTH_USER) instanceof User u && u.getFullName() != null) {
            return u.getFullName();
        }
        return "Administrator";
    }

    private long parseLong(String val, long fallback) {
        if (val == null || val.isBlank()) return fallback;
        try {
            return Long.parseLong(val.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private int parseInt(String val, int fallback) {
        if (val == null || val.isBlank()) return fallback;
        try {
            return Integer.parseInt(val.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
