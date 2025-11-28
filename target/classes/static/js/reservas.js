// Gerenciador de Reservas

class ReservaManager {
    constructor() {
        this.reservas = [];
        this.livrosParaReserva = [];
        this.usuariosAtivos = [];
    }

    async carregarReservas() {
        try {
            this.reservas = await BibliotecaUtils.fetchAPI('/reservas');
            this.exibirReservas(this.reservas);
        } catch (error) {
            console.error('Erro ao carregar reservas:', error);
            BibliotecaUtils.mostrarErro('Erro ao carregar lista de reservas');
        }
    }

    exibirReservas(reservas) {
        const tbody = document.getElementById('reservasTableBody');
        
        if (!reservas || reservas.length === 0) {
            tbody.innerHTML = '<tr><td colspan="6" class="text-center">Nenhuma reserva encontrada</td></tr>';
            return;
        }

        const reservasHtml = reservas.map(reserva => {
            const statusClass = BibliotecaUtils.getClasseStatus(reserva.status);
            const statusText = BibliotecaUtils.formatarStatus(reserva.status);
            const posicaoText = reserva.posicaoFila ? `<br><small>Posição: ${reserva.posicaoFila}ª</small>` : '';

            return `
                <tr>
                    <td>${reserva.livroTitulo}</td>
                    <td>${reserva.usuarioNome}</td>
                    <td>${BibliotecaUtils.formatarData(reserva.dataReserva)}</td>
                    <td>${BibliotecaUtils.formatarData(reserva.dataExpiracao)}${posicaoText}</td>
                    <td>
                        <span class="status-badge ${statusClass}">
                            ${statusText}
                        </span>
                    </td>
                    <td>
                        ${reserva.status === 'ATIVA' ? `
                            <button class="btn btn-sm btn-success" onclick="reservaManager.concluirReserva(${reserva.id})">
                                Concluir
                            </button>
                            <button class="btn btn-sm btn-danger" onclick="reservaManager.cancelarReserva(${reserva.id})">
                                Cancelar
                            </button>
                        ` : ''}
                        ${reserva.status === 'ATIVA' && reserva.posicaoFila ? `
                            <button class="btn btn-sm btn-info" onclick="reservaManager.verFilaReserva(${reserva.livroId})">
                                Ver Fila
                            </button>
                        ` : ''}
                    </td>
                </tr>
            `;
        }).join('');

        tbody.innerHTML = reservasHtml;
    }

    async abrirModal() {
        await this.carregarLivrosParaReserva();
        await this.carregarUsuariosParaSelecao();
        
        // Aqui você implementaria a abertura do modal de reserva
        // Por enquanto, vamos fazer uma implementação simplificada
        this.criarReservaSimplificada();
    }

    async carregarLivrosParaReserva() {
        try {
            // Carrega todos os livros, não apenas os disponíveis
            this.livrosParaReserva = await BibliotecaUtils.fetchAPI('/livros');
        } catch (error) {
            console.error('Erro ao carregar livros para reserva:', error);
        }
    }

    async carregarUsuariosParaSelecao() {
        try {
            this.usuariosAtivos = await BibliotecaUtils.fetchAPI('/usuarios/ativos');
        } catch (error) {
            console.error('Erro ao carregar usuários ativos:', error);
        }
    }

    async criarReservaSimplificada() {
        // Implementação simplificada - em uma aplicação real, 
        // você teria um modal para selecionar livro e usuário
        
        const livroId = prompt('Digite o ID do livro para reserva:');
        const usuarioId = prompt('Digite o ID do usuário:');

        if (livroId && usuarioId) {
            await this.criarReserva(parseInt(livroId), parseInt(usuarioId));
        }
    }

    async criarReserva(livroId, usuarioId) {
        try {
            await BibliotecaUtils.fetchAPI('/reservas', {
                method: 'POST',
                body: {
                    livroId: livroId,
                    usuarioId: usuarioId
                }
            });

            BibliotecaUtils.mostrarSucesso('Reserva criada com sucesso!');
            this.carregarReservas();
            
            // Atualiza dashboard
            if (dashboardManager) {
                dashboardManager.atualizarDashboard();
            }
        } catch (error) {
            console.error('Erro ao criar reserva:', error);
            BibliotecaUtils.mostrarErro(error.message || 'Erro ao criar reserva');
        }
    }

    async cancelarReserva(reservaId) {
        if (!confirm('Tem certeza que deseja cancelar esta reserva?')) {
            return;
        }

        try {
            await BibliotecaUtils.fetchAPI(`/reservas/${reservaId}`, {
                method: 'DELETE'
            });

            BibliotecaUtils.mostrarSucesso('Reserva cancelada com sucesso!');
            this.carregarReservas();
            
            // Atualiza dashboard
            if (dashboardManager) {
                dashboardManager.atualizarDashboard();
            }
        } catch (error) {
            console.error('Erro ao cancelar reserva:', error);
            BibliotecaUtils.mostrarErro(error.message || 'Erro ao cancelar reserva');
        }
    }

    async concluirReserva(reservaId) {
        try {
            await BibliotecaUtils.fetchAPI(`/reservas/${reservaId}/concluir`, {
                method: 'POST'
            });

            BibliotecaUtils.mostrarSucesso('Reserva concluída e empréstimo realizado!');
            this.carregarReservas();
            
            // Atualiza outras seções
            if (dashboardManager) {
                dashboardManager.atualizarDashboard();
            }
            if (emprestimoManager) {
                emprestimoManager.carregarEmprestimos();
            }
        } catch (error) {
            console.error('Erro ao concluir reserva:', error);
            BibliotecaUtils.mostrarErro(error.message || 'Erro ao concluir reserva');
        }
    }

    async verFilaReserva(livroId) {
        try {
            const fila = await BibliotecaUtils.fetchAPI(`/reservas/livro/${livroId}/fila`);
            this.exibirFilaReserva(fila, livroId);
        } catch (error) {
            console.error('Erro ao carregar fila de reserva:', error);
            BibliotecaUtils.mostrarErro('Erro ao carregar fila de reserva');
        }
    }

    exibirFilaReserva(fila, livroId) {
        const livro = fila.length > 0 ? fila[0].livroTitulo : 'Livro';
        
        let mensagem = `Fila de reserva para: ${livro}\n\n`;
        
        if (fila.length === 0) {
            mensagem += 'Não há reservas na fila.';
        } else {
            fila.forEach((reserva, index) => {
                const posicao = index + 1;
                mensagem += `${posicao}º - ${reserva.usuarioNome} (Reserva: ${BibliotecaUtils.formatarData(reserva.dataReserva)})\n`;
            });
        }

        alert(mensagem);
    }
}

// Inicializa o gerenciador de reservas
const reservaManager = new ReservaManager();