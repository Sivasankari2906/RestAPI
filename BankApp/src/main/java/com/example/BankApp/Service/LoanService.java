package com.example.BankApp.Service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.BankApp.Entity.LoanEntity;
import com.example.BankApp.Repo.LoanRepo;

@Service
public class LoanService {
	@Autowired LoanRepo Lr;

	private LoanEntity find(long id) {
		return Lr.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
	}

	//get
	public List<LoanEntity> Loanget() {
		return Lr.findAll();
	}

	//post
	public LoanEntity Loanpost(LoanEntity obj) {
		return Lr.save(obj);
	}

	//delete
	public String Loandelete(long id) {
		Lr.delete(find(id));
		return "Deleted successfully!";
	}

	//update
	public LoanEntity Loanput(LoanEntity body, long id) {
		LoanEntity obj = find(id);
		obj.setLoantype(body.getLoantype());
		obj.setAmount(body.getAmount());
		obj.setInterest_rate(body.getInterest_rate());
		return Lr.save(obj);
	}
}
