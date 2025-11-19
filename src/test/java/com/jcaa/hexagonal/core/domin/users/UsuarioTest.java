package com.jcaa.hexagonal.core.domin.users;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UsuarioTest {

    private Usuario createDefaultUsuario() {
        return Usuario.create(
                new UserName("john.doe"),
                new Email("john.doe@example.com"),
                new PasswordHash("hashed-password"),
                Role.USER
        );
    }

    @Test
    void shouldCreateActiveUserWithNonNullIdAndTimestamps() {
        Usuario usuario = createDefaultUsuario();

        assertNotNull(usuario.getId());
        assertTrue(usuario.isActive());
        assertNotNull(usuario.getCreatedAt());
        assertNull(usuario.getUpdatedAt());
    }

    @Test
    void shouldChangePasswordAndUpdateTimestamp() {
        Usuario usuario = createDefaultUsuario();

        usuario.changePassword(new PasswordHash("new-hash"));

        assertEquals("new-hash", usuario.getPasswordHash().getValue());
        assertNotNull(usuario.getUpdatedAt());
    }

    @Test
    void shouldRenameUserAndUpdateTimestampWhenDifferent() {
        Usuario usuario = createDefaultUsuario();

        usuario.rename(new UserName("jane.doe"));

        assertEquals("jane.doe", usuario.getUserName().getValue());
        assertNotNull(usuario.getUpdatedAt());
    }

    @Test
    void shouldNotUpdateTimestampWhenRenamingToSameName() {
        Usuario usuario = createDefaultUsuario();
        UserName sameName = new UserName(usuario.getUserName().getValue());

        usuario.rename(sameName);

        assertNull(usuario.getUpdatedAt());
    }

    @Test
    void shouldAssignNewRoleAndUpdateTimestamp() {
        Usuario usuario = createDefaultUsuario();

        usuario.assignRole(Role.ADMIN);

        assertTrue(usuario.getRole().isAdmin());
        assertNotNull(usuario.getUpdatedAt());
    }

    @Test
    void shouldNotUpdateTimestampWhenAssigningSameRole() {
        Usuario usuario = createDefaultUsuario();
        Role currentRole = usuario.getRole();

        usuario.assignRole(currentRole);

        assertNull(usuario.getUpdatedAt());
    }

    @Test
    void shouldDeactivateActiveUserAndUpdateTimestamp() {
        Usuario usuario = createDefaultUsuario();

        usuario.deactivate();

        assertFalse(usuario.isActive());
        assertTrue(usuario.isInactive());
        assertNotNull(usuario.getUpdatedAt());
    }

    @Test
    void shouldThrowWhenDeactivatingAlreadyInactiveUser() {
        Usuario usuario = createDefaultUsuario();
        usuario.deactivate();

        assertThrows(IllegalStateException.class, usuario::deactivate);
    }

    @Test
    void shouldReactivateInactiveUserAndUpdateTimestamp() {
        Usuario usuario = createDefaultUsuario();
        usuario.deactivate();
        usuario.reactivate();

        assertTrue(usuario.isActive());
        assertFalse(usuario.isInactive());
        assertNotNull(usuario.getUpdatedAt());
    }

    @Test
    void shouldThrowWhenReactivatingAlreadyActiveUser() {
        Usuario usuario = createDefaultUsuario();

        assertThrows(IllegalStateException.class, usuario::reactivate);
    }

    @Test
    void shouldUpdateEmailAndTimestamp() {
        Usuario usuario = createDefaultUsuario();

        usuario.updateEmail(new Email("new.email@example.com"));

        assertEquals("new.email@example.com", usuario.getEmail().getValue());
        assertNotNull(usuario.getUpdatedAt());
    }
}

