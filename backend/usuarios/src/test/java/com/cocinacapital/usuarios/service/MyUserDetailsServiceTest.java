package com.cocinacapital.usuarios.service;

import com.cocinacapital.usuarios.entity.Usuario;
import com.cocinacapital.usuarios.repository.UsuarioRepository;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MyUserDetailsServiceTest {

 @Test
 void loadUserByUsername_usuarioEncontrado() {

  UsuarioRepository repository = mock(UsuarioRepository.class);
  MyUserDetailsService service = new MyUserDetailsService(repository);

  Usuario usuario = new Usuario();
  usuario.setEmail("ana@outlook.com");
  usuario.setHashPassword("hash");

  when(repository.findByEmail("ana@outlook.com"))
          .thenReturn(Optional.of(usuario));

  assertSame(
          usuario,
          service.loadUserByUsername("ana@outlook.com")
  );

  verify(repository).findByEmail("ana@outlook.com");
 }

 @Test
 void loadUserByUsername_usuarioNoExiste() {

  UsuarioRepository repository = mock(UsuarioRepository.class);
  MyUserDetailsService service = new MyUserDetailsService(repository);

  when(repository.findByEmail("no@outlook.com"))
          .thenReturn(Optional.empty());

  UsernameNotFoundException exception = assertThrows(
          UsernameNotFoundException.class,
          () -> service.loadUserByUsername("no@outlook.com")
  );

  assertEquals(
          "No se encuentra el usuario con el correo ingresado",
          exception.getMessage()
  );

  verify(repository).findByEmail("no@outlook.com");
 }

 @Test
 void loadUserById_usuarioEncontrado() {

  UsuarioRepository repository = mock(UsuarioRepository.class);
  MyUserDetailsService service = new MyUserDetailsService(repository);

  Usuario usuario = new Usuario();
  usuario.setUsuarioID(1L);
  usuario.setEmail("ana@outlook.com");

  when(repository.findById(1L))
          .thenReturn(Optional.of(usuario));

  assertSame(usuario, service.loadUserById(1L));

  verify(repository).findById(1L);
 }

 @Test
 void loadUserById_usuarioNoExiste() {

  UsuarioRepository repository = mock(UsuarioRepository.class);
  MyUserDetailsService service = new MyUserDetailsService(repository);

  when(repository.findById(99L))
          .thenReturn(Optional.empty());

  UsernameNotFoundException exception = assertThrows(
          UsernameNotFoundException.class,
          () -> service.loadUserById(99L)
  );

  assertEquals(
          "No se encuentra el usuario con el ID ingresado",
          exception.getMessage()
  );

  verify(repository).findById(99L);
 }
}
