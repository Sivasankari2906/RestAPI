package com.example.BankApp.Service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.BankApp.Entity.CustEntity;
import com.example.BankApp.Repo.CustRepo;
import com.example.BankApp.Repo.EmpRepo;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class CustService {
	static final int MAX_PAGE_SIZE = 100;

	@Autowired CustRepo Ur;
	@Autowired EmpRepo Er;
	@Autowired private JavaMailSender sender;
	@Autowired private PasswordEncoder encoder;
	@Value("${app.mail.enabled:false}") private boolean mailEnabled;

	private CustEntity find(long id) {
		return Ur.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
	}

	//get
	public List<CustEntity> Custget() {
		return Ur.findAll();
	}

	//post
	public CustEntity Custpost(CustEntity cust) {
		if (cust.getPassword() == null || cust.getPassword().isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "password is required");
		}
		cust.setPassword(encoder.encode(cust.getPassword()));
		return Ur.save(cust);
	}

	//delete
	public String Custdelete(long id) {
		Ur.delete(find(id));
		return "Deleted successfully!";
	}

	//update: scalar fields only; a missing password keeps the stored one
	public CustEntity Custput (CustEntity cust,long id) {
		CustEntity obj = find(id);
		obj.setName(cust.getName());
		obj.setEmail(cust.getEmail());
		if (cust.getPassword() != null && !cust.getPassword().isBlank()) {
			obj.setPassword(encoder.encode(cust.getPassword()));
		}
		return Ur.save(obj);
	}
	public Page<CustEntity> paging(int page,int size) {
		if (page < 0 || size < 1 || size > MAX_PAGE_SIZE) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "page must be >= 0 and size between 1 and " + MAX_PAGE_SIZE);
		}
		return Ur.findAll(PageRequest.of(page, size));
	}
	public List<CustEntity> starts(String name){
		return Ur.findByNameStartingWith(name);
	}

	public List<CustEntity> ends(String name) {
		return Ur.findByNameEndingWith(name);
	}
	public List<CustEntity> namecontain(String name){
		return Ur.findByNameContains(name);
	}
	public List<CustEntity> containing(String name){
		return Ur.findByNameContaining(name);
	}
	public List<CustEntity> iscon(String name){
		return Ur.findByNameIsContaining(name);
	}
	public List<CustEntity> notcontain(String name){
		return Ur.findByNameNotContains(name);
	}
	public List<CustEntity> and(String name,String email)
	{
		return Ur.findByNameAndEmail(name, email);
	}
	public List<CustEntity> or(String name,String email)
	{
		return Ur.findByNameOrEmail(name, email);
	}
	public List<CustEntity> in(List<String> name)
	{
		return Ur.findByNameIn(name);
	}

	/** Sends a mail only when app.mail.enabled=true and the recipient is a registered customer or employee. */
	public String mail(String receiver,String subject,String body) {
		if (!mailEnabled) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "mail endpoint is disabled");
		}
		if (isBlank(receiver) || isBlank(subject) || isBlank(body)
				|| subject.length() > 200 || body.length() > 5000
				|| receiver.length() > 254 || hasLineBreak(receiver) || hasLineBreak(subject)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid receiver, subject or body");
		}
		String to = receiver.trim();
		if (!Ur.existsByEmailIgnoreCase(to) && !Er.existsByEmailIgnoreCase(to)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "receiver is not a registered customer or employee");
		}
		try {
			MimeMessage message=sender.createMimeMessage();
			MimeMessageHelper helper=new MimeMessageHelper(message);
			helper.setTo(to);
			helper.setSubject(subject);
			helper.setText(body);
			sender.send(message);
			return "Email send successfully";
		}
		catch (MessagingException | MailException e) {
			throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "email could not be sent");
		}
	}
	private static boolean isBlank(String s) { return s == null || s.isBlank(); }
	private static boolean hasLineBreak(String s) { return s.indexOf('\r') >= 0 || s.indexOf('\n') >= 0; }
}
