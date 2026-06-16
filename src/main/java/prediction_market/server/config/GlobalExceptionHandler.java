package prediction_market.server.config;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.NoHandlerFoundException;
import prediction_market.server.responses.BasicResponse;

@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<BasicResponse> handleNotFound() {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new BasicResponse(false, HttpStatus.NOT_FOUND.value(), null));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<BasicResponse> handleServerError(Exception exception) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new BasicResponse(false, HttpStatus.INTERNAL_SERVER_ERROR.value(), exception.getMessage()));
    }
}
