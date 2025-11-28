// Utilitários gerais para a aplicação

class BibliotecaUtils {
    
    // Formata data para formato brasileiro
    static formatarData(data) {
        if (!data) return '-';
        const date = new Date(data);
        return date.toLocaleDateString('pt-BR');
    }

    // Formata data e hora
    static formatarDataHora(data) {
        if (!data) return '-';
        const date = new Date(data);
        return date.toLocaleString('pt-BR');
    }

    // Formata valor monetário
    static formatarMoeda(valor) {
        if (!valor) return 'R$ 0,00';
        return new Intl.NumberFormat('pt-BR', {
            style: 'currency',
            currency: 'BRL'
        }).format(valor);
    }

    // Exibe mensagem de sucesso
    static mostrarSucesso(mensagem) {
        this.mostrarMensagem(mensagem, 'success');
    }

    // Exibe mensagem de erro
    static mostrarErro(mensagem) {
        this.mostrarMensagem(mensagem, 'error');
    }

    // Exibe mensagem de alerta
    static mostrarAlerta(mensagem) {
        this.mostrarMensagem(mensagem, 'warning');
    }

    // Exibe mensagem genérica
    static mostrarMensagem(mensagem, tipo = 'info') {
        // Remove mensagens existentes
        const mensagensExistentes = document.querySelectorAll('.mensagem-flutuante');
        mensagensExistentes.forEach(msg => msg.remove());

        // Cria nova mensagem
        const mensagemDiv = document.createElement('div');
        mensagemDiv.className = `mensagem-flutuante mensagem-${tipo}`;
        mensagemDiv.innerHTML = `
            <div class="mensagem-conteudo">
                <span class="mensagem-texto">${mensagem}</span>
                <button class="mensagem-fechar" onclick="this.parentElement.parentElement.remove()">×</button>
            </div>
        `;

        // Adiciona estilos
        mensagemDiv.style.cssText = `
            position: fixed;
            top: 20px;
            right: 20px;
            z-index: 10000;
            min-width: 300px;
            max-width: 500px;
            animation: slideInRight 0.3s ease;
        `;

        const mensagemConteudo = mensagemDiv.querySelector('.mensagem-conteudo');
        mensagemConteudo.style.cssText = `
            padding: 1rem 1.5rem;
            border-radius: 5px;
            box-shadow: 0 4px 6px rgba(0,0,0,0.1);
            display: flex;
            justify-content: space-between;
            align-items: center;
            ${tipo === 'success' ? 'background: #d4edda; color: #155724; border-left: 4px solid #28a745;' : ''}
            ${tipo === 'error' ? 'background: #f8d7da; color: #721c24; border-left: 4px solid #dc3545;' : ''}
            ${tipo === 'warning' ? 'background: #fff3cd; color: #856404; border-left: 4px solid #ffc107;' : ''}
            ${tipo === 'info' ? 'background: #cce7ff; color: #004085; border-left: 4px solid #007bff;' : ''}
        `;

        const mensagemFechar = mensagemDiv.querySelector('.mensagem-fechar');
        mensagemFechar.style.cssText = `
            background: none;
            border: none;
            font-size: 1.5rem;
            cursor: pointer;
            margin-left: 1rem;
            color: inherit;
        `;

        document.body.appendChild(mensagemDiv);

        // Remove automaticamente após 5 segundos
        setTimeout(() => {
            if (mensagemDiv.parentElement) {
                mensagemDiv.style.animation = 'slideOutRight 0.3s ease';
                setTimeout(() => mensagemDiv.remove(), 300);
            }
        }, 5000);
    }

    // Faz requisições HTTP
    static async fetchAPI(endpoint, options = {}) {
        const baseURL = 'http://localhost:8080/api';
        const url = baseURL + endpoint;
        
        const config = {
            headers: {
                'Content-Type': 'application/json',
                ...options.headers
            },
            ...options
        };

        if (config.body && typeof config.body === 'object') {
            config.body = JSON.stringify(config.body);
        }

        try {
            const response = await fetch(url, config);
            
            if (!response.ok) {
                const error = await response.json();
                throw new Error(error.message || `Erro ${response.status}: ${response.statusText}`);
            }

            // Para respostas sem conteúdo (204 No Content)
            if (response.status === 204) {
                return null;
            }

            return await response.json();
        } catch (error) {
            console.error('Erro na requisição:', error);
            this.mostrarErro(error.message || 'Erro de conexão com o servidor');
            throw error;
        }
    }

