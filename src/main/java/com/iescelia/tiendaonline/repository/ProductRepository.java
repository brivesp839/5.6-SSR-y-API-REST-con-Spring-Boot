package com.iescelia.tiendaonline.repository;

import com.iescelia.tiendaonline.entity.Product;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

import java.util.Collection;
import java.util.List;

/*Page y Pageable sirven para no cargar todas las filas de producto, 
        sino que las divide en bloques más pequeños 
        Pageable es la petición para construir el bloque 
        Page son todos los elementos dentro de ese bloque 
*/

/*
    EntiityGraph le indica a hibernate que en la consulta cargue las relaciones
    necesarias en la misma sentencia mediante un JOIN. Esto lo hacemos 
    debido a que hemos puesto que las peticiones sean de tipo LAZY, sólo cambiamos
    su comportamiento en las consultas que lo necesitamos
*/

public interface ProductRepository extends JpaRepository<Product, Long> {

    // Listado principal
    @Override
    @EntityGraph(attributePaths = { "category", "brand" })
    Page<Product> findAll(Pageable pageable);

    // Busco a partir de una relación
    @EntityGraph(attributePaths = { "category", "brand" })
    Page<Product> findByCategoryId(Long categoryId, Pageable pageable);

    @EntityGraph(attributePaths = { "category", "brand" })
    Page<Product> findByBrandId(Long brandId, Pageable pageable);

    // Buscar por texto
    /*
     * Containing: el texto puede aparecer en cualquier parte del nombre
     * IgnoreCase: sin distinguir mayúsculas y minúsculas
     */
    @EntityGraph(attributePaths = { "category", "brand" })
    Page<Product> findByNameContainingIgnoreCase(String name, Pageable pageable);

    /*
     * Si se quiere borrar marcas o categorias de productos, estos metodos nos
     * hacen saber si tienen productos asociados
     */
    boolean existsByCategoryId(Long categoryId);

    boolean existsByBrandId(Long brandId);

    // Método para relación N:N con Tag
    boolean existsByTagsId(Long tagId);

    // Carga los datos con las etiquetas
    @EntityGraph(attributePaths = { "category", "brand", "tags" })
    Optional<Product> findWithDetailsById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Product p where p.id in :ids order by p.id")
    List<Product> findAllByIdForUpdate(@Param("ids") Collection<Long> ids);
}
