package com.betacom.ut.dto.output;

public record LoginResult(
		LoginDTO loginDTO,
		String refreshToken
		) {}
