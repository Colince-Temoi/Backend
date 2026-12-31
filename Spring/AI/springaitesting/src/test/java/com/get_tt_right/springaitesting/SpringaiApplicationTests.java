package com.get_tt_right.springaitesting;

import com.get_tt_right.springaitesting.controller.ChatController;
import org.junit.jupiter.api.*;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.evaluation.FactCheckingEvaluator;
import org.springframework.ai.chat.evaluation.RelevancyEvaluator;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.document.Document;
import org.springframework.ai.evaluation.EvaluationRequest;
import org.springframework.ai.evaluation.EvaluationResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.Resource;
import org.springframework.test.context.TestPropertySource;

import java.io.IOException;
import java.nio.charset.Charset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** On top of this class first I'm going to mention a couple of annotations as discussed in comments. Once we define these annotations, I'm going to create a method#setup() which is going to return void. Check its method level docstring below for details. After the dependency injection, I am creating/defining a couple of Java secondary fields which belongs to ChatClient and the RelevancyEvaluator. The initialization part of these secondary fields we are going to take care inside the setup() method.
 * Now let me define some unit testing logic as discussed in the method#evaluateChatControllerResponseRelevancy. Check its docstring discussing for details on what we are doing.
 *
 * FactCheckingEvaluator in action - Catching AI hallucinations.
 * -------------------------------------------------------------
 * What I'll do is I'll try to copy the method#evaluateChatControllerResponseRelevancy one more time, followed by make the necessary adjustments to it based on what we are trying to write for the respective test case and respective evaluator to be leveraged, I will change the method name to evaluateFactAccuracyForGravityQuestion because as part of this unit testing method, we are going to ask some gravity related question. Check it below for more details.
 *
 * Using Spring AI Evaluator in RAG scenario.
 * -------------------------------------------
 * Here, just like how I'm injecting fact checking template above, very similarly, I have to inject the HR policy template because this will act as an contextual information inside my unit testing.
 * Check the method#evaluateHrPolicyAnswerWithRagContext for details on this unit testing scenario/objective.
 * */
@SpringBootTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS) // By default, JUnit it is going to create the object of,SpringaiApplicationTests, this class for each test method that we are going to write. But I don't want that. I want the same instance needs to be used for all the test methods that we are going to define. That's why I have mentioned Lifecycle as PER_CLASS. Apart from PER_CLASS, we have other Lifecycle approach as well, which is PER_METHOD - it is the default whether you define it or not.
@TestPropertySource(properties = { // Next by using these @TestPropertySource, I'm trying to inject some properties which are going to be leveraged during the unit testing process. During the unit testing, I want to populate these properties.spring.ai.openai.api-key by using an environment variable. If this environment variable is not available, it will consider the mentioned default value as a API key value.
        "spring.ai.openai.api-key=${OPENAI_API_KEY:test-key}",
        "logging.level.org.springframework.ai=DEBUG" // In the similar lines, I also defined another property by using this property I'm trying to set the log level as DEBUG for all the Spring AI related packages.
})
class SpringaiApplicationTests {

    @Autowired // Using this annotation, I'm trying to do fill level injection.
    private ChatController chatController; // This is the 1st bean that I want to inject. We have a ChatController class and inside this class only we have created all the Rest APIs. Since we want to invoke these Rest APIs from our unit testing logic, we need to make sure we are injecting this bean into this class.

    @Autowired
    private ChatModel chatModel; //I'm also going to inject a bean of type ChatModel. Since as of now we are using open AI as a dependency inside the pom.xml, an object of OpenAiChatModel is going to be created and that is what is going to be injected into this ChatModel(I) reference. If you navigate to this ChatModel(I) and click on the f(x) - Nothing but If you look for the dependencies - There is a single impl class with the name OpenAiChatModel. The bean of this class is going to be created by the framework behind the scenes and that is what is going to be injected here. Nothing but, the same I'm trying to inject into this test related class.

    private ChatClient chatClient;
    private RelevancyEvaluator relevancyEvaluator;
    private FactCheckingEvaluator factCheckingEvaluator;

    // Minimum acceptable relevancy score
    @Value("${test.relevancy.min-score:0.7}")
    private float minRelevancyScore;

    @Value("classpath:/promptTemplates/factcheck.st")
    Resource factCheckTemplate;

    @Value("classpath:/promptTemplates/hrPolicy.st")
    Resource hrPolicyTemplate; // Here, just like how I'm injecting fact checking template above, very similarly, I have to inject the HR policy template because this will act as an contextual information inside my unit testing.

