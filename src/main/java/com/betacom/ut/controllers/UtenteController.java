package com.betacom.ut.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.service.annotation.PatchExchange;

import com.betacom.ut.dto.input.ChangePwdReq;
import com.betacom.ut.dto.input.UtenteReq;
import com.betacom.ut.dto.input.ValidationGroups;
import com.betacom.ut.dto.output.ResponseDTO;
import com.betacom.ut.services.interfaces.IMessageServices;
import com.betacom.ut.services.interfaces.IUtenteServices;

import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("rest/utente")
public class UtenteController {

	private final IUtenteServices utS;
	private final IMessageServices msgS;
	
	@SecurityRequirements
	@PostMapping("/public/create")
	public ResponseEntity<ResponseDTO> create(
			@RequestBody(required = true) @Validated(ValidationGroups.Create.class) UtenteReq req) throws Exception {
		ResponseDTO r = new ResponseDTO();

		utS.create(req);
		r.setMsg(msgS.get("rest_created"));
		return ResponseEntity.ok(r);
	}

	@PatchMapping("/user/update")
	public ResponseEntity<ResponseDTO> update(
			@AuthenticationPrincipal(expression = "claims['userId']") Long id,
			@RequestBody(required = true)  UtenteReq req) throws Exception{
		ResponseDTO r = new ResponseDTO();
		utS.update(id.intValue() , req);
		r.setMsg(msgS.get("rest_updated"));
		return ResponseEntity.ok(r);
	}

	@PatchMapping("admin/updateAdmin")
	public ResponseEntity<ResponseDTO> updateAdmin(
			@RequestParam Integer id,
			@RequestBody(required = true)  UtenteReq req) throws Exception{
		ResponseDTO r = new ResponseDTO();
		utS.update(id , req);
		r.setMsg(msgS.get("rest_updated"));
		return ResponseEntity.ok(r);
	}

	
	@DeleteMapping("/admin/delete/{id}")
	public ResponseEntity<ResponseDTO> delete(@PathVariable(required = true)  Integer id) throws Exception{
		ResponseDTO r = new ResponseDTO();
		utS.delete(id);
		r.setMsg(msgS.get("rest_deleted"));
		return ResponseEntity.ok(r);
	}
	
	
	@GetMapping("/admin/list")
	public ResponseEntity<Object> list(@RequestParam(required = false) String userName,
									   @RequestParam(required = false) String nome, 
									   @RequestParam(required = false) String cognome,
									   @RequestParam(required = false) String role) throws Exception {

		return ResponseEntity.ok(utS.list(userName, nome, cognome, role));

	}

	
	@GetMapping("/user/findById")
	public ResponseEntity<Object> findById (@AuthenticationPrincipal(expression = "claims['userId']") Long id) throws Exception{
		return ResponseEntity.ok(utS.getById(id.intValue()));
		
	}
	
	
	@PutMapping("/user/changePwd")
	public ResponseEntity<ResponseDTO> changePwd(@AuthenticationPrincipal(expression = "claims['userId']") Long id,
			@RequestBody(required = true)  ChangePwdReq req) throws Exception{
		ResponseDTO r = new ResponseDTO();
		
		utS.changePwd(id.intValue() ,req);
		r.setMsg(msgS.get("rest_updated"));
		return ResponseEntity.ok(r);	
	}
	
	@GetMapping("/user/sendValidation")
	public ResponseEntity<ResponseDTO> sendValidation (
			@AuthenticationPrincipal(expression = "claims['userId']") Long id) throws Exception{
		ResponseDTO r = new ResponseDTO();
		
		utS.sendValidation(id.intValue());
		r.setMsg(msgS.get("rest_updated"));
		return ResponseEntity.ok(r);	
	}
	
	@GetMapping("/public/emailValidate")
	public ResponseEntity<ResponseDTO> emailValidate (
			@RequestParam Integer id) throws Exception{
		ResponseDTO r = new ResponseDTO();
		
		utS.emailValidate(id);
		r.setMsg(msgS.get("rest_updated"));
		return ResponseEntity.ok(r);	
	}

	
	@GetMapping("/user/me")
	public ResponseEntity<Object> me( @AuthenticationPrincipal(expression = "claims['userId']") Long id)throws Exception {
	    log.debug("User ID: {}", id);

	    return ResponseEntity.ok(utS.me(id.intValue()));

	}
}
