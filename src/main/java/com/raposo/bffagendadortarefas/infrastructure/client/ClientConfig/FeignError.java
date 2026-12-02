package com.raposo.bffagendadortarefas.infrastructure.client.ClientConfig;

import com.raposo.bffagendadortarefas.infrastructure.exceptions.BusinesseException;
import com.raposo.bffagendadortarefas.infrastructure.exceptions.ConflictException;
import com.raposo.bffagendadortarefas.infrastructure.exceptions.ForbiddenException;
import com.raposo.bffagendadortarefas.infrastructure.exceptions.IllegalArgumentException;
import com.raposo.bffagendadortarefas.infrastructure.exceptions.ResourceNotFoundException;
import com.raposo.bffagendadortarefas.infrastructure.exceptions.UnauthorizedException;
import feign.Response;
import feign.codec.ErrorDecoder;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class FeignError implements ErrorDecoder {

    // "metodo" é a identificação da chamada Feign, ex.: UsuarioClient#salvaUsuario(...)
    @Override
    public Exception decode(String metodo, Response response) {

        String mensagem = "Erro " + response.status() + " em " + metodo + ": " + lerCorpo(response);

        // switch com setas: cada status vira a exceção de mesmo significado
        return switch (response.status()) {
            case 400 -> new IllegalArgumentException(mensagem);
            case 401 -> new UnauthorizedException(mensagem);
            case 403 -> new ForbiddenException(mensagem);          // classe nova (abaixo)
            case 404 -> new ResourceNotFoundException(mensagem);
            case 409 -> new ConflictException(mensagem);
            default  -> new BusinesseException(mensagem);
        };
    }

    private String lerCorpo(Response response) {
        // O corpo pode ser nulo ou vazio quando o serviço responde sem conteúdo
        if (response.body() == null) {
            return "(sem corpo)";
        }
        try (InputStream entrada = response.body().asInputStream()) {
            String texto = new String(entrada.readAllBytes(), StandardCharsets.UTF_8);
            return texto.isBlank() ? "(sem corpo)" : texto;
        } catch (IOException e) {
            return "(não foi possível ler o corpo)";
        }
    }
}