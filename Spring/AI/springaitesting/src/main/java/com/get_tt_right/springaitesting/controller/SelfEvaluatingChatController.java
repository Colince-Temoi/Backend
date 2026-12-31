package com.get_tt_right.springaitesting.controller;

import com.get_tt_right.springaitesting.exception.InvalidAnswerException;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.evaluation.FactCheckingEvaluator;
import org.springframework.ai.evaluation.EvaluationRequest;
import org.springframework.ai.evaluation.EvaluationResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.nio.charset.Charset;
import java.util.List;
/**Catching Bad LLM Answers in Production with Runtime Checks.
 * -------------------------------------------------------------
 * Since the logic here is going to be same as that inside ChatController, I want to update the API paths as can be visualized because we can't have the duplicate API paths. Our target during this session is to make sure that the LLM models, they are responding properly to the end user for each and every request. In this kind of scenarios also, I can use a Spring AI evaluator component. Once my evaluator component is happy with the output, then only I'm going to return the response to the end user.
 * Otherwise, I'm going to throw an exception or return some failure message. This approach has both pros and cons. The advantages will be you are making sure that your end users are always going to get the proper response. Coming to the disadvantage, the token consumption will be double because you're trying to call the LLM model two times. By the way, it is completely possible or recommended as well to use some other LLM model during the evaluation process. In the unit testing logic that we have developed in the previous sessions, we're always relying on the same LLM model, both for the evaluation and for the actual business logic, but it is completely possible to use a different LLM model for the evaluation process.
 * To make our discussion simple, I'm trying to use the same model, but I strongly recommend you to set up a local LLM model, maybe by using Ollama or by using Docker so that you will not unnecessarily consume the tokens on the paid LLM model. The same applies for the demo that we are going to see in this session as well. Though I'm going to use the same OpenAI LLM model, I strongly recommend you to use another LLM model or a local LLM model to trigger the logic of Spring AI evaluation. How to leverage multiple LLM models in your Spring AI application? - this you already know. Inside this class, I'm going to create a Secondary variable of type FactCheckingEvaluator. Into this variable, I need to inject the bean of FactCheckingEvaluator. So inside this constructor, I can write all the logic. Check it out below.
 * So, what I'll do is - In our REST APIs below - I'll try to catch the response from the actual LLM model by using a variable aiResponse. Next line, I'm going to invoke the new private method#validateAnswer that we have developed and to this method, I'm passing both question and response as an input. Since I don't have any contextual information, I'm trying to populate here as empty in case, if you want to send some contextual information, then try to accept the same as 2nd parameter inside this method#validateAnswer, and by using the 2nd parameter you can try to populate the contextual information, but now I am keeping things very simple because we already discussed on how to populate the contextual information in the previous sessions - You can leverage that stepping stone knowledge in your real applications.
 * If this private method#validateAnswer is not throwing any runtime exception, then it's an indication to us that there is no problem with the LLM model response. That's why I'm trying to send the same back to the end user.
 * */
@RestController
@RequestMapping("/api")
public class SelfEvaluatingChatController {

    private final ChatClient chatClient;
    private final FactCheckingEvaluator factCheckingEvaluator;

    @Value("classpath:/promptTemplates/hrPolicy.st")
    Resource hrPolicyTemplate;

    /** The logic is very similar to what we have written inside the unit testing class. No rocket science! So first to this constructor, I'm trying to inject the FactCheckingTemplate as an input. Using the same FactCheckingTemplate, I'm trying to create the bean of FactCheckingEvaluator by invoking this builder() method to this builder() method, I'm passing the chat client builder followed by I'm invoking the evaluation prompt and towards the end, I'm invoking the build() method.
     * Once this FactCheckingEvaluator variable is fully initialized towards the end of this class, I'm going to create a private method#validateAnswer, which I'm planning to use inside my REST API methods. Check it out below for details.
     * */
    public SelfEvaluatingChatController(ChatClient.Builder chatClientBuilder,
            @Value("classpath:/promptTemplates/factcheck.st") Resource factCheckTemplate) throws IOException {
        this.chatClient = chatClientBuilder.defaultAdvisors(new SimpleLoggerAdvisor())
                .build();
        this.factCheckingEvaluator = FactCheckingEvaluator.builder(chatClientBuilder)
                .evaluationPrompt(factCheckTemplate.getContentAsString(Charset.defaultCharset())).build();
    }

