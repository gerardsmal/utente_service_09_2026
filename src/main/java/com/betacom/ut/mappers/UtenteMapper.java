package com.betacom.ut.mappers;

import java.util.List;

import com.betacom.ut.dto.output.UtenteDTO;
import com.betacom.ut.models.Utente;

public class UtenteMapper {
	public static List<UtenteDTO> utenteToDTO(List<Utente> utenti) {
		return utenti.stream()
				.map(UtenteMapper::utenteToDTO)
				.toList();
	}

	public static UtenteDTO utenteToDTO(Utente utente) {
		return UtenteDTO.builder()
				.id(utente.getId())
				.userName(utente.getUserName())
				.nome(utente.getNome())
				.cognome(utente.getCognome())
				.via(utente.getVia())
				.comune(utente.getComune())
				.cap(utente.getCap())
				.email(utente.getEmail())
				.role(utente.getRole().toString())
				.sesso(utente.getSesso())
				.telefono(utente.getTelefono())
				.isValidate(utente.getValidate())
				.build();
	}
}
