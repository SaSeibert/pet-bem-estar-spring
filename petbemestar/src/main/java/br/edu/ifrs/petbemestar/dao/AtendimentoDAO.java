package br.edu.ifrs.petbemestar.dao;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import br.edu.ifrs.petbemestar.dominio.Atendimento;

public interface AtendimentoDAO {

    void salvar(Atendimento atendimento);
    Atendimento buscarPorId(Long id);
    List<Atendimento> listarTodos();
    void atualizar(Atendimento atendimento);
    void remover(Long id);
    
    List<Atendimento> buscarPorPet(Long idPet);
    Double somarFaturamentoMes(int mes, int ano);
    boolean existeConflitoHorario(LocalDateTime dataHora, Long idAtendimentoAtual);
    List<Atendimento> listarPorData(LocalDate data);
    Double somarFaturamentoDia(LocalDate data);

}