    /** On top of this method, I'll mention the annotation @BeforeEach. So whatever logic that I'm going to write inside this setup() method, it is going to be executed just before the execution of the unit testing method(s). Inside this method, I will do some initialization of the required beans and objects. But before that, let me inject a couple of beans into this unit testing class as discussed in comments above.
     * Inside this setup() method I'll try to create an object of ChatClientBuilder by invoking ChatClient.builder() method. To this builder() method, we need to provide the ChatModel bean as an input. The same I'm trying to provide, followed by I'm going to fluently invoke the defaultAdvisors() method and to this method I'll pass the object of SimpleLoggingAdvisor. Once we injected the required advisors, I can mention the semicolon and on the left hand side I'll catch the output by using a variable of type ChatClient.Builder and the variable name I'll try to mention a ChatClientBuilder.
     * Now from the chatClientBuilder variable or object we can create a bean of ChatClient. So we just have to invoke the build() method by using ChatClientBuilder object. And on the left hand side I'll try to assign whatever output that I get into the chatClient field that we have defined inside this class above by using this.chatClient. Next I'll try to create an object of RelevancyEvaluator. Let me type this.relevancyEvaluator and on the right hand side I'll just simply create the object of RelevancyEvaluator by using the constructor of this class. And to the constructor of this class, we need to pass the object of ChatClientBuilder. The same I'm trying to provide here. This completes the setup part.
     * */
    @BeforeEach
    void setup() throws IOException {
        ChatClient.Builder chatClientBuilder =
                ChatClient.builder(chatModel).defaultAdvisors(new SimpleLoggerAdvisor());
        this.chatClient = chatClientBuilder.build();
        this.relevancyEvaluator = new RelevancyEvaluator(chatClientBuilder);
//        this.factCheckingEvaluator = FactCheckingEvaluator.builder(chatClientBuilder).build();
        this.factCheckingEvaluator = FactCheckingEvaluator.builder(chatClientBuilder)
                .evaluationPrompt(factCheckTemplate.getContentAsString(Charset.defaultCharset()))
                .build();
    }

