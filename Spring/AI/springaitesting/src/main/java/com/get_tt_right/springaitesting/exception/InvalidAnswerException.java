package com.get_tt_right.springaitesting.exception;

/** This custom exception class, it is going to extend the RuntimeException. Since we extended this RuntimeException class, we should also make sure to invoke the super class constructor along with the exception details.
 * Whenever I want to throw this exception, I'm going to pass the question and answer details to this constructor. By using those details, it is going to build the below visualized RuntimeException message. The same we are going to provide to the parent class as can be seen. The exception message is answer check fail. The answer is not correct for the question.
 * */
public class InvalidAnswerException extends RuntimeException {

    public InvalidAnswerException(String question, String answer) {
        super("Answer check failed: The answer \"" + answer + "\" " +
                "is not correct for the question \"" + question + "\".");
    }
}
