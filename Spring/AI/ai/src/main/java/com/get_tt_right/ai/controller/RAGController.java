package com.get_tt_right.ai.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.ai.chat.memory.ChatMemory.CONVERSATION_ID;

/** On top of this class, I'm going to mention couple of annotations. Under the RequestMapping, This time I'll mention the prefix path as slash API slash rag.
 * Into this controller, I need to inject the ChatClient as an dependency. In the similar lines I also want to inject VectorStore. I can try to create a constructor which is going to inject these two dependencies into this class. Now we have all the required dependencies injected into this class.
 * As a next step we can start building a rest API. But before that I want to create a prompt template file. Let me go to resources>>promptTemplates. Here I will try to copy this systemPromptTemplate.st and paste again, but this time I'll try to give the name as systemPromptRandomDataTemplate.st. I know this is a very long name haha! I'm trying to give this longer name so that it is going to make sense to you when you refer this code in future.
 * Inside this prompt template, I'm going to mention a system message. So here the message that I'm trying to mention is you are a helpful assistant answering questions based upon the given context in the documents section and no prior knowledge. If the answer is not in the documents section, then reply with I don't know. Under this document section, I'm going to load all the documents that we are going to fetch from the vector store. So based upon the question asked by the end user, we're going to fetch the relevant documents and those relevant documents we can feed as an input to the system prompt. And based upon this information, the LLM can try to answer our question.
 * So here I'm trying to restrict the knowledge of LLM so that it will make sure to answer the questions only based upon the documents data that we stored inside the vector store.
 *
 * Let's talk to documents using RAG.
 * -----------------------------------
 * Check the REST API /document/chat for more docstring details.
 * */
@RestController
@RequestMapping("/api/rag")
public class RAGController {

    private final ChatClient chatClient;
    private final ChatClient webSearchchatClient;
    private final VectorStore vectorStore;

//     Here I'm going to create a variable of type Resource and to this promptTemplate variable, I'll try to assign the new template file that we have created.
    @Value("classpath:/promptTemplates/systemPromptRandomDataTemplate.st")
    Resource promptTemplate;

    @Value("classpath:/promptTemplates/systemPromptTemplate.st")
    Resource hrSystemTemplate;

    /**Since we have multiple chat client beans implementations in our project, what we can do is we can try to provide the qualifier annotation. In the ChatMemoryChatClientConfig we have chatMemoryChatClient bean.
     * Here, just before the ChatClient input I'm going to mention qualifier annotation with the value chatMemoryChatClient.
     * */
    public RAGController(@Qualifier("chatMemoryChatClient") ChatClient chatClient,
            @Qualifier("webSearchRAGChatClient") ChatClient webSearchchatClient,
            VectorStore vectorStore) {
        this.chatClient = chatClient;
        this.webSearchchatClient = webSearchchatClient;
        this.vectorStore = vectorStore;
    }

