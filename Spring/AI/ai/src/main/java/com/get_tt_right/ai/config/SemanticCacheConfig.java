package com.get_tt_right.ai.config;

import io.qdrant.client.QdrantClient;
import org.springframework.ai.chat.cache.semantic.SemanticCache;
import org.springframework.ai.chat.cache.semantic.SemanticCacheAdvisor;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.qdrant.QdrantVectorStore;
import org.springframework.ai.vectorstore.redis.cache.semantic.DefaultSemanticCache;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import redis.clients.jedis.RedisClient;

/**The name to this class can be anything. On top of this class, first, I need to mention @Configuration annotation because I'm going to create certain beans inside this class. As a very first step, I need to create a bean#redisClient representing the Redis connection details. Check it out for more details.
 *
 * Implementing Semantic Caching using Qdrant Vector DB.
 * ------------------------------------------------------
 * This time, since we are not using Redis, I need to remove or comment the redisClient bean related code. For your reference, I'm going to comment this and push into the GitHub repo. Just like how we created Redis client Bean previously, in the very similar lines, this time we need to create a Bean representing the vector database.
 * Inside Spring AI, the vector databases, they are represented by using VectorStore - this you know. So that's why I need to create a Bean of type VectorStore. Check out the bean#cacheVectorStore below for details.
 * */
@Configuration
public class SemanticCacheConfig {

    /**There is a class with the name RedisClient. To create the bean of this class, I just have to invoke the builder() method followed by I need to invoke the hostAndPort() method. To this method, I need to pass my Redis hostname and port value. So these values I'm trying to read from my Spring Boot implicit provided properties with the name spring.data.redis.host. - If this property is not defined inside my application.properties, I'm going to consider a default host value as localhost. In the similar lines - we have the configurations for the port.
     * Since I'm setting up Redis by using the Spring Boot Docker Compose support, behind the scenes during the startup, the framework, it is going to define these properties implicitly and for them by default, it is going to set the hostname as localhost and the port number as 6379, whatever we have just explicitly defined here. For higher environments, obviously you need to override the default values by either injecting these properties as environment variables or defining them in the respective environment profiles. Once the RedisClient bean is available, as a next step, we need to create a bean of type SemanticCache - check it out below for more details.
     * */

    /*@Bean
    RedisClient redisClient(
            @Value("${spring.data.redis.host:localhost}") String host,
            @Value("${spring.data.redis.port:6379}") int port) {
        return RedisClient.builder().hostAndPort(host, port).build();
    }*/
/**I have to give this Bean name#cacheVectorStore because we know behind the scenes, based upon the RAG logic that we have created, the framework is going to create one default vector store Bean. Since I want to use a separate Bean for my cache related logic, I have to give this name.
 * To this method, I'm trying to inject the Bean of QdrantClient and EmbeddingModel. Both of them will be provided by the framework. Since we are using Qdrant vector database, so for this interface -VectoreStore - inside our project, we are going to have a VectorStore impl with the name QdrantVectorStore, the same class Bean I have to create.
 * So here by using the QdrantVectorStore, I'm trying to invoke the builder method. To this method, I'm passing QdrantClient, which will have all the connection details of the Qdrant database, followed by I need to pass the embedding model, which my vector database has to use whenever it wants to embed some information. Next, by fluently invoking this collection name, I'm trying to set a collection name for my cache related records, followed by I'm trying to tell to the framework to initialize the required schema by passing true to this method.
 * And towards the end, by using the build method, I'm creating a object of QdrantVectorStore. The same will be converted as a Bean by the framework. Once this Bean is ready, the same we need to configure for semantic cache. Let me comment this semantic cache related method for your reference, because this method as of now, it is using Redis client configuration. Just below this commented code, I'm going to paste a new method, which is going to configure my Qdrant database into the semantic cache.
 * */
    @Bean("cacheVectorStore")
    VectorStore cacheVectorStore(QdrantClient qdrantClient, EmbeddingModel embeddingModel) {
        return QdrantVectorStore.builder(qdrantClient, embeddingModel)
                .collectionName("semantic-cache")
                .initializeSchema(true)
                .build();
    }

