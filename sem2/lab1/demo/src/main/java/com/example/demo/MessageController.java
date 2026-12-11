package com.example.demo;

import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;

@RestController
public class MessageController {

    private List<String> userMessages = new ArrayList<>();
    private int maxMessages = 3;

    @GetMapping("/")
    public String helloWorld() {
        return "Hello, World!";
    }

    @GetMapping("/messages")
    public List<String> getAllMessages() {
        return userMessages;
    }

    @PostMapping("/messages")
    public String publishMessage(@RequestBody String message) {
        if (userMessages.size() >= maxMessages) {
            userMessages.remove(0);
        }
        userMessages.add(message);
        return "Message published successfully!";
    }

    @PutMapping("/messages/{index}")
    public String updateMessage(@PathVariable int index, @RequestBody String message) {
        if (index >= 0 && index < userMessages.size()) {
            userMessages.set(index, message);
            return "Message updated successfully!";
        }
        return "Message not found at index " + index;
    }

    @DeleteMapping("/messages/{index}")
    public String deleteMessage(@PathVariable int index) {
        if (index >= 0 && index < userMessages.size()) {
            userMessages.remove(index);
            return "Message deleted successfully!";
        }
        return "Message not found at index " + index;
    }

    @GetMapping("/messages/limit")
    public int getMaxMessages() {
        return maxMessages;
    }

    @PutMapping("/messages/limit/{limit}")
    public String setMaxMessages(@PathVariable int limit) {
        if (limit <= 0) {
            return "Limit must be greater than 0!";
        }
        maxMessages = limit;
        while (userMessages.size() > maxMessages) {
            userMessages.remove(0);
        }
        return "Limit updated to " + maxMessages;
    }
}