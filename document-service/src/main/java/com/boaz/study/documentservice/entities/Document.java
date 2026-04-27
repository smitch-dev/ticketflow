package com.boaz.study.documentservice.entities;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fileName;    // Nom d'origine (ex: rapport.pdf)
    private String fileType;    // type (ex: application/pdf)
    private Long fileSize;      // Taille en octets

    @Column(unique = true)
    private String minioKey;    // Le nom unique du fichier dans le bucket MinIO

    private LocalDateTime uploadedAt;
}