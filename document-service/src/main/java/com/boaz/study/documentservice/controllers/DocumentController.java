package com.boaz.study.documentservice.controllers;

import com.boaz.study.documentservice.dtos.DocumentResponse;
import com.boaz.study.documentservice.services.DocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;

    // DOC-001 : Upload d'un fichier avec scope spécifique
    @PostMapping("/upload")
    @PreAuthorize("hasAuthority('SCOPE_document:upload')")
    public ResponseEntity<DocumentResponse> upload(@RequestParam("file") MultipartFile file) throws Exception {
        return ResponseEntity.status(201).body(documentService.uploadDocument(file));
    }

    // DOC-002 : Récupérer les métadonnées
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('SCOPE_document:read')")
    public ResponseEntity<DocumentResponse> getMetadata(@PathVariable Long id) {
        return ResponseEntity.ok(documentService.getMetadata(id));
    }

    // DOC-003 : Obtenir l'URL présignée pour le téléchargement
    @GetMapping("/{id}/download")
    @PreAuthorize("hasAuthority('SCOPE_document:download')")
    public ResponseEntity<Map<String, String>> getDownloadUrl(@PathVariable Long id) throws Exception {
        String url = documentService.generatePresignedUrl(id);
        // je prefere renvoyer l'URL dans un objet JSON pour que ce soit propre côté client
        return ResponseEntity.ok(Map.of("url", url));
    }

    // DOC-000  liste complete des documents upload
    @GetMapping
    @PreAuthorize("hasAuthority('SCOPE_document:read')")
    public ResponseEntity<List<DocumentResponse>> getAll() {
        return ResponseEntity.ok(documentService.getAllDocuments());
    }
}