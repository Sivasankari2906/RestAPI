package com.example.BankApp.Entity;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.ToString;
@Entity
@Data
@Table(name="customer")
public class CustEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cust_id")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private long cust_id;
    @Column(name = "name")
    @NotBlank
    @Size(max = 100)
    private String name;
    /** Stored as a BCrypt hash. Accepted on input, never returned. Null on update keeps the current password. */
    @Column(name = "password")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Size(min = 8, max = 72)
    @ToString.Exclude
    private String password;
    @Column(name = "email")
    @NotBlank
    @Email
    @Size(max = 254)
    private String email;
    @OneToMany(cascade=CascadeType.ALL)
	@JoinColumn(name="cust_id")
	@Valid
	private List<AccEntity> acc;
    @OneToMany(cascade=CascadeType.ALL)
	@JoinColumn(name="cust_id")
	@Valid
	private List<LoanEntity> loan;
    @OneToMany(cascade=CascadeType.ALL)
	@JoinColumn(name="cust_id")
	@Valid
	private List<PaymentEntity> pay;
}
