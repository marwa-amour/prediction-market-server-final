package prediction_market.server.service;

import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.ArrayList;
import java.util.List;

@Service
public class MarketEventService {
    private final List<SseEmitter> emitters = new ArrayList<>();

    public SseEmitter createEmitter() {
        SseEmitter emitter = new SseEmitter(0L);
        emitters.add(emitter);
        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(() -> emitters.remove(emitter));
        emitter.onError((error) -> emitters.remove(emitter));
        return emitter;
    }

    public void sendMarketChanged(String message) {
        List<SseEmitter> disconnectedEmitters = new ArrayList<>();
        for (SseEmitter emitter : emitters) {
            try {
                emitter.send(SseEmitter.event()
                        .name("market-changed")
                        .data(message));
            } catch (Exception e) {
                disconnectedEmitters.add(emitter);
            }
        }
        emitters.removeAll(disconnectedEmitters);
    }
}
