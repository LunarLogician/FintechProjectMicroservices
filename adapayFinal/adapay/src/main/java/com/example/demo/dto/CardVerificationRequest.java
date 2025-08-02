package com.example.demo.dto;

import com.example.demo.enums.AccountStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CardVerificationRequest {
	private Long accountId;
	private String transactionRefId;
	private String cardNumber;
	private String cardPin;
	private AccountStatus accountStatus;
}
