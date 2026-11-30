package com.cocinacapital.usuarios.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.cocinacapital.usuarios.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MyUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    @Override
    public UserDetails loadUserByUsername(String correo) throws UsernameNotFoundException {
        return usuarioRepository.findByEmail(correo)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "No se encuentra el usuario con el correo ingresado"));
    }

    public UserDetails loadUserById(Long id) throws UsernameNotFoundException {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "No se encuentra el usuario con el ID ingresado"));
    }
}