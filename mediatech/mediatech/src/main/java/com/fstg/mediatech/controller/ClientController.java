package com.fstg.mediatech.controller;

import com.fstg.mediatech.services.ClientService;

import org.springframework.web.bind.annotaion.RequestMapping;
import org.springframework.web.bind.annotaion.RestController;


@RestController
@RequestMapping
public class ClientController {

    @Autowired
    @Qualifier("impl2")
    private ClientService clientService;

}