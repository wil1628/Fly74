package com.aerolinea.fly74.service;

import com.aerolinea.fly74.model.Usuario;
import com.aerolinea.fly74.repository.TokenRestablecerContrasenaRepository;
import com.aerolinea.fly74.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private TokenRestablecerContrasenaRepository tokenRestablecerContrasenaRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private FileStorageService fileStorageService;

    @InjectMocks
    private UsuarioService usuarioService;

    // Regresión: un "id", "rol" o "estado" forjados en el formulario de registro
    // nunca deben propagarse a la entidad que se persiste, porque JPA haría un
    // merge sobre una fila existente en vez de crear un usuario nuevo (toma de cuenta).
    @Test
    void registrarIgnoraIdYRolForjadosEnElFormulario() {
        when(usuarioRepository.existsByEmail("nuevo@test.com")).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("HASH_SEGURO");

        Usuario usuarioForjado = Usuario.builder()
                .id(999L) // simula el id de una cuenta existente (ej. el admin)
                .nombre("Atacante")
                .apellidos("Prueba")
                .email("nuevo@test.com")
                .telefono("8888-1234")
                .password("Passw0rd!123")
                .rol(Usuario.Rol.ADMIN) // intenta autoasignarse el rol admin
                .estado(Usuario.EstadoCuenta.ACTIVA)
                .build();

        usuarioService.registrar(usuarioForjado);

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(captor.capture());
        Usuario persistido = captor.getValue();

        assertNull(persistido.getId(), "El id forjado no debe propagarse: debe crearse un usuario nuevo");
        assertEquals(Usuario.Rol.CLIENTE, persistido.getRol(), "El rol siempre debe forzarse a CLIENTE en el registro público");
        assertEquals("HASH_SEGURO", persistido.getPassword());
        assertEquals("nuevo@test.com", persistido.getEmail());
    }

    @Test
    void registrarRechazaEmailDuplicado() {
        when(usuarioRepository.existsByEmail("existe@test.com")).thenReturn(true);

        Usuario usuario = Usuario.builder()
                .nombre("Nombre")
                .apellidos("Apellido")
                .email("existe@test.com")
                .password("Passw0rd!123")
                .build();

        assertThrows(IllegalArgumentException.class, () -> usuarioService.registrar(usuario));
        verify(usuarioRepository, never()).save(any());
    }
}
