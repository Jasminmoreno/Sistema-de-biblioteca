// Gerenciador do Dashboard

class DashboardManager {
    constructor() {
        this.stats = {};
    }

    async carregarDashboard() {
        await this.carregarEstatisticas();
        await this.carregarEmprestimosAtivos();
        await this.carregarLivrosPopulares();
    }

    async carregarEstatisticas() {
        try {
            const relatorio = await BibliotecaUtils.fetchAPI('/relatorios/dashboard');
            this.stats = relatorio;
            this.exibirEstatisticas(relatorio);
        } catch (error) {
            console.error('Erro ao carregar estatísticas:', error);
            BibliotecaUtils.mostrarErro('Erro ao carregar estatísticas do dashboard');
        }
    }

    exibirEstatisticas(relatorio) {
        const statsGrid = document.getElementById('statsGrid');
        
        const statsData = [
            { 
                number: relatorio.totalLivros || 0, 
                label: 'Total de Livros',
                icon: ''
            },
            { 
                number: relatorio.totalUsuarios || 0, 
                label: 'Usuários Ativos',
                icon: ''
            },
            { 
                number: relatorio.totalEmprestimosAtivos || 0, 
                label: 'Empréstimos Ativos',
                icon: ''
            },
            { 
                number: relatorio.totalReservasAtivas || 0, 
                label: 'Reservas Ativas',
                icon: ''
            },
            { 
                number: relatorio.totalEmprestimosAtrasados || 0, 
                label: 'Empréstimos Atrasados',
                icon: ''
            },
            { 
                number: BibliotecaUtils.formatarMoeda(relatorio.totalMultasPendentes || 0), 
                label: 'Multas Pendentes',
                icon: ''
            }
        ];

        const statsHtml = statsData.map(stat => `
            <div class="dashboard-stat">
                <span class="icon">${stat.icon}</span>
                <span class="number">${stat.number}</span>
                <span class="label">${stat.label}</span>
            </div>
        `).join('');

        statsGrid.innerHTML = statsHtml;
    }

    async carregarEmprestimosAtivos() {
        try {
            const emprestimos = await BibliotecaUtils.fetchAPI('/emprestimos/ativos');
            this.exibirEmprestimosAtivos(emprestimos);
        } catch (error) {
            console.error('Erro ao carregar empréstimos ativos:', error);
        }
    }

    exibirEmprestimosAtivos(emprestimos) {
        const container = document.getElementById('emprestimosAtivosList');
        
        if (!emprestimos || emprestimos.length === 0) {
            container.innerHTML = '<p class="text-center">Nenhum empréstimo ativo</p>';
            return;
        }

        const emprestimosHtml = emprestimos.slice(0, 5).map(emp => {
            const diasRestantes = this.calcularDiasRestantes(emp.dataDevolucaoPrevista);
            const statusClass = diasRestantes <= 0 ? 'status-atrasado' : 
                              diasRestantes <= 2 ? 'status-reservado' : 'status-disponivel';
            const statusText = diasRestantes <= 0 ? 'Atrasado' : 
                             `${diasRestantes} dia${diasRestantes !== 1 ? 's' : ''} restante${diasRestantes !== 1 ? 's' : ''}`;

            return `
                <div class="dashboard-list-item">
                    <div class="info">
                        <div class="title">${emp.livroTitulo}</div>
                        <div class="subtitle">Por: ${emp.usuarioNome}</div>
                        <div class="subtitle">Devolução: ${BibliotecaUtils.formatarData(emp.dataDevolucaoPrevista)}</div>
                    </div>
                    <span class="status-badge ${statusClass}">${statusText}</span>
                </div>
            `;
        }).join('');

        container.innerHTML = emprestimosHtml;
    }

    async carregarLivrosPopulares() {
        try {
            const relatorio = await BibliotecaUtils.fetchAPI('/relatorios/livros/populares?limite=5');
            this.exibirLivrosPopulares(relatorio);
        } catch (error) {
            console.error('Erro ao carregar livros populares:', error);
        }
    }

    exibirLivrosPopulares(relatorio) {
        const container = document.getElementById('livrosPopularesList');
        
        if (!relatorio.livrosMaisEmprestados || Object.keys(relatorio.livrosMaisEmprestados).length === 0) {
            container.innerHTML = '<p class="text-center">Nenhum dado disponível</p>';
            return;
        }

        const livrosHtml = Object.entries(relatorio.livrosMaisEmprestados)
            .map(([livro, quantidade], index) => `
                <div class="dashboard-list-item">
                    <div class="info">
                        <div class="title">${index + 1}. ${livro}</div>
                        <div class="subtitle">${quantidade} empréstimo${quantidade !== 1 ? 's' : ''}</div>
                    </div>
                    <span class="status-badge status-disponivel">Popular</span>
                </div>
            `).join('');

        container.innerHTML = livrosHtml;
    }

    calcularDiasRestantes(dataDevolucao) {
        const hoje = new Date();
        const devolucao = new Date(dataDevolucao);
        const diffTime = devolucao - hoje;
        const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24));
        return diffDays;
    }

    // Método para atualizar o dashboard em tempo real
    atualizarDashboard() {
        this.carregarDashboard();
    }
}

// Inicializa o gerenciador do dashboard
const dashboardManager = new DashboardManager();