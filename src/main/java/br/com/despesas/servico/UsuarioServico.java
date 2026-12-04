package br.com.despesas.servico;

import br.com.despesas.dto.RedefinirSenhaRequest;
import br.com.despesas.dto.RegistroRequest;
import br.com.despesas.entidade.Usuario;
import br.com.despesas.repositorio.UsuarioRepositorio;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


@Service
public class UsuarioServico implements UserDetailsService {

    private final UsuarioRepositorio usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioServico(UsuarioRepositorio usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return usuarioRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado com o e-mail: " + email));
    }

    public Usuario registrar(RegistroRequest dto) {
        String emailNormalizado = dto.email().trim().toLowerCase();

        if (usuarioRepository.existsByEmail(emailNormalizado)) {
            throw new IllegalArgumentException("Este e-mail já está cadastrado.");
        }

        Usuario novoUsuario = new Usuario();
        novoUsuario.setNome(dto.nome().trim());
        novoUsuario.setEmail(emailNormalizado);
        novoUsuario.setSenha(passwordEncoder.encode(dto.senha()));
        novoUsuario.setChaveRecuperacao(passwordEncoder.encode(dto.chaveRecuperacao().trim().toLowerCase()));

        return usuarioRepository.save(novoUsuario);
    }

    public void redefinirSenha(RedefinirSenhaRequest dto) {
        String emailNormalizado = dto.email().trim().toLowerCase();

        Usuario usuario = usuarioRepository.findByEmail(emailNormalizado)
                .orElseThrow(() -> new IllegalArgumentException("E-mail não encontrado."));

        boolean chaveValida = passwordEncoder.matches(
                dto.chaveRecuperacao().trim().toLowerCase(),
                usuario.getChaveRecuperacao()
        );

        if (!chaveValida) {
            throw new IllegalArgumentException("Chave de recuperação inválida.");
        }

        usuario.setSenha(passwordEncoder.encode(dto.novaSenha()));
        usuarioRepository.save(usuario);
    }
}
