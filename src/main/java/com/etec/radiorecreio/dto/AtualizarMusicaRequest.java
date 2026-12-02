package com.etec.radiorecreio.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

public record AtualizarMusicaRequest(
        @Pattern(regexp = ".*\\S.*", message = "Quando informado, o título não pode ficar em branco.")
        @Size(max = 150, message = "O título deve ter no máximo 150 caracteres.")
        String titulo,

        @Pattern(regexp = ".*\\S.*", message = "Quando informado, o link não pode ficar em branco.")
        @URL(message = "Informe um link válido da plataforma.")
        @Size(max = 500, message = "O link deve ter no máximo 500 caracteres.")
        String linkPlataforma
) {
}