    // Valida email
    static validarEmail(email) {
        const regex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        return regex.test(email);
    }

    // Valida se é número
    static isNumero(valor) {
        return !isNaN(parseFloat(valor)) && isFinite(valor);
    }

    // Debounce para pesquisas
    static debounce(func, wait) {
        let timeout;
        return function executedFunction(...args) {
            const later = () => {
                clearTimeout(timeout);
                func(...args);
            };
            clearTimeout(timeout);
            timeout = setTimeout(later, wait);
        };
    }

    // Carrega dados com loading
    static async carregarComLoading(promise, elementoLoading = null) {
        if (elementoLoading) {
            elementoLoading.style.display = 'block';
        }

        try {
            return await promise;
        } finally {
            if (elementoLoading) {
                elementoLoading.style.display = 'none';
            }
        }
    }

    // Formata status para exibição
    static formatarStatus(status) {
        const statusMap = {
            'DISPONIVEL': 'Disponível',
            'EMPRESTADO': 'Emprestado',
            'RESERVADO': 'Reservado',
            'MANUTENCAO': 'Manutenção',
            'ATIVO': 'Ativo',
            'DEVOLVIDO': 'Devolvido',
            'ATRASADO': 'Atrasado',
            'ATIVA': 'Ativa',
            'EXPIRADA': 'Expirada',
            'CANCELADA': 'Cancelada',
            'CONCLUIDA': 'Concluída',
            'COMUM': 'Comum',
            'PROFESSOR': 'Professor',
            'FUNCIONARIO': 'Funcionário',
            'ALUNO': 'Aluno'
        };
        return statusMap[status] || status;
    }

    // Obtém classe CSS para status
    static getClasseStatus(status) {
        const classeMap = {
            'DISPONIVEL': 'status-disponivel',
            'EMPRESTADO': 'status-emprestado',
            'RESERVADO': 'status-reservado',
            'ATRASADO': 'status-atrasado',
            'ATIVO': 'status-emprestado',
            'DEVOLVIDO': 'status-disponivel',
            'ATIVA': 'status-disponivel',
            'EXPIRADA': 'status-atrasado',
            'CANCELADA': 'status-atrasado',
            'CONCLUIDA': 'status-disponivel'
        };
        return classeMap[status] || 'status-disponivel';
    }

    // Limpa formulário
    static limparFormulario(formId) {
        const form = document.getElementById(formId);
        if (form) {
            form.reset();
            // Limpa campos hidden
            const hiddenFields = form.querySelectorAll('input[type="hidden"]');
            hiddenFields.forEach(field => field.value = '');
        }
    }

    // Alterna visibilidade de elemento
    static toggleVisibilidade(elementId) {
        const element = document.getElementById(elementId);
        if (element) {
            element.style.display = element.style.display === 'none' ? 'block' : 'none';
        }
    }

    // Adiciona estilos CSS dinamicamente
    static adicionarEstilos() {
        const styles = `
            @keyframes slideInRight {
                from { transform: translateX(100%); opacity: 0; }
                to { transform: translateX(0); opacity: 1; }
            }
            
            @keyframes slideOutRight {
                from { transform: translateX(0); opacity: 1; }
                to { transform: translateX(100%); opacity: 0; }
            }
            
            .mensagem-flutuante {
                font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            }
        `;
        
        const styleSheet = document.createElement('style');
        styleSheet.textContent = styles;
        document.head.appendChild(styleSheet);
    }
}

// Inicializa utilitários quando o DOM estiver carregado
document.addEventListener('DOMContentLoaded', () => {
    BibliotecaUtils.adicionarEstilos();
});

// Exporta para uso global
window.BibliotecaUtils = BibliotecaUtils;