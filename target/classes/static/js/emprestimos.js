// Gerenciador de Empréstimos

class EmprestimoManager {
    constructor() {
        this.emprestimos = [];
        this.livrosDisponiveis = [];
        this.usuariosAtivos = [];
        this.filtroStatus = '';
    }

    async carregarEmprestimos() {
        try {
            this.emprestimos = await BibliotecaUtils.fetchAPI('/emprestimos');
            this.exibirEmprestimos(this.emprestimos);
        } catch (error) {
            console.error('Erro ao carregar empréstimos:', error);
            BibliotecaUtils.mostrarErro('Erro ao carregar lista de empréstimos');
        }
    }

    exibirEmprestimos(emprestimos) {
        const tbody = document.getElementById('emprestimosTableBody');
        
        if (!emprestimos || emprestimos.length === 0) {
            tbody.innerHTML = '<tr><td colspan="6" class="text-center">Nenhum empréstimo encontrado</td></tr>';
            return;
        }

        const emprestimosHtml = emprestimos.map(emp => {
            const statusClass = BibliotecaUtils.getClasseStatus(emp.status);
            const statusText = BibliotecaUtils.formatarStatus(emp.status);
            const multaText = emp.multa > 0 ? `<br><small>Multa: ${BibliotecaUtils.formatarMoeda(emp.multa)}</small>` : '';

            return `
                <tr>
                    <td>${emp.livroTitulo}</td>
                    <td>${emp.usuarioNome}</td>
                    <td>${BibliotecaUtils.formatarData(emp.dataEmprestimo)}</td>
                    <td>${BibliotecaUtils.formatarData(emp.dataDevolucaoPrevista)}${multaText}</td>
                    <td>
                        <span class="status-badge ${statusClass}">
                            ${statusText}
                        </span>
                    </td>
                    <td>
                        ${emp.status === 'ATIVO' ? `
                            <button class="btn btn-sm btn-success" onclick="emprestimoManager.registrarDevolucaoModal(${emp.id})">
                                Devolver
                            </button>
                            <button class="btn btn-sm btn-primary" onclick="emprestimoManager.renovarEmprestimo(${emp.id})">
                                Renovar
                            </button>
                        ` : ''}
                        ${emp.status === 'ATRASADO' ? `
                            <button class="btn btn-sm btn-danger" onclick="emprestimoManager.registrarDevolucaoModal(${emp.id})">
                                Devolver com Multa
                            </button>
                        ` : ''}
                    </td>
                </tr>
            `;
        }).join('');

        tbody.innerHTML = emprestimosHtml;
    }

    filtrarEmprestimos() {
        const status = document.getElementById('filtroStatusEmprestimo').value;
        this.filtroStatus = status;

        let emprestimosFiltrados = this.emprestimos;

        if (status) {
            emprestimosFiltrados = this.emprestimos.filter(emp => emp.status === status);
        }

        this.exibirEmprestimos(emprestimosFiltrados);
    }

    async abrirModal() {
        await this.carregarLivrosDisponiveis();
        await this.carregarUsuariosParaSelecao();
        
        const modal = document.getElementById('modalEmprestimo');
        modal.style.display = 'block';
    }

    async carregarLivrosDisponiveis() {
        try {
            this.livrosDisponiveis = await BibliotecaUtils.fetchAPI('/livros/disponiveis');
            this.preencherSelectLivros();
        } catch (error) {
            console.error('Erro ao carregar livros disponíveis:', error);
        }
    }

    async carregarUsuariosParaSelecao() {
        try {
            this.usuariosAtivos = await BibliotecaUtils.fetchAPI('/usuarios/ativos');
            this.preencherSelectUsuarios();
        } catch (error) {
            console.error('Erro ao carregar usuários ativos:', error);
        }
    }

    preencherSelectLivros() {
        const select = document.getElementById('emprestimoLivro');
        select.innerHTML = '<option value="">Selecione um livro</option>';
        
        this.livrosDisponiveis.forEach(livro => {
            const option = document.createElement('option');
            option.value = livro.id;
            option.textContent = `${livro.titulo} - ${livro.autor}`;
            select.appendChild(option);
        });
    }

