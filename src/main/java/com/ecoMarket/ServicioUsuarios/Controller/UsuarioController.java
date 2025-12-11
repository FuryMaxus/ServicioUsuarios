package com.ecoMarket.ServicioUsuarios.Controller;

import com.ecoMarket.ServicioUsuarios.DTO.PasswordChangeDTO;
import com.ecoMarket.ServicioUsuarios.DTO.UserProfileDTO;
import com.ecoMarket.ServicioUsuarios.Model.Usuario;
import com.ecoMarket.ServicioUsuarios.Service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.coyote.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1/usuarios")
@Tag(name = "Usuarios", description = "Operaciones relacionadas con las usuarios")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    @PreAuthorize("hasAnyAuthority('ROL_ADMIN')")
    @GetMapping
    @Operation(summary = "Obtener todos los usuarios", security = @SecurityRequirement(name = "bearer-jwt"))
    public ResponseEntity<List<Usuario>> listar() {
        List<Usuario> usuarios = usuarioService.findAll();
        return ResponseEntity.ok(usuarios);
    }


    @PreAuthorize("hasAnyAuthority('ROL_ADMIN')")
    @GetMapping("/{username}")
    @Operation(summary = "Obtener usuario por username/email", security = @SecurityRequirement(name = "bearer-jwt"))
    public ResponseEntity<Usuario> obtenerPorUsername(@PathVariable String username) {
        try {
            Usuario usuario = usuarioService.findByEmail(username);
            return ResponseEntity.ok(usuario);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Obtener mi propio perfil", security = @SecurityRequirement(name = "bearer-jwt"))
    public ResponseEntity<UserProfileDTO> obtenerMiPerfil() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        try {
            Usuario usuario = usuarioService.findByEmail(email);
            UserProfileDTO dto = new UserProfileDTO();
            dto.setName(usuario.getName());
            dto.setEmail(usuario.getEmail());
            dto.setAddress(usuario.getAddress());
            return ResponseEntity.ok(dto);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{username}")
    @PreAuthorize("#username == authentication.name or hasAuthority('ROL_ADMIN')")
    @Operation(
            summary = "Actualizar perfil (Usuario o Admin)",
            description = "Actualiza nombre y dirección. El usuario puede editarse a sí mismo, o un Admin puede editar a cualquiera.",
            security = @SecurityRequirement(name = "bearer-jwt")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Actualizado correctamente"),
            @ApiResponse(responseCode = "403", description = "No tienes permiso para editar este perfil"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    public ResponseEntity<UserProfileDTO> actualizarPerfil(
            @Parameter(description = "Email/Username del usuario a editar")
            @PathVariable("username") String username,
            @RequestBody UserProfileDTO updateProfileDto) {
        try {

            UserProfileDTO updateDto = usuarioService.updateProfile(username, updateProfileDto);
            return ResponseEntity.ok(updateDto);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/me/password")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Cambiar mi contraseña (Usuario)", description = "Requiere contraseña actual.", security = @SecurityRequirement(name = "bearer-jwt"))
    public ResponseEntity<?> cambiarMiPassword(@RequestBody PasswordChangeDTO passwordDTO) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        try {
            usuarioService.changeUserPassword(email, passwordDTO);
            return ResponseEntity.ok("Contraseña actualizada exitosamente");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{username}/admin-password")
    @PreAuthorize("hasAuthority('ROL_ADMIN')")
    @Operation(summary = "Resetear contraseña (Admin)", description = "Fuerza una nueva contraseña sin saber la anterior.", security = @SecurityRequirement(name = "bearer-jwt"))
    public ResponseEntity<?> resetearPasswordAdmin(
            @PathVariable("username") String username,
            @RequestBody PasswordChangeDTO passwordDTO) {
        try {
            usuarioService.adminResetPassword(username, passwordDTO.getNewPassword());
            return ResponseEntity.ok("Contraseña reseteada por Administración");
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PreAuthorize("hasAuthority('ROL_ADMIN')")
    @DeleteMapping("/admin/{user}")
    @Operation(summary = "Eliminar usuario", security = @SecurityRequirement(name = "bearer-jwt"))
    public ResponseEntity<?> eliminar(@PathVariable("user") String user){
        try{
            usuarioService.deleteByUsername(user);
            return ResponseEntity.noContent().build();
        }catch( Exception e ) {
            return ResponseEntity.notFound().build();
        }
    }
}
