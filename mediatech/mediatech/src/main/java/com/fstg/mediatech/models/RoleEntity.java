package com.fstg.mediatech.models;

import java.io.Serializable;
import java.util.List;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "roles")
@AllArgsConstructor
@NoArgsConstructor
@Data
public class RoleEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    private Integer roleId;

    @Column(nullable = false)
    private String name;

    @ManyToMany(mappedBy = "roles")
    private List<UserEntity> users;
}
