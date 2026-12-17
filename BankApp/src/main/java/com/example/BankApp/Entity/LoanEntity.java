package com.example.BankApp.Entity;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Data;
@Entity
@Data
@Table(name="loans")
public class LoanEntity {
	@Id
	@Column(name="loan_id")
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	private long loan_id;
	@Column(name="loantype")
	@NotBlank
	@Size(max = 50)
	private String loantype;
	@Column(name="amount")
	@Positive
	private int amount;
	@Column(name="interest_rate")
	@PositiveOrZero
	@Max(100)
	private int interest_rate;
}
