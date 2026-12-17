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
@Entity
@Data
@Table(name="employees")
public class EmpEntity {

	@Id
	@Column(name="emp_id")
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	private long emp_id;
	@Column(name="name")
	@NotBlank
	@Size(max = 100)
	private String name;
	@Column(name="role")
	@NotBlank
	@Size(max = 50)
	private String role;
	@Column(name="email")
	@NotBlank
	@Email
	@Size(max = 254)
	private String email;
	@OneToMany(cascade=CascadeType.ALL)
	@JoinColumn(name="emp_id")
	@Valid
	private List<PaymentEntity> payemp;
}
