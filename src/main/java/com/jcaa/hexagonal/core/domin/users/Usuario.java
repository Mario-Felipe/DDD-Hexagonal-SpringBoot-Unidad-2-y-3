package com.jcaa.hexagonal.core.domin.users;

import com.jcaa.hexagonal.core.domin.AggregateRoot;

import java.time.LocalDateTime;
import java.util.Objects;

public class Usuario extends AggregateRoot {
    private UserId id;
    private UserName userName;
    private Email email;
    private PasswordHash passwordHash;
    private Role role;
    private boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Constructor privado para JPA
    private Usuario() {
    }
    
    public Usuario(UserId id, UserName userName, Email email, PasswordHash passwordHash, Role role) {
        this.id = id;
        this.userName = userName;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.isActive = true;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = null;
        
        addDomainEvent(new UserRegisteredEvent(id, userName, email, role));
    }
    
    public static Usuario create(UserName userName, Email email, PasswordHash passwordHash, Role role) {
        return new Usuario(UserId.newId(), userName, email, passwordHash, role);
    }
    
    // Método público para reconstrucción desde BD (sin eventos)
    public static Usuario reconstitute(
            UserId id,
            UserName userName,
            Email email,
            PasswordHash passwordHash,
            Role role,
            boolean isActive,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {
        Usuario usuario = new Usuario();
        usuario.id = id;
        usuario.userName = userName;
        usuario.email = email;
        usuario.passwordHash = passwordHash;
        usuario.role = role;
        usuario.isActive = isActive;
        usuario.createdAt = createdAt;
        usuario.updatedAt = updatedAt;
        return usuario;
    }
    
    private void markUpdated() {
        this.updatedAt = LocalDateTime.now();
    }
    
    public void changePassword(PasswordHash newPasswordHash) {
        this.passwordHash = newPasswordHash;
        markUpdated();
    }
    
    public void rename(UserName newUserName) {
        if (this.userName.equals(newUserName)) {
            return;
        }
        this.userName = newUserName;
        markUpdated();
    }
    
    public void assignRole(Role newRole) {
        if (this.role.equals(newRole)) {
            return;
        }
        this.role = newRole;
        markUpdated();
    }
    
    public void deactivate() {
        if (!isActive) {
            throw new IllegalStateException("El usuario ya está inactivo");
        }
        this.isActive = false;
        markUpdated();
    }
    
    public void reactivate() {
        if (isActive) {
            throw new IllegalStateException("El usuario ya está activo");
        }
        this.isActive = true;
        markUpdated();
    }
    
    public void updateEmail(Email newEmail) {
        this.email = newEmail;
        markUpdated();
    }
    
    public boolean isInactive() {
        return !isActive;
    }
    
    // Getters
    public UserId getId() {
        return id;
    }
    
    public UserName getUserName() {
        return userName;
    }
    
    public Email getEmail() {
        return email;
    }
    
    public PasswordHash getPasswordHash() {
        return passwordHash;
    }
    
    public Role getRole() {
        return role;
    }
    
    public boolean isActive() {
        return isActive;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Usuario usuario = (Usuario) obj;
        return Objects.equals(id, usuario.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
