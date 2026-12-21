package com.doctors.assistant.service;

import com.doctors.assistant.entity.Appointment;
import com.doctors.assistant.entity.Doctor;
import com.doctors.assistant.repository.AppointmentRepository;
import com.doctors.assistant.repository.DoctorRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DoctorAssistantService {

    private static final Logger log = LoggerFactory.getLogger(DoctorAssistantService.class);

    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;
    private final WebClient webClient;
    private final ObjectMapper objectMapper;

    // In-memory store for conversation history (sessionId -> list of messages)
    private final Map<String, List<Map<String, Object>>> sessionStore = new java.util.concurrent.ConcurrentHashMap<>();

    @Value("${openai.model}")
    private String model;

    public DoctorAssistantService(DoctorRepository doctorRepository,
                                  AppointmentRepository appointmentRepository,
                                  WebClient.Builder webClientBuilder,
                                  @Value("${openai.api.key}") String apiKey,
                                  ObjectMapper objectMapper) {
        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
        this.objectMapper = objectMapper;
        this.webClient = webClientBuilder
                .baseUrl("https://api.openai.com/v1/chat/completions")
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .build();
    }

    @Transactional
    public String chat(String sessionId, String userMessage) {
        // 1. Retrieve or create conversation history
        List<Map<String, Object>> conversation = sessionStore.computeIfAbsent(sessionId, k -> new ArrayList<>());
        conversation.add(Map.of("role", "user", "content", userMessage));

        // 2. Prepare System Prompt
        String systemPrompt = createSystemPrompt();

        // 3. Interaction Loop (Agent Pattern)
        // We allow the AI to perform actions (tools) up to a limit to prevent infinite loops
        int maxTurns = 5;
        for (int i = 0; i < maxTurns; i++) {
            // Prepare messages for OpenAI: System Prompt + History
            List<Map<String, Object>> messagesToSend = new ArrayList<>();
            messagesToSend.add(Map.of("role", "system", "content", systemPrompt));
            messagesToSend.addAll(conversation);

            String aiResponse = callOpenAI(messagesToSend);

            if (aiResponse == null) return "I am currently unavailable. Please try again later.";

            // Check if the response is a JSON Action (Tool Call)
            try {
                // We attempt to parse. If it's plain text, it will throw or not have "action" field.
                JsonNode node = objectMapper.readTree(aiResponse);
                
                if (node.has("action")) {
                    // It is a tool call
                    String actionResult = executeAction(node);
                    
                    // Add the AI's request and the System's result to history
                    conversation.add(Map.of("role", "assistant", "content", aiResponse));
                    conversation.add(Map.of("role", "system", "content", "Tool Output: " + actionResult));
                    
                    // Continue loop to let AI process the result and reply to user
                    continue;
                }
            } catch (Exception e) {
                // Not JSON or not an action, treat as final text response
            }
            
            // If we are here, it's a final text response
            conversation.add(Map.of("role", "assistant", "content", aiResponse));
            return aiResponse;
        }
        
        return "I'm having trouble processing your request right now.";
    }

    private String createSystemPrompt() {
        List<Doctor> doctors = doctorRepository.findAll();
        String doctorContext = doctors.stream()
                .map(d -> d.getName() + " (" + d.getSpecialty() + ") - " + d.getWorkingHours())
                .collect(Collectors.joining("\n"));

        return """
                You are a helpful receptionist at 'Super Clinic'.
                Current Date/Time: %s
                
                Available Doctors:
                %s
                
                INSTRUCTIONS:
                1. If the user describes symptoms, identify the appropriate specialist from the list.
                2. If the user asks for a doctor, check if they exist.
                3. Before booking, ALWAYS check availability.
                4. If a slot is unavailable, suggest alternatives based on the doctor's working hours.
                5. You must obtain the patient's name and reason for visit (symptoms) before booking.
                
                TOOLS (Output strictly valid JSON only for these actions):
                - Check Availability: {"action": "check_availability", "doctorName": "Name", "time": "ISO-8601"}
                - Book Appointment:   {"action": "book_appointment", "doctorName": "Name", "time": "ISO-8601", "patientName": "Name"}
                - Book Appointment:   {"action": "book_appointment", "doctorName": "Name", "time": "ISO-8601", "patientName": "Name", "symptoms": "Reason"}
                
                If you are not performing an action, reply to the user in plain text.
                Do not wrap JSON in markdown code blocks.
                """.formatted(LocalDateTime.now(), doctorContext);
    }

    private String executeAction(JsonNode node) {
        try {
            String action = node.get("action").asText();
            String doctorName = node.get("doctorName").asText();
            LocalDateTime dateTime = LocalDateTime.parse(node.get("time").asText());
            
            Doctor doctor = doctorRepository.findByNameIgnoreCase(doctorName);
            if (doctor == null) return "Doctor " + doctorName + " not found.";

            if ("check_availability".equals(action)) {
                boolean exists = appointmentRepository.existsByDoctorAndAppointmentTimeAndIsBookedTrue(doctor, dateTime);
                return exists ? "Slot is BOOKED." : "Slot is AVAILABLE.";
            } 
            
            if ("book_appointment".equals(action)) {
                if (appointmentRepository.existsByDoctorAndAppointmentTimeAndIsBookedTrue(doctor, dateTime)) {
                    return "Failed: Slot already booked.";
                }
                String patientName = node.has("patientName") ? node.get("patientName").asText() : "Unknown";
                String symptoms = node.has("symptoms") ? node.get("symptoms").asText() : "N/A";
                Appointment appointment = new Appointment(doctor, patientName, dateTime, symptoms);
                appointmentRepository.save(appointment);
                return "Success: Appointment booked.";
            }
            
            return "Unknown action.";
        } catch (Exception e) {
            log.error("Error executing action", e);
            return "Error executing action: " + e.getMessage();
        }
    }

    private String callOpenAI(List<Map<String, Object>> messages) {
        try {
            Map<String, Object> requestBody = Map.of(
                    "model", model,
                    "messages", messages,
                    "temperature", 0.0
            );

            String response = webClient.post()
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            JsonNode root = objectMapper.readTree(response);
            String content = root.path("choices").get(0).path("message").path("content").asText();
            
            // Cleanup markdown if present
            if (content.startsWith("```json")) {
                content = content.substring(7);
            }
            if (content.endsWith("```")) {
                content = content.substring(0, content.length() - 3);
            }
            
            return content.trim();
        } catch (Exception e) {
            log.error("Error calling OpenAI", e);
            return null;
        }
    }
}