package com.betacom.ut.services.interfaces;

import java.util.List;

import com.betacom.ut.dto.input.ChangePwdReq;
import com.betacom.ut.dto.input.UtenteReq;
import com.betacom.ut.dto.output.MeDTO;
import com.betacom.ut.dto.output.UtenteDTO;

public interface IUtenteServices {
	void create(UtenteReq req) throws Exception;
	void update(Integer id,UtenteReq req) throws Exception;
	void delete(Integer id) throws Exception;
	void changePwd(Integer id, ChangePwdReq req) throws Exception;
	void sendValidation(Integer utenteID) throws Exception;
	void emailValidate(Integer utenteID) throws Exception;
	void sendResetPssword(String userName) throws Exception;
	void resetPssword(ChangePwdReq req) throws Exception;
	
	UtenteDTO getById(Integer id) throws Exception;
	List<UtenteDTO> list(String userName, String nome, String cognome, String role);

	MeDTO me(Integer id) throws Exception;
}
