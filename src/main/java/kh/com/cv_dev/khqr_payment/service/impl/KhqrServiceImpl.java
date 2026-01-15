package kh.com.cv_dev.khqr_payment.service.impl;

import jakarta.persistence.PrePersist;
import kh.com.cv_dev.khqr_payment.config.BakongConfig;
import kh.com.cv_dev.khqr_payment.constant.Constant;
import kh.com.cv_dev.khqr_payment.dto.KhqrRequest;
import kh.com.cv_dev.khqr_payment.service.KhqrService;
import kh.gov.nbc.bakong_khqr.BakongKHQR;
import kh.gov.nbc.bakong_khqr.model.IndividualInfo;
import kh.gov.nbc.bakong_khqr.model.KHQRCurrency;
import kh.gov.nbc.bakong_khqr.model.KHQRData;
import kh.gov.nbc.bakong_khqr.model.KHQRResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.concurrent.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class KhqrServiceImpl extends BakongConfig implements KhqrService {

    private final Map<String , ScheduledFuture<?>> executorServiceMap = new ConcurrentHashMap<>();
    private final ScheduledExecutorService task = Executors.newScheduledThreadPool(1);
    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public Map<String , String> generateQrCode(KhqrRequest request) {
        IndividualInfo individualInfo = builderIndividualInfo(request);
        KHQRResponse<KHQRData> response = BakongKHQR.generateIndividual(individualInfo);
        if(response.getKHQRStatus().getCode() == 0) {
            log.info("Success to generate qr string: {}" , response.getData().getQr());
            return Map.of(
                    "qr", response.getData().getQr(),
                    "md5", response.getData().getMd5()
            );
        }
        return Map.of("error", "Can't generate qr code please try again.");
    }

    @Override
    public void taskCheckPayment(String md5) {
        if(executorServiceMap.containsKey(md5)) {
            log.info("This md5 is checking.");
            return;
        }
        Runnable runnable = () -> {
            try {
                log.info("Checking payment status info: {}" , md5);
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.set("Authorization" , "Bearer " + getToken());
                HttpEntity<Map<String , Object>> entity = new HttpEntity<>(Map.of("md5" , md5) , headers);
                ResponseEntity<Map> response = restTemplate.postForEntity(Constant.CHECK_PAYMENT_URL , entity , Map.class);
                if(response.getBody() != null && response.getBody().get("responseCode").equals(0)) {
                    log.info("Payment confirm   m from md5: {}", md5);
                    ScheduledFuture<?> future = executorServiceMap.remove(md5);
                    if(future != null) {
                        future.cancel(true);
                        log.info("Stopped pulling for md5: {}" , md5);
                    }
                    Map.of("data" , response.getBody());
                }
            }catch (Exception ex) {
                log.info("Error during payment check for md5: {} : {}" , md5 , ex.getMessage());
            }
        };

        ScheduledFuture<?> future = task.scheduleAtFixedRate(runnable , 5, 5  , TimeUnit.SECONDS);
        executorServiceMap.put(md5 , future);

        task.schedule(() -> {
            ScheduledFuture<?> running = executorServiceMap.remove(md5);
            if(running != null) {
                running.cancel(true);
                log.info("Time out reached, Stop pulling for md5: {}" , md5);
            }
        } , 2 , TimeUnit.MINUTES);
    }

    @Override
    public Map<String , Object> checkPayment(String md5) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        Map<String , Object> requestBody = Map.of("md5" ,md5);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
        headers.set("Authorization" , "Bearer " + getToken());
        ResponseEntity<Map> response = restTemplate.postForEntity(Constant.CHECK_PAYMENT_URL, entity , Map.class);
        if(response.getBody() != null && response.getBody().get("responseCode").equals(0)) {
            log.info("Info from check with md5: {}", response.getBody());
            return Map.of("data" , response.getBody());
        }
        return Map.of("error", "Fail to check payment status.");
    }

    @Override
    public IndividualInfo builderIndividualInfo(KhqrRequest request) {
        IndividualInfo individual = new IndividualInfo();
        individual.setBakongAccountId(getBangAccountId());
        individual.setMerchantName(getMerchantName());
        individual.setMerchantCity(getMerchantCity());
        individual.setMobileNumber(getMobileNumber());
        individual.setStoreLabel("VIRA_DEV");
        individual.setAcquiringBank("BAKONG");
        individual.setCurrency(KHQRCurrency.KHR);
        individual.setAmount(request.amount());
        individual.setBillNumber(request.transactionId());
        individual.setPurposeOfTransaction("Payment");
        individual.setMerchantAlternateLanguagePreference("KM");
        individual.setMerchantCityAlternateLanguage("KM");
        individual.setMerchantNameAlternateLanguage("KM");
        return individual;
    }

 @PrePersist
 public void shutdownSchedule() {
        task.shutdown();
 }
}
