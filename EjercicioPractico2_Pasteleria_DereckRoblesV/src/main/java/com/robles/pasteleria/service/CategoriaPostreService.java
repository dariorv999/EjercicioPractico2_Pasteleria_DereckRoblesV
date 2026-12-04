package com.robles.pasteleria.service;

import com.robles.pasteleria.domain.CategoriaPostre;
import java.util.List;
import java.util.Optional;

public interface CategoriaPostreService {
    public List<CategoriaPostre> getCategorias(boolean activo);

    public Optional<CategoriaPostre> getCategoria(Integer idCategoria);

    public void save(CategoriaPostre categoria);

    public void delete(Integer idCategoria);
}