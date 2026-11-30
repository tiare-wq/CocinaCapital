
package com.cocinacapital.usuarios.service;

import com.cocinacapital.usuarios.dto.TarjetaDto;
import com.cocinacapital.usuarios.dto.UsuarioDto;
import com.cocinacapital.usuarios.entity.Tarjeta;
import com.cocinacapital.usuarios.entity.Usuario;
import com.cocinacapital.usuarios.mapper.TarjetaMapper;
import com.cocinacapital.usuarios.mapper.UsuarioMapper;
import com.cocinacapital.usuarios.repository.TarjetaRepository;
import com.cocinacapital.usuarios.repository.UsuarioRepository;
import com.cocinacapital.usuarios.exception.ResourceNotFoundException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TarjetaServiceTest {

    @Mock
    private TarjetaRepository tarjetaRepository;

    @Mock
    private TarjetaMapper tarjetaMapper;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private UsuarioMapper usuarioMapper;

    @InjectMocks
    private TarjetaService tarjetaService;


    // AGREGAR TARJETA

    @Test
    void agregarTarjeta_deberiaAgregarTarjetaAlUsuario() {

        Long id = 1L;

        Usuario user = crearUsuario(id);
        TarjetaDto dto = mock(TarjetaDto.class);
        Tarjeta tarjeta = mock(Tarjeta.class);
        UsuarioDto resultado = mock(UsuarioDto.class);

        when(usuarioRepository.findById(id))
                .thenReturn(Optional.of(user));

        when(tarjetaMapper.toEntity(dto, user))
                .thenReturn(tarjeta);

        when(usuarioMapper.toDto(user))
                .thenReturn(resultado);

        UsuarioDto response = tarjetaService.agregarTarjeta(dto, id);

        assertNotNull(response);
        assertSame(resultado, response);
        assertTrue(user.getTarjetas().contains(tarjeta));

        verify(tarjetaRepository).save(tarjeta);
        verify(tarjetaMapper).toEntity(dto, user);
        verify(usuarioMapper).toDto(user);
    }


    @Test
    void agregarTarjeta_deberiaLanzarExcepcionSiUsuarioNoExiste() {

        Long id = 1L;

        TarjetaDto dto = mock(TarjetaDto.class);

        when(usuarioRepository.findById(id))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> tarjetaService.agregarTarjeta(dto, id));

        verifyNoInteractions(tarjetaMapper);
        verify(tarjetaRepository, never()).save(any());
        verifyNoInteractions(usuarioMapper);
    }


    // ELIMINAR TARJETA

    @Test
    void eliminarTarjeta_deberiaEliminarTarjetaDelUsuario() {

        Long id = 1L;
        String nroTarjeta = "123456789";

        Usuario user = crearUsuario(id);
        Tarjeta tarjeta = mock(Tarjeta.class);
        UsuarioDto resultado = mock(UsuarioDto.class);

        user.getTarjetas().add(tarjeta);

        when(usuarioRepository.findById(id))
                .thenReturn(Optional.of(user));

        when(tarjetaRepository.findByNroTarjeta(nroTarjeta))
                .thenReturn(Optional.of(tarjeta));

        when(tarjeta.getUsuario()).thenReturn(user);

        when(usuarioMapper.toDto(user))
                .thenReturn(resultado);

        UsuarioDto response = tarjetaService.eliminarTarjeta(
                nroTarjeta, id
        );

        assertNotNull(response);
        assertSame(resultado, response);
        assertFalse(user.getTarjetas().contains(tarjeta));

        verify(tarjetaRepository).findByNroTarjeta(nroTarjeta);
        verify(usuarioMapper).toDto(user);
    }


    @Test
    void eliminarTarjeta_deberiaLanzarExcepcionSiUsuarioNoExiste() {

        Long id = 1L;
        String nroTarjeta = "123456789";

        when(usuarioRepository.findById(id))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> tarjetaService.eliminarTarjeta(nroTarjeta, id));

        verify(tarjetaRepository, never()).findByNroTarjeta(anyString());
        verifyNoInteractions(usuarioMapper);
    }


    @Test
    void eliminarTarjeta_deberiaLanzarExcepcionSiTarjetaNoExiste() {

        Long id = 1L;
        String nroTarjeta = "123456789";

        Usuario user = crearUsuario(id);

        when(usuarioRepository.findById(id))
                .thenReturn(Optional.of(user));

        when(tarjetaRepository.findByNroTarjeta(nroTarjeta))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> tarjetaService.eliminarTarjeta(nroTarjeta, id));

        verify(usuarioMapper, never()).toDto(any());
    }


    @Test
    void eliminarTarjeta_deberiaLanzarExcepcionSiTarjetaNoPerteneceAlUsuario() {

        Long id = 1L;
        String nroTarjeta = "123456789";

        Usuario user = crearUsuario(id);
        Usuario otroUsuario = crearUsuario(2L);

        Tarjeta tarjeta = mock(Tarjeta.class);

        when(usuarioRepository.findById(id))
                .thenReturn(Optional.of(user));

        when(tarjetaRepository.findByNroTarjeta(nroTarjeta))
                .thenReturn(Optional.of(tarjeta));

        when(tarjeta.getUsuario()).thenReturn(otroUsuario);

        assertThrows(IllegalArgumentException.class,
                () -> tarjetaService.eliminarTarjeta(nroTarjeta, id));

        verify(usuarioMapper, never()).toDto(any());
    }


    @Test
    void eliminarTarjeta_deberiaLanzarExcepcionSiTarjetaNoTieneUsuario() {

        Long id = 1L;
        String nroTarjeta = "123456789";

        Usuario user = crearUsuario(id);
        Tarjeta tarjeta = mock(Tarjeta.class);

        when(usuarioRepository.findById(id))
                .thenReturn(Optional.of(user));

        when(tarjetaRepository.findByNroTarjeta(nroTarjeta))
                .thenReturn(Optional.of(tarjeta));

        when(tarjeta.getUsuario()).thenReturn(null);

        assertThrows(IllegalArgumentException.class,
                () -> tarjetaService.eliminarTarjeta(nroTarjeta, id));

        verify(usuarioMapper, never()).toDto(any());
    }


    // MÉTODO AUXILIAR

    private Usuario crearUsuario(Long id) {

        Usuario user = new Usuario();

        user.setUsuarioID(id);
        user.setEmail("test@gmail.com");
        user.setTarjetas(new ArrayList<>());

        return user;
    }
}
