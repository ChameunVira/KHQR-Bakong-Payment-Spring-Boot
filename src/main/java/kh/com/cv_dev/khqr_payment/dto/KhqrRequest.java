package kh.com.cv_dev.khqr_payment.dto;

public record KhqrRequest (
        double amount,
        String transactionId,
        String email,
        String username
) {
}
