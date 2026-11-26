package com.get_tt_right.ai.tools;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.time.ZoneId;

/**The name of the class can be anything. On top of this class I'm trying to mention @Component annotation because I need to make sure I'm creating a bean of this class so that the same can be injected into the Spring AI framework. As a very first statement, I'm going to add a logger statement which we are going to use for our debugging purpose. Next, we need to define a Java method#getCurrentLocalTime which is going to have a logic of providing the current time based upon where the code is executing. Chek it out for what logic have written.
 *
 * */
@Component
public class TimeTools {

    private static final Logger LOGGER = LoggerFactory.getLogger(TimeTools.class);

    /**Tool capable of providing time of the current location where your code is executing
     * Since I'm executing this code from the Nairobi location, it should give the local current time value. The return type of the method will be String. Let me mention the method name as getCurrentLocalTime this method it is not going to accept anything as an input.
     * As a very first statement inside the method, I'm going to add a log statement saying that returning the current time in the user's time zone. Next, I'm going to write the actual logic of returning the current local time. We know inside Java there is a class with the name LocalTime, which is going to give us the LocalTime value.
     * So let me invoke that LocalTime.now followed by toString() method. The output from this statement I will try to return from the method. So with this now we have a Java method ready which is capable of returning the current local time. On top of this method I need to mention an annotation @Tool. So this is a special annotation developed by the Spring AI team. Whenever we want to expose the logic of a Java method as a tool, we can happily use this annotation.
     * But simply mentioning this annotation won't help. We need to provide as much details as possible by using this annotation, so that the LLM model can have the enough context on when this tool has to be invoked. The LLM model should not invoke this method if I ask some question related to Paris. That's why it is very important to provide additional information along with this @Tool annotation. The first information that we need to provide is name to the @Tool. So this name can be anything, but please make sure you are providing a name that is very relevant to the functionality exposed by the tool.
     * Here I'm going to mention the method name itself as a tool name. If you have multiple tools, we need to make sure that every tool is having an unique name. After that name, we need to provide the description details about this tool. So this description details are very important because by reading these description details only LLM model is going to have the understanding on when this tool has to be invoked. I'm mentioning the description as get the current time in the user's time zone. With this, now we successfully created a tool. but this tool has to be configured into our ChatClient bean. Check out the TimeChatClientConfig for more details.
     *
     * */
    @Tool(name="getCurrentLocalTime", description = "Get the current time in the user's timezone")
    String getCurrentLocalTime() {
        LOGGER.info("Returning the current time in the user's timezone");
        return LocalTime.now().toString();
    }

    /**Tool capable of providing time of any location
     * This is very similar to the method#getCurrentLocalTime that we have discussed above. For this second method, I have given the name as getCurrentTime and the same name I have provided for this tool as well. Under the tool description this time I have mentioned get the current time in the specified time zone. Inside the method logic I have a logger statement, and this time whatever Local Time that I'm sending from the method it is going to consider the time zone. Inside the Java, there is a concept of zone ID. If you pass that zone ID details to the now() method, it is going to provide the current time based upon the given zone ID.
     * How to get the zone ID value? To this zoneId we need to provide the zone value like if someone is asking that time about Australia, this is the value that they need to send - check out the ZoneId class for what I am talking about. You will see a mapping docstring for all this i.e.," ACT - Australia/Darwin". if someone is asking that time about Australia, this is the value "Australia/Darwin" that they need to send and internally this will be mapped to these zoneId "ACT". So whoever is trying to invoke this method they need to make sure they are passing that time zone information i.e., "Australia/Darwin". And based upon this time zone, the Java DateTime API it is going to do all the remaining magic. This time our method it is accepting an input parameter timezone of type String.
     * Who is going to provide the value to these input parameter. It is the LLM model. When the LLM model it is giving the instructions to the Spring AI client application to invoke so-and-so tool it is going to provide all the required information. For example, if I ask the time in my city Nairobi behind the scenes the LLM is smart enough to identify what is the time zone value for the Nairobi and that time zone value it is going to provide as an input to this tool. Since this input parameter is going to act as a tool input, we need to make sure we are mentioning this annotation @ToolParam just before this variable. To this @ToolParam also, we can mention details like required as true or false in our scenario, since it is mandatory. The default value of required parameter is true. So, you can mention it exlpicitly or you can just ignore. Coming to the description, I'm trying to mention "value representing the time zone". This gives enough information to the LLM what value it should send as an input, while it is giving instructions to invoke this tool.
     * Let me save this and do the build.
     * */
    @Tool(name = "getCurrentTime",
            description = "Get the current time in the specified time zone.")
    public String getCurrentTime(@ToolParam(
            description = "Value representing the time zone") String timeZone) {
        LOGGER.info("Returning the current time in the timezone {}", timeZone);
        return LocalTime.now(ZoneId.of(timeZone)).toString();
    }
}