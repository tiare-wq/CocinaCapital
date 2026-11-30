package com.cocinacapital.usuarios.service;
import com.cocinacapital.usuarios.entity.Usuario;
import com.cocinacapital.usuarios.exception.ResourceNotFoundException;
import com.cocinacapital.usuarios.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class MyUserDetailsServiceTest {
 @Test void loadUserByUsername_usuarioEncontrado(){ UsuarioRepository r=mock(UsuarioRepository.class); MyUserDetailsService s=new MyUserDetailsService(r); Usuario u=new Usuario(); u.setEmail("ana@outlook.com"); u.setHashPassword("hash"); when(r.findByEmail("ana@outlook.com")).thenReturn(Optional.of(u)); assertSame(u,s.loadUserByUsername("ana@outlook.com")); verify(r).findByEmail("ana@outlook.com"); }
 @Test void loadUserByUsername_usuarioNoExiste(){ UsuarioRepository r=mock(UsuarioRepository.class); MyUserDetailsService s=new MyUserDetailsService(r); when(r.findByEmail("no@outlook.com")).thenReturn(Optional.empty()); ResourceNotFoundException e=assertThrows(ResourceNotFoundException.class,()->s.loadUserByUsername("no@outlook.com")); assertEquals("No se encuentra el usuario con el correo ingresado",e.getMessage()); }
}
