package br.edu.ifrs.petbemestar.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import br.edu.ifrs.petbemestar.dao.AtendimentoDAO;
import br.edu.ifrs.petbemestar.dao.PetDAO;
import br.edu.ifrs.petbemestar.dominio.Atendimento;
import br.edu.ifrs.petbemestar.dominio.SituacaoAgendamento;
import br.edu.ifrs.petbemestar.dominio.TipoAtendimento;

@Service 
public class AtendimentoService {
    private final AtendimentoDAO atendimentoDAO;
    private final PetDAO petDAO;

    public AtendimentoService(AtendimentoDAO atendimentoDAO, PetDAO petDAO) {
        this.atendimentoDAO = atendimentoDAO;
        this.petDAO = petDAO;
    }

    public List<Atendimento> listarTodos() {
        return atendimentoDAO.listarTodos();
    }

    public Atendimento buscarPorId(Long id) {
        return atendimentoDAO.buscarPorId(id);
    }

    public List<Atendimento> buscarPorPet(Long idPet) {
        return atendimentoDAO.buscarPorPet(idPet);
    }

    public Double getFaturamentoMes(int mes, int ano) {
        return atendimentoDAO.somarFaturamentoMes(mes, ano);
    }

    public List<Atendimento> listarPorData(LocalDate data) {
        return atendimentoDAO.listarPorData(data);
    }

    public void salvar(Atendimento atendimento) {
        validarAtendimento(atendimento);
        
        if (atendimento.getId() == null) {
            atendimentoDAO.salvar(atendimento);
        } else {
            atendimentoDAO.atualizar(atendimento);
        }
    }
    
    public void remover(Long id) {
        atendimentoDAO.remover(id);
    }

    private void validarAtendimento(Atendimento atendimento) {
        if (atendimento.getPet() == null || atendimento.getPet().getId() == null) {
            throw new RegraDeNegocioException("É necessário escolher um bicho.");
        }
        if (petDAO.buscarPorId(atendimento.getPet().getId()) == null) {
            throw new RegraDeNegocioException("Bicho não encontrado no sistema.");
        }

        if (atendimento.getTipoAtendimento() == TipoAtendimento.CONSULTA) {
            DayOfWeek diaDaSemana = atendimento.getDataHora().getDayOfWeek();
            if (diaDaSemana != DayOfWeek.TUESDAY && 
                diaDaSemana != DayOfWeek.THURSDAY && 
                diaDaSemana != DayOfWeek.SATURDAY) {
                throw new RegraDeNegocioException("Consultas disponiveis somente terças, quintas e sábados.");
            }
        }

        List<Atendimento> atendimentosDoDia = atendimentoDAO.listarPorData(atendimento.getDataHora().toLocalDate());
        
        for (Atendimento outro : atendimentosDoDia) {
            if (atendimento.getId() != null && atendimento.getId().equals(outro.getId())) {
                continue;
            }
            if (outro.getSituacao().equals(SituacaoAgendamento.DESMARCADO)) {
                continue;
            }

            long diferencaMinutos = Math.abs(java.time.Duration.between(
                    atendimento.getDataHora(), outro.getDataHora()).toMinutes());

            if (diferencaMinutos < 30) {
                throw new RegraDeNegocioException("Intervalo minimo de 30 minutos entre os atendimentos.");
            }
        }
    }
    
    public Double getFaturamentoDia(LocalDate data) {
        return atendimentoDAO.somarFaturamentoDia(data);
    }
}
