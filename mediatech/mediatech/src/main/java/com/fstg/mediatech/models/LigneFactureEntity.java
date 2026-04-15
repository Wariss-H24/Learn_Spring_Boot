package com.fstg.mediatech.models;

import java.io.Serializable;

import jakarta.persistence.*;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.ToString;

@Entity
@Table(name = "ligne_facture")
@Data
@ToString
public class LigneFactureEntity implements Serializable{
    
    /**
     * 
     */

    private static final long serialVersionUID = -1L;
    @EmbeddedId
    private LigneFactureKey id;

    @ManyToOne
    @MapsId("factureId")
    @JoinColumn(name="facture_id")
    private FactureEntity facture;

    @ManyToOne
    @MapsId("produitId")
    @JoinColumn(name="produit_id")
    private ProduitEntity produit;

    private double quantite;
}
