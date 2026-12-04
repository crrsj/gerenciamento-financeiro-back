package br.com.despesas.controle;

import br.com.despesas.dto.LoginRequest;
import br.com.despesas.dto.RedefinirSenhaRequest;
import br.com.despesas.dto.RegistroRequest;
import br.com.despesas.dto.UsuarioResponse;
import br.com.despesas.entidade.Usuario;
import br.com.despesas.servico.UsuarioServico;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;

import java.util.Map;


@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final UsuarioServico usuarioService;

    public AuthController(AuthenticationManager authenticationManager,
                          SecurityContextRepository securityContextRepository,
                          UsuarioServico usuarioService) {
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
        this.usuarioService = usuarioService;
    }

    @PostMapping("/login")
    @Operation(summary = "Endpoint responsável pelo login do usuario.")
    @ApiResponse(responseCode = "200", description = " sucesso", content = {
            @Content(mediaType = "application.json", schema = @Schema(implementation = ResponseEntity.class))
    })
    public ResponseEntity<?> login(@RequestBody @Valid LoginRequest request,
                                   HttpServletRequest httpRequest,
                                   HttpServletResponse httpResponse) {
        try {
            UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(request.email(), request.senha());

            Authentication authentication = authenticationManager.authenticate(authToken);

            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);
            securityContextRepository.saveContext(context, httpRequest, httpResponse);

            Usuario usuario = (Usuario) authentication.getPrincipal();
            return ResponseEntity.ok(
                    new UsuarioResponse(usuario.getId(), usuario.getNome(), usuario.getEmail())
            );
        } catch (AuthenticationException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("erro", "E-mail ou senha inválidos."));
        }
    }

    @PostMapping("/registrar")
    @Operation(summary = "Endpoint responsável pelo cadastro de login e senha do usuário.")
    @ApiResponse(responseCode = "201", description = " sucesso", content = {
            @Content(mediaType = "application.json", schema = @Schema(implementation = ResponseEntity.class))
    })
    public ResponseEntity<?> registrar(@RequestBody @Valid RegistroRequest request) {
        try {
            Usuario salvo = usuarioService.registrar(request);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new UsuarioResponse(salvo.getId(), salvo.getNome(), salvo.getEmail()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @PostMapping("/redefinir-senha")
    @Operation(summary = "Endpoint responsável por redefinir senha do usuário.")
    @ApiResponse(responseCode = "200", description = " sucesso", content = {
            @Content(mediaType = "application.json", schema = @Schema(implementation = ResponseEntity.class))
    })
    public ResponseEntity<?> redefinirSenha(@RequestBody @Valid RedefinirSenhaRequest request) {
        try {
            usuarioService.redefinirSenha(request);
            return ResponseEntity.ok(Map.of("mensagem", "Senha redefinida com sucesso!"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @GetMapping("/me")
    @Operation(summary = "Endpoint responsável por buscar usuarios autenticados.")
    @ApiResponse(responseCode = "200", description = " sucesso", content = {
            @Content(mediaType = "application.json", schema = @Schema(implementation = ResponseEntity.class))
    })
    public ResponseEntity<?> usuarioAtual(@AuthenticationPrincipal Usuario usuario) {
        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("erro", "Usuário não autenticado."));
        }
        return ResponseEntity.ok(
                new UsuarioResponse(usuario.getId(), usuario.getNome(), usuario.getEmail())
        );
    }
}
