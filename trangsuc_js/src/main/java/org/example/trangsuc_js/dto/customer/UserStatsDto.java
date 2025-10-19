package org.example.trangsuc_js.dto.customer;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserStatsDto {
	private long totalOrders;
	private BigDecimal totalSpent;
	private String memberSince;
	private String lastLogin;
}

