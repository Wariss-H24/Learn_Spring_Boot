package com.fstg.mediatech.models;

import java.io.Serializable;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table
@Data
@AllArgsConstructor
@NoArgsConstructor

public class UserProfile implements Serializable{
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String avatar;

    private String telephone;

    @OneToOne
    @JoinColumn(name = "user_id")
    private UserEntity user;
}
