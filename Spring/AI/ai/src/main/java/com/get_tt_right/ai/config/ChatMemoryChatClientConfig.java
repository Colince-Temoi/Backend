package com.get_tt_right.ai.config;

import com.get_tt_right.ai.advisors.TokenUsageAuditAdvisor;
import com.get_tt_right.ai.rag.PIIMaskingDocumentPostProcessor;
import org.springframework.ai.chat.cache.semantic.SemanticCacheAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.rag.preretrieval.query.transformation.TranslationQueryTransformer;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.memory.repository.jdbc.JdbcChatMemoryRepository;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * * */
@Configuration
public class ChatMemoryChatClientConfig {

    /**Chat memory related configurations.
     * Inside this ChatMemoryChatClientConfig class, I'm going to create a @Bean() method, which is going to create the bean of type ChatMemory. Check out its docstring for more details. To this method I'm going to inject the bean of type JdbcChatMemoryRepository with the variable name jdbcChatMemoryRepository. This bean is going to be created automatically by the Spring AI framework.
     * The customization that I want to make is related to the bean of type MessageWindowChatMemory. That's why what I'll do is, by using the MessageWindowChatMemory class I'm going to invoke the builder() method followed by there are methods like maxMessages using which you can control the maximum messages that framework needs to consider while populating the ChatMemory. Let me invoke the same, to this method I'm going to pass a int value 10. Using this 10 value I'm telling to the framework to consider a maximum of last 10 messages.
     * Next, I need to invoke the chatMemoryRepository method and pass the bean of type JdbcChatMemoryRepository followed by towards the end I need to invoke the build() method. Like this whatever bean that we are going to get from this code/logi, I'm going to return from this method by using the return keyword. And that is going to create a bean of type ChatMemory. The same is what we are trying to inject to chatMemoryChatClient bean method below where the ChatClient bean is getting created. Save changes, do build and then restart your application.
     * I'm going to send the message "What is your name ?" with the username JJ02 and LLM is going to respond your name is John Doe. Let's try to test some negative scenarios. I'll try to mention some new username JJ03, if I send this request since LLM does not have any clue it is going to send the I'm sorry response. This gives a confirmation to us everything is working even with these new changes that we have developed so far.
     * */
    @Bean
    ChatMemory chatMemory(JdbcChatMemoryRepository jdbcChatMemoryRepository) {
        return MessageWindowChatMemory.builder().maxMessages(10)
                .chatMemoryRepository(jdbcChatMemoryRepository).build();
    }

