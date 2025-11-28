// Aplicação principal da Biblioteca Virtual

class BibliotecaApp {
    constructor() {
        this.currentSection = 'dashboard';
        this.init();
    }

    init() {
        this.setupEventListeners();
        this.carregarSecaoAtiva();
        this.carregarDadosIniciais();
    }

    setupEventListeners() {
        // Navegação entre seções
        document.querySelectorAll('.nav-link').forEach(link => {
            link.addEventListener('click', (e) => {
                e.preventDefault();
                const sectionId = link.getAttribute('href').substring(1);
                this.mostrarSecao(sectionId);
            });
        });

        // Submissão de formulários
        this.setupFormSubmissions();

        // Fechar modais ao clicar fora
        this.setupModalEvents();
    }

    setupFormSubmissions() {
        // Formulário de Livro
        document.getElementById('formLivro').addEventListener('submit', (e) => {
            e.preventDefault();
            this.salvarLivro();
        });

        // Formulário de Usuário
        document.getElementById('formUsuario').addEventListener('submit', (e) => {
            e.preventDefault();
            this.salvarUsuario();
        });

        // Formulário de Empréstimo
        document.getElementById('formEmprestimo').addEventListener('submit', (e) => {
            e.preventDefault();
            this.realizarEmprestimo();
        });

        // Formulário de Devolução
        document.getElementById('formDevolucao').addEventListener('submit', (e) => {
            e.preventDefault();
            this.registrarDevolucao();
        });
    }

    setupModalEvents() {
        // Fechar modais ao clicar fora
        window.addEventListener('click', (e) => {
            if (e.target.classList.contains('modal')) {
                e.target.style.display = 'none';
            }
        });

        // Fechar modais com ESC
        document.addEventListener('keydown', (e) => {
            if (e.key === 'Escape') {
                this.fecharTodosModais();
            }
        });
    }

    mostrarSecao(sectionId) {
        // Atualiza navegação
        document.querySelectorAll('.nav-link').forEach(link => {
            link.classList.remove('active');
        });
        document.querySelector(`[href="#${sectionId}"]`).classList.add('active');

        // Esconde todas as seções
        document.querySelectorAll('.section').forEach(section => {
            section.classList.remove('active');
        });

        // Mostra seção atual
        document.getElementById(sectionId).classList.add('active');
        this.currentSection = sectionId;

        // Carrega dados específicos da seção
        this.carregarDadosSecao(sectionId);
    }

    carregarSecaoAtiva() {
        const hash = window.location.hash.substring(1) || 'dashboard';
        this.mostrarSecao(hash);
    }

    carregarDadosIniciais() {
        // Carrega dados essenciais para a aplicação
        this.carregarLivros();
        this.carregarUsuarios();
        this.carregarEmprestimos();
        this.carregarReservas();
    }

    carregarDadosSecao(sectionId) {
        switch (sectionId) {
            case 'dashboard':
                dashboardManager.carregarDashboard();
                break;
            case 'livros':
                livroManager.carregarLivros();
                break;
            case 'usuarios':
                usuarioManager.carregarUsuarios();
                break;
            case 'emprestimos':
                emprestimoManager.carregarEmprestimos();
                break;
            case 'reservas':
                reservaManager.carregarReservas();
                break;
            case 'relatorios':
                this.carregarRelatorios();
                break;
        }
    }

    async carregarRelatorios() {
        try {
            const relatorio = await BibliotecaUtils.fetchAPI('/relatorios/estatisticas');
            this.exibirRelatorios(relatorio);
        } catch (error) {
            console.error('Erro ao carregar relatórios:', error);
        }
    }

