package com.biblioteca.service;

import com.biblioteca.dto.UsuarioDTO;
import com.biblioteca.exeption.ResourceNotFoundException;
import com.biblioteca.model.Usuario;
import com.biblioteca.model.TipoUsuario;
import com.biblioteca.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private EmprestimoService emprestimoService;

    public List<UsuarioDTO> listarTodos() {
        return usuarioRepository.findAll().stream()
                .map(this::converterParaDTO)
                .collect(Collectors.toList());
    }

    public List<UsuarioDTO> listarAtivos() {
        return usuarioRepository.findByAtivoTrue().stream()
                .map(this::converterParaDTO)
                .collect(Collectors.toList());
    }

    public UsuarioDTO buscarPorId(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário", "id", id));
        return converterParaDTO(usuario);
    }

    public UsuarioDTO buscarPorEmail(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário", "email", email));
        return converterParaDTO(usuario);
    }

    public UsuarioDTO criarUsuario(Usuario usuario) {
        validarUsuario(usuario);
        
        // Verificar se email já existe
        if (usuarioRepository.existsByEmail(usuario.getEmail())) {
            throw new IllegalArgumentException("Já existe um usuário com este email");
        }
        
        Usuario usuarioSalvo = usuarioRepository.save(usuario);
        return converterParaDTO(usuarioSalvo);
    }

    public UsuarioDTO atualizarUsuario(Long id, Usuario usuarioAtualizado) {
        Usuario usuarioExistente = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário", "id", id));
        
        // Verificar se o email foi alterado e se já existe
        if (!usuarioExistente.getEmail().equals(usuarioAtualizado.getEmail()) &&
            usuarioRepository.existsByEmail(usuarioAtualizado.getEmail())) {
            throw new IllegalArgumentException("Já existe um usuário com este email");
        }
        
        usuarioExistente.setNome(usuarioAtualizado.getNome());
        usuarioExistente.setEmail(usuarioAtualizado.getEmail());
        usuarioExistente.setTelefone(usuarioAtualizado.getTelefone());
        usuarioExistente.setEndereco(usuarioAtualizado.getEndereco());
        usuarioExistente.setTipo(usuarioAtualizado.getTipo());
        
        Usuario usuarioSalvo = usuarioRepository.save(usuarioExistente);
        return converterParaDTO(usuarioSalvo);
    }

    public void deletarUsuario(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário", "id", id));
        
        // Verificar se o usuário tem empréstimos ativos
        boolean temEmprestimosAtivos = emprestimoService.usuarioTemEmprestimosAtivos(id);
        if (temEmprestimosAtivos) {
            throw new IllegalStateException("Não é possível deletar usuário com empréstimos ativos");
        }
        
        usuarioRepository.delete(usuario);
    }

    public UsuarioDTO ativarUsuario(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário", "id", id));
        usuario.setAtivo(true);
        Usuario usuarioSalvo = usuarioRepository.save(usuario);
        return converterParaDTO(usuarioSalvo);
    }

    public UsuarioDTO desativarUsuario(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário", "id", id));
        
        // Verificar se o usuário tem empréstimos ativos antes de desativar
        boolean temEmprestimosAtivos = emprestimoService.usuarioTemEmprestimosAtivos(id);
        if (temEmprestimosAtivos) {
            throw new IllegalStateException("Não é possível desativar usuário com empréstimos ativos");
        }
        
        usuario.setAtivo(false);
        Usuario usuarioSalvo = usuarioRepository.save(usuario);
        return converterParaDTO(usuarioSalvo);
    }

    public List<UsuarioDTO> buscarPorTermo(String termo) {
        return usuarioRepository.buscarUsuariosAtivosPorTermo(termo).stream()
                .map(this::converterParaDTO)
                .collect(Collectors.toList());
    }

    public List<UsuarioDTO> buscarPorTipo(TipoUsuario tipo) {
        return usuarioRepository.findByTipo(tipo).stream()
                .map(this::converterParaDTO)
                .collect(Collectors.toList());
    }

    public Object listarEmprestimosUsuario(Long usuarioId) {
        // Verificar se usuário existe
        usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário", "id", usuarioId));
        
        return emprestimoService.listarPorUsuario(usuarioId);
    }

    public Long contarTotalUsuarios() {
        return usuarioRepository.count();
    }

    public Long contarUsuariosAtivos() {
        return usuarioRepository.countByAtivoTrue();
    }

    private void validarUsuario(Usuario usuario) {
        if (usuario.getNome() == null || usuario.getNome().trim().isEmpty()) {
            throw new IllegalArgumentException("Nome do usuário é obrigatório");
        }
        if (usuario.getEmail() == null || usuario.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Email do usuário é obrigatório");
        }
    }

    private UsuarioDTO converterParaDTO(Usuario usuario) {
        return new UsuarioDTO(
            usuario.getId(),
            usuario.getNome(),
            usuario.getEmail(),
            usuario.getTelefone(),
            usuario.getEndereco(),
            usuario.getTipo(),
            usuario.isAtivo(),
            usuario.getDataCadastro()
        );
    }
}