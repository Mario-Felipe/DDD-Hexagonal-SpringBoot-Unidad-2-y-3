package com.jcaa.hexagonal.core.service;

import com.jcaa.hexagonal.core.domin.exception.NotFoundException;
import com.jcaa.hexagonal.core.domin.exception.ValidationException;
import com.jcaa.hexagonal.core.domin.users.Email;
import com.jcaa.hexagonal.core.domin.users.PasswordHash;
import com.jcaa.hexagonal.core.domin.users.Role;
import com.jcaa.hexagonal.core.domin.users.UserId;
import com.jcaa.hexagonal.core.domin.users.UserName;
import com.jcaa.hexagonal.core.domin.users.Usuario;
import com.jcaa.hexagonal.core.port.PasswordHasherPort;
import com.jcaa.hexagonal.core.port.UsuarioRepository;
import com.jcaa.hexagonal.core.service.dto.UsuarioDto;
import com.jcaa.hexagonal.core.service.mappers.UsuarioServiceMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class UsuarioService {
    
    private final UsuarioRepository usuarioRepository;
    private final PasswordHasherPort passwordHasher;
    
    public UsuarioService(UsuarioRepository usuarioRepository, PasswordHasherPort passwordHasher) {
        this.usuarioRepository = usuarioRepository;
        this.passwordHasher = passwordHasher;
    }
    
    public UsuarioDto createUsuario(String userName, String email, String password, String role) {
        Email emailVo = new Email(email);
        UserName userNameVo = new UserName(userName);
        Role roleVo = Role.fromNullable(role);
        
        if (usuarioRepository.existsByEmail(emailVo)) {
            throw new ValidationException("El email ya est\u00e1 registrado");
        }
        
        if (usuarioRepository.existsByUserName(userNameVo)) {
            throw new ValidationException("El nombre de usuario ya est\u00e1 en uso");
        }
        
        String passwordHash = passwordHasher.hash(password);
        Usuario usuario = Usuario.create(userNameVo, emailVo, new PasswordHash(passwordHash), roleVo);
        usuario = usuarioRepository.save(usuario);
        
        return UsuarioServiceMapper.INSTANCE.toDto(usuario);
    }
    
    @Transactional(readOnly = true)
    public UsuarioDto getUsuarioById(UUID id) {
        Usuario usuario = findUsuarioOrThrow(id);
        return UsuarioServiceMapper.INSTANCE.toDto(usuario);
    }
    
    @Transactional(readOnly = true)
    public Page<UsuarioDto> getAllUsuarios(Pageable pageable) {
        Page<Usuario> usuarios = usuarioRepository.findAll(pageable);
        return usuarios.map(UsuarioServiceMapper.INSTANCE::toDto);
    }
    
    public UsuarioDto updateUsuario(UUID id, String userName, String email, String role, Boolean isActive) {
        Usuario usuario = findUsuarioOrThrow(id);
        
        if (userName != null) {
            UserName newUserName = new UserName(userName);
            if (usuarioRepository.existsByUserName(newUserName) &&
                    !usuario.getUserName().equals(newUserName)) {
                throw new ValidationException("El nombre de usuario ya est\u00e1 en uso");
            }
            usuario.rename(newUserName);
        }
        
        if (email != null) {
            Email newEmail = new Email(email);
            if (usuarioRepository.existsByEmail(newEmail) &&
                    !usuario.getEmail().equals(newEmail)) {
                throw new ValidationException("El email ya est\u00e1 registrado");
            }
            usuario.updateEmail(newEmail);
        }
        
        if (role != null) {
            usuario.assignRole(Role.fromNullable(role));
        }
        
        if (isActive != null) {
            if (isActive && !usuario.isActive()) {
                usuario.reactivate();
            } else if (!isActive && usuario.isActive()) {
                usuario.deactivate();
            }
        }
        
        usuario = usuarioRepository.save(usuario);
        return UsuarioServiceMapper.INSTANCE.toDto(usuario);
    }
    
    public void deleteUsuario(UUID id) {
        Usuario usuario = findUsuarioOrThrow(id);
        usuarioRepository.delete(usuario.getId());
    }
    
    @Transactional(readOnly = true)
    public UsuarioDto getCurrentUsuario(UUID userId) {
        return getUsuarioById(userId);
    }
    
    private Usuario findUsuarioOrThrow(UUID id) {
        return usuarioRepository.findById(new UserId(id))
                .orElseThrow(() -> new NotFoundException("Usuario", id));
    }
}
