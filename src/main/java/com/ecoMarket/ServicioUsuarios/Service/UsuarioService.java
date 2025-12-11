package com.ecoMarket.ServicioUsuarios.Service;
import com.ecoMarket.ServicioUsuarios.DTO.PasswordChangeDTO;
import com.ecoMarket.ServicioUsuarios.DTO.UserProfileDTO;
import com.ecoMarket.ServicioUsuarios.Model.Usuario;
import com.ecoMarket.ServicioUsuarios.Repository.UsuarioRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@Transactional
public class UsuarioService implements UserDetailsService {
    @Autowired
    private UsuarioRepository usuarioRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;


    public List<Usuario> findAll(){ return usuarioRepository.findAll(); }

    public Usuario findByEmail(String email){
        return usuarioRepository.findByEmail(email).
                orElseThrow(() -> new NoSuchElementException("Usuario no encontrado con email: " + email));
    }

    public boolean existsByEmail(String email) {
        return usuarioRepository.existsByEmail(email);
    }

    public void deleteByUsername(String user){usuarioRepository.deleteByEmail(user);}

    public Usuario save(Usuario usuario){
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        return usuarioRepository.save(usuario);
    }

    public boolean existsByUsername(String username){
        return usuarioRepository.findByEmail(username).isPresent();
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Usuario user = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> {
                    return new UsernameNotFoundException("Usuario no encontrado");
                });
        return new User(
                user.getEmail(),
                user.getPassword(),
                List.of(new SimpleGrantedAuthority(user.getRol().name())));
    }

    @Transactional
    public UserProfileDTO updateProfile(String authenticatedEmail, UserProfileDTO updateDto) throws Exception {
        Usuario usuario = findByEmail(authenticatedEmail);

        if (updateDto.getName() != null && !updateDto.getName().trim().isEmpty()){
            usuario.setName(updateDto.getName());
        }

        if (updateDto.getAddress() != null){
            usuario.setAddress(updateDto.getAddress());
        }
        Usuario usuarioActualizado = usuarioRepository.save(usuario);

        return mapToUserProfileDTO(usuarioActualizado);
    }

    public void changeUserPassword(String email, PasswordChangeDTO dto) {
        Usuario usuario = findByEmail(email);

        if (!passwordEncoder.matches(dto.getCurrentPassword(), usuario.getPassword())) {
            throw new IllegalArgumentException("La contraseña actual es incorrecta");
        }

        usuario.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        usuarioRepository.save(usuario);
    }

    public void adminResetPassword(String targetEmail, String newPassword) {
        Usuario usuario = findByEmail(targetEmail);

        usuario.setPassword(passwordEncoder.encode(newPassword));
        usuarioRepository.save(usuario);
    }



    private UserProfileDTO mapToUserProfileDTO(Usuario usuario) {
        UserProfileDTO dto = new UserProfileDTO();
        dto.setName(usuario.getName());
        dto.setEmail(usuario.getEmail());
        dto.setAddress(usuario.getAddress());

        return dto;
    }


}
