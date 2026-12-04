package com.robles.pasteleria.service.impl;

import com.robles.pasteleria.domain.CategoriaPostre;
import com.robles.pasteleria.domain.Postre;
import com.robles.pasteleria.domain.ReporteVenta;
import com.robles.pasteleria.repository.CategoriaPostreRepository;
import com.robles.pasteleria.repository.PostreRepository;
import com.robles.pasteleria.service.PostreService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PostreServiceImpl implements PostreService {
    private final PostreRepository postreRepository;
    private final CategoriaPostreRepository categoriaRepository;

    public PostreServiceImpl(PostreRepository postreRepository, CategoriaPostreRepository categoriaRepository) {
        this.postreRepository = postreRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Postre> getPostres(boolean activo) {
        if (activo) {
            return postreRepository.findByActivoTrueOrderByNombreAsc();
        }
        return postreRepository.findAllByOrderByNombreAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Postre> getPostre(Integer idPostre) {
        return postreRepository.findById(idPostre);
    }

    @Override
    @Transactional
    public void save(Postre postre) {
        Integer idCategoria = postre.getCategoria() == null ? null : postre.getCategoria().getIdCategoria();
        if (idCategoria == null) {
            throw new IllegalArgumentException("Debe seleccionar una categoría.");
        }
        CategoriaPostre categoria = categoriaRepository.findById(idCategoria)
                .orElseThrow(() -> new IllegalArgumentException("La categoría seleccionada no existe."));
        postre.setCategoria(categoria);
        postreRepository.save(postre);
    }

    @Override
    @Transactional
    public void delete(Integer idPostre) {
        if (!postreRepository.existsById(idPostre)) {
            throw new IllegalArgumentException("El postre con ID " + idPostre + " no existe.");
        }
        try {
            postreRepository.deleteById(idPostre);
            postreRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("No se puede eliminar el postre. Tiene pedidos asociados.", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<Postre> consultaDerivada(Integer idCategoria) {
        return postreRepository.findByCategoriaIdCategoriaAndActivoTrueOrderByNombreAsc(idCategoria);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Postre> consultaJPQL(BigDecimal precioMin, BigDecimal precioMax) {
        return postreRepository.consultaJPQL(precioMin, precioMax);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReporteVenta> reporteVentas(LocalDate fechaInicio, LocalDate fechaFin) {
        LocalDate inicio = fechaInicio != null ? fechaInicio : LocalDate.of(2000, 1, 1);
        LocalDate fin = fechaFin != null ? fechaFin : LocalDate.now();
        return postreRepository.reporteVentas(inicio.atStartOfDay(), fin.atTime(LocalTime.MAX));
    }
}