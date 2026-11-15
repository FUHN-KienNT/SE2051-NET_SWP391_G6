package com.lms.service;

import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.util.Key;
import com.lms.dao.PaymentDAO;
import com.lms.model.Course;
import com.lms.model.PaymentOrder;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/** Payment business rules and SePay integration. Controllers must call this service, never DAOs. */
public class PaymentService {

    private final CourseService courseService;
    private final PaymentDAO paymentDAO;

    public PaymentService() {
        this(new CourseService(), new PaymentDAO());
    }

    public PaymentService(CourseService courseService, PaymentDAO paymentDAO) {
        this.courseService = courseService;
        this.paymentDAO = paymentDAO;
    }

    public PaymentOrder createPendingPayment(long userId, long courseId) throws SQLException {
        Course course = courseService.findPublishedCourseById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy khóa học đang mở đăng ký."));
        if (course.isFree() || course.getPrice() <= 0) {
            throw new IllegalArgumentException("Khóa học miễn phí không cần thanh toán online.");
        }
        if (courseService.isAlreadyRegistered(userId, courseId)) {
            throw new IllegalArgumentException("Bạn đã đăng ký khóa học này rồi.");
        }

        BigDecimal amount = BigDecimal.valueOf(course.getPrice()).setScale(2, RoundingMode.UNNECESSARY);
        return paymentDAO.createOrReusePending(userId, courseId, amount);
    }

    public Optional<PaymentOrder> findPaymentForUser(long paymentId, long userId) throws SQLException {
        if (paymentId <= 0 || userId <= 0) {
            return Optional.empty();
        }
        return paymentDAO.findByIdForUser(paymentId, userId);
    }

    public Optional<PaymentOrder> findPaymentByInvoice(String invoiceNumber) throws SQLException {
        if (invoiceNumber == null || !invoiceNumber.matches("LMS-[A-F0-9]{32}")) {
            return Optional.empty();
        }
        return paymentDAO.findByInvoiceNumber(invoiceNumber);
    }

    public boolean isCheckoutConfigured() {
        return configuration().missingCheckoutValues().isEmpty();
    }

    public String getCheckoutConfigurationMessage() {
        var missing = configuration().missingCheckoutValues();
        return missing.isEmpty() ? null : "Cổng thanh toán chưa được cấu hình trên Tomcat: "
                + String.join(", ", missing) + ".";
    }

    public String getCheckoutAction() {
        return configuration().checkoutUrl;
    }

    /** Returns server-signed fields; the merchant secret itself is never sent to the browser. */
    public Map<String, String> createSePayCheckoutFields(PaymentOrder payment) {
        SepayConfiguration config = configuration();
        if (!config.missingCheckoutValues().isEmpty()) {
            throw new IllegalStateException(getCheckoutConfigurationMessage());
        }

        String invoice = payment.getInvoiceNumber();
        String baseUrl = config.publicBaseUrl;
        String encodedInvoice = URLEncoder.encode(invoice, StandardCharsets.UTF_8);

        Map<String, String> fields = new LinkedHashMap<>();
        fields.put("order_amount", payment.getAmount().setScale(0, RoundingMode.UNNECESSARY).toPlainString());
        fields.put("merchant", config.merchantId);
        fields.put("currency", "VND");
        fields.put("operation", "PURCHASE");
        fields.put("order_description", "LMS course registration " + invoice);
        fields.put("order_invoice_number", invoice);
        fields.put("customer_id", Long.toString(payment.getUserId()));
        fields.put("success_url", baseUrl + "/payment/sepay/success?invoice=" + encodedInvoice);
        fields.put("error_url", baseUrl + "/payment/sepay/error?invoice=" + encodedInvoice);
        fields.put("cancel_url", baseUrl + "/payment/sepay/cancel?invoice=" + encodedInvoice);
        fields.put("signature", signFields(fields, config.merchantSecret));
        return fields;
    }

    /** Validate SePay's IPN secret, payload and amount, then atomically activate registration. */
    public IpnResult processSePayIpn(String rawBody, String suppliedSecret)
            throws IOException, SQLException {
        SepayConfiguration config = configuration();
        if (isBlank(config.ipnSecret) || !constantTimeEquals(config.ipnSecret, suppliedSecret)) {
            throw new SecurityException("Invalid SePay IPN secret");
        }
        if (rawBody == null || rawBody.isBlank() || rawBody.length() > 65_536) {
            throw new IllegalArgumentException("Invalid IPN payload");
        }

        SepayIpnPayload payload = GsonFactory.getDefaultInstance()
                .fromString(rawBody, SepayIpnPayload.class);
        if (payload == null || payload.order == null) {
            throw new IllegalArgumentException("Missing SePay order data");
        }

        if (!"ORDER_PAID".equalsIgnoreCase(payload.notificationType)) {
            return IpnResult.IGNORED;
        }
        if (!"CAPTURED".equalsIgnoreCase(payload.order.orderStatus)) {
            return IpnResult.IGNORED;
        }
        if (payload.transaction == null
                || !"APPROVED".equalsIgnoreCase(payload.transaction.transactionStatus)) {
            return IpnResult.IGNORED;
        }
        if (!"VND".equalsIgnoreCase(payload.order.orderCurrency)
                || !"VND".equalsIgnoreCase(payload.transaction.transactionCurrency)) {
            throw new IllegalArgumentException("Unexpected payment currency");
        }

        String invoice = payload.order.orderInvoiceNumber;
        BigDecimal orderAmount = parseAmount(payload.order.orderAmount);
        BigDecimal transactionAmount = parseAmount(payload.transaction.transactionAmount);
        if (orderAmount.compareTo(transactionAmount) != 0) {
            throw new IllegalArgumentException("SePay order and transaction amounts differ");
        }

        PaymentOrder storedOrder = paymentDAO.findByInvoiceNumber(invoice)
                .orElseThrow(() -> new IllegalArgumentException("Unknown SePay invoice"));
        if (storedOrder.getAmount().compareTo(orderAmount) != 0) {
            throw new IllegalArgumentException("SePay amount does not match the LMS invoice");
        }

        boolean newlyPaid = paymentDAO.markPaid(invoice, orderAmount,
                payload.order.id, payload.transaction.transactionId);
        return newlyPaid ? IpnResult.PAID : IpnResult.DUPLICATE;
    }

