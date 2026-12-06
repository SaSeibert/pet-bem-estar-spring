package br.edu.ifrs.petbemestar.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import br.edu.ifrs.petbemestar.dao.PetDAO;
import br.edu.ifrs.petbemestar.dao.TutorDAO;
import br.edu.ifrs.petbemestar.dominio.Especie;
import br.edu.ifrs.petbemestar.dominio.Pet;
import br.edu.ifrs.petbemestar.dominio.Tamanho;
import br.edu.ifrs.petbemestar.dominio.Tutor;
import jakarta.validation.Valid;

@Controller
public class PetPaginaController {

	private final PetDAO petDAO;
	private final TutorDAO tutorDAO;


	public PetPaginaController(PetDAO petDAO, TutorDAO tutorDAO) {
		this.petDAO = petDAO;
		this.tutorDAO = tutorDAO;
	}

	private void adicionarListasNoModel(Model model) {
		model.addAttribute("tutores", tutorDAO.listarTodos());
		model.addAttribute("especies", Especie.values());
		model.addAttribute("tamanhos", Tamanho.values());
	}

	private String redirectListaDoTutor(Long tutorId) {
		return "redirect:/paginas/tutores/" + tutorId + "/pets";
	}

	// A listagem geral foi substituida pela listagem por tutor
	@GetMapping("/paginas/pets")
	public String listar() {
		return "redirect:/paginas/tutores";
	}

	@GetMapping("/paginas/tutores/{tutorId}/pets")
	public String listarPorTutor(@PathVariable Long tutorId, Model model) {
		Tutor tutor = tutorDAO.buscarPorId(tutorId);
		if (tutor == null) {
			return "redirect:/paginas/tutores";
		}
		model.addAttribute("tutor", tutor);
		model.addAttribute("pets", petDAO.buscarPorTutor(tutorId));
		return "pets/lista";
	}

	@GetMapping("/paginas/tutores/{tutorId}/pets/novo")
	public String formulario(@PathVariable Long tutorId, Model model) {
		Tutor tutor = tutorDAO.buscarPorId(tutorId);
		if (tutor == null) {
			return "redirect:/paginas/tutores";
		}
		Pet pet = new Pet();
		pet.setTutor(tutor);
		model.addAttribute("pet", pet);
		model.addAttribute("tutor", tutor);
		adicionarListasNoModel(model);
		return "pets/formulario";
	}

	@PostMapping("/paginas/tutores/{tutorId}/pets/novo")
	public String cadastrar(@PathVariable Long tutorId, @Valid @ModelAttribute Pet pet, BindingResult resultado, Model model) {
		Tutor tutor = tutorDAO.buscarPorId(tutorId);
		if (tutor == null) {
			return "redirect:/paginas/tutores";
		}
		if(resultado.hasErrors()) {
			model.addAttribute("tutor", tutor);
			adicionarListasNoModel(model);
			return "pets/formulario";
		}
		pet.setTutor(tutor);
		petDAO.salvar(pet);
		return redirectListaDoTutor(tutorId);
	}

	@GetMapping("/paginas/pets/{id}/editar")
	public String edicao(@PathVariable Long id, Model model) {
		Pet pet = petDAO.buscarPorId(id);
		if (pet == null) {
			return "redirect:/paginas/tutores";
		}
		model.addAttribute("pet", pet);
		model.addAttribute("tutorOrigemId", pet.getTutor().getId());
		adicionarListasNoModel(model);
		return "pets/edicao";
	}

	@PostMapping("/paginas/pets/editar")
	public String atualizar(@Valid @ModelAttribute Pet pet, BindingResult resultado,
			@RequestParam Long tutorOrigemId, Model model) {
		if(resultado.hasErrors()) {
			model.addAttribute("tutorOrigemId", tutorOrigemId);
			adicionarListasNoModel(model);
			return "pets/edicao";
		}
		petDAO.atualizar(pet);
		return redirectListaDoTutor(pet.getTutor().getId());
	}

	@PostMapping("/paginas/pets/{id}/remover")
	public String remover(@PathVariable Long id) {
		Pet pet = petDAO.buscarPorId(id);
		if (pet == null) {
			return "redirect:/paginas/tutores";
		}
		Long tutorId = pet.getTutor().getId();
		petDAO.remover(id);
		return redirectListaDoTutor(tutorId);
	}

}
