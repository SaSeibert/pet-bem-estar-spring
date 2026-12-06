package br.edu.ifrs.petbemestar.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import br.edu.ifrs.petbemestar.dao.FotoDAO;
import br.edu.ifrs.petbemestar.dao.PetDAO;
import br.edu.ifrs.petbemestar.dominio.Foto;
import br.edu.ifrs.petbemestar.dominio.Pet;

@Service
public class FotoService {

	private static final int TAMANHO_MAX_DESCRICAO = 100;

	// Tipos de imagem aceitos -> extensao usada no arquivo salvo
	private static final Map<String, String> TIPOS_PERMITIDOS = Map.of(
			"image/jpeg", ".jpg",
			"image/png", ".png",
			"image/webp", ".webp",
			"image/gif", ".gif");

	private final FotoDAO fotoDAO;
	private final PetDAO petDAO;
	private final Path pastaUploads;

	public FotoService(FotoDAO fotoDAO, PetDAO petDAO,
			@Value("${petbemestar.uploads.dir:uploads}") String pastaUploads) {
		this.fotoDAO = fotoDAO;
		this.petDAO = petDAO;
		this.pastaUploads = Paths.get(pastaUploads).toAbsolutePath().normalize();
	}

	public List<Foto> listarTodas() {
		return fotoDAO.listarTodas();
	}

	public void salvar(MultipartFile arquivo, String descricao, Long petId) {
		if (petId == null) {
			throw new RegraDeNegocioException("Selecione o pet da foto.");
		}
		Pet pet = petDAO.buscarPorId(petId);
		if (pet == null) {
			throw new RegraDeNegocioException("Pet não encontrado no sistema.");
		}

		if (descricao == null || descricao.isBlank()) {
			throw new RegraDeNegocioException("A descrição da foto é obrigatória.");
		}
		descricao = descricao.trim();
		if (descricao.length() > TAMANHO_MAX_DESCRICAO) {
			throw new RegraDeNegocioException("A descrição deve ter no máximo " + TAMANHO_MAX_DESCRICAO + " caracteres.");
		}

		if (arquivo == null || arquivo.isEmpty()) {
			throw new RegraDeNegocioException("Selecione uma imagem para enviar.");
		}
		String extensao = TIPOS_PERMITIDOS.get(arquivo.getContentType());
		if (extensao == null) {
			throw new RegraDeNegocioException("Formato de imagem não permitido. Use JPG, PNG, WEBP ou GIF.");
		}

		// Nome gerado: nunca usamos o nome original (evita repeticao e caminhos maliciosos)
		String nomeArquivo = UUID.randomUUID() + extensao;
		try (InputStream entrada = arquivo.getInputStream()) {
			Files.createDirectories(pastaUploads);
			Files.copy(entrada, pastaUploads.resolve(nomeArquivo), StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			throw new RegraDeNegocioException("Não foi possível salvar a imagem.");
		}

		Foto foto = new Foto();
		foto.setDescricao(descricao);
		foto.setNomeArquivo(nomeArquivo);
		foto.setPet(pet);
		foto.setDataEnvio(LocalDateTime.now());
		try {
			fotoDAO.salvar(foto);
		} catch (RuntimeException e) {
			apagarArquivo(nomeArquivo); // nao deixa arquivo sem registro no banco
			throw e;
		}
	}

	public void remover(Long id) {
		Foto foto = fotoDAO.buscarPorId(id);
		if (foto == null) {
			throw new RegraDeNegocioException("Foto não encontrada.");
		}
		fotoDAO.remover(id);
		apagarArquivo(foto.getNomeArquivo());
	}

	// Usado quando o pet e removido: apaga todas as fotos dele (registros e arquivos)
	public void removerPorPet(Long idPet) {
		for (Foto foto : fotoDAO.buscarPorPet(idPet)) {
			fotoDAO.remover(foto.getId());
			apagarArquivo(foto.getNomeArquivo());
		}
	}

	private void apagarArquivo(String nomeArquivo) {
		if (nomeArquivo == null) {
			return;
		}
		try {
			Files.deleteIfExists(pastaUploads.resolve(nomeArquivo));
		} catch (IOException e) {
			// O registro ja foi removido; um arquivo orfao na pasta nao quebra o sistema
		}
	}

}
