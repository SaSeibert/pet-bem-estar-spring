package br.edu.ifrs.petbemestar.service;

import java.util.List;

import org.springframework.stereotype.Service;

import br.edu.ifrs.petbemestar.dao.PetDAO;
import br.edu.ifrs.petbemestar.dao.TutorDAO;
import br.edu.ifrs.petbemestar.dominio.Pet;
import br.edu.ifrs.petbemestar.dominio.Tutor;

@Service
public class PetService {

	
	private final PetDAO petdao;
	private final TutorDAO tutordao;
	private final FotoService fotoService;

	public PetService(TutorDAO tutordao, PetDAO petdao, FotoService fotoService) {
		this.tutordao = tutordao;
		this.petdao = petdao;
		this.fotoService = fotoService;
	}
	
	public List<Pet> listarTodos(){
		return petdao.listarTodos();
	}
	
	public List<Pet> buscarPorTutor(Long idTutor){
		return petdao.buscarPorTutor(idTutor);
	}

	public Pet buscarPorId(Long id) {
		return petdao.buscarPorId(id);
	}
	
	public void salvar(Pet pet) {
		exigirTutorValido(pet);
		petdao.salvar(pet);
	}
	
	public void atualizar(Pet pet) {
		exigirTutorValido(pet);
		petdao.atualizar(pet);
	}
	
	public void remover(Long id) {
		if (petdao.verifAtendimento(id)) {
	        throw new RegraDeNegocioException("Nao é permitido remover pets com atendimentos no cadastro.");
	    }
		// As fotos do mural sao apagadas junto com o pet (registros e arquivos)
		fotoService.removerPorPet(id);
		petdao.remover(id);
	}
	
	private void exigirTutorValido(Pet pet) {
		if(pet.getTutor() == null || pet.getTutor().getId() == null) {
			throw new RegraDeNegocioException("O campo Tutor é obrigatório");
		}
		
		Tutor tutorEncontrado = tutordao.buscarPorId(pet.getTutor().getId());
		
		if(tutorEncontrado == null) {
			throw new RegraDeNegocioException("Tutor não encontrado no sistema");

		}
		pet.setTutor(tutorEncontrado);
	}
	

}
