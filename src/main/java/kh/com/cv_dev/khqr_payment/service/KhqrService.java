package kh.com.cv_dev.khqr_payment.service;

import kh.com.cv_dev.khqr_payment.dto.KhqrRequest;
import kh.gov.nbc.bakong_khqr.model.IndividualInfo;

import java.util.Map;

public interface KhqrService {
    Map<String , String> generateQrCode(KhqrRequest request);
    void taskCheckPayment(String md5);
    Map<String , Object> checkPayment(String md5);
    IndividualInfo builderIndividualInfo(KhqrRequest request);
}