    /** We need to make sure to mention this @Test annotation on top of the method. I'm also going to mention @DisplayName annotation and to this annotation I'm providing a description like should return relevant response for basic geography question. So, whatever information that we are trying to provide to this annotation, it is going to describe what you are trying to test by using this test method. After the @DisplayName annotation, I'm going to mention @Timeout annotation as well. To this annotation, I'll mention 30 as a value 30 means 30s. So, I'm giving a target to complete entire unit testing within 30s. This way you can also test the responsiveness of the LLM models. If some LLM model it is taking more than 30s, then it is an indication to you that the LLM is facing some performance issues or network issues.
     * Inside the test method first I'm going to define a question under the "Given" section. This will be the input to the ChatController method. So the question is what is the capital of Kenya? Feel free to change the same based upon your country name. "Given" this question/input, we want to invoke the actual Rest API present in the ChatController - nothing but "When" section. So, using the ChatController I'm going to invoke the chat() method and to the same I'll provide the question variable as an input and whatever output that I'm going to get from the chat() method, I'll catch it with the variable name as aiResponse. At this point of time, we are invoking the actual Rest API or the logic that we have written inside the controller logic. This logic, it is going to give us the aiResponse. As a next step, we need to make sure that this aiResponse is relevant to the question that we asked as that's the whole intention of writing this unit testing method. This is where the evaluator components or implementation classes they are going to help us.
     * Since we are looking to check the relevancy of the response, we need to make sure to invoke the evaluate method of RelevancyEvaluator class. So this method it is going to accept the request in the form of EvaluationRequest object. If you navigate to this EvaluationRequest class, Inside this class we have multiple overloaded constructors. One of them is a constructor which is going to accept the userText and responseContent. In case if you want to pass some contextual information, then you need to use this third constructor where you can pass userText, dataList and responseContent. We also have another constructor which is going to accept only the contextual information and the responseContent. We're going to use this constructor while we are exploring the fact checking evaluator. For now let's try to use this very first constructor i.e., EvaluationRequest(String userText, String responseContent). Reason: because we don't have any contextual information to send to the LLM model. Here I'll try to create an object of EvaluationRequest and here to the constructor I'm passing the original question that we posted to the ChatController method and the original response that we received from the LLM model. Now this EvaluationRequest object I can pass as an input while invoking the evaluate() method as can be visulaized below.
     * So let me invoke the evaluate() method by using the RelevancyEvaluator. From this method, we are going to get the output in the form of EvaluationResponse and by using this response object now I can write some unit testing checks as can be visualized below. We need to import this assertThat. It is a static method that's why let me mention a static import statement at the top. So inside the Assertions class we have this assertThat static method. The same I'm trying to import and by using the assertThat, I'm checking if the aiResponse that we received from the ChatController method if it is blank if it is not blank, then it should be pass. Otherwise, we are going to make the unit testing case as fail. This way we can pass any number of assert statements to this assertAll() method. All these are basic unit testing concepts which you already know. That's why I'm not trying to discuss in detail about them. But I'm assuming you're getting some clarity about the purpose of these methods. After these initial assert check, I have defined another assert check as well, where we are checking if the response.isPass() is true, then we are going to make this unit testing case as successful. Otherwise, we are going to fail it with the message the answer was not considered relevant for a given question and response. Unless this isPass() returns a true value, this entire assert logic will not pass.
     * In order to make this entire test method to pass successfully, both these assert statement needs to be passed. So the first one is the aiResponse should not be a blank and the second one is whatever response that we get after invoking the RelevancyEvaluator, it should return true value under these isPass boolean variable. We can also write one more assert logic to check the relevancy score as well. As of now, it is not going to make any sense but in the future, if the framework logic gets updated to calculate an actual relevancy score in those scenarios this check is going to be helpful. Let me define a variable at the top with the name as minimumRelevancyScore. The value into this variable we can either inject by using a property Otherwise it is going to consider this default value of 0.7. Unless the relevancy score is  > than 0.7 value I'm not going to make the test case pass. So let's use these minimumRelevancyScore and write one more assert statement. I'm going to define one more lambda expression which is going to this time check what is the score value. I need to invoke the getScore() method. If this get score value is greater than a given value, then only I want to pass the entire test case. So let me invoke the isGreaterThan() method and to the same I'll pass the minimumRelevancyScore variable as an input. If needed we can also build an fail message as well, just like how we have this with fail message here for isPass(). Here also, also, I can mention a fail message by invoking the withFailMessage() method. Here we are throwing a fail message. The given score is lower than minimum required value for this question and response.
     * Like this now, I think our first unit testing method is ready. We can try to test this method, but before that let's make sure to inject this environment variable into this unit testing configurations. What I have to do I just have to right-click here inside this class and select these modify run configurations. In this pop up window, please make sure to create an environment variable along its value. Once the value is mentioned we can click on this apply and ok. Next we can try to execute this unit testing scenario. We can either select this run option here or you can directly run this unit testing method here as well. For now I'll try to trigger the unit testing by using the run in debug button on the LHS of our test class name. Let me select the DEBUG option. After a few seconds, the entire unit testing case is marked as successful. That's why I'm able to see these test passed symbol. This gives a confidence to us that whatever logic that we have written, it is working properly. We can also try to debug this method. Let me keep a breakpoint at the line of code, i.e.,EvaluationRequest evaluationRequest = new EvaluationRequest(question, aiResponse); and followed by at the line of code, i.e.,Assertions.assertAll(() -> assertThat(aiResponse).isNotBlank(), as well. Once the breakpoints are enabled, we can try to trigger the unit testing method by using the debug option. With this, the breakpoint is going to stop at the line of code i.e.,EvaluationRequest evaluationRequest = new EvaluationRequest(question, aiResponse); Like this we can visualize that the LLM model responded with a answer saying that the capital of Kenya is Nairobi. Let me release the breakpoint, which is going to trigger one more call to the LLM model by the framework. This time after the LLM is executed we are going to get aiResponse object with the passed value as true and the score as 1.0 with the feedback as empty value.
     * Let me release this breakpoint, which is going to mark my unit testing method as fail because we waited for longer period of time. Maybe what I can do is, I can disable these breakpoints and retrigger one more time. This time it should get successful because the response is going to get within 30s. If you are interested, you can debug further by going into this evaluate() method. Inside this method only and another call to the LLM will be made by the Spring AI framework. So inside this evaluationResponse, if we have a value as "yes" these variables will be populated. And by using these variables inside our unit testing logic, we have built all these assert statements. With what we have discussed do far, I hope you are crisp clear on how to use this relevancy evaluator. Let's see the demo of fact checking evaluator in the next session.
     * */
    @Test
    @DisplayName("Should return relevant response for basic geography question")
    @Timeout(value = 30)
    void evaluateChatControllerResponseRelevancy() {
        // Given
        String question = "What is the capital of Kenya ?";

        // When
        String aiResponse = chatController.chat(question);
        EvaluationRequest evaluationRequest = new EvaluationRequest(question, aiResponse);
        EvaluationResponse response = relevancyEvaluator.evaluate(evaluationRequest);

        Assertions.assertAll(() -> assertThat(aiResponse).isNotBlank(),
                () -> assertThat(response.isPass())
                        .withFailMessage("""
                                ========================================
                                The answer was not considered relevant.
                                Question: "%s"
                                Response: "%s"
                                ========================================
                                """, question, aiResponse)
                        .isTrue(),
                () -> assertThat(response.getScore())
                        .withFailMessage("""
                                ========================================
                                The score %.2f is lower than the minimum required %.2f.
                                Question: "%s"
                                Response: "%s"
                                ========================================
                                """, response.getScore(), minRelevancyScore, question, aiResponse)
                        .isGreaterThan(minRelevancyScore));

    }

