package com.etec.radiorecreio.service;

import com.etec.radiorecreio.domain.MusicaRecreio;
import com.etec.radiorecreio.dto.AtualizarMusicaRequest;
import com.etec.radiorecreio.dto.CriarMusicaRequest;
import com.etec.radiorecreio.dto.MusicaResponse;
import com.etec.radiorecreio.exception.RecursoNaoEncontradoException;
import com.etec.radiorecreio.exception.RegraNegocioException;
import com.etec.radiorecreio.exception.SolicitacaoInvalidaException;
import com.etec.radiorecreio.repository.MusicaRecreioRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MusicaRecreioService {

    private final MusicaRecreioRepository repository;

    @Transactional(readOnly = true)
    public List<MusicaResponse> listar() {
        return repository.findAll().stream()
                .map(MusicaResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public MusicaResponse buscarPorId(Long id) {
        MusicaRecreio musica = repository.findById(id)
                .orElseThrow(() -> musicaNaoEncontrada(id));
        return MusicaResponse.fromEntity(musica);
    }

    @Transactional
    public MusicaResponse cadastrar(CriarMusicaRequest request) {
        // A validação do DTO protege a API; esta checagem também protege a regra na camada de serviço.
        if (request.duracaoSegundos() == null
                || request.duracaoSegundos() < 1
                || request.duracaoSegundos() > MusicaRecreio.DURACAO_MAXIMA_SEGUNDOS) {
            throw new SolicitacaoInvalidaException(
                    "A duração deve ser de 1 a 300 segundos (no máximo 5 minutos)."
            );
        }

        MusicaRecreio musica = new MusicaRecreio(
                request.titulo().trim(),
                request.artista().trim(),
                request.linkPlataforma().trim(),
                request.duracaoSegundos()
        );
        return MusicaResponse.fromEntity(repository.save(musica));
    }

    @Transactional
    public MusicaResponse atualizar(Long id, AtualizarMusicaRequest request) {
        if (request.titulo() == null && request.linkPlataforma() == null) {
            throw new SolicitacaoInvalidaException("Informe um título ou um link para atualizar.");
        }

        MusicaRecreio musica = buscarParaAlteracao(id);
        exigirVotacaoAberta(musica, "A música só pode ser editada enquanto estiver em votação.");
        musica.atualizarDados(
                request.titulo() == null ? null : request.titulo().trim(),
                request.linkPlataforma() == null ? null : request.linkPlataforma().trim()
        );
        return MusicaResponse.fromEntity(repository.save(musica));
    }

    @Transactional
    public void remover(Long id) {
        MusicaRecreio musica = buscarParaAlteracao(id);
        repository.delete(musica);
    }

    @Transactional
    public MusicaResponse votar(Long id) {
        MusicaRecreio musica = buscarParaAlteracao(id);
        exigirVotacaoAberta(musica, "Apenas músicas com votação ativa podem receber votos.");
        musica.registrarVoto();
        return MusicaResponse.fromEntity(repository.save(musica));
    }

    private MusicaRecreio buscarParaAlteracao(Long id) {
        return repository.buscarPorIdParaAtualizacao(id)
                .orElseThrow(() -> musicaNaoEncontrada(id));
    }

    private void exigirVotacaoAberta(MusicaRecreio musica, String mensagem) {
        if (!MusicaRecreio.EM_VOTACAO.equals(musica.getStatus())) {
            throw new RegraNegocioException(mensagem);
        }
    }

    private RecursoNaoEncontradoException musicaNaoEncontrada(Long id) {
        return new RecursoNaoEncontradoException("Música de ID " + id + " não encontrada.");
    }
}
