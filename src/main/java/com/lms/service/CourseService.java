package com.lms.service;

import com.lms.dao.CourseDAO;
import com.lms.dao.RegistrationDAO;
import com.lms.model.CheckoutOrder;
import com.lms.model.Course;
import com.lms.model.Registration;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Nghiệp vụ Public Course (List / Detail) + Checkout.
 * Luồng: Servlet → CourseService → CourseDAO / RegistrationDAO.
 */
public class CourseService {

    public static final int PAGE_SIZE = 6;
    private static final Set<String> VALID_PAYMENT_METHODS = Set.of("VNPAY", "SEPAY");

    private final CourseDAO courseDAO;
    private final RegistrationDAO registrationDAO;

    public CourseService() {
        this(new CourseDAO(), new RegistrationDAO());
    }

    public CourseService(CourseDAO courseDAO, RegistrationDAO registrationDAO) {
        this.courseDAO = courseDAO;
        this.registrationDAO = registrationDAO;
    }

    /** Courses featured on the public home page, ordered by enrollment count. */
    public List<Course> getFeaturedCourses() throws SQLException {
        return courseDAO.findTop10FeaturedCourses();
    }

    /** Kết quả phân trang danh sách khóa học public. */
    public record PublishedCoursePage(
            List<Course> courses,
            List<String> categories,
            List<String> instructors,
            int currentPage,
            int totalPages,
            int totalItems,
            int fromItem,
            int toItem
    ) {}

    // =========================
    // PUBLIC LIST
    // =========================

    public PublishedCoursePage getPublishedCoursePage(
            String keyword,
            String category,
            String instructor,
            int page
    ) throws SQLException {

        keyword = keyword == null ? "" : keyword.trim();
        category = category == null ? "" : category.trim();
        instructor = instructor == null ? "" : instructor.trim();
        if (page < 1) {
            page = 1;
        }

        int totalItems = courseDAO.countPublishedCourses(keyword, category, instructor);
        int totalPages = Math.max(1, (int) Math.ceil(totalItems / (double) PAGE_SIZE));
        if (page > totalPages) {
            page = totalPages;
        }

        List<Course> courses = totalItems == 0
                ? Collections.emptyList()
                : courseDAO.findPublishedCourses(keyword, category, instructor, page, PAGE_SIZE);

        List<String> categories = courseDAO.findPublishedCategories();
        List<String> instructors = courseDAO.findPublishedInstructors();

        int fromIndex = (page - 1) * PAGE_SIZE;
        int fromItem = totalItems == 0 ? 0 : fromIndex + 1;
        int toItem = totalItems == 0 ? 0 : fromIndex + courses.size();

        return new PublishedCoursePage(
                courses, categories, instructors,
                page, totalPages, totalItems, fromItem, toItem
        );
    }

    // =========================
    // PUBLIC DETAIL
    // =========================

    public Optional<Course> findPublishedCourseById(long courseId) throws SQLException {
        if (courseId <= 0) {
            return Optional.empty();
        }
        return courseDAO.findPublishedCourseById(courseId);
    }

    // =========================
    // CHECKOUT
    // =========================

    /** true nếu user đã có registration ACTIVE hoặc COMPLETED. */
    public boolean isAlreadyRegistered(long userId, long courseId) throws SQLException {
        return registrationDAO.findActiveOrCompleted(userId, courseId).isPresent();
    }

    /**
     * Validate payment method. Trả về tên chuẩn (VNPAY/SEPAY) hoặc empty nếu không hợp lệ.
     */
    public Optional<String> normalizePaymentMethod(String paymentMethod) {
        if (paymentMethod == null || paymentMethod.isBlank()) {
            return Optional.empty();
        }
        String normalized = paymentMethod.trim().toUpperCase();
        return VALID_PAYMENT_METHODS.contains(normalized)
                ? Optional.of(normalized)
                : Optional.empty();
    }

    /**
     * Tạo / tái sử dụng registration PENDING_PAYMENT.
     */
    public long createPendingPaymentRegistration(long userId, long courseId) throws SQLException {
        return registrationDAO.upsertPendingPayment(userId, courseId);
    }

    /**
     * Build CheckoutOrder (voucher chưa áp dụng – discount = 0).
     */
    public CheckoutOrder buildCheckoutOrder(
            long registrationId,
            Course course,
            String paymentMethod,
            String voucherCode
    ) {
        double original = course.getPrice();
        double discount = 0;
        double total = Math.max(0, original - discount);

        CheckoutOrder order = new CheckoutOrder();
        order.setRegistrationId(registrationId);
        order.setCourseId(course.getCourseId());
        order.setCourseTitle(course.getTitle());
        order.setPaymentMethod(paymentMethod);
        order.setOriginalPrice(original);
        order.setDiscountAmount(discount);
        order.setTotalFee(total);
        order.setVoucherCode(voucherCode != null && !voucherCode.isBlank()
                ? voucherCode.trim()
                : null);
        return order;
    }
        // =========================
    // ENROLL FREE
    // =========================

    /**
     * Đăng ký khóa miễn phí → status ACTIVE.
     * @return true nếu tạo thành công; false nếu không đủ điều kiện (không free / đã đăng ký / không tồn tại)
     */
    public boolean enrollFree(long userId, long courseId) throws SQLException {
        Optional<Course> opt = courseDAO.findPublishedCourseById(courseId);
        if (opt.isEmpty()) {
            return false;
        }
        Course course = opt.get();
        if (!course.isFree()) {
            return false;
        }
        if (registrationDAO.findActiveOrCompleted(userId, courseId).isPresent()) {
            return false;
        }
        registrationDAO.insertActive(userId, courseId);
        return true;
    }
        // =========================
    // REGISTRATION HISTORY (Student)
    // =========================

    public record RegistrationHistoryPage(
            List<Registration> items,
            int total,
            long pendingCount,
            long activeCount,
            long completedCount,
            long cancelledCount
    ) {}

    public RegistrationHistoryPage getRegistrationHistory(long userId) throws SQLException {
        List<Registration> items = registrationDAO.findHistoryByUserId(userId);
        long pending = items.stream().filter(r -> "PENDING_PAYMENT".equalsIgnoreCase(r.getStatus())).count();
        long active = items.stream().filter(r -> "ACTIVE".equalsIgnoreCase(r.getStatus())).count();
        long completed = items.stream().filter(r -> "COMPLETED".equalsIgnoreCase(r.getStatus())).count();
        long cancelled = items.stream().filter(r ->
                "CANCELLED".equalsIgnoreCase(r.getStatus()) || "EXPIRED".equalsIgnoreCase(r.getStatus())).count();
        return new RegistrationHistoryPage(items, items.size(), pending, active, completed, cancelled);
    }
}