    /**So there is a class with the name DefaultSemanticCache. This implements the interface SemanticCache - you can visualize this. So we need to create the bean of this class. While we are trying to create the bean of this DefaultSemanticCache, we need to invoke the builder() method and using the same method, we need to invoke various methods like jedisClient() which is going to accept RedisClient bean as an input.
     *As of today, RedisClient is a recommended approach to create the connection of Redis details. But before RedisClient, there used to be a class with the name JedisPool. So this class is deprecated in the favor of RedisClient. Though this class is deprecated, we are still seeing the method name here at jedisClient(). Ideally, it should be something like redisClient(). I'm not sure if they're going to update this method name in the future versions. If such updates introduced, I'm going to update the same in the GitHub repo.
     *In case if you are getting an error, always refer to the code that my instructor is providing inside the GitHub repo. After the RedisClient configurations, we need to invoke the embeddingModel(). To this, we need to create the bean of EmbeddingModel. Since we are using OpenAI starter dependencies inside our project behind the scenes, the framework it is also going to create the required bean of EmbeddingModel. The same I have injected to this method and passing here. Next I need to invoke the similarityThreshold() to this - I have defined a value 0.8, which will work for my scenario.
     * If you are building any real enterprise application, feel free to tweak this value to 0.7 or 0.75 or 0.9. You need to identify a sweet spot for your business use case. Here I have hardcoded the 0.8 directly, but you can inject this value from application.properties by using @Value annotation as well. So that you will have a flexibility to change this value from environment to environment. Next by using the indexName() method, I need to provide a name to my index where the semantic cache records will be saved. I have given it as; get_tt_right-semantic-cache. The name can be anything.
     * Next by invoking the prefix() method, I'm trying to use a prefix which will be appended for all my cache records and towards the end, I'm invoking the build() method, which is going to give me the bean of DefaultSemanticCache. After defining these two beans, we need to create a bean of advisor related to semantic cache. i.e., semanticCacheAdvisor - check it out for more details.
     * */

    /*
    @Bean

    public SemanticCache semanticCache(RedisClient redisClient, EmbeddingModel embeddingModel) {
        return DefaultSemanticCache.builder()
                .jedisClient(redisClient)
                .embeddingModel(embeddingModel)
                .similarityThreshold(0.9)
                .indexName("get_tt_right-semantic-cache")
                .prefix("cache:")
                .build();
    } */

    /**So if you see this time to the method, along with the embedding model, I am passing the vector store details by referring to the actual Bean name, which is cacheVectorStore. So in the previous example, we passed Redis client and embedding model. This time, we only changed the very first parameter, which is the Qdrant database details.
     * Coming to the logic, everything else is going to be same by using the builder method here against the default semantic cache. We're trying to invoke the vector store to this vector store. We need to pass a vector store Bean. So previously we invoke the jedisClient method. This time, since we are trying to use vector database, we need to invoke this method#vectoreStore.
     * Next, we have to provide the embedding model and similarity threshold. Coming to the index name and prefix, this time, we don't have to mention because inside the vector store, they are going to work something different compared to the Redis. While we are creating the vector store, we already provided the required collection name. If you recall inside the vector databases, we call them as collections.
     * That's why we don't have to invoke these index name and prefix for the vector databases. So these are the only two changes that I have to make. So first I have to create a Bean of vector store database followed by I need to feed the same into the semantic cache. And there won't be any changes inside the advisor because the advisor is relying on the semantic cache Bean.
     * */
    @Bean
    SemanticCache semanticCache(@Qualifier("cacheVectorStore") VectorStore vectorStore,
            EmbeddingModel embeddingModel) {
        return DefaultSemanticCache.builder()
                .vectorStore(vectorStore)
                .embeddingModel(embeddingModel)
                .similarityThreshold(0.8)
                .build();
    }

    /**Based upon the starter dependency that we have added, the framework is going to provide us an advisor with the name SemanticCacheAdvisor. The same advisor bean we have to create. To this method, we need to inject the SemanticCache bean that we have created in the above method.
     * So let me mention @Bean annotation on top of this method followed by I'm going to invoke the SemanticCacheAdvisor.builder() method followed by I need to invoke the cache() method, which is very important. So to this cache() method, I need to pass the bean that is going to take care of my caching mechanism.
     * So what does that mean? It is of type SemanticCache. By the time this code is executed, the bean of type DefaultSemanticCache will be injected into my advisor. Next, I need to configure this advisor into my ChatClient bean wherever I want to leverage semantic cache. What I'll do is I'll try to create a separate ChatClient for these semantic caching demo. Let me create a Java class with the name OpenChatClientConfig - check it out for more details.
     *
     * Implementing Semantic Caching using Qdrant Vector DB.
     * ------------------------------------------------------
     * From the perspective of advisor, it does not care about whether Redis is handling the cache mechanism or vector database. All that caching logic is abstracted away from the advisor. So that's why there won't be any changes inside the advisor Bean.
     * And we don't have to make any changes in other places like where we have created open chat client config and chat memory chat client config as there I'm injecting the same advisor.
     * */
    @Bean
    public SemanticCacheAdvisor semanticCacheAdvisor(SemanticCache semanticCache) {
        return SemanticCacheAdvisor.builder().cache(semanticCache).build();
    }

}