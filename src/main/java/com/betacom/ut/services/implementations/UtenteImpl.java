package com.betacom.ut.services.implementations;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.betacom.ut.dto.input.ChangePwdReq;
import com.betacom.ut.dto.input.LoginReq;
import com.betacom.ut.dto.input.MailReq;
import com.betacom.ut.dto.input.UtenteFilterReq;
import com.betacom.ut.dto.input.UtenteReq;
import com.betacom.ut.dto.output.CarelloInfosDTO;
import com.betacom.ut.dto.output.MeDTO;
import com.betacom.ut.dto.output.UtenteDTO;
import com.betacom.ut.enums.Roles;
import com.betacom.ut.exceptions.AcademyException;
import com.betacom.ut.mappers.UtenteMapper;
import com.betacom.ut.models.Utente;
import com.betacom.ut.repositories.IUtenteRepository;
import com.betacom.ut.rest.CarelloClient;
import com.betacom.ut.rest.UtilitiesClient;
import com.betacom.ut.services.interfaces.IUtenteServices;
import com.betacom.ut.services.specifications.UtenteSpecification;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Service
public class UtenteImpl implements IUtenteServices{

	private final IUtenteRepository utR;
	private final PasswordEncoder encoder;
	private final CarelloClient carCli;
	private final UtilitiesClient utilC;
	
	@Value("${mail.validation}")
	private String validationURL;
	
	@Transactional
	@Override
	public void create(UtenteReq req) throws Exception {
		log.debug("create {}", req);
		if (utR.existsByUserName(req.getUserName()))
			throw new AcademyException("user_exist");


		Utente acc = new Utente();
		acc.setUserName(req.getUserName());
		acc.setPwd(req.getPwd());  // encode password

		acc.setNome(req.getNome());
		acc.setCognome(req.getCognome());
		acc.setEmail(req.getEmail());
		acc.setComune(req.getCommune());
		acc.setVia(req.getVia());
		acc.setCap(req.getCap());
		acc.setTelefono(req.getTelefono());
		acc.setPwd(encoder.encode(req.getPwd()));
		acc.setRole(Roles.valueOf(req.getRole()));
	//	acc.setDataCreazione(LocalDate.now());  // creato automaticamente (vedere il model)

		acc.setSesso(req.getSesso());
		acc.setValidate(false);
		sendMailValidation(acc);
		utR.save(acc);


	}


	@Override
	public List<UtenteDTO> list(String userName, String nome, String cognome, String role) {
		UtenteFilterReq filters = UtenteFilterReq.builder()
				.userName(userName)
				.nome(nome)
				.cognome(cognome)
				.role(role)
				.build();			
		
		log.debug("list {}", filters);

		List<Utente> lU = utR.findAll(UtenteSpecification.search(filters));

		return UtenteMapper.utenteToDTO(lU);

	}


	@Override
	public MeDTO me(Integer id) throws Exception {
		log.debug("login {}", id);
		Utente ut = utR.findById(id)
				.orElseThrow(() -> new AcademyException("user_invalid_pwd"));
		CarelloInfosDTO infos = carCli.getCarelloInfos();
		return MeDTO.builder()
				.id(ut.getId())
				.userName(ut.getUserName())
				.role(ut.getRole().toString())
				.mailValidate(ut.getValidate())
				.carelloSize(infos.getSize())
				.build();
	}


	@Transactional
	@Override
	public void update(Integer id, UtenteReq req) throws Exception {
		log.debug("update {}", req);
		boolean isMailChanged = false;
		Utente ut = utR.findById(id)
				.orElseThrow(() -> new AcademyException("user_ntfnd"));
		if (req.getPwd() != null)
			ut.setPwd(encoder.encode(req.getPwd()));
		if (req.getEmail() != null) {
			ut.setEmail(req.getEmail());
			ut.setValidate(false);
			isMailChanged = true;
		}
		if (req.getRole() != null)
			ut.setRole(Roles.valueOf(req.getRole()));
		if (req.getNome() != null)
			ut.setNome(req.getNome());
		if (req.getCognome() != null)
			ut.setCognome(req.getCognome());
		if (req.getCommune() != null)
			ut.setComune(req.getCommune());
		if (req.getVia() != null)
			ut.setVia(req.getVia());
		if (req.getCap() != null)
			ut.setCap(req.getCap());
		if (req.getTelefono() != null)	
			ut.setTelefono(req.getTelefono());
		if (req.getSesso() != null)	
			ut.setSesso(req.getSesso());
		
		utR.save(ut);
		if (isMailChanged)
			sendMailValidation(ut);
	}


	@Transactional 
	@Override
	public void delete(Integer id) throws Exception {
		log.debug("delete {}", id);
		Utente ut = utR.findById(id)
				.orElseThrow(() -> new AcademyException("user_ntfnd"));

		utR.delete(ut);
	}



	@Transactional 
	@Override
	public void changePwd(Integer id, ChangePwdReq req) throws Exception {
		log.debug("changePwd {}", req);
		
		Utente ut = utR.findById(id)
				.orElseThrow(() -> new AcademyException("user_ntfnd"));

		if (!encoder.matches(req.getOldPwd(), ut.getPwd()))
			throw new Exception("login_invalid");
		
		Optional.ofNullable(req.getNewPwd())
			.ifPresentOrElse(pwd -> {
				ut.setPwd(encoder.encode(req.getNewPwd()));
			}, () -> { 
				throw new RuntimeException("user_no_newpwd");
			});
		
		utR.save(ut);
	}



	@Override
	public void sendValidation(Integer utenteID) throws Exception {
		log.debug("sendValidation: {}", utenteID);
		Utente ut = utR.findById(utenteID)
				.orElseThrow(() -> new AcademyException("user_ntfnd"));
		sendMailValidation(ut);
	}


	@Override
	public void emailValidate(Integer Utenteid) throws Exception {
	log.debug("emailValidate {}", Utenteid);	
		Utente ut = utR.findById(Utenteid)
				.orElseThrow(() -> new AcademyException("user_ntfnd"));	
		ut.setValidate(true);
		utR.save(ut);
	}


	@Override
	public void sendResetPssword(String userName) throws Exception {
		// TODO Auto-generated method stub
		
	}


	@Override
	public void resetPssword(ChangePwdReq req) throws Exception {
		// TODO Auto-generated method stub
		
	}


	@Override
	public UtenteDTO getById(Integer id) throws Exception {
		log.debug("getById {}", id);
		Utente u = utR.findById(id)
				.orElseThrow(() -> new AcademyException("user_ntfnd"));
		
		return UtenteMapper.utenteToDTO(u);
	}

	private void sendMailValidation(Utente acc) throws Exception{
		StringBuilder body = new StringBuilder();
		body.append("<h2>Vendita Veicoli</h2><br><br>");
		body.append("Buongiorno ");
		body.append(acc.getNome());
		body.append("<br><br>");
		body.append("<br>Per validare tuo mail va sull'URL");
		body.append("<br><a>"+ validationURL  + acc.getId() + "</a><br>");
		body.append("<br><br>Il team Vendita Veicoli <br><br>");
		
		MailReq req = MailReq.builder()
				.to(acc.getEmail())
				.oggetto("Validazione email")
				.body(body.toString())
				.build();

		utilC.sendMail(req);
	}

}
