package com.etec.radiorecreio.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

public record CriarMusicaRequest(
        @NotBlank(message = "O título é obrigatório.")
        @Size(max = 150, message = "O título deve ter no máximo 150 caracteres.")
        String titulo,

        @NotBlank(message = "O nome do artista é obrigatório.")
        @Size(max = 120, message = "O nome do artista deve ter no máximo 120 caracteres.")
        String artista,

        @NotBlank(message = "O link da plataforma é obrigatório.")
        @URL(message = "Informe um link válido da plataforma.")
        @Size(max = 500, message = "O link deve ter no máximo 500 caracteres.")
        String linkPlataforma,

        @NotNull(message = "A duração da música é obrigatória.")
        @Min(value = 1, message = "A duração deve ser de pelo menos 1 segundo.")
        @Max(value = 300, message = "A música não pode exceder 300 segundos (5 minutos).")
        Integer duracaoSegundos
) {
}
