package com.example.BankApp.Entity;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.Data;
@Entity
@Data
@Table(name="payments")
public class PaymentEntity {
	@Id
	@Column(name="payment_no")
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	private long payment_no;
	/** Date as yyyy-MM-dd. */
	@Column(name="date")
	@NotBlank
	@Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}", message = "must be yyyy-MM-dd")
	private String date;
	@Column(name="amount")
	@Positive
	private int amount;
}
