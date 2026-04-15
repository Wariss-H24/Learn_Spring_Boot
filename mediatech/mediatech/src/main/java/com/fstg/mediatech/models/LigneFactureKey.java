package com.fstg.mediatech.models;

import java.io.Serializable;

import jakarta.persistence.*;

@Embeddable
public class LigneFactureKey implements Serializable{

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    @Column(name = "facture_id")
    private Integer factureId;

    @Column(name = "produit_id")
    private Integer produitId;
}
