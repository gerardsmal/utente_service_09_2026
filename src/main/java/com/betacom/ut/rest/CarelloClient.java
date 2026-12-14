package com.betacom.ut.rest;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import com.betacom.ut.dto.output.CarelloInfosDTO;
import com.betacom.ut.dto.output.ResponseDTO;
import com.betacom.ut.exceptions.AcademyException;


@Component
public class CarelloClient {

    private final RestClient restClient;

    public CarelloClient(
            @Qualifier("gatewayRestClient") 
            RestClient restClient) {

        this.restClient = restClient;
    }

    public CarelloInfosDTO getCarelloInfos() {

        try {
            ResponseEntity<CarelloInfosDTO> response = restClient.get()
                .uri(uriBuilder -> uriBuilder
                    .path("/rest/carello/user/getSize")
                    .build()
                )
                .retrieve()
                .toEntity(CarelloInfosDTO.class);
            if (response.getStatusCode().is2xxSuccessful()
                    && response.getBody() != null) {
                return response.getBody();
            }
            throw new AcademyException("carello_service_error");

        } catch (HttpClientErrorException e) {
            ResponseDTO error = e.getResponseBodyAs(ResponseDTO.class);
            if (error != null && error.getMsg() != null) {
                throw new AcademyException(error.getMsg());
            }
            throw new AcademyException("carello_service_error");
        }
        
    }
}
