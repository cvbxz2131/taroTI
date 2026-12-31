package br.fatec.taroTI.service;

import br.fatec.taroTI.modelos.Carta;
import br.fatec.taroTI.modelos.NaipeType;
import br.fatec.taroTI.repositorios.CartaRepo;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TesteLeituraDoDia {

    private static final LocalDateTime HOJE = LocalDateTime.of(2026, 1, 31, 0, 0);

    private final LeituraService service = spy(LeituraService.class);
    private final CartaRepo repositorio = mock(CartaRepo.class);
    private final String leitor = UUID.randomUUID().toString();
    private final MockHttpServletResponse resposta = new MockHttpServletResponse();

    @BeforeEach
    void preparar() {
        service.cartaRepositorio = repositorio;
        doReturn(HOJE).when(service).getDia();
        Carta menor = carta(NaipeType.COPAS);
        Carta maior = carta(NaipeType.MAIOR);
        when(repositorio.findByValorAndNaipe(anyInt(), any())).thenReturn(menor);
        when(repositorio.findByValorAndNaipe(anyInt(), eq(NaipeType.MAIOR))).thenReturn(maior);
    }

    private Carta carta(NaipeType naipe) {
        Carta carta = mock(Carta.class);
        when(carta.getNaipe()).thenReturn(naipe);
        when(carta.getValor()).thenReturn(1);
        return carta;
    }

    private MockHttpServletRequest requisicao(String id) {
        var request = new MockHttpServletRequest();
        if (id != null) {
            request.setCookies(new Cookie("taroti_leitor", id));
        }
        return request;
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = "invalido")
    void geraUuidParaCookieAusenteOuInvalidoEReutilizaALeitura(String valor) {
        var primeira = service.getLeituraDoDia(requisicao(valor), resposta);
        Cookie cookie = resposta.getCookie("taroti_leitor");

        assertNotNull(primeira);
        assertNotNull(cookie);
        assertEquals(cookie.getValue(), UUID.fromString(cookie.getValue()).toString());
        var novaResposta = new MockHttpServletResponse();
        assertEquals(primeira, service.getLeituraDoDia(requisicao(cookie.getValue()), novaResposta));
        assertNull(novaResposta.getCookie("taroti_leitor"));
        verify(repositorio).findByValorAndNaipe(anyInt(), any());
    }

    @Test
    void separaAsLeiturasPorLeitor() {
        var primeira = service.getLeituraDoDia(requisicao(leitor), resposta);
        String outroLeitor = UUID.randomUUID().toString();
        assertNotNull(service.getLeituraDoDia(requisicao(outroLeitor), resposta));

        assertEquals(primeira, service.getLeituraDoDia(requisicao(leitor), resposta));
        verify(repositorio, times(2)).findByValorAndNaipe(anyInt(), any());
    }

    @Test
    void mantemCachesSeparadosParaLeituraEMaior() {
        var menor = service.getLeituraDoDia(requisicao(leitor), resposta);
        var maior = service.getLeituraMaiorDoDia(requisicao(leitor), resposta);

        assertEquals("copos/01", menor.imagem());
        assertEquals("maior/01", maior.imagem());
        assertEquals(menor, service.getLeituraDoDia(requisicao(leitor), resposta));
        assertEquals(maior, service.getLeituraMaiorDoDia(requisicao(leitor), resposta));
        verify(repositorio, times(2)).findByValorAndNaipe(anyInt(), any());
    }

    @Test
    void sorteiaNovamenteAoMudarODia() {
        assertNotNull(service.getLeituraDoDia(requisicao(leitor), resposta));
        doReturn(HOJE.plusDays(1)).when(service).getDia();

        var novaLeitura = service.getLeituraDoDia(requisicao(leitor), resposta);
        assertNotNull(novaLeitura);
        assertEquals(novaLeitura, service.getLeituraDoDia(requisicao(leitor), resposta));
        verify(repositorio, times(2)).findByValorAndNaipe(anyInt(), any());
    }

    @Test
    void naoGuardaLeituraNulaNoCache() {
        Carta encontrada = carta(NaipeType.PAUS);
        when(repositorio.findByValorAndNaipe(anyInt(), any())).thenReturn(null, encontrada);

        assertNull(service.getLeituraDoDia(requisicao(leitor), resposta));
        assertNotNull(service.getLeituraDoDia(requisicao(leitor), resposta));
    }
}
