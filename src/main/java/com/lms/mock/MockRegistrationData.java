package com.lms.mock;

import com.lms.model.Registration;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Added by Hưng – Registration Detail / List
public final class MockRegistrationData {

    private static final List<Registration> REGISTRATIONS = buildSampleData();

    private MockRegistrationData() {
    }

    public static List<Registration> getAll() {
        return new ArrayList<>(REGISTRATIONS);
    }

    public static Registration getById(Long id) {
        if (id == null) {
            return null;
        }
        for (Registration registration : REGISTRATIONS) {
            if (id.equals(registration.getRegistrationId())) {
                return registration;
            }
        }
        return null;
    }

    /**
     * TODO DAO sau: mock in-memory — restart server sẽ mất thay đổi status/note.
     */
    public static boolean updateStatusAndNote(Long id, String newStatus, String note) {
        Registration registration = getById(id);
        if (registration == null) {
            return false;
        }
        if (newStatus != null && !newStatus.isBlank()) {
            String trimmedStatus = newStatus.trim();
            String currentStatus = registration.getStatus();
            if (currentStatus == null || !currentStatus.equalsIgnoreCase(trimmedStatus)) {
                String history = registration.getStatusHistory();
                if (history == null || history.isBlank()) {
                    registration.setStatusHistory(trimmedStatus);
                } else {
                    registration.setStatusHistory(history + " → " + trimmedStatus);
                }
            }
            registration.setStatus(trimmedStatus);
        }
        if (note != null) {
            registration.setNote(note);
        }
        return true;
    }

    private static List<Registration> buildSampleData() {
        List<Registration> list = new ArrayList<>();

        Registration r1 = new Registration(1L, 11L, 1L, "SUBMITTED",
                LocalDateTime.of(2026, 9, 28, 9, 15));
        r1.setStudentFullName("Nguyễn Văn An");
        r1.setStudentEmail("an.nguyen@student.lms.edu");
        r1.setStudentPhone("0901234001");
        r1.setStudentUsername("annguyen");
        r1.setCourseTitle("Xây dựng ứng dụng Web với Java Servlet & JSP");
        r1.setCourseCategoryName("Lập trình Java Web");
        r1.setInstructorName("Trần Minh Expert");
        r1.setOriginalPrice(1_500_000d);
        r1.setTotalFee(1_500_000d);
        r1.setPaymentStatus("UNPAID");
        r1.setNote("Học viên chờ Manager duyệt đăng ký.");
        r1.setStatusHistory("SUBMITTED");
        list.add(r1);

        Registration r2 = new Registration(2L, 12L, 6L, "APPROVED",
                LocalDateTime.of(2026, 9, 20, 14, 30));
        r2.setStudentFullName("Lê Thị Bình");
        r2.setStudentEmail("binh.le@student.lms.edu");
        r2.setStudentPhone("0901234002");
        r2.setStudentUsername("lebinh");
        r2.setCourseTitle("Lập trình RESTful API với Spring Boot & Microservices");
        r2.setCourseCategoryName("Java Frameworks");
        r2.setInstructorName("Trần Minh Expert");
        r2.setOriginalPrice(2_200_000d);
        r2.setTotalFee(1_980_000d);
        r2.setPaymentStatus("UNPAID");
        r2.setNote("Đã duyệt. Học viên được giảm 10% học phí.");
        r2.setStatusHistory("SUBMITTED → APPROVED");
        list.add(r2);

        Registration r3 = new Registration(3L, 13L, 4L, "PAID",
                LocalDateTime.of(2026, 9, 10, 8, 0));
        r3.setStudentFullName("Phạm Quốc Cường");
        r3.setStudentEmail("cuong.pham@student.lms.edu");
        r3.setStudentPhone("0901234003");
        r3.setStudentUsername("cuongpham");
        r3.setCourseTitle("Kiểm thử tự động & Tích hợp liên tục cho Java");
        r3.setCourseCategoryName("DevOps & Testing");
        r3.setInstructorName("Trần Minh Expert");
        r3.setOriginalPrice(1_800_000d);
        r3.setTotalFee(1_800_000d);
        r3.setPaymentStatus("PAID");
        r3.setNote("Đã thanh toán đủ, mở khóa học.");
        r3.setStatusHistory("SUBMITTED → APPROVED → PAID");
        list.add(r3);

        Registration r4 = new Registration(4L, 14L, 7L, "CANCELLED",
                LocalDateTime.of(2026, 8, 30, 16, 45));
        r4.setStudentFullName("Hoàng Thị Dung");
        r4.setStudentEmail("dung.hoang@student.lms.edu");
        r4.setStudentPhone("0901234004");
        r4.setStudentUsername("hoangdung");
        r4.setCourseTitle("Lập trình Java cơ bản cho người mới bắt đầu");
        r4.setCourseCategoryName("Lập trình cơ bản");
        r4.setInstructorName("Trần Minh Expert");
        r4.setOriginalPrice(990_000d);
        r4.setTotalFee(0d);
        r4.setPaymentStatus("CANCELLED");
        r4.setNote("Học viên hủy vì trùng lịch làm việc.");
        r4.setStatusHistory("SUBMITTED → CANCELLED");
        list.add(r4);

        Registration r5 = new Registration(5L, 15L, 1L, "APPROVED",
                LocalDateTime.of(2026, 10, 1, 11, 20));
        r5.setStudentFullName("Vũ Minh Đức");
        r5.setStudentEmail("duc.vu@student.lms.edu");
        r5.setStudentPhone("0901234005");
        r5.setStudentUsername("vuduc");
        r5.setCourseTitle("Xây dựng ứng dụng Web với Java Servlet & JSP");
        r5.setCourseCategoryName("Lập trình Java Web");
        r5.setInstructorName("Trần Minh Expert");
        r5.setOriginalPrice(1_500_000d);
        r5.setTotalFee(1_500_000d);
        r5.setPaymentStatus("UNPAID");
        r5.setNote("Chờ thanh toán trong 7 ngày.");
        r5.setStatusHistory("SUBMITTED → APPROVED");
        list.add(r5);

        return list;
    }
}
