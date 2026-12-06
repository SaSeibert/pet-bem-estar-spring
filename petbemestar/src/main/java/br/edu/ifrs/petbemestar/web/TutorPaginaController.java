package br.edu.ifrs.petbemestar.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.edu.ifrs.petbemestar.dominio.Tutor;
import br.edu.ifrs.petbemestar.service.RegraDeNegocioException;
import br.edu.ifrs.petbemestar.service.TutorService;
import jakarta.validation.Valid;

@Controller
public class TutorPaginaController {

	private final TutorService tutorService;

	public TutorPaginaController(TutorService tutorService) {
		this.tutorService = tutorService;
	}

	@GetMapping("/paginas/tutores")
	public String listar(Model model) {
		model.addAttribute("tutores", tutorService.listarTodos());
		return "tutores/lista";
	}

	@GetMapping("/paginas/tutores/novo")
	public String formulario(Model model) {
		model.addAttribute("tutor", new Tutor());
		return "tutores/formulario";
	}

	@PostMapping("/paginas/tutores/novo")
	public String cadastrar(@Valid @ModelAttribute Tutor tutor, BindingResult resultado, Model model) {
		if(resultado.hasErrors()) {
			return "tutores/formulario";
		}
		try {
			tutorService.salvar(tutor);
			return "redirect:/paginas/tutores";
		} catch (RegraDeNegocioException e) {
			model.addAttribute("erro", e.getMessage());
			return "tutores/formulario";
		}
	}

	@GetMapping("/paginas/tutores/{id}/editar")
	public String edicao(@PathVariable Long id, Model model) {
		Tutor tutor = tutorService.buscarPorId(id);
		if (tutor == null) {
			return "redirect:/paginas/tutores";
		}
		model.addAttribute("tutor", tutor);
		return "tutores/edicao";
	}

	@PostMapping("/paginas/tutores/editar")
	public String atualizar(@Valid @ModelAttribute Tutor tutor, BindingResult resultado, Model model) {
		if(resultado.hasErrors()) {
			return "tutores/edicao";
		}
		try {
			// TutorService.salvar atualiza quando o id ja existe
			tutorService.salvar(tutor);
			return "redirect:/paginas/tutores";
		} catch (RegraDeNegocioException e) {
			model.addAttribute("erro", e.getMessage());
			return "tutores/edicao";
		}
	}

	@PostMapping("/paginas/tutores/{id}/remover")
	public String remover(@PathVariable Long id, RedirectAttributes atributos) {
		try {
			tutorService.remover(id);
			atributos.addFlashAttribute("mensagem", "Tutor removido com sucesso.");
		} catch (RegraDeNegocioException e) {
			atributos.addFlashAttribute("erro", e.getMessage());
		}
		return "redirect:/paginas/tutores";
	}

}
