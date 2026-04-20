package com.fstg.mediatech.services;

import org.springframework.stereotype.Service;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;


import com.fstg.mediatech.dto.*;
import com.fstg.mediatech.dao.*;
import com.fstg.mediatech.models.ClientEntity;

@Service("impl1")
public class ClientServiceImpl implements ClientService{

    private ClientRepository clientRepository;
    private ModelMapper modelMapper;

  
    public ClientServiceImpl(ClientRepository clientRepository, ModelMapper modelMapper) {
        this.clientRepository = clientRepository;
        this.modelMapper = modelMapper;
    }

    @Override
    public ClientResponseDto save(ClientRequestDto clientRequestDto) {
       ClientEntity clientEntity = modelMapper.map(clientRequestDto, ClientEntity.class);
       ClientEntity saved = clientRepository.save(clientEntity);
         return modelMapper.map(saved, ClientResponseDto.class);
    }

    @Override
    public ClientResponseDto findById(Integer id) {
        ClientEntity clientEntity = clientRepository.findById(id).orElseThrow(() -> new RuntimeException("Client not found"));
        return modelMapper.map(clientEntity, ClientResponseDto.class);
    }
    
    @Override
    public ClientResponseDto findByNom(String nom) {
        ClientEntity clientEntity = clientRepository.findByNom(nom);
        return modelMapper.map(clientEntity, ClientResponseDto.class);
    }
    
    @Override
    public void delete(Integer id) {
        clientRepository.deleteById(id);    
    }

    @Override
    public ClientResponseDto update(Integer id, ClientRequestDto clientRequestDto) {
        return null;
    }
    
}
