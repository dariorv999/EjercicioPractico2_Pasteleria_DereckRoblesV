package com.robles.pasteleria.service.impl;

import com.robles.pasteleria.domain.CategoriaPostre;
import com.robles.pasteleria.repository.CategoriaPostreRepository;
import com.robles.pasteleria.service.CategoriaPostreService;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoriaPostreServiceImpl implements CategoriaPostreService {
    private final CategoriaPostreRepository categoriaRepository;

    public CategoriaPostreServiceImpl(CategoriaPostreRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoriaPostre> getCategorias(boolean activo) {
        if (activo) {
            return categoriaRepository.findByActivoTrueOrderByNombreAsc();
        }
        return categoriaRepository.findAllByOrderByNombreAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CategoriaPostre> getCategoria(Integer idCategoria) {
        return categoriaRepository.findById(idCategoria);
    }

    @Override
    @Transactional
    public void save(CategoriaPostre categoria) {
        try {
            categoriaRepository.saveAndFlush(categoria);
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("Ya existe una categoría con ese nombre.", e);
        }
    }

    @Override
    @Transactional
    public void delete(Integer idCategoria) {
        if (!categoriaRepository.existsById(idCategoria)) {
            throw new IllegalArgumentException("La categoría con ID " + idCategoria + " no existe.");
        }
        try {
            categoriaRepository.deleteById(idCategoria);
            categoriaRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("No se puede eliminar la categoría. Tiene postres asociados.", e);
        }
    }
}