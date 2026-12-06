package br.edu.ifrs.petbemestar.web;

import java.time.LocalDate;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import br.edu.ifrs.petbemestar.service.AtendimentoService;

@Controller
public class FaturamentoPaginaController {

	private final AtendimentoService atendimentoService;

	public FaturamentoPaginaController(AtendimentoService atendimentoService) {
		this.atendimentoService = atendimentoService;
	}

	// Sem filtro, mostra o mes/ano atual
	@GetMapping("/paginas/faturamento")
	public String faturamento(@RequestParam(required = false) Integer mes,
			@RequestParam(required = false) Integer ano, Model model) {
		LocalDate hoje = LocalDate.now();
		int mesFiltro = (mes != null) ? mes : hoje.getMonthValue();
		int anoFiltro = (ano != null) ? ano : hoje.getYear();

		model.addAttribute("mes", mesFiltro);
		model.addAttribute("ano", anoFiltro);
		model.addAttribute("totalFaturamento", atendimentoService.getFaturamentoMes(mesFiltro, anoFiltro));
		return "faturamento";
	}

}
