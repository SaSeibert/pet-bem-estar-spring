package br.edu.ifrs.petbemestar.web;

import org.springframework.ui.Model;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.edu.ifrs.petbemestar.dominio.Atendimento;
import br.edu.ifrs.petbemestar.dominio.Pet;
import br.edu.ifrs.petbemestar.dominio.SituacaoAgendamento;
import br.edu.ifrs.petbemestar.dominio.TipoAtendimento;
import br.edu.ifrs.petbemestar.service.AtendimentoService;
import br.edu.ifrs.petbemestar.service.PetService;
import br.edu.ifrs.petbemestar.service.RegraDeNegocioException;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/paginas/atendimentos")
public class AtendimentoPaginaController {

    private final AtendimentoService atendimentoService;
    private final PetService petService;

    public AtendimentoPaginaController(AtendimentoService atendimentoService, PetService petService) {
        this.atendimentoService = atendimentoService;
        this.petService = petService;
    }

    // petOrigemId: preenchido quando o usuario veio do historico de um pet,
    // para que salvar/cancelar/remover voltem para esse historico em vez da agenda geral
    private void adicionarListasNoModel(Model model, Long petOrigemId) {
        model.addAttribute("pets", petService.listarTodos());
        model.addAttribute("tiposAtendimento", TipoAtendimento.values());
        model.addAttribute("situacoes", SituacaoAgendamento.values());
        model.addAttribute("petOrigemId", petOrigemId);
    }

    private String redirectDestino(Long petOrigemId) {
        if (petOrigemId != null) {
            return "redirect:/paginas/atendimentos/historico/" + petOrigemId;
        }
        return "redirect:/paginas/atendimentos";
    }

    // Agenda: historico geral, do mais recente ao mais antigo
    @GetMapping
    public String listar(Model model) {
        model.addAttribute("atendimentos", atendimentoService.listarTodos());
        return "atendimentos/lista";
    }

    @GetMapping("/novo")
    public String formulario(@RequestParam(required = false) Long petId, Model model) {
        Atendimento atendimento = new Atendimento();
        atendimento.setSituacao(SituacaoAgendamento.MARCADO);

        Long petOrigemId = null;
        if (petId != null) {
            Pet pet = petService.buscarPorId(petId);
            if (pet != null) {
                atendimento.setPet(pet);
                petOrigemId = pet.getId();
            }
        }

        model.addAttribute("atendimento", atendimento);
        adicionarListasNoModel(model, petOrigemId);
        return "atendimentos/formulario";
    }

    @PostMapping("/novo")
    public String cadastrar(@Valid @ModelAttribute("atendimento") Atendimento atendimento,
                            BindingResult resultado,
                            @RequestParam(required = false) Long petOrigemId, Model model) {
        if (resultado.hasErrors()) {
            adicionarListasNoModel(model, petOrigemId);
            return "atendimentos/formulario";
        }
        try {
            atendimentoService.salvar(atendimento);
            return redirectDestino(petOrigemId);
        } catch (RegraDeNegocioException e) {
            model.addAttribute("erro", e.getMessage());
            adicionarListasNoModel(model, petOrigemId);
            return "atendimentos/formulario";
        }
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, @RequestParam(required = false) Long petOrigemId, Model model) {
        Atendimento atendimento = atendimentoService.buscarPorId(id);
        if (atendimento == null) {
            return "redirect:/paginas/atendimentos";
        }
        model.addAttribute("atendimento", atendimento);
        adicionarListasNoModel(model, petOrigemId);
        return "atendimentos/formulario";
    }

    @PostMapping("/{id}/editar")
    public String atualizar(@PathVariable Long id, @Valid @ModelAttribute("atendimento") Atendimento atendimento,
                            BindingResult resultado,
                            @RequestParam(required = false) Long petOrigemId, Model model) {
        if (resultado.hasErrors()) {
            adicionarListasNoModel(model, petOrigemId);
            return "atendimentos/formulario";
        }
        try {
            atendimento.setId(id);
            atendimentoService.salvar(atendimento);
            return redirectDestino(petOrigemId);
        } catch (RegraDeNegocioException e) {
            model.addAttribute("erro", e.getMessage());
            adicionarListasNoModel(model, petOrigemId);
            return "atendimentos/formulario";
        }
    }

    @PostMapping("/{id}/remover")
    public String remover(@PathVariable Long id, @RequestParam(required = false) Long petOrigemId,
                          RedirectAttributes atributos) {
        try {
            atendimentoService.remover(id);
            atributos.addFlashAttribute("mensagem", "Atendimento removido com sucesso.");
        } catch (Exception e) {
            atributos.addFlashAttribute("erro", "Erro ao remover o atendimento.");
        }
        return redirectDestino(petOrigemId);
    }

    // Historico de atendimentos de um pet especifico
    @GetMapping("/historico/{idPet}")
    public String historico(@PathVariable Long idPet, Model model) {
        Pet pet = petService.buscarPorId(idPet);

        if (pet == null) {
            return "redirect:/paginas/tutores";
        }

        model.addAttribute("pet", pet);
        model.addAttribute("atendimentos", atendimentoService.buscarPorPet(idPet));

        return "atendimentos/historico";
    }

}
