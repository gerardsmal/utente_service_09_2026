package com.betacom.ut.dto.input;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@Builder
@ToString
public class UtenteFilterReq {
	private String userName;
	private String nome;
	private String cognome;
	private String role;
}
