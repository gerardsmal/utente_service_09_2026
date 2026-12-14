package com.betacom.ut.services.specifications;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.betacom.ut.dto.input.UtenteFilterReq;
import com.betacom.ut.models.Utente;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class UtenteSpecification {

	/*
	 * cb.equal(a, b)	a = b
     * cb.and(p1, p2)	p1 AND p2
     * cb.or(p1, p2)	p1 OR p2
     * cb.not(p1)	NOT p1
     * cb.like(a, pattern)	a LIKE pattern
	 */
    public static Specification<Utente> search(UtenteFilterReq filter) {
    	log.debug("search (specification) {}", filter);
    	
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (filter.getUserName() != null) {
                predicates.add(cb.like(root.get("userName"), filter.getUserName() + "%"));
            }
            if (filter.getNome() != null) {
                predicates.add(cb.like(root.get("nome"), filter.getNome() + "%"));
            }
            if (filter.getCognome() != null) {
                predicates.add(cb.like(root.get("cognome"), filter.getCognome() + "%"));
            }
            if (filter.getRole() != null) {
                predicates.add(cb.equal(root.get("role"), filter.getRole()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
