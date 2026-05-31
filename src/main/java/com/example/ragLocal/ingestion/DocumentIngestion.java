package com.example.ragLocal.ingestion;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class DocumentIngestion implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DocumentIngestion.class);
    @Value("classpath:/pdf/springBoot.pdf")
    private Resource resource;
    private final VectorStore vectorStore;

    public DocumentIngestion(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    @Override
    public void run(String... args) {
        TikaDocumentReader reader = new TikaDocumentReader(resource);

        log.info("Initializing document reader");

        TextSplitter textSplitter = TokenTextSplitter.builder()
                .withChunkSize(300)
                .withMinChunkSizeChars(100)
                .withMinChunkLengthToEmbed(5)
                .withMaxNumChunks(10000)
                .withKeepSeparator(true)
                .build();
        log.info("Reading PDF File");

        List<Document> documents = reader.read();

        List<Document> chunks = textSplitter.split(documents)
                .stream()
                .filter(doc -> doc.getText() != null
                        && !doc.getText().isBlank()
                        && doc.getText().length() > 20)
                .toList();

        log.info("Generated {} chunks", chunks.size());
        log.info("Ingesting PDF into vector store");
        vectorStore.add(chunks);
        log.info("Completed ingestion of chunks into vector store");
    }
}