    /** I'm going to get rid of all these chatOptions because I just wanted to create a simple ChatClientBean
     * I am also getting rid of defaultAdvisors, defaultSystem and defaultUser related configurations. So this is a simple ChatClientBean that I'm trying to create with the help of this class.
     * But since we already have another ChatClient Bean with the same name inside another class, ChatClientConfig, the Spring Boot is going to throw an error while we are trying to start the application. To resolve the problem what I'll do is, I'll try to provide a name to this @Bean.
     * The name is "chatMemoryChatClient". As a next step, I can try to inject this ChatClient into one of the controller class. Let me go to the controller package and create a new controller class with the name "ChatMemoryController". Check it out for more details.
     *
     * From Stateless to Stateful - Spring AI memory in action.
     * --------------------------------------------------------
     * To this constructor, first I'm going to inject a Bean of type ChatMemory, the same I'm trying to add as an input parameter to the constructor.
     * By default, Spring AI framework behind the scenes, it is going to create a Bean of ChatMemory implementation. As of now, inside the framework, we have a single Bean of type MessageWindowChatMemory. This you can visualize if you go to the ChatMemory interface and on it's RHS click on the (fx) icon. - We aleady visualized this.
     * The same Bean is what will be injected into our constructor. This class/bean(MessageWindowChatMemory) we also visualized that it has a dependency on the Bean of type ChatMemoryRepository. As of now, inside our classpath, we have a single implementation class to this interface i.e., InMemoryChatMemoryRepository. and this is what will be injected into the MessageWindowChatMemory bean/class.
     * So by the time we are injecting the ChatMemory Bean into our constructor, this ChatMemory Bean internally, it is also going to have the required ChatMemoryRepository Bean configured. The job of the developer is very simple. First, the developer has to create the object of advisor. In total, we have three kinds of advisors available in the framework - this we discussed and visualized. If you try to search (Ctl + N) for *MemoryAdvisor, there is an advisor with the name MessageChatMemoryAdvisor and PromptChatMemoryAdvisor.
     * The framework is not showing me the advisor related to the vector store because I have not added any dependency related to the vector database inside my pom.xml. The BaseChatMemoryAdvisor that yiu are seeing is just a simple interface which is being extended by all the memory advisors. Let me go for the implementation class with the name MessageChatMemoryAdvisor. So I have to create an object of this class. For the same, what I'll do is, I'll try to invoke the builder() method and to this builder() method, we need to pass the Bean of ChatMemory.
     * We already have that as an input to the constructor. The same, I'm trying to pass to this builder() method and towards the end, I'm going to invoke the build() method, which is going to give me an object of type Advisor. Let me give a name to the variable of the object. The name is memoryAdvisor. In the similar lines, I also want to configure one more advisor, which is going to help us in logging the request and response. Let me create a variable of type Advisor with the variable name as loggerAdvisor. To this, I'm assigning the object of SimpleLoggerAdvisor.
     * So these two advisors, I want to configure into this ChatClient. It's very simple. We just have to invoke the defaultAdvisors() method against the ChatClientBuilder. Since I want to provide multiple advisors, I'll try to pass all of them as a list by using the of() method in the List. And to this method, I'm passing the LoggerAdvisor and MemoryAdvisor as an input. With these changes, now my chatMemoryChatClientBean, it is going to have the capability to memorize all the conversations that are going to happen inside my application. But configuring this MemoryAdvisor alone is not going to work because when this advisor is trying to memorize all the conversations, it needs an input from our side against which key it has to save all the conversations.
     * That key details we can provide from our controller layer. We know this Bean is being used right now inside the ChatMemoryController. Check out it's docstring for a contnuation on this.
     *
     * Using maxMessages to limit chat history in Spring AI.
     * ------------------------------------------------------
     * Here this ChatMemory input represents the bean of MessageWindowChatMemory. If you open this ChatMemory interface, you will see that it has an implementation class MessageWindowChatMemory. Into this bean, if you open it, a bean of type ChatMemoryRepository will be injected by the framework and that will be the bean of JdbcChatMemoryRepository. If you open the ChatMemoryRepository interface, you will see that it has an implementation class InMemoryChatMemoryRepository and JdbcChatMemoryRepository - this we have visualized.
     * So this is all working fine. But what if you have a requirement if you want to change something around the default behavior of the Spring AI framework. For example, this MessageWindowChatMemory implementation by default it is going to use a MAX_MESSAGES of 20 to populate the chat messages into the request that will be sent to the LLM model. You may want to increase this or decrease this number of messages. In these kind of scenarios, it is advisable to create your own beans and don't depend on the default beans created by the framework.
     * How to do the same? let's visualize this. Inside this ChatMemoryChatClientConfig class, I'm going to create a @Bean() method, which is going to create the bean of type ChatMemory. Check out its docstring for more details. To this method I'm going to inject the bean of type JdbcChatMemoryRepository with the variable name jdbcChatMemoryRepository. This bean is going to be created automatically by the Spring AI framework.
     *
     * Let's talk to documents using RAG.
     * ------------------------------------
     * To understand the token usage details, we need to make sure we are passing that token usage advisor to the ChatClient.
     *Let me create an anonymous object of TokenUsageAuditAdvisor by passing it as one of the advisor to the default advisors. Once the build is completed, I'll try to restart my application. So this is going to give us the token usage details inside the log.
     * */
    @Bean("chatMemoryChatClient")
    public ChatClient openAiChatClient(OpenAiChatModel openAiChatModel
                                        , ChatMemory chatMemory
                                        , RetrievalAugmentationAdvisor  retrievalAugmentationAdvisor
                                        , SemanticCacheAdvisor semanticCacheAdvisor) {
//        var options = OpenAiChatOptions.builder().model("gpt-5.4-mini").temperature(0.8);
//        Advisor loggerAdvisor = new SimpleLoggerAdvisor(); // This is a duplicate as we have already injected the advisor globally.
        Advisor memoryAdvisor = MessageChatMemoryAdvisor.builder(chatMemory).build();
        ChatClient.Builder chatClientBuilder = ChatClient.builder(openAiChatModel);
//        chatClientBuilder
//                .defaultOptions(options) // Setting the default chat options. With this, what is going to happen is, inside my project wherever I am using this openAiChatClient to perform the interaction with the OpenAI LLM model, in all those places, these options will be send by the Spring AI framework during the Chat interaction. Of course there are many other mandator options which the Spring AI framework is going take care of by setting some default values.
//                .defaultSystem("""
//                        You are an internal HR assistant. Your role is to help\s
//                        employees with questions related to HR policies, such as\s
//                        leave policies, working hours, benefits, and code of conduct.
//                        If a user asks for help with anything outside of these topics,\s
//                        kindly inform them that you can only assist with queries related to\s
//                        HR policies.
//                        """)
//                .defaultAdvisors(new SimpleLoggerAdvisor())
//                .defaultAdvisors(List.of( new SimpleLoggerAdvisor(), new TokenUsageAuditAdvisor()))
//        .defaultUser("How can you help me ?");
//        return chatClientBuilder.build();
        return chatClientBuilder
                .defaultAdvisors(List.of(
//                                        loggerAdvisor, // This is a duplicate as we have already injected the respective advisor globally.
//                                        new TokenUsageAuditAdvisor(),  // This is a duplicate as we have already injected the respective advisor globally.
                                         memoryAdvisor
                                        ,retrievalAugmentationAdvisor
                                        ,semanticCacheAdvisor)
                                )
                .build();
    }
/**
 *  */
    @Bean("ollamaChatMemoryChatClient")
    public ChatClient ollamaChatClient(OllamaChatModel ollamaChatModel) {
        ChatClient.Builder chatClientBuilder = ChatClient.builder(ollamaChatModel);
        return chatClientBuilder.build();
    }

