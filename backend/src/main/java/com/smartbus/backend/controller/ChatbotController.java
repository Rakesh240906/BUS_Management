package com.smartbus.backend.controller;

import com.smartbus.backend.entity.Route;
import com.smartbus.backend.entity.Stop;
import com.smartbus.backend.repository.RouteRepository;
import com.smartbus.backend.repository.StopRepository;
import com.smartbus.backend.repository.TripRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/chatbot")
public class ChatbotController {

    @Value("${openai.api.key:}")
    private String openAiKey;

    private final RouteRepository routeRepository;
    private final StopRepository stopRepository;
    private final TripRepository tripRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    public ChatbotController(RouteRepository routeRepository,
                             StopRepository stopRepository,
                             TripRepository tripRepository) {
        this.routeRepository = routeRepository;
        this.stopRepository = stopRepository;
        this.tripRepository = tripRepository;
    }

    @PostMapping("/ask")
    public ResponseEntity<Map<String, String>> askChatbot(@RequestBody Map<String, String> request) {
        String question = request.getOrDefault("question", "");
        String answer;

        // Try Ollama first as requested
        answer = callOllama(question);
        
        // Final fallback if Ollama and OpenAI both fails
        if (answer == null || answer.isBlank()) {
            answer = keywordFallback(question);
        }

        Map<String, String> responseBody = new HashMap<>();
        responseBody.put("answer", answer);
        return ResponseEntity.ok(responseBody);
    }

    private String callOllama(String question) {
        try {
            List<Route> routes = routeRepository.findAll();
            List<Stop> stops = stopRepository.findAll();
            long activeTrips = tripRepository.count();

            String routeNames = routes.stream().map(Route::getRouteName).limit(10).collect(Collectors.joining(", "));
            String stopNames  = stops.stream().map(Stop::getName).limit(15).collect(Collectors.joining(", "));

            String systemInstructions = 
                "You are the 'Smart Bus Neural Guide', a conversational AI for Coimbatore public transport. " +
                "Think and act like ChatGPT or Copilot. Be professional, helpful, and concise. " +
                "CONTEXT: We have " + routes.size() + " routes total (Major: " + routeNames + "). " +
                "We cover " + stops.size() + " stops (Key: " + stopNames + "). " +
                "There are " + activeTrips + " buses physically running right now. " +
                "If asked for routes, don't just list all IDs; give a helpful summary. " +
                "If you don't know something, ask the user for their origin or destination.";

            String fullPrompt = systemInstructions + "\n\nUser Question: " + question + "\nNeural Guide Answer:";

            Map<String, Object> body = new LinkedHashMap<>();
            body.put("model", "llama3"); 
            body.put("prompt", fullPrompt);
            body.put("stream", false);
            Map<String, Object> options = new HashMap<>();
            options.put("temperature", 0.7);
            body.put("options", options);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            
            ResponseEntity<Map> response = restTemplate.postForEntity(
                "http://localhost:11434/api/generate", entity, Map.class
            );

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                return (String) response.getBody().get("response");
            }
        } catch (Exception e) {
            System.err.println("Ollama connection refused or failed. Using Neural Fallback...");
        }
        return null;
    }

    private String keywordFallback(String question) {
        List<Route> routes = routeRepository.findAll();
        long activeTrips   = tripRepository.count();

        String q = question.toLowerCase();

        if (q.contains("route") || q.contains("available") || q.contains("which")) {
            return "I see you're looking for route information! 🚍 In our Coimbatore network, we have " + routes.size() + 
                   " distinct routes currently active. To get the exact bus for your journey, simply use the **Transit Planner** on the left. " +
                   "I'll analyze all " + activeTrips + " live trips and show you the fastest options!";
        }
        if (q.contains("stop") || q.contains("where")) {
            return "We cover a vast area of Coimbatore with high-density nodes. If you're looking for a specific stop, search for it in our **Transit Planner**. " +
                   "I'll then pinpoint the live location of every bus approaching that station!";
        }
        if (q.contains("seat") || q.contains("crowd") || q.contains("available")) {
            return "Comfort is king! 👑 Check the **Crowd Density** indicators on each bus card. A 'Green' rating means plenty of seats, while 'Red' means it's a popular choice right now. " +
                   "Average fleet occupancy is currently holding steady at 60%.";
        }
        if (q.contains("hello") || q.contains("hi") || q.contains("hey")) {
            return "Hello! I'm your Neural Transit Assistant. 👋 I'm here to make your Coimbatore commute seamless. What can I help you discover today?";
        }
        if (q.contains("fare") || q.contains("ticket") || q.contains("cost")) {
            return "Fares are calculated based on your journey's link density, typically between ₹5 and ₹30. " +
                   "Your conductor will issue a thermal ticket on-board. Check the **Insights** tab for your optimization stats!";
        }
        
        return "I'm here to help you navigate our live Coimbatore bus grid! 🚌 I have telemetry data from " + activeTrips + 
               " active buses across the city. Try asking about specific routes, crowd levels, or fares!";
    }
}
