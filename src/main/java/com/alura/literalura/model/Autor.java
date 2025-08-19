package com.alura.literalura.model;

import com.alura.literalura.dto.DadosAutor;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Entity
@Table(name = "autores")
public class Autor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String nome;
    private Integer anoNascimento;
    private Integer anoFalecimento;

    @OneToMany(mappedBy = "autor", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<Livro> livros = new ArrayList<>();

    public Autor() {}

    // Este é o construtor que o erro aponta. Ele precisa receber um objeto DadosAutor
    public Autor(DadosAutor dadosAutor) {
        this.nome = dadosAutor.nome();
        this.anoNascimento = dadosAutor.anoNascimento();
        this.anoFalecimento = dadosAutor.anoFalecimento();
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public Integer getAnoNascimento() { return anoNascimento; }
    public void setAnoNascimento(Integer anoNascimento) { this.anoNascimento = anoNascimento; }
    public Integer getAnoFalecimento() { return anoFalecimento; }
    public void setAnoFalecimento(Integer anoFalecimento) { this.anoFalecimento = anoFalecimento; }
    public List<Livro> getLivros() { return livros; }
    public void setLivros(List<Livro> livros) { this.livros = livros; }

    @Override
    public String toString() {
        String livrosDoAutor = livros.isEmpty() ? "Nenhum livro cadastrado" :
                livros.stream()
                        .map(Livro::getTitulo)
                        .collect(Collectors.joining(", "));

        return String.format(
                "----- AUTOR -----\n" +
                        "Nome: %s\n" +
                        "Ano de Nascimento: %s\n" +
                        "Ano de Falecimento: %s\n" +
                        "Livros: %s\n" +
                        "-----------------\n",
                nome,
                anoNascimento != null ? anoNascimento : "N/A",
                anoFalecimento != null ? anoFalecimento : "N/A",
                livrosDoAutor
        );
    }
}