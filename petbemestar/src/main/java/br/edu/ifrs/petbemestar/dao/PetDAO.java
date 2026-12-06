package br.edu.ifrs.petbemestar.dao;

import java.util.List;

import br.edu.ifrs.petbemestar.dominio.Pet;


public interface PetDAO {
	
	void salvar(Pet pet);
	Pet buscarPorId(Long id);
	List<Pet> listarTodos();
	void atualizar(Pet pet);
	void remover(Long id);
	List<Pet> buscarPorTutor(Long id);
	boolean verifAtendimento(Long idPet);

}
