package com.springAi.project.service;

import com.springAi.project.config.RagProperties;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@Service
public class DocumentIngestionService {

    private final VectorStore vectorStore;
    private final RagProperties ragProperties;

    public DocumentIngestionService(VectorStore vectorStore, RagProperties ragProperties) {
        this.vectorStore = vectorStore;
        this.ragProperties = ragProperties;
    }

    public record UploadResult(String documentId, String filename, int chunksStored) {}

    public UploadResult ingest(MultipartFile file) {
        String documentId = UUID.randomUUID().toString();
        String filename = file.getOriginalFilename() != null ? file.getOriginalFilename() : "unknown";

        // 1. Read PDF/DOCX/TXT/etc. into Spring AI Document(s)
        TikaDocumentReader reader = new TikaDocumentReader(file.getResource());
        List<Document> rawDocuments = reader.get();

        // 2. Split into smaller overlapping chunks
        TokenTextSplitter splitter = TokenTextSplitter.builder()
                .withChunkSize(ragProperties.chunkSize())
                .withMinChunkSizeChars(50)
                .withKeepSeparator(true)
                .build();
        List<Document> chunks = splitter.apply(rawDocuments);

        // 3. Attach metadata so you can cite sources or delete by documentId later
        chunks.forEach(chunk -> {
            chunk.getMetadata().put("documentId", documentId);
            chunk.getMetadata().put("filename", filename);
        });

        // 4. Generate embeddings (via Gemini) and insert rows into public.vector_store
        vectorStore.add(chunks);

        return new UploadResult(documentId, filename, chunks.size());
    }
}