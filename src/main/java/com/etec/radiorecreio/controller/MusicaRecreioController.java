package com.etec.radiorecreio.controller;

import com.etec.radiorecreio.dto.AtualizarMusicaRequest;
import com.etec.radiorecreio.dto.CriarMusicaRequest;
import com.etec.radiorecreio.dto.MusicaResponse;
import com.etec.radiorecreio.service.MusicaRecreioService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import java.net.URI;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/musicas-recreio")
@RequiredArgsConstructor
public class MusicaRecreioController {

    private final MusicaRecreioService service;

    @GetMapping
    public ResponseEntity<List<MusicaResponse>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MusicaResponse> buscarPorId(@PathVariable @Positive Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<MusicaResponse> cadastrar(@Valid @RequestBody CriarMusicaRequest request) {
        MusicaResponse criada = service.cadastrar(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(criada.id())
                .toUri();
        return ResponseEntity.created(location).body(criada);
    }

    @PutMapping("/{id}")
    public ResponseEntity<MusicaResponse> atualizar(
            @PathVariable @Positive Long id,
            @Valid @RequestBody AtualizarMusicaRequest request
    ) {
        return ResponseEntity.ok(service.atualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable @Positive Long id) {
        service.remover(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/votar")
    public ResponseEntity<MusicaResponse> votar(@PathVariable @Positive Long id) {
        return ResponseEntity.ok(service.votar(id));
    }
}
