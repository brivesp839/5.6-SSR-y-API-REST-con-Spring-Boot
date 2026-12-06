package com.iescelia.tiendaonline.entity;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity //Para que hibernate sepa que la clase representa una tabla 
@Table(name = "categories") //nombre de la tabla 
@Getter
@Setter
@NoArgsConstructor
public class Category {

    @Id //marca la clave primaria 
    @GeneratedValue(strategy = GenerationType.IDENTITY) //La BD es la que genera el id
    private Long id;

    @NotBlank(message = "El nombre de la categoría es obligatorio") //No permite null o vacío
    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
    @Column(nullable = false, unique = true, length = 100) //genera name VARCHAR(100)
    private String name;

    @Size(max = 500, message = "La descripción no puede superar los 500 caracteres")
    @Column(length = 500)
    private String description;

    //Relaciones
    @OneToMany(mappedBy = "category")
    private Set<Product> products = new HashSet<>();
}
