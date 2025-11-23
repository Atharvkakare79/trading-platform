package com.atharv.trading.model;

import com.atharv.trading.domain.VerificationType;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Data;

@Data
@Embeddable
public class TwoFactorAuth {

    private boolean isEnabled = false;

    private String sendTo; // ✅ FIXED: should be String (email/phone)

    @Enumerated(EnumType.STRING)
    private VerificationType verificationType; // ✅ remains enum
}
