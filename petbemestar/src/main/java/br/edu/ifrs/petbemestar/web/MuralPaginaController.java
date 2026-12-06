package br.edu.ifrs.petbemestar.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.edu.ifrs.petbemestar.service.FotoService;
import br.edu.ifrs.petbemestar.service.PetService;
import br.edu.ifrs.petbemestar.service.RegraDeNegocioException;

@Controller
@RequestMapping("/paginas/mural")
public class MuralPaginaController {

	private final FotoService fotoService;
	private final PetService petService;

	public MuralPaginaController(FotoService fotoService, PetService petService) {
		this.fotoService = fotoService;
		this.petService = petService;
	}

	@GetMapping
	public String mural(Model model) {
		model.addAttribute("fotos", fotoService.listarTodas());
		model.addAttribute("pets", petService.listarTodos());
		return "mural";
	}

	@PostMapping
	public String enviar(@RequestParam(required = false) MultipartFile arquivo,
			@RequestParam(required = false) String descricao,
			@RequestParam(required = false) Long petId,
			RedirectAttributes atributos) {
		try {
			fotoService.salvar(arquivo, descricao, petId);
			atributos.addFlashAttribute("mensagem", "Foto adicionada ao mural!");
		} catch (RegraDeNegocioException e) {
			atributos.addFlashAttribute("erro", e.getMessage());
			// Mantem o que foi digitado para nao precisar preencher de novo
			atributos.addFlashAttribute("descricao", descricao);
			atributos.addFlashAttribute("petId", petId);
		}
		return "redirect:/paginas/mural";
	}

	@PostMapping("/{id}/remover")
	public String remover(@PathVariable Long id, RedirectAttributes atributos) {
		try {
			fotoService.remover(id);
			atributos.addFlashAttribute("mensagem", "Foto removida do mural.");
		} catch (RegraDeNegocioException e) {
			atributos.addFlashAttribute("erro", e.getMessage());
		}
		return "redirect:/paginas/mural";
	}

}
