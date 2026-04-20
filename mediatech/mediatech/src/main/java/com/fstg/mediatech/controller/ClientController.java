package com.fstg.mediatech.controller;

import com.fstg.mediatech.services.ClientService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import java.util.List;

import com.fstg.mediatech.dto.ClientRequestDto;
import com.fstg.mediatech.dto.ClientResponseDto;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("clients")
public class ClientController {

    private ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping("")
    public List<ClientResponseDto> getClient() {
        return clientService.findAll();
    }

    @PostMapping("")
    public ClientResponseDto save(@RequestBody() ClientRequestDto clientRequestDto) {
        return clientService.save(clientRequestDto);
    }
    
    @GetMapping("/id/{id}")
    public ClientResponseDto findById(@PathVariable() Integer id) {
        return clientService.findById(id);
    }

    @GetMapping("/nom/{nom}")
    public ClientResponseDto findByNom(@PathVariable() String nom) {
        return clientService.findByNom(nom);
    }

    @DeleteMapping("/id/{id}")
    public void delete(@PathVariable() Integer id) {
        clientService.delete(id);
    }

    @PutMapping("/id/{id}")
    public ClientResponseDto update(@RequestBody() ClientRequestDto clientRequestDto, @PathVariable() Integer id) {
        return clientService.update(clientRequestDto, id);
    }

}