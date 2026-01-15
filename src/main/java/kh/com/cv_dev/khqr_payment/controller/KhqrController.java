package kh.com.cv_dev.khqr_payment.controller;

import kh.com.cv_dev.khqr_payment.constant.Constant;
import kh.com.cv_dev.khqr_payment.dto.KhqrRequest;
import kh.com.cv_dev.khqr_payment.service.KhqrService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/khqr")
@RequiredArgsConstructor
public class KhqrController {

    public final KhqrService khqrService;

    @PostMapping("/generate/qr-code")
    public ResponseEntity<?> generateQrcode(@RequestBody KhqrRequest request) {
        try {
         return ResponseEntity.ok().body(khqrService.generateQrCode(request));
        }catch (Exception ex) {
            log.info("Some thing went wrong can't generate qr string.");
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    @PostMapping("/check/payment")
    public ResponseEntity<?> checkPayment(@RequestBody Map<String , String> md5) {
        try {
            String md5Value = md5.get("md5");
            log.info("Check payment request: {}" , md5Value);
            return ResponseEntity.ok().body(khqrService.checkPayment(md5Value));
        }catch (Exception ex) {
            log.info("Error can't check payment something missing or wrong.");
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

}
