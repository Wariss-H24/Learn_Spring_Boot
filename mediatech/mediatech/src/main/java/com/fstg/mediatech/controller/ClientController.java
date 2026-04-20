package com.fstg.mediatech.controller;

import com.fstg.mediatech.services.ClientService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;


@RestController
@RequestMapping
public class ClientController {

    @Autowired
    @Qualifier("impl2")
    private ClientService clientService;

}