    /** I'm updating the display name to "Should return factually correct response for gravity related question" Coming to the question, the question will be who discovered the law of universal gravitation? We all know Newton discovered laws related to universal gravitation. So for this question, the LLM might respond with some response, the same we are trying to catch here using the variable aiResponse.
     * So this AI response, whatever generated by LLM, we want to make sure that it is actually correct and relevant. Basically, with the fact checking, we're going to perform the both operations, whether the answer is relevant and if it is valid, only if it is a relevant answer, then only it is going to be accepted as a valid answer. There won't be a scenario where the answer is valid, but it is not relevant. This time I want to leverage fact checking evaluator. So what I have to do here, just after this relevancy evaluator secondary field above, I'm going to create a secondary field of type FactCheckingEvaluator with the variable name "factCheckingEvaluator". To this variable, we need to assign the bean of FactCheckingEvaluator - so, Inside the setup method, I'm going to write a small logic to do the same i.e., this.factCheckingEvaluator = FactCheckingEvaluator.builder(chatClientBuilder).build() and as can be visualized, And to this builder() method, we need to pass the ChatClient builder and towards the end, we need to invoke the build() method.
     * Now I can use this bean#factCheckingEvaluator inside my unit testing method to invoke the method#evaluate. We're trying to pass this EvaluationRequest as an input to this evaluate() method. If you try to open/navigate to this EvaluationRequest constructor, so we're only passing the "userText" question and whatever "responseContent" generated by the AI. If you see that constructor's logic behind the scenes it is going to invoke another constructor using the logic i.e., this(userText, Collections.emptyList(), responseContent);. If you navigate to that, you will visulaize that the constructor being invoked has the signature i.e., public EvaluationRequest(String userText, List<Document> dataList, String responseContent). Like this to this cother constructor, it is also passing user question, the LLM response, and as a second parameter, it is also passing the dataList. So this data list is nothing but the contextual information that we want to pass to the LLM model. Since we are not sending anything, the second parameter will go as an empty value.
     * Before I try to test this, I will try to replace the entire "then" section with the new test code/objectives. Note: While we are evaluating fact checking, we don't need to check for the relevancy score like we did in the test method#evaluateChatControllerResponseRelevancy. So that's why this time the code will be very less because we're only going to confirm whether the response is pass or not. If you try to understand the test code objectives that I have written first, I'm checking with the AI response that we received is not blank. If yes, then I'm also checking whether the response that I received from the fact checking evaluator is pass. If yes, it is going to pass the unit testing. Otherwise, we're going to fail it with this message saying that the response was not considered factually correct, for this question, response and context. So for the context, anyway, we're not sending anything. So for now, I'll just send some empty value as a context. Otherwise you can get rid of this context and this third parameter as well. That also works.
     * Let's visualize what is happening inside this evaluate() method. Theere it is trying to use an "evaluationPrompt" which will come from "DEFAULT_EVALUATION_PROMPT_TEXT" - the default evaluation prompt text constant. This is the prompt that we are going to send when we are trying to ask to perform the fact check. The prompt is, "evaluate whether or not the following "claim" is supported by the provided document respond with yes, if the claim is supported or no, if it is not". Like this, we should pass the {document} along with the {claim}. So claim is nothing but whatever the response that is provided by the LLM for our initial prompt and coming to that document, these are the supporting documents. But in our case, we are not sending any supporting documents haha! If you visualize inside our unit testing logic, when we are invoking the constructor i.e., new EvaluationRequest(question, aiResponse) here, internalyy whe the other construstor is invoked i.e., this(userText, Collections.emptyList(), responseContent); we are passing the empty data as a document or the supporting document and with this, we are going to face some issue haha!
     * First, let's visualize what is the issue that we are going to face, followed by we can try to solve it by writing our own prompt template. So what I'll do is I'll try to increase the timeout to 300 for our unit testing. And for the first unit testing method#evaluateChatControllerResponseRelevancy, I will try to comment the @Test annotation. Reason: So that we are not going to invoke this method#evaluateChatControllerResponseRelevancy unnecessarily. Now, let's keep a breakpoint at the line of code i.e., Assertions.assertAll(... and inside the inside the FactCheckingEvaluator evaluate() method as well I'm going to keep a breakpoint at the line of code i.e., boolean passing = "yes".equalsIgnoreCase(normalizedResponse); Now, initiate the unit testing in debug mode. The breakpoint stopped inside my FactCheckingEvaluator. The "normalizedResponse" that my istructor got is "no". My self I got "yes" even with the empty dataList/ supporting document haha! Focusing on what my instructor got, incase you bump into the same scenarion in future - That means when I ask my LLM to do some fact checking based upon the "claims" and the "document" that we are passing, it is responding "no". Let's visualize why it is responding no. Under the request, first, we are taking the "response" that is generated by the LLM initially i.e., "The law of universal gravitation was discovered and formulated by Sir Isaac Newton" -  We know this is a valid response. But coming to the "context", we are sending empty value or empty data.
     * Since we are sending this empty data inside the prompt that we are sending to the LLM under this "document", we are going to pass empty data. So with this, what the LLM it is trying to do is it is trying to validate whether the given claim is valid based upon the document content that we are sending. Since we are not sending any document content, it is failing my unit testing by sending "no" as a response. Basically what is happening here is the framework people, when they develop this evaluator default prompt, they consider always we are going to send the contextual information and this is going to work perfectly for the RAG scenarios. But what if there is a scenario where always we don't want to send the contextual information? Sometimes we want the LLM to perform the fact checking based upon its own knowledge. For such scenarios, we have to define our own custom evaluation prompt template. So what I can do here is I can go to the resources prompt templates and here I can try to create a new file with the name factcheck.st. Inside this, I'm going to define my own system prompt that my LLM should follow when it is trying to perform the fact checking. This time I'm clearly giving instructions to the LLM saying that if the document fully supports a claim, respond with yes. If the document partially supports a claim, use your own general knowledge to verify the remaining information. In case if the document contradicts any part of the claim, respond with no. If no document is provided, rely entirely on your own general knowledge - This is the point which is going to handle our scenario. In our scenario, as of now, we are not sending any document data or contextual data. And finally, I'm saying respond only with yes or no, don't provide explanation. And this will be the placeholder for {document} and this will be the {claim} placeholder.
     * We can try to use this prompt template inside our logic. What I can do is when I'm trying to create the bean of FactCheckingEvaluator, I can ask it to consider my own prompt template. First let me inject the template as a dependency into this class as can be seen above. Next, after this builder() method, before invoking this build() method, I can invoke evaluationPrompt() method. To this I can pass the fact checking template followed by I need to invoke the getContentAsString(). And to this method, I need to pass charset or default charset. With this small change, I'm trying to give my own system prompt to the FactCheckingEvaluator.  i.e., evaluationPrompt(factCheckTemplate.getContentAsString(Charset.defaultCharset())). Save the changes, do a build and retest you test method by running your test class in debug mode. This time we should get successful response. This time also the breakpoint stopped. And if I hover on to this variable evaluation response, I have the value yes. This is because we have given clear instructions and this time though the document contextual data is empty, the LLM model, it has used its own knowledge to perform the fact checking. Let me release this breakpoint, which will mark my unit testing case as successful. We can try to test some negative scenario and see if it is working. But before that, let me go to the FactCheckingEvaluator. This time I want to put a breakpoint at line of code i.e., var context = doGetSupportingData(evaluationRequest); so that we can modify the "response" that LLM generated initially. Save , build and restart the unit testing scenario again. As part of the response, as you can see, the LLM generated "The law of universal gravitation was formulated by Sir Isaac Newton. What I can do is I can try to change this value by removing Newton and mentioning my name. How? In the debug console, right-click on that "response" and the click on "Set Value" or click F2 to do this change/modify. Next, press enter and release the breakpoint, you know what is going to happen. Obviously, this is not a valid answer haha! And that's why my unit testing failed with the failed message that we have given.
     * With what we have discussed so far, I hope you are clear on how we have performed the fact checking by using this FactCheckingEvaluator. Let's try to take a RAG scenario in the next scenario.
     * */
    @Test
    @DisplayName("Should return factually correct response for gravity-related question")
    @Timeout(value = 30)
    void evaluateFactAccuracyForGravityQuestion() {
        // Given
        String question = "Who discovered the law of universal gravitation?";

        // When
        String aiResponse = chatController.chat(question);
        EvaluationRequest evaluationRequest = new EvaluationRequest(question, aiResponse);
        EvaluationResponse response = factCheckingEvaluator.evaluate(evaluationRequest);

        // Then
        Assertions.assertAll(
                () -> assertThat(aiResponse).isNotBlank(),
                () -> assertThat(response.isPass())
                        .withFailMessage("""
                        ========================================
                        The response was not considered factually accurate.
                        Question: %s
                        Response: %s
                        Context: %s
                        ========================================
                        """, question, aiResponse, "")
                        .isTrue());

    }

/** You already know the purpose of the @Test, @DisplayName and @Timeout annotations.
 * The question that we are going to ask the LLM is how many paid leaves do employees get annually? For this question, we are going to send to the LLM by invoking the promptStuffing method available inside the ChatController, whatever response that we receive from the LLM, the same we are going to pass on to the evaluator. But before that, we need to retrieve the relevant context inside our unit testing method. Our relevant context is present inside this HR policy template i.e, "hrPolicyTemplate". That's why I'm trying to use the same and invoke this getContentAsString and whatever I receive as an output that I'm storing inside the variable i.e., "retrievedContext"
 * Once I have the AI response retrieved context and the question of the user in my hand, this time while I'm trying to create the object of evaluation request, I'm passing the question and the contextual information as a list of documents along with the AI response that I have received. So, if I open this constructor, you will be able to see this constructor is accepting all the contextual information as a list of documents. In my scenario, I have a single document That's why I'm passing it by using this new Document. But in case if you are using a pure RAG scenario where you have all your contextual data inside a vector store, you should be able to load that information at this line i.e., String retrievedContext = hrPolicyTemplate.getContentAsString(Charset.defaultCharset()); How to do so, you know as we have stepping stone knowledge around the same from our previous discussions including the code. Instead of relying on the prompt template, you can write some code to load the contextual information from the vector store and pass on the same to the evaluation request.
 * Next, you know the story, we're going to invoke the evaluate method of the fact checking and based upon the response, we're going to perform the check(s) below. And accordingly, we're going to either pass or fail our unit testing. So the only difference between a proper RAG and non-RAG unit testing is the creation of the evaluation request object. In the second and the first unit testing methods We're simply passing question and a response as an input inside this constructor. You can visualize the framework is passing the second parameter as empty, which is the contextual information. Now, you can go ahead and try to test all these three unit testing methods inside this class by uncommenting the @Test annotation where commented. You can make sure the test timeout to test the responsiveness of the LLM model is 30 seconds for all the test cases. Hurreey! All the three methods are validated successfully.
 * */
    @Test
    @DisplayName("Should correctly evaluate factual response based on HR policy context (RAG scenario)")
    @Timeout(value = 30)
    public void evaluateHrPolicyAnswerWithRagContext() throws IOException {
        // Given
        String question = "How many paid leaves do employees get annually?";

        // When
        String aiResponse = chatController.promptStuffing(question);
        String retrievedContext = hrPolicyTemplate.getContentAsString(Charset.defaultCharset());

        EvaluationRequest evaluationRequest = new EvaluationRequest(
                question,List.of(new Document(retrievedContext)),
                aiResponse
        );

        EvaluationResponse evaluationResponse = factCheckingEvaluator.evaluate(evaluationRequest);

        // Then
        Assertions.assertAll(
                () -> assertThat(aiResponse).isNotBlank(),
                () -> assertThat(evaluationResponse.isPass())
                        .withFailMessage("""
                        ========================================
                        The response was not considered factually accurate.
                        Question: %s
                        Response: %s
                        Context: %s
                        ========================================
                        """, question, aiResponse, retrievedContext)
                        .isTrue());
    }



}
