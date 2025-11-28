package com.biblioteca.controller;

import com.biblioteca.dto.UsuarioDTO;
import com.biblioteca.model.Usuario;
import com.biblioteca.model.TipoUsuario;
import com.biblioteca.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "http://localhost:8080")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping
    public ResponseEntity<List<UsuarioDTO>> listarTodos() {
        List<UsuarioDTO> usuarios = usuarioService.listarTodos();
        return ResponseEntity.ok(usuarios);
    }

    @GetMapping("/ativos")
    public ResponseEntity<List<UsuarioDTO>> listarAtivos() {
        List<UsuarioDTO> usuarios = usuarioService.listarAtivos();
        return ResponseEntity.ok(usuarios);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioDTO> buscarPorId(@PathVariable Long id) {
        UsuarioDTO usuario = usuarioService.buscarPorId(id);
        return ResponseEntity.ok(usuario);
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<UsuarioDTO> buscarPorEmail(@PathVariable String email) {
        UsuarioDTO usuario = usuarioService.buscarPorEmail(email);
        return ResponseEntity.ok(usuario);
    }

    @PostMapping
    public ResponseEntity<UsuarioDTO> criarUsuario(@Valid @RequestBody Usuario usuario) {
        UsuarioDTO novoUsuario = usuarioService.criarUsuario(usuario);
        return ResponseEntity.ok(novoUsuario);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UsuarioDTO> atualizarUsuario(@PathVariable Long id, @Valid @RequestBody Usuario usuario) {
        UsuarioDTO usuarioAtualizado = usuarioService.atualizarUsuario(id, usuario);
        return ResponseEntity.ok(usuarioAtualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarUsuario(@PathVariable Long id) {
        usuarioService.deletarUsuario(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/ativar")
    public ResponseEntity<UsuarioDTO> ativarUsuario(@PathVariable Long id) {
        UsuarioDTO usuario = usuarioService.ativarUsuario(id);
        return ResponseEntity.ok(usuario);
    }

    @PatchMapping("/{id}/desativar")
    public ResponseEntity<UsuarioDTO> desativarUsuario(@PathVariable Long id) {
        UsuarioDTO usuario = usuarioService.desativarUsuario(id);
        return ResponseEntity.ok(usuario);
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<UsuarioDTO>> buscarUsuarios(@RequestParam String termo) {
        List<UsuarioDTO> usuarios = usuarioService.buscarPorTermo(termo);
        return ResponseEntity.ok(usuarios);
    }

    @GetMapping("/tipo/{tipo}")
    public ResponseEntity<List<UsuarioDTO>> buscarPorTipo(@PathVariable TipoUsuario tipo) {
        List<UsuarioDTO> usuarios = usuarioService.buscarPorTipo(tipo);
        return ResponseEntity.ok(usuarios);
    }

    @GetMapping("/{id}/emprestimos")
    public ResponseEntity<?> listarEmprestimosUsuario(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.listarEmprestimosUsuario(id));
    }

    @GetMapping("/estatisticas/total")
    public ResponseEntity<Long> contarTotalUsuarios() {
        Long total = usuarioService.contarTotalUsuarios();
        return ResponseEntity.ok(total);
    }

    @GetMapping("/estatisticas/ativos")
    public ResponseEntity<Long> contarUsuariosAtivos() {
        Long total = usuarioService.contarUsuariosAtivos();
        return ResponseEntity.ok(total);
    }
}