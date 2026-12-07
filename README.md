# Sistema Pet Bem-Estar

Aplicação desenvolvida como requisito da disciplina de Programação para Web I (N3). O sistema tem como objetivo o cadastro e gerenciamento de tutores (clientes) e seus animais de estimação, contando com controle de acesso e autenticação de usuários.

## Configuração do Banco de Dados

O projeto utiliza o SGBD MySQL. O banco de dados configurado na aplicação é: `springpet`

## Passo a Passo para Execução

1. Crie previamente o schema `springpet` no seu servidor MySQL.
2. Abra o terminal na pasta raiz do projeto e inicie a aplicação com o comando: `./mvnw spring-boot:run` (ou `.\mvnw.cmd spring-boot:run` caso esteja no Windows).
3. Com o servidor rodando, acesse no navegador: `http://localhost:8080/login`.

## Funcionalidades Implementadas (Etapa N3)

1. **Camada de Serviço:** Criação das classes `AtendimentoService` e `FotoService`, somando-se a `TutorService` e `PetService`. Os controllers agora apenas repassam as requisições para os serviços, que são os únicos responsáveis por se comunicar com os DAOs. Erros de regra de negócio são lançados como `RegraDeNegocioException` e exibidos como aviso na própria tela.
2. **Validação de Exclusão:** O sistema bloqueia a remoção de tutores que possuam animais vinculados e de animais que possuam atendimentos registrados. Nesses casos, o `TutorService` ou o `PetService` dispara uma `RegraDeNegocioException` exibindo um aviso amigável na tela de listagem.
3. **Pets de Cada Tutor:** Ao clicar no nome do tutor, é exibida a página com seus dados (email e telefone) e a lista de seus animais (consulta JPQL ordenada por nome). Nela é possível cadastrar um novo pet, já vinculado ao tutor, além de editar e remover; todas as ações retornam para a lista do mesmo tutor.
4. **Atendimentos:** Criação da entidade `Atendimento` e dos enums `TipoAtendimento` (Banho, Tosa, Banho e Tosa, Consulta) e `SituacaoAgendamento` (Marcado, Realizado, Desmarcado, Faltou). O `AtendimentoService` valida que consultas só podem ser marcadas às terças, quintas e sábados, e exige um intervalo mínimo de 30 minutos entre atendimentos (desconsiderando os desmarcados).
5. **Agenda:** Página acessível pelo cabeçalho com o histórico geral de atendimentos de todos os pets, do mais recente ao mais antigo, exibindo data e hora, tipo, situação, pet e tutor, com opções de marcar, editar e remover atendimentos.
6. **Histórico do Pet:** Ao clicar no nome de um pet, é exibido o histórico de atendimentos daquele animal, com um botão para marcar um novo atendimento já com o pet selecionado. Ao salvar, editar ou remover, o usuário retorna ao histórico do pet.
7. **Faturamento Mensal:** Página que soma o valor dos atendimentos com situação Realizado no mês e ano escolhidos (por padrão, o mês atual), utilizando consulta JPQL com `SUM` no DAO.
8. **Mural da Fofura:** Galeria de fotos dos pets, em que cada foto possui uma descrição curta e é vinculada a um animal. O `FotoService` aceita apenas imagens JPG, PNG, WEBP ou GIF de até 5MB e salva os arquivos em disco com nome gerado (UUID), guardando no banco apenas a referência. A remoção apaga o registro e o arquivo, e as fotos de um pet são excluídas automaticamente junto com ele.

## Tecnologias Utilizadas

* Java 17 / Spring Boot
* Spring Data JPA
* Thymeleaf
* MySQL
* HTML / CSS
