package com.example.BankApp.Service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.BankApp.Entity.EmpEntity;
import com.example.BankApp.Repo.EmpRepo;

@Service
public class EmpService {
	@Autowired EmpRepo Er;

	private EmpEntity find(long id) {
		return Er.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
	}

	//get
	public List<EmpEntity> Empget() {
		return Er.findAll();
	}

	//post
	public EmpEntity Emppost(EmpEntity obj) {
		return Er.save(obj);
	}

	//delete
	public String Empdelete(long id) {
		Er.delete(find(id));
		return "Deleted successfully!";
	}

	//update
	public EmpEntity Empput(EmpEntity body, long id) {
		EmpEntity obj = find(id);
		obj.setName(body.getName());
		obj.setRole(body.getRole());
		obj.setEmail(body.getEmail());
		return Er.save(obj);
	}
	public List<EmpEntity> starts(String name){
		return Er.findByNameStartingWith(name);
	}
	public List<EmpEntity> ends(String name) {
		return Er.findByNameEndingWith(name);
	}
	public List<EmpEntity> namecontain(String name){
		return Er.findByNameContains(name);
	}
	public List<EmpEntity> containing(String name){
		return Er.findByNameContaining(name);
	}
	public List<EmpEntity> iscon(String name){
		return Er.findByNameIsContaining(name);
	}
	public List<EmpEntity> notcontain(String name){
		return Er.findByNameNotContains(name);
	}
}