    private static BigDecimal parseAmount(String value) {
        try {
            BigDecimal amount = new BigDecimal(value);
            if (amount.signum() <= 0) {
                throw new IllegalArgumentException("Invalid payment amount");
            }
            return amount;
        } catch (NumberFormatException | NullPointerException exception) {
            throw new IllegalArgumentException("Invalid payment amount", exception);
        }
    }

    private static String signFields(Map<String, String> fields, String secret) {
        String[] signedNames = {
            "order_amount", "merchant", "currency", "operation", "order_description",
            "order_invoice_number", "customer_id", "payment_method", "success_url", "error_url", "cancel_url"
        };
        StringBuilder signed = new StringBuilder();
        for (String name : signedNames) {
            String value = fields.get(name);
            if (value == null || value.isEmpty() || "0".equals(value)) {
                continue;
            }
            if (signed.length() > 0) {
                signed.append(',');
            }
            signed.append(name).append('=').append(value);
        }
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return java.util.Base64.getEncoder().encodeToString(mac.doFinal(signed.toString().getBytes(StandardCharsets.UTF_8)));
        } catch (java.security.GeneralSecurityException exception) {
            throw new IllegalStateException("Could not sign SePay checkout", exception);
        }
    }

    private static boolean constantTimeEquals(String expected, String actual) {
        if (expected == null || actual == null) {
            return false;
        }
        return MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                actual.getBytes(StandardCharsets.UTF_8));
    }

    private SepayConfiguration configuration() {
        return new SepayConfiguration(
                readSetting("SEPAY_ENV"),
                readSetting("SEPAY_MERCHANT_ID"),
                readSetting("SEPAY_MERCHANT_SECRET_KEY"),
                readSetting("SEPAY_IPN_SECRET_KEY"),
                stripTrailingSlash(readSetting("SEPAY_PUBLIC_BASE_URL")),
                readSetting("SEPAY_CHECKOUT_URL"));
    }

    private static String readSetting(String key) {
        String value = System.getenv(key);
        if (value == null || value.isBlank()) {
            value = System.getProperty(key);
        }
        return value == null ? "" : value.trim();
    }

    private static String stripTrailingSlash(String value) {
        String result = value == null ? "" : value.trim();
        while (result.endsWith("/")) {
            result = result.substring(0, result.length() - 1);
        }
        return result;
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    public enum IpnResult { PAID, DUPLICATE, IGNORED }

    private static final class SepayConfiguration {
        private final String environment;
        private final String merchantId;
        private final String merchantSecret;
        private final String ipnSecret;
        private final String publicBaseUrl;
        private final String configuredCheckoutUrl;
        private final String checkoutUrl;

        private SepayConfiguration(String environment, String merchantId, String merchantSecret,
                                   String ipnSecret, String publicBaseUrl, String configuredCheckoutUrl) {
            this.environment = environment.toLowerCase();
            this.merchantId = merchantId;
            this.merchantSecret = merchantSecret;
            this.ipnSecret = ipnSecret;
            this.publicBaseUrl = publicBaseUrl;
            this.configuredCheckoutUrl = configuredCheckoutUrl;
            if ("production".equals(this.environment)) {
                this.checkoutUrl = "https://pay.sepay.vn/v1/checkout/init";
            } else if ("sandbox".equals(this.environment)) {
                this.checkoutUrl = "https://pay-sandbox.sepay.vn/v1/checkout/init";
            } else {
                this.checkoutUrl = configuredCheckoutUrl;
            }
        }

        private java.util.List<String> missingCheckoutValues() {
            java.util.List<String> missing = new java.util.ArrayList<>();
            if (!"production".equals(environment) && !"sandbox".equals(environment)) {
                missing.add("SEPAY_ENV (production hoặc sandbox)");
            }
            if (isBlank(merchantId)) missing.add("SEPAY_MERCHANT_ID");
            if (isBlank(merchantSecret)) missing.add("SEPAY_MERCHANT_SECRET_KEY");
            if (isBlank(ipnSecret)) missing.add("SEPAY_IPN_SECRET_KEY");
            if (!publicBaseUrl.startsWith("https://")) missing.add("SEPAY_PUBLIC_BASE_URL (HTTPS công khai)");
            return missing;
        }
    }

    public static final class SepayIpnPayload {
        @Key("notification_type") public String notificationType;
        @Key public SepayOrder order;
        @Key public SepayTransaction transaction;
    }

    public static final class SepayOrder {
        @Key public String id;
        @Key("order_status") public String orderStatus;
        @Key("order_currency") public String orderCurrency;
        @Key("order_amount") public String orderAmount;
        @Key("order_invoice_number") public String orderInvoiceNumber;
    }

    public static final class SepayTransaction {
        @Key("transaction_id") public String transactionId;
        @Key("transaction_status") public String transactionStatus;
        @Key("transaction_amount") public String transactionAmount;
        @Key("transaction_currency") public String transactionCurrency;
    }
}
