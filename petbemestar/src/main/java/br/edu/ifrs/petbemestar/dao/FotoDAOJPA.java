package br.edu.ifrs.petbemestar.dao;

import java.util.List;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifrs.petbemestar.dominio.Foto;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Repository
@Transactional
public class FotoDAOJPA implements FotoDAO {

	@PersistenceContext
	private EntityManager em;

	@Override
	public void salvar(Foto foto) {
		em.persist(foto);
	}

	@Override
	public Foto buscarPorId(Long id) {
		return em.find(Foto.class, id);
	}

	@Override
	public List<Foto> listarTodas() {
		return em.createQuery("SELECT f FROM Foto f JOIN FETCH f.pet ORDER BY f.dataEnvio DESC", Foto.class)
				.getResultList();
	}

	@Override
	public List<Foto> buscarPorPet(Long idPet) {
		return em.createQuery("SELECT f FROM Foto f WHERE f.pet.id = :idPet", Foto.class)
				.setParameter("idPet", idPet)
				.getResultList();
	}

	@Override
	public void remover(Long id) {
		Foto foto = em.find(Foto.class, id);
		if (foto != null) {
			em.remove(foto);
		}
	}

}
