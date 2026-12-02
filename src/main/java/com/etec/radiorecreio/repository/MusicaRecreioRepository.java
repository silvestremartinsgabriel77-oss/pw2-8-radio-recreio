package com.etec.radiorecreio.repository;

import com.etec.radiorecreio.domain.MusicaRecreio;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MusicaRecreioRepository extends JpaRepository<MusicaRecreio, Long> {

    // Serializa alterações/votos da mesma música para evitar perda de votos simultâneos.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT musica FROM MusicaRecreio musica WHERE musica.id = :id")
    Optional<MusicaRecreio> buscarPorIdParaAtualizacao(@Param("id") Long id);
}
