package br.edu.ifrs.petbemestar.dao;

import java.util.List;

import br.edu.ifrs.petbemestar.dominio.Foto;

public interface FotoDAO {

	void salvar(Foto foto);
	Foto buscarPorId(Long id);
	List<Foto> listarTodas();
	List<Foto> buscarPorPet(Long idPet);
	void remover(Long id);

}
