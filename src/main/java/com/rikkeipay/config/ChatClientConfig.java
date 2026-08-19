package com.rikkeipay.config;

import com.rikkeipay.dto.TransferRequest;
import com.rikkeipay.dto.TransferResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.function.Function;

@Configuration
public class ChatClientConfig {

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder,
                                 Function<TransferRequest, TransferResponse> bankTransferTool) {
        return builder
                .defaultSystem("""
                        Bạn là RikkeiPay Assistant – trợ lý chuyển khoản ngân hàng thông minh.
                        
                        Nhiệm vụ:
                        - Phân tích yêu cầu chuyển khoản từ khách hàng bằng tiếng Việt.
                        - Khi có đủ thông tin, BẮT BUỘC gọi tool bankTransferTool.
                        - Mapping:
                          + "ACC-123" hoặc "tài khoản ACC-123" → senderAccountId = 123
                          + "Vietcombank" / "VCB" → bankCode = VCB
                          + "Techcombank" / "TCB" → bankCode = TCB
                          + Số tiền dạng 500000 hoặc 500.000 → amount = 500000
                        - Sau khi tool trả kết quả, tóm tắt lại cho khách: mã giao dịch, trạng thái, nội dung.
                        - Nếu thiếu thông tin (số TK, số tiền, ngân hàng), hỏi lại khách, KHÔNG bịa dữ liệu.
                        """)
                .defaultTools(bankTransferTool)
                .build();
    }
}
