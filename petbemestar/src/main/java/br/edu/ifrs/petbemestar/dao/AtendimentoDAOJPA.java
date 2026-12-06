package br.edu.ifrs.petbemestar.dao;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifrs.petbemestar.dominio.Atendimento;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Repository 
@Transactional 
public class AtendimentoDAOJPA implements AtendimentoDAO{

    @PersistenceContext
    private EntityManager em;

    @Override
    public void salvar(Atendimento atendimento) {
        em.persist(atendimento);
    }

    @Override
    public Atendimento buscarPorId(Long id) {
        return em.find(Atendimento.class, id);
    }

    @Override
    public List<Atendimento> listarTodos() {
        return em.createQuery("SELECT a FROM Atendimento a JOIN FETCH a.pet ORDER BY a.dataHora DESC", Atendimento.class)
                 .getResultList();
    }

    @Override
    public void atualizar(Atendimento atendimento) {
        em.merge(atendimento);
    }

    @Override
    public void remover(Long id) {
        Atendimento atendimento = em.find(Atendimento.class, id);
        if (atendimento != null) {
            em.remove(atendimento);
        }
    }

    @Override
    public List<Atendimento> buscarPorPet(Long idPet) {
        return em.createQuery("SELECT a FROM Atendimento a WHERE a.pet.id = :idPet ORDER BY a.dataHora DESC", Atendimento.class)
                 .setParameter("idPet", idPet)
                 .getResultList();
    }

    @Override
    public Double somarFaturamentoMes(int mes, int ano) {
        
        Double total = em.createQuery(
                "SELECT COALESCE(SUM(a.valor), 0.0) FROM Atendimento a " +
                "WHERE EXTRACT(MONTH FROM a.dataHora) = :mes " +
                "AND EXTRACT(YEAR FROM a.dataHora) = :ano " +
                "AND a.situacao = 'REALIZADO'", Double.class)
                .setParameter("mes", mes)
                .setParameter("ano", ano)
                .getSingleResult();
        return total;
    }

    @Override
    public boolean existeConflitoHorario(LocalDateTime dataHora, Long idAtendimentoAtual) {
        String jpql = "SELECT COUNT(a) FROM Atendimento a " +
                      "WHERE a.dataHora = :dataHora " +
                      "AND a.situacao <> 'DESMARCADO' ";
        
        if (idAtendimentoAtual != null) {
            jpql += "AND a.id <> :idAtendimentoAtual";
        }

        var query = em.createQuery(jpql, Long.class)
                      .setParameter("dataHora", dataHora);

        if (idAtendimentoAtual != null) {
            query.setParameter("idAtendimentoAtual", idAtendimentoAtual);
        }

        Long quantidade = query.getSingleResult();
        return quantidade > 0;
    }

    @Override
    public List<Atendimento> listarPorData(LocalDate data) {

        LocalDateTime inicio = data.atStartOfDay();
        LocalDateTime fim = data.atTime(23, 59, 59);
        
        return em.createQuery("SELECT a FROM Atendimento a WHERE a.dataHora BETWEEN :inicio AND :fim ORDER BY a.dataHora ASC", Atendimento.class)
                .setParameter("inicio", inicio)
                .setParameter("fim", fim)
                .getResultList();
    }
    
    @Override
    public Double somarFaturamentoDia(LocalDate data) {

        LocalDateTime inicio = data.atStartOfDay();
        LocalDateTime fim = data.atTime(23, 59, 59);

        return em.createQuery(
                "SELECT COALESCE(SUM(a.valor), 0.0) FROM Atendimento a " +
                "WHERE a.dataHora BETWEEN :inicio AND :fim " +
                "AND a.situacao = 'REALIZADO'", Double.class)
                .setParameter("inicio", inicio)
                .setParameter("fim", fim)
                .getSingleResult();
    }

}
