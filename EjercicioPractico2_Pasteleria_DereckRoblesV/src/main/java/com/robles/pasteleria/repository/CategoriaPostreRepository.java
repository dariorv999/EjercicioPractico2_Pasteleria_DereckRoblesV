package com.robles.pasteleria.repository;

import com.robles.pasteleria.domain.CategoriaPostre;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CategoriaPostreRepository extends JpaRepository<CategoriaPostre, Integer> {
    public List<CategoriaPostre> findByActivoTrueOrderByNombreAsc();

    public List<CategoriaPostre> findAllByOrderByNombreAsc();
}