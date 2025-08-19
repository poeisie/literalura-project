package com.alura.literalura.model;

import com.alura.literalura.dto.DadosLivro;
import jakarta.persistence.*;
import java.util.stream.Collectors;

@Entity
@Table(name = "livros")
public class Livro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String titulo;
    private String idioma;
    private String urlImagem;
    private Integer numeroDownloads;

    @ManyToOne(cascade = CascadeType.MERGE)
    private Autor autor;

    public Livro() {}

    public Livro(DadosLivro dadosLivro) {
        this.titulo = dadosLivro.titulo();
        this.idioma = dadosLivro.idiomas() != null && !dadosLivro.idiomas().isEmpty() ? dadosLivro.idiomas().get(0) : "N/A";
        this.urlImagem = dadosLivro.formats() != null && dadosLivro.formats().get("image/jpeg") != null ? dadosLivro.formats().get("image/jpeg") : "N/A";
        this.numeroDownloads = dadosLivro.numeroDownloads();
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getIdioma() { return idioma; }
    public void setIdioma(String idioma) { this.idioma = idioma; }
    public String getUrlImagem() { return urlImagem; }
    public void setUrlImagem(String urlImagem) { this.urlImagem = urlImagem; }
    public Integer getNumeroDownloads() { return numeroDownloads; }
    public void setNumeroDownloads(Integer numeroDownloads) { this.numeroDownloads = numeroDownloads; }
    public Autor getAutor() { return autor; }
    public void setAutor(Autor autor) { this.autor = autor; }

    @Override
    public String toString() {
        String nomeAutor = (autor != null) ? autor.getNome() : "Autor desconhecido";
        String anoNascimentoAutor = (autor != null && autor.getAnoNascimento() != null) ? String.valueOf(autor.getAnoNascimento()) : "N/A";
        String anoFalecimentoAutor = (autor != null && autor.getAnoFalecimento() != null) ? String.valueOf(autor.getAnoFalecimento()) : "N/A";

        return String.format(
                "----- LIVRO -----\n" +
                        "Título: %s\n" +
                        "Autor: %s\n" +
                        "Ano de Nascimento do Autor: %s\n" +
                        "Ano de Falecimento do Autor: %s\n" +
                        "Idioma: %s\n" +
                        "Número de Downloads: %d\n" +
                        "-----------------\n",
                titulo,
                nomeAutor,
                anoNascimentoAutor,
                anoFalecimentoAutor,
                idioma,
                numeroDownloads
        );
    }
}