    exibirRelatorios(relatorio) {
        // Estatísticas Gerais
        const estatisticasHtml = `
            <div class="stats-grid">
                <div class="stat-card">
                    <span class="stat-number">${relatorio.totalLivros || 0}</span>
                    <span class="stat-label">Total de Livros</span>
                </div>
                <div class="stat-card">
                    <span class="stat-number">${relatorio.totalUsuarios || 0}</span>
                    <span class="stat-label">Usuários Ativos</span>
                </div>
                <div class="stat-card">
                    <span class="stat-number">${relatorio.totalEmprestimosAtivos || 0}</span>
                    <span class="stat-label">Empréstimos Ativos</span>
                </div>
                <div class="stat-card">
                    <span class="stat-number">${relatorio.totalEmprestimosAtrasados || 0}</span>
                    <span class="stat-label">Empréstimos Atrasados</span>
                </div>
            </div>
        `;
        document.getElementById('estatisticasGerais').innerHTML = estatisticasHtml;

        // Livros Mais Emprestados
        if (relatorio.livrosMaisEmprestados) {
            const livrosHtml = Object.entries(relatorio.livrosMaisEmprestados)
                .map(([livro, quantidade]) => `
                    <div class="dashboard-list-item">
                        <div class="info">
                            <div class="title">${livro}</div>
                        </div>
                        <span class="status status-disponivel">${quantidade} empréstimos</span>
                    </div>
                `).join('');
            document.getElementById('livrosMaisEmprestados').innerHTML = livrosHtml;
        }

        // Usuários Mais Ativos
        if (relatorio.usuariosMaisAtivos) {
            const usuariosHtml = Object.entries(relatorio.usuariosMaisAtivos)
                .map(([usuario, quantidade]) => `
                    <div class="dashboard-list-item">
                        <div class="info">
                            <div class="title">${usuario}</div>
                        </div>
                        <span class="status status-disponivel">${quantidade} empréstimos</span>
                    </div>
                `).join('');
            document.getElementById('usuariosMaisAtivos').innerHTML = usuariosHtml;
        }
    }

    // Métodos para abrir modais
    abrirModal(modalId) {
        document.getElementById(modalId).style.display = 'block';
    }

    fecharModal(modalId) {
        document.getElementById(modalId).style.display = 'none';
        BibliotecaUtils.limparFormulario(modalId.replace('modal', 'form'));
    }

    fecharTodosModais() {
        document.querySelectorAll('.modal').forEach(modal => {
            modal.style.display = 'none';
        });
    }

    // Métodos específicos de formulários serão implementados nos managers
    async salvarLivro() {
        await livroManager.salvarLivro();
    }

    async salvarUsuario() {
        await usuarioManager.salvarUsuario();
    }

    async realizarEmprestimo() {
        await emprestimoManager.realizarEmprestimo();
    }

    async registrarDevolucao() {
        await emprestimoManager.registrarDevolucao();
    }

    // Métodos de carregamento de dados
    async carregarLivros() {
        await livroManager.carregarLivros();
    }

    async carregarUsuarios() {
        await usuarioManager.carregarUsuarios();
    }

    async carregarEmprestimos() {
        await emprestimoManager.carregarEmprestimos();
    }

    async carregarReservas() {
        await reservaManager.carregarReservas();
    }
}

// Inicializa a aplicação quando o DOM estiver carregado
document.addEventListener('DOMContentLoaded', () => {
    window.bibliotecaApp = new BibliotecaApp();
});

// Funções globais para uso nos HTMLs
function abrirModalLivro() {
    livroManager.abrirModal();
}

function abrirModalUsuario() {
    usuarioManager.abrirModal();
}

function abrirModalEmprestimo() {
    emprestimoManager.abrirModal();
}

function abrirModalReserva() {
    reservaManager.abrirModal();
}

function fecharModal(modalId) {
    window.bibliotecaApp.fecharModal(modalId);
}

function buscarLivros() {
    livroManager.buscarLivros();
}

function buscarUsuarios() {
    usuarioManager.buscarUsuarios();
}

function filtrarEmprestimos() {
    emprestimoManager.filtrarEmprestimos();
}

function gerarRelatorioCompleto() {
    window.bibliotecaApp.carregarRelatorios();
}