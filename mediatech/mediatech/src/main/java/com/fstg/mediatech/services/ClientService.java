package com.fstg.mediatech.services;

import com.fstg.mediatech.dto.ClientRequestDto;
import com.fstg.mediatech.dto.ClientResponseDto;
import java.util.*;

public interface ClientService {

  ClientResponseDto save(ClientRequestDto clientRequestDto);

  ClientResponseDto findById(Integer id);

  ClientResponseDto findByNom(String nom);

  void delete(Integer id);

  ClientResponseDto update( ClientRequestDto clientRequestDto, Integer id );

  List<ClientResponseDto> findAll();
}
