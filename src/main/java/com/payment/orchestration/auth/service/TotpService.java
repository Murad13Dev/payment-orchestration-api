package com.payment.orchestration.auth.service;

import dev.samstevens.totp.code.CodeVerifier;
import dev.samstevens.totp.exceptions.QrGenerationException;
import dev.samstevens.totp.qr.QrData;
import dev.samstevens.totp.qr.QrDataFactory;
import dev.samstevens.totp.qr.QrGenerator;
import dev.samstevens.totp.secret.SecretGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Base64;

@Service
@RequiredArgsConstructor
public class TotpService {

    private final SecretGenerator secretGenerator;
    private final CodeVerifier    codeVerifier;
    private final QrDataFactory   qrDataFactory;
    private final QrGenerator     qrGenerator;

    public String generateSecret() {
        return secretGenerator.generate();
    }

    public boolean verifyCode(String secret, String code) {
        try {
            return codeVerifier.isValidCode(secret, code);
        } catch (Exception e) {
            return false;
        }
    }

    public String generateQrCodeBase64(String secret, String email) throws QrGenerationException {
        QrData data = qrDataFactory.newBuilder()
                .label(email)
                .secret(secret)
                .issuer("Payment Orchestration")
                .build();
        byte[] imageBytes = qrGenerator.generate(data);
        return "data:image/png;base64," + Base64.getEncoder().encodeToString(imageBytes);
    }
}
