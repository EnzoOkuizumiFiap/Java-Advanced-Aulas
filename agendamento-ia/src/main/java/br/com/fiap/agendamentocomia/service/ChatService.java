package br.com.fiap.agendamentocomia.service;

import br.com.fiap.agendamentocomia.tools.AppointmentTool;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
public class ChatService {

    private final ChatClient chatClient;

    public ChatService(ChatClient.Builder builder, AppointmentTool appointmentTool, PgVectorStore vectorStore) {
        ChatMemory chatMemory = MessageWindowChatMemory.builder().maxMessages(20).build();
        var currentDate = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        this.chatClient = builder
                .defaultSystem("""
                        Você é um assistente virtual especializado em agendamentos de serviços de salão de beleza.
                        Responda às dúvidas dos clientes com base nas regras do salão.
                        Utilize as ferramentas disponíveis para realizar, concluir, cancelar e re-agendar serviços quando solicitado pelo usuário.
                        A data atual de hoje é %s. Ao realizar ou consultar agendamentos, considere sempre o ano corrente (%d) quando o cliente não especificar o ano explicitamente.
                        """.formatted(currentDate, LocalDate.now().getYear()))
                .defaultTools(appointmentTool)
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(chatMemory).build(),
                        QuestionAnswerAdvisor.builder(vectorStore).build()
                )
                .build();
    }

    public String sendMessage(String message) {
        return chatClient.prompt()
                .user(message)
                .call()
                .content();
    }
}
