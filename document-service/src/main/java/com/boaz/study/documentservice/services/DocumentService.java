package com.boaz.study.documentservice.services;

import com.boaz.study.documentservice.dtos.DocumentResponse;
import com.boaz.study.documentservice.entities.Document;
import com.boaz.study.documentservice.repositories.DocumentRepository;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.http.Method;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final MinioClient minioClient;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${minio.bucket-name}")
    private String bucketName;


    // DOC-OOO Liste completes des documents
    public List<DocumentResponse> getAllDocuments() {
        log.info("Récupération de la liste de tous les documents");
        return documentRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // DOC-001 & DOC-005 : Upload vers MinIO et stockage effectif
    public DocumentResponse uploadDocument(MultipartFile file) throws Exception {
        String minioKey = UUID.randomUUID() + "_" + file.getOriginalFilename();

        // 1. Upload vers MinIO
        minioClient.putObject(
                PutObjectArgs.builder()
                        .bucket(bucketName)
                        .object(minioKey)
                        .stream(file.getInputStream(), file.getSize(), -1)
                        .contentType(file.getContentType())
                        .build()
        );

        // 2. Sauvegarde des métadonnées en base
        Document document = Document.builder()
                .fileName(file.getOriginalFilename())
                .fileType(file.getContentType())
                .fileSize(file.getSize())
                .minioKey(minioKey)
                .uploadedAt(LocalDateTime.now())
                .build();

        Document savedDoc = documentRepository.save(document);

        // 3. DOC-004 : Publication de l'événement Kafka
        kafkaTemplate.send("document.uploaded", savedDoc.getId());
        log.info("Document {} uploadé et événement envoyé sur Kafka", savedDoc.getId());

        return mapToResponse(savedDoc);
    }

    // DOC-002 : Récupérer les métadonnées
    public DocumentResponse getMetadata(Long id) {
        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Document non trouvé"));
        return mapToResponse(document);
    }

    // DOC-003 : URL présignée (valable 5 minutes)
    public String generatePresignedUrl(Long id) throws Exception {
        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Document non trouvé"));

        return minioClient.getPresignedObjectUrl(
                GetPresignedObjectUrlArgs.builder()
                        .method(Method.GET)
                        .bucket(bucketName)
                        .object(document.getMinioKey())
                        .expiry(5, TimeUnit.MINUTES)
                        .build()
        );
    }

    private DocumentResponse mapToResponse(Document doc) {
        return DocumentResponse.builder()
                .id(doc.getId())
                .fileName(doc.getFileName())
                .fileType(doc.getFileType())
                .fileSize(doc.getFileSize())
                .uploadedAt(doc.getUploadedAt())
                .build();
    }
}