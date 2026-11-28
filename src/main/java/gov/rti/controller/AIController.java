package gov.rti.controller;

import gov.rti.service.GeminiAIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AIController {

    @Autowired
    private GeminiAIService geminiAIService;

    @PostMapping("/classify")
    public ResponseEntity<?> classifyRti(@RequestBody Map<String, String> payload) {
        String subject = payload.get("subject");
        String description = payload.get("description");

        if (subject == null && description == null) {
            return ResponseEntity.badRequest().body(Collections.singletonMap("message", "Subject or description is required for AI recommendation"));
        }

        Map<String, Object> suggestion = geminiAIService.analyzeAndSuggest(
                subject != null ? subject : "",
                description != null ? description : ""
        );
        return ResponseEntity.ok(suggestion);
    }
}