    /** So to this method we need to make sure we are passing a bean of VectorStore. Unless we pass the bean of VectorStore, this advisor does not know where to query for the similar documents. By using the class name of this advisor, I'm going to invoke the builder() method followed by we need to invoke the documentRetriever() method. To this method, we need to pass an object of VectorStoreDocumentRetriever. So using this class name we need to invoke the builder() method followed by vectorStore. To this method#vectorStore, we need to pass the bean of VectorStore.
     * Once you pass the VectorStore details, you can also perform the tuning of the search operation by invoking the topK, similarityThreshold method and towards the end I need to invoke the build() method. So whatever object or VectorStoreDocumentRetriever we are going to get, we're passing that as an input to the documentRetriever(). After this documentRetriever() method, we need to invoke/chain the build() method which is going to create an object of this Advisor. The same I'm trying to return from this method. So this Advisor we need to configure to the ChatClient.
     * What I'll do is, I'll pass this Advisor as a dependency to the method#openAiChatClient, where we are trying to create the bean of chatMemoryChatClient. Now we can pass under these list of advisors. With this now my chat client is properly configured with the required advisor. Like this now you can go back to the RAGController and comment all the code that we have automated for your future reference.
     *
     * RAG flow with Web Search.
     * ---------------------------
     * In the previous session, we saw how easy it is to implement RAG by using this RetrievalAugmentationAdvisor. While creating a bean or object of this advisor, we invoked an important method with the name documentRetriever(). Using this method only, we are telling to the advisor from where the documents need to be retrieved that can be filled as a context to the LLM models. If I open this documentRetriever() method this method it is accepting an object of type DocumentRetriever. If you open DocumentRetriever you will see it is an interface. So this interface is a component responsible for retrieving Documents from an underlying data source, such as it can be a search engine or a vector store or a database or a knowledge graph. If you check it's docstring you will see what I am saying here.
     * So this gives a confirmation to us that the data source, it don't have to be only a vector database. Based upon your business use case, the storage system can be anything. This RetrievalAugmentationAdvisor it just need an implementation class of this interface. This interface has an abstract method with the name retrieve. So to this method the input will be Query and the return type from this method will be List of Document - all this you can clearly see in the docstring. Let's try to see what are the implementation classes that we have for this interface. So there is a single implementation class with the name VectorStoreDocumentRetriever. By default, Spring AI framework they have defined this implementation class because storing the document inside a vector database is very common scenario that's why they might have provided this implementation.
     * But in real applications the requirements may be complex, and sometimes you may have very unique requirement as well. So that's why I want to take a scenario and show you how to define our own DocumentRetriever implementation class, so that the same can be fit to this RetrievalAugmentationAdvisor. Like this we will take VectorStoreDocumentRetriever as our reference. To show you the demo example around this, this time we are going to implement a RAG flow with web search capabilities. So previously the required context information is retrieved from the private documents by using vector store, but this time the Retrieval component, it is going to fetch the relevant contextual information from the web. So whatever document retrieval implementation class that we are going to write, it should have the functionality to fetch all the latest relevant information around the Prompt asked by the end user.
     * Here you may have a question which is, why should I look for the latest information inside web? Whatever LLM models that I'm using, they are trained on humongous amount of data they should have pretty much very good information. That can be your question. Let me answer your question. Sometimes we may need the latest information to answer a question properly. Under such scenarios, implementing a RAG flow with the web search capability is going to be helpful. So whatever core LLM models that we are trying to integrate with, they are not capable of reading the latest information from the web. They're always going to have a cut off knowledge date. I came to this https://developers.openai.com/api/docs/models/all website. You can click on any model to visualize what I am talking about - You even know this already. For example if September 30th, 2024 is a knowledge cutoff date of a given model that means any latest data that we have after this cutoff date, that information is not available for this core LLM model.
     * To answer the questions. We can also validate the same, let me click on this try in playground, which is going to allow me to start a conversation with the core LLM model. Here by using this chat box I'm asking a question - How is the USA stock market perform today? So if I send this question, I'm going to get a response from the LLM model. After a few seconds, I got a response saying that "I can’t access live market data, so I can’t reliably say how U.S. stocks are performing today. For a quick snapshot, check the S&P 500, Dow Jones Industrial Average, and Nasdaq Composite on a live market site or brokerage app. If you paste their current figures here, I can summarize what’s happening." So basically it is recommending some other websites/sources. But if you ask the same question inside the ChatGPT application, it is going to give you some good answer or information Because ChatGPT is a wrapper application. Under this wrapper application, the OpenAI team they might have developed a lot of plugins and functionalities using which the required contextual information will be feed to the core LLM model behind the scenes and by using that information, the ChatGPT application is going to answer your question.
     * Very similar thing we are going to do inside our Spring AI application as well. To implement this RAG flow with web search, we need to invoke some search engine API from our Spring AI code to get the required contextual information about a prompt message. For the same, we are going to use Tavily - https://www.tavily.com/. Tavily is a product which is going to expose the search engine capabilities as a Rest APIs. So from our Java code, we are going to consume the APIs exposed by these tavily. In order to do the same we need to set up an account in this website. So please go ahead and sign up. Since ours is a small demo, we should be able to complete the flow without any charges. Once you are logged in - navigate to the home page, you should be able to see something like this where you will see an API key created by default. If not, you can create an API key by yourself. So by default with the free plan you're going to get 1000 credits, which is more than enough for our demo. So copy your API key and store it somewhere, which I'm going to copy and configure inside our Spring AI application in the next session. I hope you are clear with this RAG flow with the web search from the next session, let's start making code changes inside our Spring AI application.
     * Just like how we have this VectorStoreDocumentRetriever, in the very similar lines, I'm going to create my own document retriever, which is capable of pulling the relevant data from the web. In the rag package, I'm going to create a new Java class with the name WebSearchDocumentRetriever. Check it's docstring for more details.
     *
     * Advanced RAG with Pre-Retrieval.
     * ----------------------------------
     * Here just like how we have fluently invoked the method#documentRetriever, very similarly, we can fluently invoke a method with the name queryTransformers(). To this queryTransformers() method  we can pass the implementation of QueryTransformer interface. If you open it you can see how it is structured. public Builder queryTransformers(QueryTransformer... queryTransformers). So by using these QueryTransformer interface we can transform the input query to make it more effective for retrieval tasks addressing challenges such as fully formed queries, ambiguous terms, complex vocabulary or unsupported languages. So if you try to look for the implementation classes for this interface, there are three implementation classes. The first one is CompressionQueryTransformer. So this transformer, it is going to use a large language model to compress a conversational history and a follow-up query into a standalone query that captures the essence of the conversation. Basically by using this transformer, we can compress the number of lines that we are sending as an input to the retrieval process. In the similar lines, we also have other implementation class with the name RewriteQueryTransformer. When we are using this query transformer behind the scenes, it is going to use a large language model to rewrite a user query to provide a better results when querying a target system, such as a vector store or a web search engine. So, based upon that target system where you are trying to retrieve the documents or information, the query can be optimized.
     * So that's why if you see inside this transformer, there is a prompt message to the LLM model saying that, " given a user query rewrite it to provide better results when querying a {target}. So this target will be provided by the developer when creating the object of this transformer. If the developer says the target system is a web search, then the query will be optimized for the web search instead of the vector database. The last implementation is TranslationQueryTransformer. Behind the scenes, it is going to use a large language model to translate a query to a target language that is supported by the embedding model used to generate that document embeddings. If the query is already in the target language, it is return unchanged. If the language of the query is unknown, it is also returned unchanged. Inside this transformer, if you scroll down, there is a PromptTemplate inside this PromptTemplate, the prompt message to the LLM model is configured i.e., "So given a user query, translate it to {targetLanguage}..." So as a developer we need to configure what is the targetLanguage. Accordingly, behind the scenes the framework is going to perform the magic. So let's try to configure this TranslationQueryTransformer, inside our ChatMemoryChartClientConfig class bean/method#retrievalAugmentationAdvisor. After invoking these queryTransformers() method, I'm going to type/pass TranslationQueryTransformer and invoke the builder() method followed by we need to invoke the chatClientBuilder() method. Because behind the scenes this query transformer, it is going to make a call to the LLM model to translate the given prompt.
     * That's why we need to give the bean of chatClientBuilder() as an input to this method. So what I'll do is, I'll try to inject the bean that we have already with the name OpenAiChatModel. So anyway, the framework is going to prepare this bean. The same is what we are trying to inject. Next, I'm going to invoke the clone() method, which is going to take care of injecting the bean into the chatClientBuilder() method. "ChatClient.Builder is mutable. Every defaultSystem(...), defaultAdvisors(...), defaultOptions(...) and so on changes the builder in place. clone() gives you an independent copy, so the translator’s client can’t be affected by later changes to the original builder, and the original can’t be affected by the translator."  After that chatClientBuilder(), we need to invoke that targetLanguage() method. To this method, I'm passing the targetLanguage as english followed by build() method. With this we have made the required configurations.
     * So whatever we configured with the help of query transformers, it is going to act as a Pre-Retrieval process. So in the Pre-Retrieval process what we are doing we are converting the prompt message provided by the end user into the English language. If it is already in English language, nothing is going to happen.
     *
     * Advanced RAG with Post-Retrieval.
     * ----------------------------------
     * Just after the query transformer, which is acting as a Pre-Retrieval process we have that documentRetriever. So documentRetriever it is going to handle the retrieval process. We want our logic to start after the retrieval process. So that's why what I'll do is, so just after these documentRetriever logic I'm going to invoke a method#documentPostProcessors().
     * So, this method is going to accept a List of DocumentPostProcessor i.e., List<DocumentPostProcessor>. Or any number of objects of this DocumentPostProcessor. So let me open this interface. So this is an interface which is going to help us for post-processing retrieved documents based upon a query, addressing challenges such as "lost in the middle" context, length restrictions from the model, and the need to reduce noise and redundancy...You can check its docstring for this. Does it have any impl clasee? haha! unfortunately it doesn't. since there are no implementation classes, we can define our own implementation class what I'll do is, under the rag package I'm going to create a new Java class with the name PIIMaskingDocumentPostProcessor. Check it out for more details.
     * So now I have a DocumentPostProcessor implementation ready which we need to configure inside this ChatMemoryChatClientConfig. So here to this documentPostProcessor() method I need to pass the object of PIIMaskingDocumentPostProcessor by invoking the builder() method. Now save, build and restart your application.
     *  */
    @Bean
    RetrievalAugmentationAdvisor retrievalAugmentationAdvisor(VectorStore vectorStore
                                                                ,OpenAiChatModel openAiChatModel
    ) {
        ChatClient.Builder chatClientBuilder = ChatClient.builder(openAiChatModel);
        return RetrievalAugmentationAdvisor.builder()
                .queryTransformers(TranslationQueryTransformer.builder()
                        .chatClientBuilder(chatClientBuilder.clone())
                        .targetLanguage("english").build())
                .documentRetriever(VectorStoreDocumentRetriever.builder().vectorStore(vectorStore)
                        .topK(3).similarityThreshold(0.5).build())
                .documentPostProcessors(PIIMaskingDocumentPostProcessor.builder())
                .build();
    }
}
