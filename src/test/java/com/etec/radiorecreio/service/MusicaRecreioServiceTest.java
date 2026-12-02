package com.etec.radiorecreio.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.etec.radiorecreio.domain.MusicaRecreio;
import com.etec.radiorecreio.dto.AtualizarMusicaRequest;
import com.etec.radiorecreio.dto.CriarMusicaRequest;
import com.etec.radiorecreio.exception.RegraNegocioException;
import com.etec.radiorecreio.exception.SolicitacaoInvalidaException;
import com.etec.radiorecreio.repository.MusicaRecreioRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MusicaRecreioServiceTest {

    @Mock
    private MusicaRecreioRepository repository;

    @InjectMocks
    private MusicaRecreioService service;

    private MusicaRecreio musica;

    @BeforeEach
    void preparar() {
        musica = new MusicaRecreio(
                "Música de teste", "Artista de teste", "https://open.spotify.com/track/exemplo", 210
        );
    }

    @Test
    void deveCadastrarMusicaComZeroVotosEStatusEmVotacao() {
        when(repository.save(any(MusicaRecreio.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        var resposta = service.cadastrar(new CriarMusicaRequest(
                "Música nova", "Artista", "https://open.spotify.com/track/abc", 180
        ));

        assertEquals(0, resposta.totalVotos());
        assertEquals(MusicaRecreio.EM_VOTACAO, resposta.status());
        verify(repository).save(any(MusicaRecreio.class));
    }

    @Test
    void naoDeveCadastrarMusicaComMaisDeCincoMinutos() {
        assertThrows(SolicitacaoInvalidaException.class, () -> service.cadastrar(
                new CriarMusicaRequest("Música", "Artista", "https://example.com/musica", 301)
        ));
        verify(repository, never()).save(any(MusicaRecreio.class));
    }

    @Test
    void deveIncrementarVotoSemAprovarAntesDaMeta() {
        for (int i = 0; i < 12; i++) {
            musica.registrarVoto();
        }
        when(repository.buscarPorIdParaAtualizacao(1L)).thenReturn(Optional.of(musica));
        when(repository.save(any(MusicaRecreio.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        var resposta = service.votar(1L);

        assertEquals(13, resposta.totalVotos());
        assertEquals(MusicaRecreio.EM_VOTACAO, resposta.status());
    }

    @Test
    void deveAprovarAutomaticamenteAoAtingirQuinzeVotos() {
        for (int i = 0; i < 14; i++) {
            musica.registrarVoto();
        }
        when(repository.buscarPorIdParaAtualizacao(1L)).thenReturn(Optional.of(musica));
        when(repository.save(any(MusicaRecreio.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        var resposta = service.votar(1L);

        assertEquals(15, resposta.totalVotos());
        assertEquals(MusicaRecreio.APROVADA_TOCAR, resposta.status());
    }

    @Test
    void naoDevePermitirVotoEmMusicaJaAprovada() {
        for (int i = 0; i < 15; i++) {
            musica.registrarVoto();
        }
        when(repository.buscarPorIdParaAtualizacao(1L)).thenReturn(Optional.of(musica));

        assertThrows(RegraNegocioException.class, () -> service.votar(1L));
        verify(repository, never()).save(any(MusicaRecreio.class));
    }

    @Test
    void devePermitirAtualizacaoEnquantoMusicaEstiverEmVotacao() {
        when(repository.buscarPorIdParaAtualizacao(1L)).thenReturn(Optional.of(musica));
        when(repository.save(any(MusicaRecreio.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        var resposta = service.atualizar(1L, new AtualizarMusicaRequest("Título corrigido", null));

        assertEquals("Título corrigido", resposta.titulo());
    }

    @Test
    void naoDevePermitirEdicaoDepoisDaAprovacao() {
        for (int i = 0; i < 15; i++) {
            musica.registrarVoto();
        }
        when(repository.buscarPorIdParaAtualizacao(1L)).thenReturn(Optional.of(musica));

        assertThrows(RegraNegocioException.class, () ->
                service.atualizar(1L, new AtualizarMusicaRequest("Outro título", null))
        );
        verify(repository, never()).save(any(MusicaRecreio.class));
    }
}
