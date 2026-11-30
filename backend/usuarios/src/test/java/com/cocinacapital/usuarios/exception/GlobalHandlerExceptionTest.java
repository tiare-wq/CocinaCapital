package com.cocinacapital.usuarios.exception;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import static org.junit.jupiter.api.Assertions.*;
class GlobalHandlerExceptionTest {
 private final GlobalHandlerException handler=new GlobalHandlerException();
 @Test void resourceNotFound(){ var r=handler.handlerResourceNotFoundException(new ResourceNotFoundException("No existe")); assertEquals(HttpStatus.BAD_REQUEST,r.getStatusCode()); assertEquals("Resource Not Found",r.getBody().getNombre()); assertEquals(404,r.getBody().getCodigo()); assertEquals("No existe",r.getBody().getMensaje()); }
 @Test void illegalArgument(){ var r=handler.handlerIllegalArgumentException(new IllegalArgumentException("Dato inválido")); assertEquals(HttpStatus.BAD_REQUEST,r.getStatusCode()); assertEquals("Illegal Argument Exception",r.getBody().getNombre()); assertEquals("Dato inválido",r.getBody().getMensaje()); }
 @Test void validationPrimerError(){ var b=new BeanPropertyBindingResult(new Object(),"target"); b.addError(new FieldError("target","email","Email inválido")); var e=new MethodArgumentNotValidException(null,b); var r=handler.handlerMethodArgumentNotValidException(e); assertEquals(HttpStatus.BAD_REQUEST,r.getStatusCode()); assertEquals("Email inválido",r.getBody().getMensaje()); }
 @Test void validationSinErrores(){ var b=new BeanPropertyBindingResult(new Object(),"target"); var e=new MethodArgumentNotValidException(null,b); var r=handler.handlerMethodArgumentNotValidException(e); assertEquals("Al menos uno de los campos no es válido",r.getBody().getMensaje()); }
 @Test void internalError(){ var r=handler.handlerException(new Exception("detalle")); assertEquals(HttpStatus.INTERNAL_SERVER_ERROR,r.getStatusCode()); assertEquals(500,r.getBody().getCodigo()); assertTrue(r.getBody().getMensaje().contains("detalle")); }
}