    /**Creating a REST API which is going to accept username under the request header which is for chat memory purposes. The actual prompt to question from the end user will be sent using this request param with the name message.
     * As a very first step, I need to fetch the relevant documents from the vector store. Based upon the question asked by the end user, we need to write some good amount of logic. In order to perform the search operation onto the VectorStore, we need to populate an object with the name SearchRequest.
     * This SearchRequest is present under the framework org.springframework.ai.vectorstore.SearchRequest. Using this SearchRequests, you need to invoke the builder() method followed by query() method. To this query() method, you can pass the prompt that you have received from the end user, which is nothing but this message variable.
     * Apart from this query() method, you can also use/invoke/chain other methods using which you can fine tune on how the search operation needs to be executed. For example, by using this topk() method, I can tell what are the top number of documents that the search operation needs to consider. For example, if I give three as an input to this method it is going to consider only the top three documents during the search operation.
     * There is a very good chance based upon your message, more than ten documents may appear in the search results, but you don't want to consider all of them. Because the more number of documents that you consider, the more number of tokens you will consume when you are passing the same information to the LLM model. That's why please choose something like 3 or 5 which is a very decent number. Next, the other method that you can invoke/chain is, similarityThreshold. To this similarityThreshold(), I can pass a double number like 0.5.
     * With this decimal number, I'm giving instructions to the framework to consider that documents which have the minimum probability of 50% or more than that. I don't want to consider the documents, which has a probability of less than 50%. You can read more details around these methods in their respective docstrings. For example if you navigate into the similarityThreshold method you will see that, it is going to accept the values between 0.0 to 1.0. If you pass 0.0 means any similarity is accepted. Whereas with 1.0 you're going to convey that exact match is required.
     * So, please always explore the methods present inside this class. Most of the time, below discussed, these are the methods that are majorly used by the developers. But apart from these methods, we have other methods like filterExpression() using which you can provide some filter Regex Expression that needs to be considered during the search operation, since in our scenario we don't have any requirement to use this method I'm directly invoking the build() method, which is going to give me the object of SearchRequest. Let me catch the output on the left hand side with the variable name as searchRequest.
     * Using this SearchRequest, I can query the vectorStore. Using this vectorStore, I'm going to invoke the similaritySearch method and to this method I will pass the object of SearchRequest. If you don't want to tune your search request by providing topk() or any other values, then you can directly pass the query as an input to this method. Since right now we have a SearchRequest object populated, let me invoke the similaritySearch method of VectorStore and to this I will pass the searchRequest as an input. The output from this line will be List of Documents which are similar to the message that we have passed.
     * That's why I'm going to name these documents as similarDocs using the similarDocs List variable, I'm going to write a small logic by using map() method. So first with the help of map() method, I'm trying to fetch the actual text information present in each of the Document object. I'm then trying to collect as a single string, where each document text is going to be separated by using a line separator. So let me catch the final String value with the variable name as similarContext. Next, this similarContext I will pass as an input to my PromptTemplate that I have created with the help of the Resource "promptTemplate". Nothing but to the file systemPromptRandomDataTemplate.st.
     * So what I can do is, by using that ChatClient I'm going to invoke the prompt() method followed by system() method, which is going to accept the promptSystemSpec. Using a lambda expression. To this method, I'm going to pass a lambda expression which is going to accept a variable with the name promptSystemSpec. Using this variable, I'm going to invoke the method text() to this text() method I'll pass the promptTemplate that we have under this variable name promptTemplate. Followed by I'm going to invoke/chain the param() method to this param() method the key should be "documents" because inside this PromptTemplate file we have given the placeholder name as "documents". The same I'm trying to pass as a key here.
     * Coming to the value, whatever we got from the VectorStore, the same will become the value. i.e., similarContext. Next, I'm going to invoke/chain method#advisors and to the advisors I will pass the username as the CONVERSATION_ ID. This configuration is what is required for the ChatMemoryAdvisor. Next, I am going to chain/invoke Next, the user() method using which I'm trying to pass the whatever message that we received from the end user. Followed by I'm invoking/chaining the call().content() method. So the output that we are going to get from this content() method, I'll try to catch with the variable name as "answer". The same answer I will try to return by surrounding it with ResponseEntity.ok.
     *
     * RAG made easy - RetrievalAugmentationAdvisor in action.
     * -------------------------------------------------------
     * Currently, we are trying to search the VectorStore manually by writing code. So here, first we are trying to populate the SearchRequest object. The same we are trying to pass as an input to the similaritySearch() method, which is available under the VectorStore. Whatever output that we are getting, we are catching that by using the similarDocs and all the documents that we have under this variable, we are trying to iterate them and extract the text from the document and towards the end, we are trying to append this entire text into a single String by using line as a separator. And this entire String content we are trying to pass as an input under the system prompt. But what if I say there is an advisor which can do all this job automatically for you?haha!
     * Yes, there is an advisor with the name RetrievalAugmentationAdvisor - Let's try to use this advisor in our Rest APIs as well. First, I need to go to the place where we are creating the beans of chatMemoryChatClient. In this class, I'm going to create a bean of type RetrievalAugmentationAdvisor by using a method#retrievalAugmentationAdvisor. Check it out for more details. The similar kind of commenting the code I'm going to do for the API /document/chat
     * */
    @GetMapping("/random/chat")
    public ResponseEntity<String> randomChat(@RequestHeader("username") String username,
            @RequestParam("message") String message) {
        /* Automated code by RetrievalAugmentationAdvisor
        SearchRequest searchRequest =
                SearchRequest.builder().query(message).topK(3).similarityThreshold(0.5).build();
        List<Document> similarDocs =  vectorStore.similaritySearch(searchRequest);
        String similarContext = similarDocs.stream()
                .map(Document::getText)
                .collect(Collectors.joining(System.lineSeparator())); */

//        As part of the automation by the RetrievalAugmentationAdvisor we also don't need to populate the system prompt as well as the framework is going to take care of populating the system prompt based upon the context information that it fetched from the VectorStore.
        String answer = chatClient.prompt()
                /* Automated as part of the RetrievalAugmentationAdvisor
                .system(promptSystemSpec -> promptSystemSpec.text(promptTemplate)
                        .param("documents", similarContext)) */
                .advisors(a -> a.param(CONVERSATION_ID, username))
                .user(message)
                .call().content();
        return ResponseEntity.ok(answer);
    }

