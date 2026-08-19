package com.rikkeipay.dto;

import java.math.BigDecimal;

public record TransferRequest(
        Long senderAccountId,
        String receiverAccountNumber,
        String bankCode,
        BigDecimal amount,
        String description
) {}
