package prediction_market.server.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import prediction_market.server.service.MarketEventService;

@RestController
public class SseController extends BasicController {
    private final MarketEventService marketEventService;

    public SseController(MarketEventService marketEventService) {
        this.marketEventService = marketEventService;
    }

    @RequestMapping("/api/sse/stream")
    public SseEmitter stream() {
        SseEmitter emitter = marketEventService.createEmitter();
        try {
            emitter.send(SseEmitter.event().name("connected").data("connected"));
        } catch (Exception ignored) {
        }
        return emitter;
    }
}
