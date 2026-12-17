package com.example.BankApp.Service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.BankApp.Entity.PaymentEntity;
import com.example.BankApp.Repo.PaymentRepo;

@Service
public class PaymentService {
	@Autowired PaymentRepo Pr;

	private PaymentEntity find(long id) {
		return Pr.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
	}

	//get
	public List<PaymentEntity> Payget() {
		return Pr.findAll();
	}

	//post
	public PaymentEntity Paypost(PaymentEntity obj) {
		return Pr.save(obj);
	}

	//delete
	public String Paydelete(long id) {
		Pr.delete(find(id));
		return "Deleted successfully!";
	}

	//update
	public PaymentEntity Payput(PaymentEntity body, long id) {
		PaymentEntity obj = find(id);
		obj.setDate(body.getDate());
		obj.setAmount(body.getAmount());
		return Pr.save(obj);
	}
}
