package br.com.fiap.agendamentocomia.service;

import jakarta.annotation.PostConstruct;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.stereotype.Service;

@Service
public class InjestionService {

    private final PgVectorStore vectorStore;

    public InjestionService(PgVectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    @PostConstruct
    public void loadDataToDatabase(){
        var pdf = "classpath:doc/regras.pdf";
        var document = new PagePdfDocumentReader(pdf);
        var splitter = TokenTextSplitter.builder().build();
        var chunks = splitter.apply(document.get());
        vectorStore.accept(chunks);
    }

}
