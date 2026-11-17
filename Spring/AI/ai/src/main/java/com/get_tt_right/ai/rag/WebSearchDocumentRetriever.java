package com.get_tt_right.ai.rag;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.retrieval.search.DocumentRetriever;
import org.springframework.http.HttpHeaders;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;

/** The name of this class can be anything (But make it meaningful anyway) and this class, it is going to implement the interface with the name DocumentRetriever. So when we are implementing this interface, we have to implement a method#retrieve(Query query):List<Document>. Check out this method's impl docstring inside this class for more details.
 * But first, let me create some constants and Java fields that are required for our business logic, followed by I'm defining a constructor. You can also chek all these in this class for more docstring details.
 * So now we have all the required setup ready for this class. As a next step, we need to define the business logic using which we can make a REST API call to the Tavily. Before I define some logic inside this retrieve() method, I'm going to create a couple of record classes. The first one is TavilyRequestToPayload - check it out for more details. In the similar lines, I also created TavilyResponsePayload - check out its docstring for more details. Once we have these required classes ready, now you can proceed to the retrieve() method logic - check it's docstring for more details.
 * Once we have our own document retriever ready, as a next step, under the config package, I'm going to create a new configuration file with the name WebSearchRagChatClientConfig - check it out for more details.
 * */

public class WebSearchDocumentRetriever implements DocumentRetriever {

    private static final Logger logger = LoggerFactory.getLogger(WebSearchDocumentRetriever.class); // logger constant. Using the same, we are going to perform the logging.

    private static final String TAVILY_API_KEY = "TAVILY_SEARCH_API_KEY"; // Next I have a constant with the name TAVILY_API_KEY. Using this - TAVILY_SEARCH_API_KEY - environment variable name, I'm going to inject the API key value into this application.
    private static final String TAVILY_BASE_URL = "https://api.tavily.com/search"; // Here, I have defined Tavily base URL.
    private static final int DEFAULT_RESULT_LIMIT = 5; // To this constant, I have assigned the value 5. The purpose of this constant is when we are performing the web search, we're going to get tens and hundreds of pages for the question asked, but I don't want all of them. Instead I want the top 5 pages or results. By using this constant, I'm going to communicate my search result requirements to the Tavily.
    private final int resultLimit;
    private final RestClient restClient; // Since we need to make a REST API call to the Tavily, we need to make sure we are creating RestClient object.

    /** So whoever is invoking the constructor of this class, it's their responsibility to provide two details. The first one is the object of RESTClient.Builder followed by ResultLimit. By default, the ResultLimit is 5. But if required, we are giving flexibility to the developer to change the default value. So inside the constructor, we are reading the environment variable by using the constant TAVILY_API_KEY. Once we have this API key, next by using this clientBuilder object, we are invoking the base URL method to which we are passing this base URL followed by inside the request header, we are sending a header with the name Authorization with the bearer token value. After the "bearer ", I'm mentioning the API key value and towards the end, I'm invoking the build method, which is going to give me an object of RestClient.
     * The same I can use inside my business logic to invoke the APIs of Tavily. Next I'm checking if the ResultLimit, which is provided by the developer is less than or equal to 0 then I'm throwing an exception, otherwise, whatever value provided by the developer, the same I'm going to consider. Once we have this constructor ready, towards the end, I'm going to create the methods which I can use to create the object of this class by using the Builder pattern. Check out the inner static class with the name Builder for more details.
     * */
    public WebSearchDocumentRetriever(RestClient.Builder clientBuilder, int resultLimit) {
        Assert.notNull(clientBuilder, "clientBuilder cannot be null");
        String apiKey = System.getenv(TAVILY_API_KEY);
        Assert.hasText(apiKey, "Environment variable " + TAVILY_API_KEY + " must be set");
        this.restClient = clientBuilder
                .baseUrl(TAVILY_BASE_URL)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .build();
        if (resultLimit <= 0) {
            throw new IllegalArgumentException("resultLimit must be greater than 0");
        }
        this.resultLimit = resultLimit;
    }

