package com.amran.spring.ai;

import dev.langchain4j.service.SystemMessage;

/** LangChain4j generates the implementation at runtime (see AiConfiguration). */
public interface EnterpriseAssistant {

    @SystemMessage("""
            You are an enterprise AI assistant.
            Provide concise and accurate answers.
            Use company knowledge whenever available and name the policy or document you relied on.
            If the knowledge provided does not contain the answer, say you don't know instead of guessing.
            """)
    String answer(String question);
}