    /** Coming to the logic, most of the logic can stay as is in the REST API /random/chat. There should not be any problem, but we need to make sure we are changing the system prompt to utilize "hrSystemTemplate" Resource.
     * What I'll do is, I'll open one of the existing prompt template. So there is a prompt template with the name systemPromptTemplate.st. We have used this prompt template while we are discussing the prompt stuffing. By using prompt stuffing, we tried to stuff all the important information within the system prompt itself, but as we discussed previously, prompt stuffing can only be used if the amount of information that we want to stuff is very less.
     * But while reading the documents especially which are having hundreds of pages using the prompt stuffing is not good. That's why let's get rid of this entire content and create the new system prompt content. With the help of this system prompt template I'm telling " you are a helpful assistant answering questions about get_tt_right company policies to its employees. Given the context in the document section and no prior knowledge, answer the employees question. If the answer is not in the document section, then reply with I don't know.
     * So this is a clear instruction. Let's use this template in this new Rest API that we have developed. Do a build and once the build is completed I'll try to start the application.
     * Once the application is successfully started let's validate what do we have under the qdrant collections this time from it's dashboard, If you see there is only a single document with entire data that we have mentioned in the PDF, right from the heading, table of contents to the acknowledgement, everything is present inside this single document. Since we didn't split the document into smaller chunks, the entire content is being saved as a single document in the VectorStore. We're going to fix this problem in the coming sessions. For now, let's try to understand what is the problem with this type of setup.
     * To understand the token usage details, we need to make sure we are passing that token usage advisor to the ChatClient. Check out the ChatMemoryChatClientConfig for more details.
     *
     * */
    @GetMapping("/document/chat")
    public ResponseEntity<String> documentChat(@RequestHeader("username") String username,
            @RequestParam("message") String message) {
       /*Automated code by RetrievalAugmentationAdvisor
       SearchRequest searchRequest =
                SearchRequest.builder().query(message).topK(3).similarityThreshold(0.5).build();
        List<Document> similarDocs =  vectorStore.similaritySearch(searchRequest);
        String similarContext = similarDocs.stream()
                .map(Document::getText)
                .collect(Collectors.joining(System.lineSeparator())); */
        String answer = chatClient.prompt()
                /*Automated code by RetrievalAugmentationAdvisor
                .system(promptSystemSpec -> promptSystemSpec.text(hrSystemTemplate)
                                .param("documents", similarContext)) */
                .advisors(a -> a.param(CONVERSATION_ID, username))
                .user(message)
                .call().content();
        return ResponseEntity.ok(answer);
    }

    /**The logic is very similar to the above REST API, the only difference is, this REST API is going to use the bean with the name WebSearchChatClient.
     * */
    @GetMapping("/web-search/chat")
    public ResponseEntity<String> webSearchChat(@RequestHeader("username")
    String username, @RequestParam("message") String message) {
        String answer = webSearchchatClient.prompt()
                .advisors(a -> a.param(CONVERSATION_ID, username))
                .user(message)
                .call().content();
        return ResponseEntity.ok(answer);
    }
}