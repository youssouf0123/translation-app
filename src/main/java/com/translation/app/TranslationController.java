package com.translation.app;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/translate")
@CrossOrigin(origins = "*")
public class TranslationController {
    
    private final TranslationService translationService;

    public TranslationController(TranslationService translationService) {
        this.translationService = translationService;
    }
    
    @PostMapping("/en-fr")
    public TranslationResponse translateEnToFr(@RequestBody TranslationRequest request) {
        String translated = translationService.translateEnglishToFrench(request.getText());
        return new TranslationResponse(translated);
    }
    
    @PostMapping("/fr-en")
    public TranslationResponse translateFrToEn(@RequestBody TranslationRequest request) {
        String translated = translationService.translateFrenchToEnglish(request.getText());
        return new TranslationResponse(translated);
    }
    
    @GetMapping("/health")
    public HealthResponse health() {
        return new HealthResponse("OK", "Translation service is running");
    }
    
    public static class TranslationRequest {
        private String text;
        
        public String getText() {
            return text;
        }
        
        public void setText(String text) {
            this.text = text;
        }
    }
    
    public static class TranslationResponse {
        private String translatedText;
        private String status;
        
        public TranslationResponse() {}
        
        public TranslationResponse(String translatedText) {
            this.translatedText = translatedText;
            this.status = "success";
        }
        
        public String getTranslatedText() {
            return translatedText;
        }
        
        public void setTranslatedText(String translatedText) {
            this.translatedText = translatedText;
        }
        
        public String getStatus() {
            return status;
        }
        
        public void setStatus(String status) {
            this.status = status;
        }
    }
    
    public static class HealthResponse {
        private String status;
        private String message;
        
        public HealthResponse() {}
        
        public HealthResponse(String status, String message) {
            this.status = status;
            this.message = message;
        }
        
        public String getStatus() {
            return status;
        }
        
        public void setStatus(String status) {
            this.status = status;
        }
        
        public String getMessage() {
            return message;
        }
        
        public void setMessage(String message) {
            this.message = message;
        }
    }
}
