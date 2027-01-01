package br.fatec.taroTI;

import br.fatec.taroTI.modelos.NaipeType;
import br.fatec.taroTI.modelos.ValorType;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.util.EnumSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class TesteCartas {

    @Test
    void cadaCartaTemValorEImagemCorrespondentes() throws IOException {
        var valores = EnumSet.noneOf(ValorType.class);
        int total = 0;
        for (NaipeType naipe : NaipeType.values()) {
            int inicio = naipe == NaipeType.MAIOR ? 0 : 1;
            int fim = naipe == NaipeType.MAIOR ? 21 : 14;
            for (int numero = inicio; numero <= fim; numero++) {
                String caminho = "/static/img/%s/%02d.png".formatted(naipe.getCaminho(), numero);
                ValorType valor = ValorType.getByNaipeAndValor(naipe, numero);
                assertNotNull(valor, caminho);
                assertEquals(numero, valor.getValor(), caminho);
                var recurso = getClass().getResource(caminho);
                assertNotNull(recurso, caminho);
                var imagem = ImageIO.read(recurso);
                assertNotNull(imagem, caminho);
                assertEquals(42, imagem.getWidth(), caminho);
                assertEquals(64, imagem.getHeight(), caminho);
                valores.add(valor);
                total++;
            }
        }
        assertEquals(78, total);
        assertEquals(EnumSet.allOf(ValorType.class), valores);
    }
}
