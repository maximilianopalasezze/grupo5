package com.minimarket.service;

import com.minimarket.dto.categoria.CategoriaRequest;
import com.minimarket.dto.categoria.CategoriaResponse;
import com.minimarket.entity.Categoria;
import com.minimarket.exception.RecursoDuplicadoException;
import com.minimarket.exception.RecursoNoEncontradoException;
import com.minimarket.exception.ReglaNegocioException;
import com.minimarket.mapper.RespuestaMapper;
import com.minimarket.repository.CategoriaRepository;
import com.minimarket.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;

    @Transactional(readOnly = true)
    public List<CategoriaResponse> listar() {
        return categoriaRepository.findAllByOrderByNombreAsc().stream()
                .map(RespuestaMapper::aCategoria)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoriaResponse obtener(Long id) {
        return RespuestaMapper.aCategoria(buscarEntidad(id));
    }

    @Transactional
    public CategoriaResponse crear(CategoriaRequest request) {
        if (categoriaRepository.existsByNombreIgnoreCase(request.nombre().trim())) {
            throw new RecursoDuplicadoException("Ya existe una categoría con ese nombre");
        }
        Categoria categoria = Categoria.builder()
                .nombre(request.nombre().trim())
                .descripcion(limpiar(request.descripcion()))
                .activo(request.activo() == null || request.activo())
                .build();
        return RespuestaMapper.aCategoria(categoriaRepository.save(categoria));
    }

    @Transactional
    public CategoriaResponse actualizar(Long id, CategoriaRequest request) {
        Categoria categoria = buscarEntidad(id);
        if (categoriaRepository.existsByNombreIgnoreCaseAndIdNot(request.nombre().trim(), id)) {
            throw new RecursoDuplicadoException("Ya existe otra categoría con ese nombre");
        }
        categoria.setNombre(request.nombre().trim());
        categoria.setDescripcion(limpiar(request.descripcion()));
        if (request.activo() != null) {
            categoria.setActivo(request.activo());
        }
        return RespuestaMapper.aCategoria(categoria);
    }

    @Transactional
    public void eliminar(Long id) {
        Categoria categoria = buscarEntidad(id);
        if (productoRepository.existsByCategoriaId(id)) {
            throw new ReglaNegocioException("No se puede eliminar una categoría que tiene productos asociados; desactívala mediante actualización");
        }
        categoriaRepository.delete(categoria);
    }

    public Categoria buscarEntidad(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría no encontrada con id " + id));
    }

    private String limpiar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
