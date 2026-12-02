IF OBJECT_ID(N'dbo.musicas_recreio', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.musicas_recreio (
        id BIGINT IDENTITY(1,1) NOT NULL,
        titulo VARCHAR(150) NOT NULL,
        artista VARCHAR(120) NOT NULL,
        link_plataforma VARCHAR(500) NOT NULL,
        duracao_segundos INT NOT NULL,
        total_votos INT NOT NULL CONSTRAINT DF_musicas_recreio_total_votos DEFAULT (0),
        status VARCHAR(20) NOT NULL CONSTRAINT DF_musicas_recreio_status DEFAULT ('EM_VOTACAO'),
        CONSTRAINT PK_musicas_recreio PRIMARY KEY (id),
        CONSTRAINT CK_musicas_recreio_duracao CHECK (duracao_segundos BETWEEN 1 AND 300),
        CONSTRAINT CK_musicas_recreio_total_votos CHECK (total_votos >= 0),
        CONSTRAINT CK_musicas_recreio_status CHECK (status IN ('EM_VOTACAO', 'APROVADA_TOCAR', 'REJEITADA'))
    );
END;
