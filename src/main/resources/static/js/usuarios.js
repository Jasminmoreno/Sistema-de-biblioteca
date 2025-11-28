// Gerenciador de Usuários

class UsuarioManager {
    constructor() {
        this.usuarios = [];
        this.filtroAtual = '';
    }

    async carregarUsuarios() {
        try {
            this.usuarios = await BibliotecaUtils.fetchAPI('/usuarios/ativos');
            this.exibirUsuarios(this.usuarios);
        } catch (error) {
            console.error('Erro ao carregar usuários:', error);
            BibliotecaUtils.mostrarErro('Erro ao carregar lista de usuários');
        }
    }

    exibirUsuarios(usuarios) {
        const tbody = document.getElementById('usuariosTableBody');
        
        if (!usuarios || usuarios.length === 0) {
            tbody.innerHTML = '<tr><td colspan="5" class="text-center">Nenhum usuário cadastrado</td></tr>';
            return;
        }

        const usuariosHtml = usuarios.map(usuario => `
            <tr>
                <td>${usuario.nome}</td>
                <td>${usuario.email}</td>
                <td>${BibliotecaUtils.formatarStatus(usuario.tipo)}</td>
                <td>
                    <span class="status-badge ${usuario.ativo ? 'status-disponivel' : 'status-atrasado'}">
                        ${usuario.ativo ? 'Ativo' : 'Inativo'}
                    </span>
                </td>
                <td>
                    <button class="btn btn-sm btn-primary" onclick="usuarioManager.editarUsuario(${usuario.id})">
                        Editar
                    </button>
                    <button class="btn btn-sm btn-warning" onclick="usuarioManager.alterarStatusUsuario(${usuario.id}, ${!usuario.ativo})">
                        ${usuario.ativo ? 'Desativar' : 'Ativar'}
                    </button>
                    <button class="btn btn-sm btn-danger" onclick="usuarioManager.excluirUsuario(${usuario.id})">
                        Excluir
                    </button>
                </td>
            </tr>
        `).join('');

        tbody.innerHTML = usuariosHtml;
    }

    async buscarUsuarios() {
        const termo = document.getElementById('searchUsuarios').value.trim();
        this.filtroAtual = termo;

        try {
            let usuariosFiltrados;
            if (termo) {
                usuariosFiltrados = await BibliotecaUtils.fetchAPI(`/usuarios/buscar?termo=${encodeURIComponent(termo)}`);
            } else {
                usuariosFiltrados = await BibliotecaUtils.fetchAPI('/usuarios/ativos');
            }
            this.exibirUsuarios(usuariosFiltrados);
        } catch (error) {
            console.error('Erro ao buscar usuários:', error);
        }
    }

    abrirModal(usuarioId = null) {
        const modal = document.getElementById('modalUsuario');
        const tituloModal = document.getElementById('modalUsuarioTitulo');
        
        if (usuarioId) {
            tituloModal.textContent = 'Editar Usuário';
            this.carregarUsuarioParaEdicao(usuarioId);
        } else {
            tituloModal.textContent = 'Novo Usuário';
            BibliotecaUtils.limparFormulario('formUsuario');
        }
        
        modal.style.display = 'block';
    }

    async carregarUsuarioParaEdicao(usuarioId) {
        try {
            const usuario = await BibliotecaUtils.fetchAPI(`/usuarios/${usuarioId}`);
            this.preencherFormularioUsuario(usuario);
        } catch (error) {
            console.error('Erro ao carregar usuário:', error);
            BibliotecaUtils.mostrarErro('Erro ao carregar dados do usuário');
        }
    }

    preencherFormularioUsuario(usuario) {
        document.getElementById('usuarioId').value = usuario.id;
        document.getElementById('usuarioNome').value = usuario.nome;
        document.getElementById('usuarioEmail').value = usuario.email;
        document.getElementById('usuarioTelefone').value = usuario.telefone || '';
        document.getElementById('usuarioEndereco').value = usuario.endereco || '';
        document.getElementById('usuarioTipo').value = usuario.tipo;
    }

