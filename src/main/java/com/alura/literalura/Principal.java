package com.alura.literalura;

import com.alura.literalura.dto.DadosAutor;
import com.alura.literalura.dto.DadosLivro;
import com.alura.literalura.dto.ResultadoBusca;
import com.alura.literalura.model.Autor;
import com.alura.literalura.model.Livro;
import com.alura.literalura.repository.AutorRepository;
import com.alura.literalura.repository.LivroRepository;
import com.alura.literalura.service.ConsumoApi;
import com.alura.literalura.service.ConverteDados;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.InputMismatchException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.stream.Collectors;

@Component
public class Principal implements CommandLineRunner {

    private final String URL_BASE = "https://gutendex.com/books/";
    private ConsumoApi consumoApi = new ConsumoApi();
    private ConverteDados conversor = new ConverteDados();
    private Scanner teclado = new Scanner(System.in);

    @Autowired
    private LivroRepository livroRepository;

    @Autowired
    private AutorRepository autorRepository;

    @Override
    public void run(String... args) throws Exception {
        var opcao = -1;
        while (opcao != 0) {
            var menu = """
                    ----------------------------------------
                    Escolha o número da opção desejada:
                    1 - Buscar livro pelo título
                    2 - Listar livros registrados
                    3 - Listar autores registrados
                    4 - Listar autores vivos em um determinado ano
                    5 - Listar livros em um determinado idioma
                    0 - Sair
                    ----------------------------------------
                    """;
            System.out.println(menu);
            try {
                opcao = teclado.nextInt();
                teclado.nextLine();

                switch (opcao) {
                    case 1:
                        buscarLivroPorTitulo();
                        break;
                    case 2:
                        listarLivrosRegistrados();
                        break;
                    case 3:
                        listarAutoresRegistrados();
                        break;
                    case 4:
                        listarAutoresVivosNoAno();
                        break;
                    case 5:
                        listarLivrosPorIdioma();
                        break;
                    case 0:
                        System.out.println("Saindo da aplicação. Até logo!");
                        break;
                    default:
                        System.out.println("Opção inválida. Por favor, escolha uma opção entre 0 e 5.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Entrada inválida. Por favor, digite um número.");
                teclado.next();
            }
        }
    }

    private void buscarLivroPorTitulo() {
        System.out.println("Digite o título do livro que deseja buscar:");
        var tituloLivro = teclado.nextLine();
        var json = consumoApi.obterDados(URL_BASE + "?search=" + tituloLivro.replace(" ", "+"));

        if (json == null) {
            System.out.println("Nenhum livro encontrado com este título na Gutendex API.");
            return;
        }

        ResultadoBusca resultado = conversor.obterDados(json, ResultadoBusca.class);

        if (resultado != null && !resultado.resultados().isEmpty()) {
            DadosLivro dadosLivro = resultado.resultados().get(0);
            Livro livro = new Livro(dadosLivro);

            Optional<Livro> livroExistente = livroRepository.findByTituloContainsIgnoreCase(livro.getTitulo());

            if (livroExistente.isPresent()) {
                System.out.println("Livro já cadastrado no banco de dados:\n" + livroExistente.get());
            } else {
                if (dadosLivro.autores() != null && !dadosLivro.autores().isEmpty()) {
                    DadosAutor dadosAutor = dadosLivro.autores().get(0);
                    Autor autor = new Autor(dadosAutor);

                    Optional<Autor> autorExistente = autorRepository.findByNomeContainsIgnoreCase(autor.getNome());

                    if (autorExistente.isPresent()) {
                        autor = autorExistente.get();
                    } else {
                        autorRepository.save(autor);
                    }
                    livro.setAutor(autor);
                } else {
                    System.out.println("Autor não encontrado para o livro.");
                }

                livroRepository.save(livro);
                System.out.println("Livro salvo com sucesso!\n" + livro);
            }
        } else {
            System.out.println("Nenhum livro encontrado com este título na Gutendex API.");
        }
    }

    private void listarLivrosRegistrados() {
        List<Livro> livros = livroRepository.findAll();
        if (livros.isEmpty()) {
            System.out.println("Nenhum livro registrado ainda.");
        } else {
            livros.forEach(System.out::println);
        }
    }

    private void listarAutoresRegistrados() {
        List<Autor> autores = autorRepository.findAll();
        if (autores.isEmpty()) {
            System.out.println("Nenhum autor registrado ainda.");
        } else {
            autores.forEach(System.out::println);
        }
    }

    private void listarAutoresVivosNoAno() {
        System.out.println("Digite o ano para buscar autores vivos:");
        try {
            var ano = teclado.nextInt();
            teclado.nextLine();

            List<Autor> autoresVivos = autorRepository.buscarAutoresVivosNoAno(ano);
            if (autoresVivos.isEmpty()) {
                System.out.println("Nenhum autor vivo encontrado no ano " + ano + ".");
            } else {
                autoresVivos.forEach(System.out::println);
            }
        } catch (InputMismatchException e) {
            System.out.println("Entrada inválida. Por favor, digite um ano válido (número inteiro).");
            teclado.next();
        }
    }

    private void listarLivrosPorIdioma() {
        System.out.println("Escolha o idioma para buscar livros:");
        System.out.println("pt - Português");
        System.out.println("en - Inglês");
        System.out.println("es - Espanhol");
        System.out.println("fr - Francês");
        System.out.println("Outros (digite o código do idioma, ex: 'fi' para Finlandês)");
        var idioma = teclado.nextLine().trim().toLowerCase();

        List<Livro> livrosPorIdioma = livroRepository.findByIdioma(idioma);
        if (livrosPorIdioma.isEmpty()) {
            System.out.println("Nenhum livro encontrado para o idioma '" + idioma + "'.");
        } else {
            livrosPorIdioma.forEach(System.out::println);
        }
    }
}