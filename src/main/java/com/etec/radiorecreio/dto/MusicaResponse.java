package com.etec.radiorecreio.dto;

import com.etec.radiorecreio.domain.MusicaRecreio;

public record MusicaResponse(
        Long id,
        String titulo,
        String artista,
        String linkPlataforma,
        Integer duracaoSegundos,
        Integer totalVotos,
        String status
) {
    public static MusicaResponse fromEntity(MusicaRecreio musica) {
        return new MusicaResponse(
                musica.getId(),
                musica.getTitulo(),
                musica.getArtista(),
                musica.getLinkPlataforma(),
                musica.getDuracaoSegundos(),
                musica.getTotalVotos(),
                musica.getStatus()
        );
    }
}
