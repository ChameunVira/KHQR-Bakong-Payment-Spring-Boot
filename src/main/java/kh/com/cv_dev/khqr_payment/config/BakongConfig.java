package kh.com.cv_dev.khqr_payment.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
@Data
public class BakongConfig {

//    protected final String BAKONG_URL = "https://api-bakong.nbc.gov.kh/document";
//    protected final String CHECK_PAYMENT_URL =  "";


    @Value("${bakong.token}")
    private String token;
    @Value("${bakong.bankAccountId}")
    private String bangAccountId;
    @Value("${bakong.merchantName}")
    private String merchantName;
    @Value("${bakong.merchantCity}")
    private String merchantCity;
    @Value("${bakong.mobileNumber}")
    private String mobileNumber;


}
