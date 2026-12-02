
package com.cocinacapital.usuarios.service;

import com.cocinacapital.usuarios.dto.UsuarioDto;
import com.cocinacapital.usuarios.dto.PreferenciaDto;
import com.cocinacapital.usuarios.entity.Preferencia;
import com.cocinacapital.usuarios.entity.TipoPreferencia;
import com.cocinacapital.usuarios.entity.Usuario;
import com.cocinacapital.usuarios.exception.ResourceNotFoundException;
import com.cocinacapital.usuarios.mapper.PreferenciaMapper;
import com.cocinacapital.usuarios.mapper.UsuarioMapper;
import com.cocinacapital.usuarios.repository.PreferenciaRepository;
import com.cocinacapital.usuarios.repository.TarjetaRepository;
import com.cocinacapital.usuarios.repository.UsuarioRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    UsuarioMapper usuarioMapper;

    @Mock
    PreferenciaMapper preferenciaMapper;

    @Mock
    UsuarioRepository usuarioRepository;

    @Mock
    PreferenciaRepository preferenciaRepository;

    @Mock
    TarjetaRepository tarjetaRepository;

    @Mock
    PasswordEncoder passwordEncoder;

    @InjectMocks
    UsuarioService usuarioService;

    // ==================================
    // MÉTODOS AUXILIARES
    // ==================================

    private Usuario usuarioBase() {

        Usuario usuario = new Usuario();

        usuario.setUsuarioID(1L);
        usuario.setEmail("ana@outlook.com");
        usuario.setNombre("Ana");
        usuario.setHashPassword("hash");

        Preferencia preferencia = new Preferencia();

        preferencia.setId(1L);
        preferencia.setTipoPreferencia(TipoPreferencia.CULINARIA);
        preferencia.setSubtipoPreferencias(new ArrayList<>());
        preferencia.setUsuario(usuario);

        usuario.setPreferencias(
                new ArrayList<>(List.of(preferencia))
        );

        return usuario;
    }

    private UsuarioDto dtoBase() {

        UsuarioDto dto = new UsuarioDto();

        dto.setUsuarioID(1L);
        dto.setEmail("ana@outlook.com");
        dto.setNombre("Ana");
        dto.setHashPassword("password123");
        dto.setPreferencias(new ArrayList<>());
        dto.setTarjetas(new ArrayList<>());

        return dto;
    }

    private PreferenciaDto preferenciaDtoBase() {

        PreferenciaDto dto = new PreferenciaDto();

        dto.setTipoPreferencia(TipoPreferencia.CULINARIA);
        dto.setListaPreferencias(new ArrayList<>());

        return dto;
    }

    // ==================================
    // CREATE
    // ==================================

    @Test
    void crearUsuario_debeGuardarUsuarioYDevolverDto() {

        UsuarioDto request = dtoBase();
        Usuario guardado = usuarioBase();
        UsuarioDto esperado = dtoBase();

        when(usuarioRepository.existsByEmail(request.getEmail()))
                .thenReturn(false);

        when(passwordEncoder.encode("password123"))
                .thenReturn("hash");

        when(usuarioRepository.save(any(Usuario.class)))
                .thenReturn(guardado);

        when(usuarioMapper.toDto(guardado))
                .thenReturn(esperado);

        UsuarioDto resultado = usuarioService.crearUsuario(request);

        assertSame(esperado, resultado);

        verify(usuarioRepository).save(any(Usuario.class));
        verify(passwordEncoder).encode("password123");
        verify(preferenciaRepository).saveAll(anyList());
        verify(tarjetaRepository).saveAll(anyList());
    }

    @Test
    void crearUsuario_debeRechazarEmailDuplicado() {

        UsuarioDto request = dtoBase();

        when(usuarioRepository.existsByEmail(request.getEmail()))
                .thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.crearUsuario(request)
        );

        verify(usuarioRepository, never()).save(any());
        verifyNoInteractions(passwordEncoder);
    }

    // ==================================
    // READ
    // ==================================

    @Test
    void obtenerUsuarios_debeConvertirResultadosAPageableDto() {

        Usuario usuario = usuarioBase();
        UsuarioDto esperado = dtoBase();

        var pageable = PageRequest.of(0, 10);

        when(usuarioRepository.findAll(pageable))
                .thenReturn(new PageImpl<>(List.of(usuario)));

        when(usuarioMapper.toDto(usuario))
                .thenReturn(esperado);

        List<UsuarioDto> resultado =
                usuarioService.obtenerUsuarios(pageable);

        assertEquals(1, resultado.size());
        assertSame(esperado, resultado.get(0));

        verify(usuarioRepository).findAll(pageable);
    }

    @Test
    void obtenerUsuarioById_debeDevolverUsuarioExistente() {

        Usuario usuario = usuarioBase();

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        assertSame(usuario, usuarioService.obtenerUsuarioById(1L));
    }

    @Test
    void obtenerUsuarioById_debeLanzarExcepcionSiNoExiste() {

        when(usuarioRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> usuarioService.obtenerUsuarioById(99L)
        );
    }

    @Test
    void obtenerUsuarioByEmail_debeDevolverDto() {

        Usuario usuario = usuarioBase();
        UsuarioDto esperado = dtoBase();

        when(usuarioRepository.findByEmail("ana@outlook.com"))
                .thenReturn(Optional.of(usuario));

        when(usuarioMapper.toDto(usuario))
                .thenReturn(esperado);

        assertSame(
                esperado,
                usuarioService.obtenerUsuarioByEmail("ana@outlook.com")
        );
    }

    @Test
    void obtenerUsuarioByEmail_debeLanzarExcepcionSiNoExiste() {

        when(usuarioRepository.findByEmail("no@outlook.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> usuarioService.obtenerUsuarioByEmail("no@outlook.com")
        );
    }

    // ==================================
    // UPDATE
    // ==================================

    @Test
    void actualizarUsuario_debeActualizarDatosYConservarPasswordSiNoSeEnvia() {

        Usuario existente = usuarioBase();
        UsuarioDto request = dtoBase();

        request.setNombre("Ana María");
        request.setHashPassword(null);

        // Preparar preferencia DTO
        PreferenciaDto preferenciaDto = preferenciaDtoBase();

        request.setPreferencias(
                new ArrayList<>(List.of(preferenciaDto))
        );

        Preferencia preferenciaExistente =
                existente.getPreferencias().get(0);

        Preferencia preferenciaMapeada = new Preferencia();

        preferenciaMapeada.setTipoPreferencia(
                TipoPreferencia.CULINARIA
        );

        preferenciaMapeada.setSubtipoPreferencias(
                preferenciaDto.getListaPreferencias()
        );

        preferenciaMapeada.setUsuario(existente);

        Long idPreferencia = preferenciaExistente.getId();

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(existente));

        when(usuarioRepository.save(existente))
                .thenReturn(existente);

        when(preferenciaMapper.toEntity(preferenciaDto, existente))
                .thenReturn(preferenciaMapeada);

        when(usuarioMapper.toDto(existente))
                .thenReturn(request);

        UsuarioDto resultado =
                usuarioService.actualizarUsuario(1L, request);

        assertSame(request, resultado);

        assertEquals("Ana María", existente.getNombre());
        assertEquals("hash", existente.getHashPassword());

        // Conserva el ID original
        assertEquals(
                idPreferencia,
                existente.getPreferencias().get(0).getId()
        );

        // No inserta preferencias nuevas
        verify(preferenciaRepository, never()).saveAll(anyList());

        // No elimina preferencias existentes
        verify(preferenciaRepository).deleteAll(
                argThat(iterable -> !iterable.iterator().hasNext())
        );

        // No vuelve a codificar la contraseña
        verify(passwordEncoder, never()).encode(anyString());

        // No modifica tarjetas
        verifyNoInteractions(tarjetaRepository);
    }

    @Test
    void actualizarUsuario_debeEliminarPreferenciasQueYaNoExisten() {

        Usuario existente = usuarioBase();
        UsuarioDto request = dtoBase();

        Preferencia preferenciaExistente =
                existente.getPreferencias().get(0);

        request.setPreferencias(new ArrayList<>());

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(existente));

        when(usuarioRepository.save(existente))
                .thenReturn(existente);

        when(usuarioMapper.toDto(existente))
                .thenReturn(request);

        UsuarioDto resultado =
                usuarioService.actualizarUsuario(1L, request);

        assertNotNull(resultado);

        assertTrue(existente.getPreferencias().isEmpty());

        verify(preferenciaRepository).deleteAll(
                argThat(iterable -> {
                    var iterator = iterable.iterator();

                    return iterator.hasNext()
                            && iterator.next().getId()
                            .equals(preferenciaExistente.getId())
                            && !iterator.hasNext();
                })
        );

        verify(preferenciaRepository, never()).saveAll(anyList());
    }

    @Test
    void actualizarUsuario_debeRechazarEmailUsadoPorOtroUsuario() {

        Usuario existente = usuarioBase();
        UsuarioDto request = dtoBase();

        request.setEmail("otro@outlook.com");

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(existente));

        when(usuarioRepository.existsByEmail("otro@outlook.com"))
                .thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.actualizarUsuario(1L, request)
        );

        verify(usuarioRepository, never()).save(any());
        verify(preferenciaRepository, never()).saveAll(anyList());
        verify(preferenciaRepository, never()).deleteAll(anyList());
    }

    @Test
    void actualizarUsuario_debeConservarPreferenciasSiSonNull() {

        Usuario existente = usuarioBase();
        UsuarioDto request = dtoBase();

        request.setPreferencias(null);

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(existente));

        when(usuarioRepository.save(existente))
                .thenReturn(existente);

        when(usuarioMapper.toDto(existente))
                .thenReturn(request);

        UsuarioDto resultado =
                usuarioService.actualizarUsuario(1L, request);

        assertNotNull(resultado);

        assertEquals(1, existente.getPreferencias().size());

        verify(preferenciaRepository, never()).deleteAll(anyList());
        verify(preferenciaRepository, never()).saveAll(anyList());
    }

    @Test
    void actualizarUsuario_debeActualizarPreferenciaExistente() {

        Usuario existente = usuarioBase();
        UsuarioDto request = dtoBase();

        PreferenciaDto dto = preferenciaDtoBase();

        request.setPreferencias(new ArrayList<>(List.of(dto)));

        Preferencia mapeada = new Preferencia();

        mapeada.setTipoPreferencia(TipoPreferencia.CULINARIA);
        mapeada.setSubtipoPreferencias(new ArrayList<>());
        mapeada.setUsuario(existente);

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(existente));

        when(preferenciaMapper.toEntity(dto, existente))
                .thenReturn(mapeada);

        when(usuarioRepository.save(existente))
                .thenReturn(existente);

        when(usuarioMapper.toDto(existente))
                .thenReturn(request);

        usuarioService.actualizarUsuario(1L, request);

        assertEquals(1, existente.getPreferencias().size());

        assertEquals(
                1L,
                existente.getPreferencias().get(0).getId()
        );

        verify(preferenciaRepository, never()).saveAll(anyList());
    }

    @Test
    void actualizarUsuario_debeInsertarPreferenciaNueva() {

        Usuario existente = usuarioBase();
        UsuarioDto request = dtoBase();

        PreferenciaDto dto = preferenciaDtoBase();

        dto.setTipoPreferencia(TipoPreferencia.MONETARIA);

        request.setPreferencias(new ArrayList<>(List.of(
                preferenciaDtoBase(),
                dto
        )));

        Preferencia mapeadaExistente = new Preferencia();
        mapeadaExistente.setTipoPreferencia(TipoPreferencia.CULINARIA);
        mapeadaExistente.setSubtipoPreferencias(new ArrayList<>());
        mapeadaExistente.setUsuario(existente);

        Preferencia nueva = new Preferencia();
        nueva.setTipoPreferencia(TipoPreferencia.MONETARIA);
        nueva.setSubtipoPreferencias(new ArrayList<>());
        nueva.setUsuario(existente);

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(existente));

        when(preferenciaMapper.toEntity(any(), eq(existente)))
                .thenAnswer(invocation -> {
                    PreferenciaDto recibido = invocation.getArgument(0);

                    if (recibido.getTipoPreferencia()
                            == TipoPreferencia.MONETARIA) {
                        return nueva;
                    }

                    return mapeadaExistente;
                });

        when(usuarioRepository.save(existente))
                .thenReturn(existente);

        when(usuarioMapper.toDto(existente))
                .thenReturn(request);

        usuarioService.actualizarUsuario(1L, request);

        assertEquals(2, existente.getPreferencias().size());

        verify(preferenciaRepository).saveAll(
                argThat(iterable ->
                        StreamSupport.stream(iterable.spliterator(), false).count() == 1
                )
        );
    }

    // ==================================
    // DELETE
    // ==================================

    @Test
    void eliminarUsuario_debeEliminarUsuarioExistente() {

        Usuario usuario = usuarioBase();

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        assertDoesNotThrow(
                () -> usuarioService.eliminarUsuario(1L)
        );

        verify(usuarioRepository).delete(usuario);
    }

    // ==================================
    // AUTH
    // ==================================

    @Test
    void login_debeDevolverDtoConCredencialesValidas() {

        Usuario usuario = usuarioBase();
        UsuarioDto esperado = dtoBase();

        when(usuarioRepository.findByEmail("ana@outlook.com"))
                .thenReturn(Optional.of(usuario));

        when(passwordEncoder.matches("password123", "hash"))
                .thenReturn(true);

        when(usuarioMapper.toDto(usuario))
                .thenReturn(esperado);

        assertSame(
                esperado,
                usuarioService.login("ana@outlook.com", "password123")
        );
    }

    @Test
    void login_debeRechazarPasswordIncorrecta() {

        Usuario usuario = usuarioBase();

        when(usuarioRepository.findByEmail("ana@outlook.com"))
                .thenReturn(Optional.of(usuario));

        when(passwordEncoder.matches("incorrecta", "hash"))
                .thenReturn(false);

        assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.login(
                        "ana@outlook.com",
                        "incorrecta"
                )
        );

        verifyNoInteractions(usuarioMapper);
    }

    @Test
    void login_debeRechazarEmailInexistente() {

        when(usuarioRepository.findByEmail("no@outlook.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.login(
                        "no@outlook.com",
                        "password123"
                )
        );
    }
}