package com.etec.radiorecreio.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "musicas_recreio")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MusicaRecreio {

    public static final String EM_VOTACAO = "EM_VOTACAO";
    public static final String APROVADA_TOCAR = "APROVADA_TOCAR";
    public static final String REJEITADA = "REJEITADA";
    public static final int META_VOTOS = 15;
    public static final int DURACAO_MAXIMA_SEGUNDOS = 300;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(nullable = false, length = 120)
    private String artista;

    @Column(name = "link_plataforma", nullable = false, length = 500)
    private String linkPlataforma;

    @Column(name = "duracao_segundos", nullable = false)
    private Integer duracaoSegundos;

    @Column(name = "total_votos", nullable = false)
    private Integer totalVotos;

    @Column(nullable = false, length = 20)
    private String status;

    public MusicaRecreio(String titulo, String artista, String linkPlataforma, Integer duracaoSegundos) {
        this.titulo = titulo;
        this.artista = artista;
        this.linkPlataforma = linkPlataforma;
        this.duracaoSegundos = duracaoSegundos;
        this.totalVotos = 0;
        this.status = EM_VOTACAO;
    }

    public void atualizarDados(String novoTitulo, String novoLinkPlataforma) {
        if (novoTitulo != null) {
            this.titulo = novoTitulo;
        }
        if (novoLinkPlataforma != null) {
            this.linkPlataforma = novoLinkPlataforma;
        }
    }

    public void registrarVoto() {
        this.totalVotos++;
        if (this.totalVotos >= META_VOTOS) {
            this.status = APROVADA_TOCAR;
        }
    }
}
