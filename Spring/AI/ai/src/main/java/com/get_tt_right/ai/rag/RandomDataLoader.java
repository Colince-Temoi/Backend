package com.get_tt_right.ai.rag;

import jakarta.annotation.PostConstruct;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**On top of this class, first, let me mention @Component annotation and into this class I want to inject a vector store dependency. Using this vector store dependency only I'm going to store that data into the vector database.
 * Let me type private final VectorStore the variable name I'll keep it as vectorStore itself. Since we have added required qdrant vector store dependencies and properties inside our Spring Boot application behind the scenes during the startup the framework is going to create a bean of type VectorStore.
 * VectorStore is an interface - and for this interface as of now we have an implementation class with the name QdrantVectorStore - If you go into VectorStore interface and click on (fx) you should be able to visualize this.  Since we are right now using the qdrant database, the bean of this - QdrantVectorStore - class will be created during the startup.
 * To inject this -VectoreStore - dependency into this RandomDataLoader, I need to make sure I'm creating a constructor of this - RandomDataLoader - class as can be seen below. Next I'm going to create a method#loadSentencesIntoVectorStore() and the return type from this method is void. Check it our for more details.
 * */

// @Component
public class RandomDataLoader {

    private final VectorStore vectorStore; // VectorStore Secondary attribute.

    public RandomDataLoader(VectorStore vectorStore) {
        this.vectorStore = vectorStore; // Injecting via Constructor.
    }

    /**On top of this method, I want to mention an annotation @postConstruct. The reason why I'm mentioning this annotation is as soon as the bean of this class is created, I want the logic present inside this method to be executed.
     * This way, whenever I'm starting the spring boot application, this method is going to be executed and based upon the logic that we are going to write all the data will be loaded into the vectorStore. So this is a small workaround that I'm following for our demo application.
     * But in your real application, you're going to load the data into the vector store by writing a job or by writing a scheduled task. Actually, there are multiple approaches/alternatives which you can explore based upon your business requirements. Inside this method, I'm going to paste a few lines of code.
     * So first what I'm trying to do is, I have created a List of sentences. I'm trying to provide good amount of sentences and all the sentences they cover about different concepts. For example, this first sentence it is talking about Java and the second sentence it is talking about Python followed by JavaScript, Docker.
     * Apart from this technology concept, I also have some sentences related to the credit score, Mutual funds, Bitcoin, Ethereum, The stock market, Compound interest, etc. After these investment related sentences we have some science related sentences like photosynthesis, water cycle, ozone layer, Earth revolves, lightning, DNA, Volcanoes, Earthquake, Sahara Desert, Mountain, Kilimanjaro, etc.
     * Next, I have some sentences around countries like Japan, China, Canada, Amazon River. Next I have some food related sentences followed by health related sentences around the meditation walking 30 minutes, reading daily, setting daily goals. So this way I make sure I have mentioned multiple sentences covering multiple concepts. There is a reason why I'm doing this - we will get more clarity in a few.
     * So once we have these list of sentences, by using these sentences I want to create documents. And each of these documents I want to store into the vector store. Whenever we want to store the information inside the vector store, we need to convert the information into documents. As of now, we have the information in the form of String. So what I'll do is I'll try to iterate all the sentences by using stream dot map method.
     * Inside this map method by using the method reference, I'm trying to create an object of Document by taking the input sentence as an input. You're going to get/visualize multiple import statements around Document. Please make sure you are selecting the package with the name org.springframework.ai.document.Document. Once I have the documents created for each sentence towards the end, I want to execute a terminal operation which is going to take care of collecting all the documents as a list.
     * I can catch the output by using a variable with the name "documents" of type List of Document. Now these documents I need to store into my vector database. How to do that? Easy! We already have a dependency with the name vectorStore injected into this class. By using this vector store, we need to invoke the add method, which is going to accept the list of documents as an input. Let me pass the documents variable as input. Save the changes and do the build. With this, we completed the logic of loading the required data into the vector store. Do you see how easy it is? haha!
     * */
    @PostConstruct
    public void loadSentencesIntoVectorStore() {
        List<String> sentences = List.of(
                "Java is used for building scalable enterprise applications.",
                "Python is commonly used for machine learning and automation tasks.",
                "JavaScript is essential for creating interactive web pages.",
                "Docker packages applications into lightweight containers.",
                "Kubernetes automates container orchestration at scale.",
                "Redis is an in-memory data store used for caching.",
                "PostgreSQL supports complex queries and full ACID compliance.",
                "Kafka is a distributed event streaming platform.",
                "REST APIs allow stateless client-server communication.",
                "GraphQL enables clients to fetch exactly the data they need.",
                "Credit scores influence the interest rates on loans.",
                "Mutual funds pool money from investors to buy securities.",
                "Bitcoin operates on a decentralized peer-to-peer network.",
                "Ethereum supports smart contract deployment.",
                "The stock market opens at 9:30 a.m. EST on weekdays.",
                "Compound interest increases investment returns over time.",
                "Diversifying investments reduces overall risk.",
                "A blockchain is a distributed, immutable ledger of transactions.",
                "Photosynthesis is how plants convert sunlight into energy.",
                "The water cycle involves evaporation, condensation, and precipitation.",
                "The ozone layer protects Earth from harmful ultraviolet rays.",
                "Earth revolves around the Sun in an elliptical orbit.",
                "Lightning is a discharge of electricity caused by charged clouds.",
                "DNA is the molecule that carries genetic instructions in living organisms.",
                "Volcanoes form when magma rises through Earth's crust.",
                "Earthquakes are caused by sudden tectonic shifts.",
                "The Sahara is the largest hot desert in the world.",
                "Mount Kilimanjaro is the tallest mountain in Africa.",
                "Japan is known for its cherry blossoms and advanced technology.",
                "The Great Wall of China is over 13,000 miles long.",
                "Niagara Falls is located between Canada and the U.S.",
                "The Amazon River is the second longest river in the world.",
                "Oats are high in fiber and help reduce cholesterol.",
                "Drinking water improves digestion and skin health.",
                "A balanced diet includes proteins, carbs, fats, and vitamins.",
                "Broccoli is rich in vitamins A, C, and K.",
                "Green tea contains antioxidants beneficial for metabolism.",
                "Too much sugar increases the risk of diabetes.",
                "Walking 30 minutes a day improves cardiovascular health.",
                "Meditation can reduce stress and improve focus.",
                "Gratitude journaling is linked to higher happiness levels.",
                "Deep breathing exercises help regulate anxiety.",
                "Reading daily improves vocabulary and cognitive function.",
                "Setting daily goals increases productivity.",
                "STEM stands for Science, Technology, Engineering, and Mathematics.",
                "Bloom’s taxonomy categorizes educational goals.",
                "Project-based learning enhances student engagement.",
                "Online courses offer flexibility for remote learners.",
                "Flashcards are effective for memorizing vocabulary.",
                "Agile methodology promotes iterative software development.",
                "OKRs help align team goals with business strategy.",
                "Remote work offers flexibility but requires clear communication.",
                "CRM systems manage customer relationships and sales pipelines.",
                "SWOT analysis identifies strengths, weaknesses, opportunities, and threats."
        );
        List<Document> documents = sentences.stream().map(Document::new).collect(Collectors.toList());
        vectorStore.add(documents);
    }

}