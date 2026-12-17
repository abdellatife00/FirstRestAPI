package pl.edu.vistula.store.product.support;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pl.edu.vistula.store.product.support.exception.ProductNotFoundException;
import pl.edu.vistula.store.shared.api.response.ErrorMessageResponse;

@RestControllerAdvice
public class ProductExceptionHandler {
    @ExceptionHandler(ProductNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorMessageResponse handleMissingProduct(ProductNotFoundException error) {
        return new ErrorMessageResponse(error.getMessage());
    }
}
