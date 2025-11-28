// Gerenciador de Livros

class LivroManager {
    constructor() {
        this.livros = [];
        this.filtroAtual = '';
    }

    async carregarLivros() {
        try {
            this.livros = await BibliotecaUtils.fetchAPI('/livros');
            this.exibirLivros(this.livros);
        } catch (error) {
            console.error('Erro ao carregar livros:', error);
            BibliotecaUtils.mostrarErro('Erro ao carregar lista de livros');
        }
    }

    exibirLivros(livros) {
        const tbody = document.getElementById('livrosTableBody');
        
        if (!livros || livros.length === 0) {
            tbody.innerHTML = '<tr><td colspan="5" class="text-center">Nenhum livro cadastrado</td></tr>';
            return;
        }

        const livrosHtml = livros.map(livro => `
            <tr>
                <td>${livro.titulo}</td>
                <td>${livro.autor}</td>
                <td>${livro.categoria || '-'}</td>
                <td>
                    <span class="status-badge ${BibliotecaUtils.getClasseStatus(livro.status)}">
                        ${BibliotecaUtils.formatarStatus(livro.status)}
                    </span>
                </td>
                <td>
                    <button class="btn btn-sm btn-primary" onclick="livroManager.editarLivro(${livro.id})">
                        Editar
                    </button>
                    <button class="btn btn-sm btn-danger" onclick="livroManager.excluirLivro(${livro.id})">
                        Excluir
                    </button>
                </td>
            </tr>
        `).join('');

        tbody.innerHTML = livrosHtml;
    }

    async buscarLivros() {
        const termo = document.getElementById('searchLivros').value.trim();
        this.filtroAtual = termo;

        try {
            let livrosFiltrados;
            if (termo) {
                livrosFiltrados = await BibliotecaUtils.fetchAPI(`/livros/buscar?termo=${encodeURIComponent(termo)}`);
            } else {
                livrosFiltrados = await BibliotecaUtils.fetchAPI('/livros');
            }
            this.exibirLivros(livrosFiltrados);
        } catch (error) {
            console.error('Erro ao buscar livros:', error);
        }
    }

    abrirModal(livroId = null) {
        const modal = document.getElementById('modalLivro');
        const tituloModal = document.getElementById('modalLivroTitulo');
        
        if (livroId) {
            tituloModal.textContent = 'Editar Livro';
            this.carregarLivroParaEdicao(livroId);
        } else {
            tituloModal.textContent = 'Novo Livro';
            BibliotecaUtils.limparFormulario('formLivro');
        }
        
        modal.style.display = 'block';
    }

    async carregarLivroParaEdicao(livroId) {
        try {
            const livro = await BibliotecaUtils.fetchAPI(`/livros/${livroId}`);
            this.preencherFormularioLivro(livro);
        } catch (error) {
            console.error('Erro ao carregar livro:', error);
            BibliotecaUtils.mostrarErro('Erro ao carregar dados do livro');
        }
    }

    preencherFormularioLivro(livro) {
        document.getElementById('livroId').value = livro.id;
        document.getElementById('livroTitulo').value = livro.titulo;
        document.getElementById('livroAutor').value = livro.autor;
        document.getElementById('livroIsbn').value = livro.isbn || '';
        document.getElementById('livroEditora').value = livro.editora || '';
        document.getElementById('livroAno').value = livro.anoPublicacao || '';
        document.getElementById('livroCategoria').value = livro.categoria || '';
    }

    async salvarLivro() {
        const formData = this.obterDadosFormulario();
        
        if (!this.validarLivro(formData)) {
            return;
        }

        try {
            if (formData.id) {
                // Editar livro existente
                await BibliotecaUtils.fetchAPI(`/livros/${formData.id}`, {
                    method: 'PUT',
                    body: formData
                });
                BibliotecaUtils.mostrarSucesso('Livro atualizado com sucesso!');
            } else {
                // Criar novo livro
                await BibliotecaUtils.fetchAPI('/livros', {
                    method: 'POST',
                    body: formData
                });
                BibliotecaUtils.mostrarSucesso('Livro cadastrado com sucesso!');
            }

            this.fecharModal();
            this.carregarLivros();
            // Atualiza dashboard se estiver visível
            if (dashboardManager) {
                dashboardManager.atualizarDashboard();
            }
        } catch (error) {
            console.error('Erro ao salvar livro:', error);
            BibliotecaUtils.mostrarErro(error.message || 'Erro ao salvar livro');
        }
    }

    obterDadosFormulario() {
        return {
            id: document.getElementById('livroId').value || null,
            titulo: document.getElementById('livroTitulo').value,
            autor: document.getElementById('livroAutor').value,
            isbn: document.getElementById('livroIsbn').value,
            editora: document.getElementById('livroEditora').value,
            anoPublicacao: document.getElementById('livroAno').value ? parseInt(document.getElementById('livroAno').value) : null,
            categoria: document.getElementById('livroCategoria').value
        };
    }

    validarLivro(livro) {
        if (!livro.titulo || livro.titulo.trim() === '') {
            BibliotecaUtils.mostrarErro('Título do livro é obrigatório');
            return false;
        }
        if (!livro.autor || livro.autor.trim() === '') {
            BibliotecaUtils.mostrarErro('Autor do livro é obrigatório');
            return false;
        }
        return true;
    }

    async excluirLivro(livroId) {
        if (!confirm('Tem certeza que deseja excluir este livro?')) {
            return;
        }

        try {
            await BibliotecaUtils.fetchAPI(`/livros/${livroId}`, {
                method: 'DELETE'
            });
            BibliotecaUtils.mostrarSucesso('Livro excluído com sucesso!');
            this.carregarLivros();
            // Atualiza dashboard se estiver visível
            if (dashboardManager) {
                dashboardManager.atualizarDashboard();
            }
        } catch (error) {
            console.error('Erro ao excluir livro:', error);
            BibliotecaUtils.mostrarErro(error.message || 'Erro ao excluir livro');
        }
    }

    editarLivro(livroId) {
        this.abrirModal(livroId);
    }

    fecharModal() {
        document.getElementById('modalLivro').style.display = 'none';
        BibliotecaUtils.limparFormulario('formLivro');
    }
}

// Inicializa o gerenciador de livros
const livroManager = new LivroManager();

// Debounce para busca
const buscarLivrosDebounced = BibliotecaUtils.debounce(() => {
    livroManager.buscarLivros();
}, 300);

// Atualiza o evento de busca
document.getElementById('searchLivros').addEventListener('input', buscarLivrosDebounced);