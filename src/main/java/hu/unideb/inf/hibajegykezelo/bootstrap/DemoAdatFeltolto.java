package hu.unideb.inf.hibajegykezelo.bootstrap;

import hu.unideb.inf.hibajegykezelo.service.AdatAlaphelyzetService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DemoAdatFeltolto implements CommandLineRunner {

    private final AdatAlaphelyzetService adatAlaphelyzetService;

    @Override
    public void run(String... args) {
        adatAlaphelyzetService.inicializalasHaUres();
    }
}