    async salvarUsuario() {
        const formData = this.obterDadosFormulario();
        
        if (!this.validarUsuario(formData)) {
            return;
        }

        try {
            if (formData.id) {
                // Editar usuário existente
                await BibliotecaUtils.fetchAPI(`/usuarios/${formData.id}`, {
                    method: 'PUT',
                    body: formData
                });
                BibliotecaUtils.mostrarSucesso('Usuário atualizado com sucesso!');
            } else {
                // Criar novo usuário
                await BibliotecaUtils.fetchAPI('/usuarios', {
                    method: 'POST',
                    body: formData
                });
                BibliotecaUtils.mostrarSucesso('Usuário cadastrado com sucesso!');
            }

            this.fecharModal();
            this.carregarUsuarios();
            // Atualiza listas de seleção
            this.atualizarListasSelecao();
        } catch (error) {
            console.error('Erro ao salvar usuário:', error);
            BibliotecaUtils.mostrarErro(error.message || 'Erro ao salvar usuário');
        }
    }

    obterDadosFormulario() {
        return {
            id: document.getElementById('usuarioId').value || null,
            nome: document.getElementById('usuarioNome').value,
            email: document.getElementById('usuarioEmail').value,
            telefone: document.getElementById('usuarioTelefone').value,
            endereco: document.getElementById('usuarioEndereco').value,
            tipo: document.getElementById('usuarioTipo').value
        };
    }

    validarUsuario(usuario) {
        if (!usuario.nome || usuario.nome.trim() === '') {
            BibliotecaUtils.mostrarErro('Nome do usuário é obrigatório');
            return false;
        }
        if (!usuario.email || usuario.email.trim() === '') {
            BibliotecaUtils.mostrarErro('Email do usuário é obrigatório');
            return false;
        }
        if (!BibliotecaUtils.validarEmail(usuario.email)) {
            BibliotecaUtils.mostrarErro('Email do usuário é inválido');
            return false;
        }
        return true;
    }

    async alterarStatusUsuario(usuarioId, ativar) {
        const acao = ativar ? 'ativar' : 'desativar';
        const confirmacao = ativar ? 
            'Tem certeza que deseja ativar este usuário?' : 
            'Tem certeza que deseja desativar este usuário?';

        if (!confirm(confirmacao)) {
            return;
        }

        try {
            const endpoint = ativar ? 
                `/usuarios/${usuarioId}/ativar` : 
                `/usuarios/${usuarioId}/desativar`;

            await BibliotecaUtils.fetchAPI(endpoint, {
                method: 'PATCH'
            });

            BibliotecaUtils.mostrarSucesso(`Usuário ${acao}do com sucesso!`);
            this.carregarUsuarios();
            this.atualizarListasSelecao();
        } catch (error) {
            console.error(`Erro ao ${acao} usuário:`, error);
            BibliotecaUtils.mostrarErro(error.message || `Erro ao ${acao} usuário`);
        }
    }

    async excluirUsuario(usuarioId) {
        if (!confirm('Tem certeza que deseja excluir este usuário?')) {
            return;
        }

        try {
            await BibliotecaUtils.fetchAPI(`/usuarios/${usuarioId}`, {
                method: 'DELETE'
            });
            BibliotecaUtils.mostrarSucesso('Usuário excluído com sucesso!');
            this.carregarUsuarios();
            this.atualizarListasSelecao();
        } catch (error) {
            console.error('Erro ao excluir usuário:', error);
            BibliotecaUtils.mostrarErro(error.message || 'Erro ao excluir usuário');
        }
    }

    async atualizarListasSelecao() {
        // Atualiza lista de usuários para empréstimos e reservas
        await emprestimoManager.carregarUsuariosParaSelecao();
        await reservaManager.carregarUsuariosParaSelecao();
    }

    editarUsuario(usuarioId) {
        this.abrirModal(usuarioId);
    }

    fecharModal() {
        document.getElementById('modalUsuario').style.display = 'none';
        BibliotecaUtils.limparFormulario('formUsuario');
    }
}

// Inicializa o gerenciador de usuários
const usuarioManager = new UsuarioManager();

// Debounce para busca
const buscarUsuariosDebounced = BibliotecaUtils.debounce(() => {
    usuarioManager.buscarUsuarios();
}, 300);

// Atualiza o evento de busca
document.getElementById('searchUsuarios').addEventListener('input', buscarUsuariosDebounced);