    preencherSelectUsuarios() {
        const select = document.getElementById('emprestimoUsuario');
        select.innerHTML = '<option value="">Selecione um usuário</option>';
        
        this.usuariosAtivos.forEach(usuario => {
            const option = document.createElement('option');
            option.value = usuario.id;
            option.textContent = `${usuario.nome} (${usuario.email})`;
            select.appendChild(option);
        });
    }

    async realizarEmprestimo() {
        const formData = this.obterDadosFormularioEmprestimo();
        
        if (!this.validarEmprestimo(formData)) {
            return;
        }

        try {
            await BibliotecaUtils.fetchAPI('/emprestimos/emprestar', {
                method: 'POST',
                body: {
                    livroId: formData.livroId,
                    usuarioId: formData.usuarioId,
                    diasEmprestimo: formData.diasEmprestimo
                }
            });

            BibliotecaUtils.mostrarSucesso('Empréstimo realizado com sucesso!');
            this.fecharModalEmprestimo();
            this.carregarEmprestimos();
            
            // Atualiza dashboard e outras seções
            if (dashboardManager) {
                dashboardManager.atualizarDashboard();
            }
            if (livroManager) {
                livroManager.carregarLivros();
            }
        } catch (error) {
            console.error('Erro ao realizar empréstimo:', error);
            BibliotecaUtils.mostrarErro(error.message || 'Erro ao realizar empréstimo');
        }
    }

    obterDadosFormularioEmprestimo() {
        return {
            livroId: document.getElementById('emprestimoLivro').value,
            usuarioId: document.getElementById('emprestimoUsuario').value,
            diasEmprestimo: parseInt(document.getElementById('emprestimoDias').value) || 15
        };
    }

    validarEmprestimo(dados) {
        if (!dados.livroId) {
            BibliotecaUtils.mostrarErro('Selecione um livro');
            return false;
        }
        if (!dados.usuarioId) {
            BibliotecaUtils.mostrarErro('Selecione um usuário');
            return false;
        }
        return true;
    }

    async registrarDevolucaoModal(emprestimoId) {
        document.getElementById('devolucaoEmprestimoId').value = emprestimoId;
        document.getElementById('modalDevolucao').style.display = 'block';
    }

    async registrarDevolucao() {
        const emprestimoId = document.getElementById('devolucaoEmprestimoId').value;
        const observacoes = document.getElementById('devolucaoObservacoes').value;

        if (!emprestimoId) {
            BibliotecaUtils.mostrarErro('ID do empréstimo não encontrado');
            return;
        }

        try {
            await BibliotecaUtils.fetchAPI('/emprestimos/devolver', {
                method: 'POST',
                body: {
                    emprestimoId: parseInt(emprestimoId),
                    observacoes: observacoes
                }
            });

            BibliotecaUtils.mostrarSucesso('Devolução registrada com sucesso!');
            this.fecharModalDevolucao();
            this.carregarEmprestimos();
            
            // Atualiza dashboard e outras seções
            if (dashboardManager) {
                dashboardManager.atualizarDashboard();
            }
            if (livroManager) {
                livroManager.carregarLivros();
            }
        } catch (error) {
            console.error('Erro ao registrar devolução:', error);
            BibliotecaUtils.mostrarErro(error.message || 'Erro ao registrar devolução');
        }
    }

    async renovarEmprestimo(emprestimoId) {
        if (!confirm('Deseja renovar este empréstimo por mais 15 dias?')) {
            return;
        }

        try {
            await BibliotecaUtils.fetchAPI(`/emprestimos/${emprestimoId}/renovar`, {
                method: 'PATCH'
            });

            BibliotecaUtils.mostrarSucesso('Empréstimo renovado com sucesso!');
            this.carregarEmprestimos();
        } catch (error) {
            console.error('Erro ao renovar empréstimo:', error);
            BibliotecaUtils.mostrarErro(error.message || 'Erro ao renovar empréstimo');
        }
    }

    fecharModalEmprestimo() {
        document.getElementById('modalEmprestimo').style.display = 'none';
        BibliotecaUtils.limparFormulario('formEmprestimo');
    }

    fecharModalDevolucao() {
        document.getElementById('modalDevolucao').style.display = 'none';
        BibliotecaUtils.limparFormulario('formDevolucao');
    }
}

// Inicializa o gerenciador de empréstimos
const emprestimoManager = new EmprestimoManager();