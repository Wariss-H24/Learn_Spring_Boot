package com.fstg.mediatech.services;

import org.springframework.stereotype.Service;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;

import java.util.List;
import java.util.stream.Collectors;
import java.util.Optional;
import com.fstg.mediatech.dto.*;
import com.fstg.mediatech.dao.*;
import com.fstg.mediatech.models.ClientEntity;

@Service
@Primary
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
    public ClientResponseDto update(ClientRequestDto clientRequestDto, Integer id) {
        // 1. On vérifie l'existence
        Optional<ClientEntity> clientEntityOptional = clientRepository.findById(id);
        
        if (clientEntityOptional.isPresent()) {
            // 2. On mappe le DTO vers l'Entité
            // ClientEntity clientEntity = modelMapper.map(clientRequestDto, ClientEntity.class);
            // 3. IMPORTANT : On force l'ID pour garantir que c'est un UPDATE
            // clientEntity.setId(id); 
            // 4. Sauvegarde et retour
            //
            // Alternative : Récupérer l'entité existante, puis mettre à jour les champs
            ClientEntity clientEntity = clientEntityOptional.get();
            modelMapper.map(clientRequestDto, clientEntity); // Met à jour les champs existants

  
            ClientEntity updated = clientRepository.save(clientEntity);
            return modelMapper.map(updated, ClientResponseDto.class);

        } else {
            throw new RuntimeException("Client not found");
        }
    }

    @Override
    public List<ClientResponseDto> findAll() {
        // TODO Auto-generated method stub
        return clientRepository.findAll()
                      .stream()
                      .map(clientEntityel -> modelMapper.map(clientEntityel, ClientResponseDto.class))
                      .collect(Collectors.toList());
    }
    


    
}
  