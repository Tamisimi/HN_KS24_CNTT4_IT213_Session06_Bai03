package com.rikkeipay.config;

import com.rikkeipay.dto.TransferRequest;
import com.rikkeipay.dto.TransferResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

@Configuration
public class BankTransferToolConfig {

    private static final Logger log = LoggerFactory.getLogger(BankTransferToolConfig.class);
    private final Map<Long, BigDecimal> mockBalances = new ConcurrentHashMap<>();

    public BankTransferToolConfig() {
        mockBalances.put(123L, new BigDecimal("10000000"));
        mockBalances.put(1001L, new BigDecimal("5000000"));
    }

    @Bean
    @Description("""
            Thực hiện chuyển khoản ngân hàng từ tài khoản nguồn sang tài khoản đích.
            Dùng tool này khi khách yêu cầu chuyển tiền / chuyển khoản / thanh toán.
            
            Tham số TransferRequest:
            - senderAccountId: ID tài khoản nguồn (số, ví dụ ACC-123 → 123)
            - receiverAccountNumber: Số tài khoản người nhận
            - bankCode: Mã ngân hàng (VCB, TCB, MB, ACB, BIDV, VTB...)
            - amount: Số tiền (lớn hơn 10000 VND)
            - description: Nội dung chuyển khoản
            """)
    public Function<TransferRequest, TransferResponse> bankTransferTool() {
        return request -> {
            log.info(">>> TOOL bankTransferTool | sender={} receiver={} bank={} amount={}",
                    request.senderAccountId(), request.receiverAccountNumber(),
                    request.bankCode(), request.amount());

            if (request.senderAccountId() == null || request.amount() == null
                    || request.receiverAccountNumber() == null || request.receiverAccountNumber().isBlank()) {
                return TransferResponse.failed("Thiếu thông tin bắt buộc (sender, receiver, amount).");
            }

            BigDecimal balance = mockBalances.getOrDefault(request.senderAccountId(), new BigDecimal("2000000"));
            if (balance.compareTo(request.amount()) < 0) {
                return TransferResponse.failed("Số dư không đủ. Số dư: " + balance + " VND.");
            }

            mockBalances.put(request.senderAccountId(), balance.subtract(request.amount()));
            String txnId = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            log.info(">>> TOOL SUCCESS | txnId={}", txnId);
            return TransferResponse.success(txnId,
                    "Đã chuyển " + request.amount() + " VND tới "
                            + request.receiverAccountNumber() + " (" + request.bankCode() + "). "
                            + "Nội dung: " + request.description());
        };
    }
}
