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
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
@Entity
@Data
@Table(name="account")
public class AccEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "acc_no")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private long acc_no;
    @Column(name = "accholder_name")
    @NotBlank
    @Size(max = 100)
    private String accholder_name;
    @Column(name = "acc_type")
    @NotBlank
    @Size(max = 50)
    private String acc_type;
    @OneToMany(cascade=CascadeType.ALL)
	@JoinColumn(name="acc_no")
	@Valid
	private List<LoanEntity> loan;
}
