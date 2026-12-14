package com.betacom.ut.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.betacom.ut.enums.Roles;
import com.betacom.ut.models.Utente;

public interface IUtenteRepository extends JpaRepository<Utente, Integer>,
										JpaSpecificationExecutor<Utente>{
	
	Optional<Utente> findByUserName(String userName);
	Boolean existsByUserName(String userName);
}
