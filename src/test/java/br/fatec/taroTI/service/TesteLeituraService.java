package br.fatec.taroTI.service;

import br.fatec.taroTI.repositorios.CartaRepo;
import com.google.common.collect.Range;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;

import java.util.Random;
import java.util.stream.Stream;

class TesteLeituraService {

    @Spy
    private LeituraService spy;

    @Mock
    private CartaRepo cartaRepo;

    private AutoCloseable autoCloseable;

    @BeforeEach
    void setUp() {
        autoCloseable = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void tearDown() throws Exception {
        if (autoCloseable != null)
            autoCloseable.close();
    }

    private static Stream<Arguments> testeGetValorAleatorio() {

        Random random = new Random();
        return Stream.of(
                Arguments.of(random, 0, Range.closed(0, 21)),
                Arguments.of(random, 1, Range.closed(1, 14)),
                Arguments.of(random, 2, Range.closed(1, 14)),
                Arguments.of(random, 3, Range.closed(1, 14)),
                Arguments.of(random, 4, Range.closed(1, 14))
        );
    }

    @ParameterizedTest
    @MethodSource
    void testeGetValorAleatorio(Random random, int naipe, Range<Integer> valoresAceitaveis) {
        for (int i = 0; i<10; i++) {
            int valorResult = spy.getValorAleatorio(random, naipe);
            Assertions.assertTrue(valoresAceitaveis.contains(valorResult));
        }
    }

    @ParameterizedTest
    @CsvSource({
            "-1, false",
            "0, true",
            "1, true",
            "4, true",
            "5, false"
    })
    void testeIsNaipeValido(int naipe, boolean esperado) {
        Assertions.assertEquals(esperado, spy.isNaipeValido(naipe));
    }

    @ParameterizedTest
    @CsvSource({
            // arcana maior: 0 a 21
            "0, -1, false",
            "0, 0, true",
            "0, 21, true",
            "0, 22, false",
            // arcanas menores: 1 a 14
            "1, 0, false",
            "1, 1, true",
            "1, 14, true",
            "1, 15, false",
            "4, 0, false",
            "4, 1, true",
            "4, 14, true",
            "4, 15, false"
    })
    void testeIsCartaValida(int naipe, int carta, boolean esperado) {
        Assertions.assertEquals(esperado, spy.isCartaValida(naipe, carta));
    }

}