package com.example.BankApp.Service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.BankApp.Entity.AccEntity;
import com.example.BankApp.Repo.AccRepo;

@Service
public class AccService {
	@Autowired AccRepo Ac;

	private AccEntity find(long id) {
		return Ac.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
	}

	//get
	public List<AccEntity> Accget() {
		return Ac.findAll();
	}

	//post
	public AccEntity Accpost(AccEntity obj) {
		return Ac.save(obj);
	}

	//delete
	public String Accdelete(long id) {
		Ac.delete(find(id));
		return "Deleted successfully!";
	}

	//update
	public AccEntity Accput(AccEntity body, long id) {
		AccEntity obj = find(id);
		obj.setAccholder_name(body.getAccholder_name());
		obj.setAcc_type(body.getAcc_type());
		return Ac.save(obj);
	}
}
