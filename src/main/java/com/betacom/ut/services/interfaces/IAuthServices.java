package com.betacom.ut.services.interfaces;

import com.betacom.ut.dto.input.LoginReq;
import com.betacom.ut.dto.output.LoginDTO;
import com.betacom.ut.dto.output.LoginResult;

public interface IAuthServices {
	LoginResult  login(LoginReq req) throws Exception;
	LoginDTO refresh(String refreshToken);

}