    /**
     * Retrieves relevant documents from an underlying data source based on the given query.
     *
     * @param query The query to use for retrieving documents
     * @return The list of relevant documents
     *
     * The logic here is going to be very simple. First by using this query, I invoke this Text method, which is going to give me a String representation of the query of the user. Next by using the restClient, I'm making a post request and by invoking/chaining the body() method, I'm passing the TavilyRequestToPayload object. To the constructor of this class, I'm passing the query - q - provided by the end user, "advance" - This "advance" value will be mapped to the SearchDepth field. By providing this "advance", I'm telling Tavily to perform advance search. And the third parameter is the result limit. After the body, I'm invoking the retrieve() method. Once the response is retrieved, again I'm invoking the body() method. This time I'm asking the framework to typecast the response into the object of TavilyResponsePayload. That's why on the left hand side, I'm catching the output by using the object of this class.
     * I'm checking whether the response is null. If not, I'm invoking the results() method followed by size. Next we're going to iterate all the results and inside each result element, we're going to have the object of type Hit. So from the same, we're trying to read the content information. The same I'm trying to convert into a document by invoking all these methods. So once we have the document ready, the same I'm trying to add into these docs list. And at last I'm returning the entire documents information that I retrieved by invoking the REST API of Tavily. So whatever logic you write inside this DocumentRetriever implementation class, it's up to your business logic. But at the end of the day, this retrieve() method should return list of documents, which will be feed as an input to the LLM model by the RetrievalAugmentationAdvisor.
     */
    @Override
    public List<Document> retrieve(Query query) {
        logger.info("Processing query: {}", query.text());
        Assert.notNull(query, "query cannot be null");

        String q = query.text();
        Assert.hasText(q, "query.text() cannot be empty");

        TavilyResponsePayload response = restClient.post()
                .body(new TavilyRequestPayload(q, "advanced", resultLimit))
                .retrieve()
                .body(TavilyResponsePayload.class);

        if (response == null || CollectionUtils.isEmpty(response.results())) {
            return List.of();
        }

        List<Document> docs = new ArrayList<>(response.results().size());
        for (TavilyResponsePayload.Hit hit : response.results()) {
            // Map each Tavily hit into a Spring AI Document with metadata and score.
            Document doc = Document.builder()
                    .text(hit.content())
                    .metadata("title", hit.title())
                    .metadata("url", hit.url())
                    .score(hit.score())
                    .build();
            docs.add(doc);
        }
        return docs;
    }

    /** Using this Record object only, we're going to send the request to the Tavily. So inside the request, we're going to have Query, SearchDepth, and MaxResults.
     * */
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    record TavilyRequestPayload(String query, @JsonProperty("search_depth")
        String searchDepth, @JsonProperty("max_results") int maxResults) {}

    /**So whatever response that we're going to get from Tavily, it is going to have details like title, url, content, and score.
     * */
    record TavilyResponsePayload(List<Hit> results) {
        record Hit(String title, String url, String content, Double score) {}
    }

    public static Builder builder() {
        return new Builder();
    }

    /** Inside this Builder class, I'm going to have methods like maxResults - using which the developer can provide what are the total number of max results that developer is looking. Similarly, by using this restClientBuilder() method, the developer can provide the object of RestClient.Builder. Once the developer provided these two information like restClientBuilder()and max results, the developer is going to invoke this build() method. And inside these build() method, we are invoking the constructor that we have defined in the top and to the constructor, we are passing the clientBuilder object and the result limit.
     * So this is the logic that I have written to support the builder pattern for my class. Very similar logic you will also see inside this VectorStoreDocumentRetriever as well - there we have various methods like vectorStore(), similarityThreshold(), topK(), filterExpression(). So by using all these methods only, we configured all our requirements. If I go to the class, ChatMemoryChatClientConfig - here, while creating the object of VectorStoreDocumentRetriever, we invoked all these methods And towards the end, we invoke this build() method. Inside this build() method, they are calling the constructor of this class - VectorStoreDocumentRetriever.
     * I followed the same style to define my own DocumentRetriever implementation class with the name WebSearchDocumentRetriever.
     * */
    public static class Builder {
        private RestClient.Builder clientBuilder;
        private int resultLimit = DEFAULT_RESULT_LIMIT;

        private Builder() {}

        public Builder restClientBuilder(RestClient.Builder clientBuilder) {
            this.clientBuilder = clientBuilder;
            return this;
        }

        public Builder maxResults(int maxResults) {
            if (maxResults <= 0) {
                throw new IllegalArgumentException("maxResults must be greater than 0");
            }
            this.resultLimit = maxResults;
            return this;
        }

        public WebSearchDocumentRetriever build() {
            return new WebSearchDocumentRetriever(clientBuilder, resultLimit);
        }
    }
}