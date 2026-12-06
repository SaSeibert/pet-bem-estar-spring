package br.edu.ifrs.petbemestar.web;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// Arquivo maior que o limite do application.properties e barrado antes de chegar
// no controller; aqui transformamos isso numa mensagem amigavel no mural
@ControllerAdvice
public class UploadExceptionHandler {

	@ExceptionHandler(MaxUploadSizeExceededException.class)
	public String arquivoGrandeDemais(RedirectAttributes atributos) {
		atributos.addFlashAttribute("erro", "A imagem é grande demais. O tamanho máximo é 5MB.");
		return "redirect:/paginas/mural";
	}

}
