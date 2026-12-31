package br.fatec.taroTI;

import br.fatec.taroTI.dto.CartaLeituraDTO;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import static org.junit.jupiter.api.Assertions.assertTrue;

class TesteLeituraTemplate {

    @ParameterizedTest
    @CsvSource({
            "cima, 0deg, O Mago",
            "baixo, 180deg, O Mago (Invertida)",
            "outro, 180deg, O Mago (Invertida)"
    })
    void tituloIndicaSeACartaEstaInvertida(String sentido, String rotacao, String titulo) {
        var resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("templates/");
        resolver.setSuffix(".html");
        resolver.setCharacterEncoding("UTF-8");
        var engine = new SpringTemplateEngine();
        engine.setTemplateResolver(resolver);

        var context = new Context();
        context.setVariable("leitura", new CartaLeituraDTO("O Mago", sentido, "maior/01", rotacao, ""));
        String pagina = engine.process("leitura", context);

        assertTrue(pagina.contains("<h2>" + titulo + "</h2>"), "Título visível da carta");
        assertTrue(pagina.contains("<title>TaroTI - " + titulo + "</title>"), "Título da aba");
    }
}