    /** Please make sure you are importing this annotation from the Retry library. When using this annotation, I'm trying to pass two different important data. The first one is retryFor, using this I'm telling to the Spring Retry library, please perform the retry operation only if this REST API method throws InvalidAnswerException. We know whenever the answer is invalid, the code that we have written here, it is going to throw this exception.
     * Instead of performing the retry operation for all kinds of exceptions, it will be a nice idea to perform the retry only when this exception is happening inside our business logic. Coming to the 2nd the second parameter maxAttempts, by using the same, I'm telling to the framework how many maximum attempts that the framework has to perform whenever the code is throwing this runtime exception. So these maxAttempts will include the original first request as well.
     * I can try to keep a breakpoint here and try to test this, instead of sending "aiResponse" as a response to the valid answer, I'm going to send the response as the capital of Kenya is Arusha. We know this is an invalid answer and with that, we're going to get InvalidAnswerException. After making these changes before we try to test our REST API, I need to do one more change as well. I have to go to the Spring Boot main class. On top of this class, I need to mention an annotation @EnableRetry from the Retry library. This annotation is going to enable the retry mechanism inside my application.
     * */
    @Retryable(retryFor =  InvalidAnswerException.class,maxAttempts = 3)
    @GetMapping("/evaluate/chat")
    public String chat(@RequestParam("message") String message) {
        String aiResponse = chatClient.prompt().user(message)
                .call().content();
//        validateAnswer(message, aiResponse);
        validateAnswer(message, "The capital of Kenya is Arusha"); // This will help us to validate that the retry pattern is working. You can comment it out and uncomment the above once your testing + satisfaction is done.
        return aiResponse;
    }

    @GetMapping("/evaluate/prompt-stuffing")
    public String promptStuffing(@RequestParam("message") String message) {
        return chatClient
                .prompt().system(hrPolicyTemplate)
                .user(message)
                .call().content();
    }

    /** This method, it is going to accept message and answer as an input. By using both these values, it is going to populate the evaluation request. Once the request object is ready, by using the FactCheckingEvaluator, it is going to trigger the evaluate() method.
     * So whatever response that we get from this evaluate() method, if it has a false boolean value under this isPass(), it is going to throw a custom exception, InvalidAnswerException. So let's try to create this custom exception class as well inside the exception package. Check that out for details.
     * Like this now, our private method is ready! And now we can start leveraging it inside our REST API methods.
     * */
    private void validateAnswer(String message, String answer) {
        EvaluationRequest evaluationRequest =
                new EvaluationRequest(message, List.of(), answer);
        EvaluationResponse evaluationResponse = factCheckingEvaluator.evaluate(evaluationRequest);
        if (!evaluationResponse.isPass()) {
            throw new InvalidAnswerException(message, answer);
        }
    }

    /** So this method logic should execute only when this exception is being thrown by my code. On top of this private method, we need to mention an important annotation with the name @Recover. This is how you're going to tie up the @Retryable and @Recover annotation.
     * So inside the @Retryable, if you see, we are telling the retry operation should happen when this exception happens with a maximum attempts of three. Even after maximum attempts, if the same exception is being thrown again, then the framework will decide to execute the logic that we have mentioned inside this recover() method.
     * In simple terms, from this method, I'm simply returning a safe response i.e., "I'm sorry, I could not answer your question. Please try rephrasing it." When you develop these recover() private method, the name of this method can be anything, but please make sure that these methods accepting the same exception input parameter as whatever we have configured here under the retryFor. Apart from these requirements, you should also make sure that return type of the original method and the recover() method is same. In our scenario, both these methods, they have return type as String.
     * This time, if I save these changes and do the build, we should expect some meaningful response.
     * */
    @Recover
    public String recover(InvalidAnswerException exception) {
        return "I'm sorry, I couldn't answer your question. Please try rephrasing it.";
    }

}
