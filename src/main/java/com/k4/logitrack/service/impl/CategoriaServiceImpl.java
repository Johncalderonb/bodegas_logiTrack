package com.k4.logitrack.service.impl;

import com.k4.logitrack.dto.request.CategoriaRequestDto;
import com.k4.logitrack.dto.response.CategoriaResponseDto;
import com.k4.logitrack.exception.BusinessException;
import com.k4.logitrack.exception.ResourceNotFoundException;
import com.k4.logitrack.mapper.CategoriaMapper;
import com.k4.logitrack.model.Categoria;
import com.k4.logitrack.repository.CategoriaRepository;
import com.k4.logitrack.repository.ProductoRepository;
import com.k4.logitrack.service.CategoriaService;
import com.k4.logitrack.security.UsuarioActual;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * CRUD de categorías. No deja borrar una categoría con productos.
 */
@Service
@RequiredArgsConstructor
public class CategoriaServiceImpl implements CategoriaService {
    private final UsuarioActual usuarioActual;
    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    private final CategoriaMapper categoriaMapper;

    @Override
    @Transactional
    public CategoriaResponseDto guardar(CategoriaRequestDto dto) {
        usuarioActual.exigirAdmin(); //Solo el ADMIN modifica el catalogo
        if (categoriaRepository.existsByNombreIgnoreCase(dto.nombre().trim()))
            throw new BusinessException("Ya existe la categoria " + dto.nombre());
        Categoria categoria = categoriaRepository.save(categoriaMapper.dtoToEntity(dto));
        return categoriaMapper.entityToDto(categoria);
    }

    @Override
    @Transactional
    public CategoriaResponseDto actualizar(CategoriaRequestDto dto, Long id) {
        usuarioActual.exigirAdmin(); //Solo el ADMIN modifica el catalogo
        Categoria categoria = buscarEntidad(id);
        if (!categoria.getNombre().equalsIgnoreCase(dto.nombre().trim())
                && categoriaRepository.existsByNombreIgnoreCase(dto.nombre().trim()))
            throw new BusinessException("Ya existe la categoria " + dto.nombre());
        categoriaMapper.updateEntityFromDto(dto, categoria);
        return categoriaMapper.entityToDto(categoriaRepository.save(categoria));
    }

    @Override
    public List<CategoriaResponseDto> listar() {
        return categoriaRepository.findAll().stream().map(categoriaMapper::entityToDto).toList();
    }

    @Override
    public CategoriaResponseDto buscarId(Long id) {
        return categoriaMapper.entityToDto(buscarEntidad(id));
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        usuarioActual.exigirAdmin(); //Solo el ADMIN modifica el catalogo
        Categoria categoria = buscarEntidad(id);
        if (productoRepository.existsByCategoriaId(id))
            throw new BusinessException("No se puede eliminar: la categoria tiene productos");
        categoriaRepository.delete(categoria);
    }

    //Metodo de apoyo: busca o lanza 404
    private Categoria buscarEntidad(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria", id));
    }
}
