package br.edu.ifrs.petbemestar.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.edu.ifrs.petbemestar.dominio.Especie;
import br.edu.ifrs.petbemestar.dominio.Pet;
import br.edu.ifrs.petbemestar.dominio.Tamanho;
import br.edu.ifrs.petbemestar.dominio.Tutor;
import br.edu.ifrs.petbemestar.service.PetService;
import br.edu.ifrs.petbemestar.service.RegraDeNegocioException;
import br.edu.ifrs.petbemestar.service.TutorService;
import jakarta.validation.Valid;

@Controller
public class PetPaginaController {

	private final PetService petService;
	private final TutorService tutorService;


	public PetPaginaController(PetService petService, TutorService tutorService) {
		this.petService = petService;
		this.tutorService = tutorService;
	}

	private void adicionarListasNoModel(Model model) {
		model.addAttribute("tutores", tutorService.listarTodos());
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
		Tutor tutor = tutorService.buscarPorId(tutorId);
		if (tutor == null) {
			return "redirect:/paginas/tutores";
		}
		model.addAttribute("tutor", tutor);
		model.addAttribute("pets", petService.buscarPorTutor(tutorId));
		return "pets/lista";
	}

	@GetMapping("/paginas/tutores/{tutorId}/pets/novo")
	public String formulario(@PathVariable Long tutorId, Model model) {
		Tutor tutor = tutorService.buscarPorId(tutorId);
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
		Tutor tutor = tutorService.buscarPorId(tutorId);
		if (tutor == null) {
			return "redirect:/paginas/tutores";
		}
		if(resultado.hasErrors()) {
			model.addAttribute("tutor", tutor);
			adicionarListasNoModel(model);
			return "pets/formulario";
		}
		try {
			pet.setTutor(tutor);
			petService.salvar(pet);
			return redirectListaDoTutor(tutorId);
		} catch (RegraDeNegocioException e) {
			model.addAttribute("erro", e.getMessage());
			model.addAttribute("tutor", tutor);
			adicionarListasNoModel(model);
			return "pets/formulario";
		}
	}

	@GetMapping("/paginas/pets/{id}/editar")
	public String edicao(@PathVariable Long id, Model model) {
		Pet pet = petService.buscarPorId(id);
		if (pet == null) {
			return "redirect:/paginas/tutores";
		}
		model.addAttribute("pet", pet);
		model.addAttribute("tutorOrigemId", pet.getTutor().getId());
		adicionarListasNoModel(model);
		return "pets/edicao";
	}

	@PostMapping("/paginas/pets/editar")
	public String atualizar(@Valid @ModelAttribute Pet pet, BindingResult resultado, @RequestParam Long tutorOrigemId, Model model) {
		if(resultado.hasErrors()) {
			model.addAttribute("tutorOrigemId", tutorOrigemId);
			adicionarListasNoModel(model);
			return "pets/edicao";
		}
		
		try {
            petService.atualizar(pet);
            return redirectListaDoTutor(pet.getTutor().getId());
        } catch (RegraDeNegocioException e) {
            model.addAttribute("erro", e.getMessage());
            model.addAttribute("tutorOrigemId", tutorOrigemId);
            adicionarListasNoModel(model);
            return "pets/edicao";
        }
	}

	@PostMapping("/paginas/pets/{id}/remover")
	public String remover(@PathVariable Long id, RedirectAttributes atributos) {
		// Busca o pet ANTES de remover: depois da remocao ele nao existe mais
		Pet pet = petService.buscarPorId(id);
		if (pet == null) {
			return "redirect:/paginas/tutores";
		}
		Long tutorId = pet.getTutor().getId();

		try {
			petService.remover(id);
			atributos.addFlashAttribute("mensagem", "Pet removido!");
		} catch(RegraDeNegocioException e){
			atributos.addFlashAttribute("erro", e.getMessage());
		}
		return redirectListaDoTutor(tutorId);
	}

}
