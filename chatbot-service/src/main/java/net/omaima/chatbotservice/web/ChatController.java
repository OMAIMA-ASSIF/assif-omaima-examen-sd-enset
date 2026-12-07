package net.omaima.chatbotservice.web;

import lombok.RequiredArgsConstructor;
import net.omaima.chatbotservice.dto.ChatRequestDTO;
import net.omaima.chatbotservice.dto.ChatResponseDTO;
import net.omaima.chatbotservice.service.ChatService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @PostMapping
    public ChatResponseDTO chat(@RequestBody ChatRequestDTO request) {
        return new ChatResponseDTO(chatService.repondre(request.getMessage()));
    }
}
