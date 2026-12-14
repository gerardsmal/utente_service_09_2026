package com.betacom.ut.dto.input;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class ChangePwdReq {
	String oldPwd;
	String newPwd;
}

