package com.fstg.mediatech.services;

import com.fstg.mediatech.dto.ClientRequestDto;
import com.fstg.mediatech.dto.ClientResponseDto;
import com.fstg.mediatech.models.ClientEntity;


public interface ClientService {

  ClientResponseDto save(ClientRequestDto clientRequestDto);

  ClientResponseDto findById(Integer id);

  ClientResponseDto findByNom(String nom);

  void delete(Integer id);

  ClientResponseDto update(Integer id, ClientRequestDto clientRequestDto);

  

}
