package com.get_tt_right.ai.rag;

import jakarta.annotation.PostConstruct;
import org.apache.tika.Tika;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.util.List;

/** On top of this class, I'm going to mention @Component annotation followed by I will try to inject the VectorStore as a dependency into this new class as well.
 * next I'm going to create a method#loadPDF which is going to have @PostConstruct annotation on top of it. Check out it's docstring for more details. 
 * */
@Component
public class HRPolicyLoader {

    private final VectorStore vectorStore;

    @Value("classpath:get_tt_right_HR_Policies.pdf")
    Resource policyFile;

    public HRPolicyLoader(VectorStore vectorStore) {
        this.vectorStore = vectorStore; // Constructor injection.
    }

    /** I'm going to write some logic inside this method, but before that, let me create one more Secondary class level variable of type Resource. On top of that variable name I have mentioned @Value annotation along with the location where my PDF document is present.
     * Inside these loadPdf() method, I need to read this PDF file, in order to read the PDF file - There is a good helper library available inside the spring ecosystem. The library name is Apache Tika - spring-ai-tika-document-reader. By using this Apache Tika, we can read the text from a thousand different file types such as PPT, xls, PDF, word documents, and so on.
     * So this is a very powerful library, the same I want to use inside our application as well. There is a dependency which we need to add inside the Pom.xml related to Apache Tika library. So just after this Qdrant dependency, I'm adding a new dependency with the name - spring-ai-tika-document-reader.
     * You can stop and rebuild your application. Once the build is completed, we can write the logic inside this loadPdf() method. First, let me create a object of TikaDocumentReader class and to the constructor of this class I need to pass the location of the PDF. The location details are available under this policyFile variable. Next, using this variable, I'm going to invoke the get() method, which is going to give me all the content present inside this PDF as a list of Document.
     * Let me catch the output with the variable of type List of Document. The Document should be from the package - org.springframework.ai.document with the variable name as docs. Now all these docs I'm going to save into the VectorStore. We already have VectorStore dependency injected here. Let me invoke the add() method to this. I'm going to pass docs as an input, but with this default code there is a problem. We are simply reading the PDF and saving into the VectorStore. We are not splitting the document in small chunks. We're going to do that in few.
     * But before that, let's see the demo with this code and see what are the disadvantages if you don't split the document into smaller chunks. Let's go to the RAGController.java for more.
     *
     * Breaking down big documents - the art of chunking for LLMs.
     * ------------------------------------------------------------
     * I'm going to use a class with the name TokenTextSplitter followed by a builder() method. After the builder() method, I'm going to invoke the method#withChunkSize and to this I'm going to pass some number like 100, followed by the method#withMaximumChunks - to this method I'm going to pass 400, and towards the end I'm going to invoke the build() method.
     * The return type from this build() method will be the object of TokenTextSplitter. But since this class is extending TextSplitter, which is an abstract class, it will be a wise decision/best practice to catch the output by using the parent class. The parent class is TextSplitter with the variable name as textSplitter. What am I trying to do here? I'm telling to the framework, please split the text that I'm going to provide with a chunk size of 100 tokens, every small document that the framework is going to generate it can have the content which is equal to or around 100 tokens.
     * And I'm also giving clear instructions to the framework - Please make sure at any point of time that a single document should not have the text that exceeds 400 tokens. In the similar lines, we also have another method with the name withMinChunkSizeChars(). This we can use when we want to set a minimum chunk size, but we should be fine with chunk size and the max num chunks. Now, using these TextSplitter, we need to split our entire document into smaller chunks of document. Just before adding our documents to the VectorStore, we need to use this TextSplitter to perform the split() operation.
     * The docs varaible, as of now, it is representing a single document, but the same single document we want to split it into multiple documents by taking the chunk size configurations. How to do that ? It's very easy. By using the TextSplitter object, we need to invoke the split() method. To this split() method, we need to pass docs as an input. By the time the split() method is executed, whatever documents that we are passing as an input, all of them, they are going to be splitted into small documents. Once the documents are split, all the smaller documents will be added to the VectorStore.
     * */
    @PostConstruct
    public void loadPDF() {
        TikaDocumentReader tikaDocumentReader = new TikaDocumentReader(policyFile);
        List<Document> docs = tikaDocumentReader.get();
//        vectorStore.add(docs);
        TextSplitter textSplitter =
                TokenTextSplitter.builder().withChunkSize(200).withMaxNumChunks(400).build();
        vectorStore.add(textSplitter.split(docs));
    }
}