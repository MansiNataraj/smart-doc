package com.example.smart_doc.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.example.smart_doc.model.DocumentEntity;
import com.example.smart_doc.repository.DocumentRepository;

class DocumentMetadataServiceTest {

    private final DocumentRepository repository = mock(DocumentRepository.class);
    private final DocumentMetadataService service = new DocumentMetadataService(repository);

    @Test
    void existsReflectsRepositoryLookup() {
        when(repository.findByDocumentName("a.pdf")).thenReturn(Optional.of(new DocumentEntity("a.pdf", null)));
        when(repository.findByDocumentName("b.pdf")).thenReturn(Optional.empty());

        assertTrue(service.exists("a.pdf"));
        assertFalse(service.exists("b.pdf"));
    }

    @Test
    void saveOrUpdateCreatesNewDocumentWithTimestamp() {
        when(repository.findByDocumentName("new.pdf")).thenReturn(Optional.empty());
        when(repository.save(any(DocumentEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        DocumentEntity saved = service.saveOrUpdate("new.pdf");

        assertEquals("new.pdf", saved.getDocumentName());
        assertNotNull(saved.getUploadedAt());
    }

    @Test
    void saveOrUpdateRefreshesTimestampOfExistingDocument() {
        DocumentEntity existing = new DocumentEntity("old.pdf", LocalDateTime.of(2020, 1, 1, 0, 0));
        when(repository.findByDocumentName("old.pdf")).thenReturn(Optional.of(existing));
        when(repository.save(any(DocumentEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        DocumentEntity saved = service.saveOrUpdate("old.pdf");

        assertTrue(saved.getUploadedAt().isAfter(LocalDateTime.of(2020, 1, 1, 0, 0)));
    }

    @Test
    void listAllReturnsRepositoryOrder() {
        DocumentEntity first = new DocumentEntity("x.pdf", LocalDateTime.now());
        when(repository.findAllByOrderByUploadedAtDesc()).thenReturn(List.of(first));

        assertEquals(List.of(first), service.listAll());
    }

    @Test
    void deleteRemovesExistingRowOnly() {
        DocumentEntity existing = new DocumentEntity("a.pdf", LocalDateTime.now());
        when(repository.findByDocumentName("a.pdf")).thenReturn(Optional.of(existing));
        when(repository.findByDocumentName("missing.pdf")).thenReturn(Optional.empty());

        service.deleteByDocumentName("a.pdf");
        service.deleteByDocumentName("missing.pdf");

        verify(repository).delete(existing);
        verify(repository, times(1)).delete(any(DocumentEntity.class));
    }
}
