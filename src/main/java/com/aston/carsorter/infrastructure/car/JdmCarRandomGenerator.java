package com.aston.carsorter.infrastructure.car;

import com.aston.carsorter.domain.car.Car;
import com.aston.carsorter.infrastructure.io.Generator;
import java.time.Year;
import java.util.List;
import java.util.Objects;
import java.util.random.RandomGenerator;

public final class JdmCarRandomGenerator implements Generator<Car> {

    private static final List<String> JDM_MODELS = List.of(
            "Nissan Skyline GT-R R32",
            "Nissan Skyline GT-R R33 V-Spec",
            "Nissan Skyline GT-R R34 V-Spec II",
            "Nissan Silvia S13 K's",
            "Nissan Silvia S14 Kouki",
            "Nissan Silvia S15 Spec-R",
            "Nissan 180SX Type X",
            "Nissan Fairlady Z (S30)",
            "Nissan Fairlady Z 300ZX (Z32)",
            "Nissan Pulsar GTI-R",
            "Nissan Stagea 260RS Autech",
            "Nissan Laurel C33 Medalist",
            "Nissan Cefiro A31",
            "Toyota Supra MK4 (JZA80)",
            "Toyota Supra MK3 (JZA70)",
            "Toyota Sprinter Trueno AE86",
            "Toyota Corolla Levin AE86",
            "Toyota Chaser JZX100 Tourer V",
            "Toyota Mark II JZX90 Tourer V",
            "Toyota Cresta JZX100 Roulant G",
            "Toyota MR2 GT-S (SW20)",
            "Toyota MR-S (ZZW30)",
            "Toyota Celica GT-Four (ST205)",
            "Toyota Soarer 2.5GT-T (JZZ30)",
            "Toyota Altezza RS200",
            "Toyota Starlet Glanza V (EP91)",
            "Mazda RX-7 FD3S Spirit R",
            "Mazda RX-7 FC3S Savanna",
            "Mazda RX-7 SA22C",
            "Mazda RX-8 Spirit R",
            "Mazda MX-5 Miata (NA)",
            "Mazda Roadster (NB8C)",
            "Mazda Eunos Cosmo 20B",
            "Mazda Autozam AZ-1",
            "Honda NSX Type R (NA1)",
            "Honda NSX-R (NA2)",
            "Honda Civic Type R (EK9)",
            "Honda Civic Type R (FD2)",
            "Honda Civic SiR-II (EG6)",
            "Honda Integra Type R (DC2)",
            "Honda Integra Type R (DC5)",
            "Honda S2000 (AP1)",
            "Honda Prelude Si VTEC (BB4)",
            "Honda CR-X SiR (EF8)",
            "Honda Beat (PP1)",
            "Honda Accord Euro R (CL7)",
            "Subaru Impreza WRX STI (GC8)",
            "Subaru Impreza 22B STI",
            "Subaru Impreza WRX STI (GDB)",
            "Subaru Legacy B4 RSK (BE5)",
            "Mitsubishi Lancer Evolution III GSR",
            "Mitsubishi Lancer Evolution VI TME",
            "Mitsubishi Lancer Evolution VIII MR",
            "Mitsubishi Lancer Evolution IX MR",
            "Mitsubishi Lancer Evolution X Final Edition",
            "Mitsubishi 3000GT VR-4 (GTO)",
            "Mitsubishi FTO GP Version R",
            "Mitsubishi Galant VR-4",
            "Suzuki Cappuccino (EA11R)",
            "Suzuki Alto Works RS/Z",
            "Suzuki Swift Sport (ZC33S)",
            "Lexus LFA");
    private static final int MIN_YEAR = 1886;
    private static final int MIN_POWER = 64;
    private static final int MAX_POWER = 1000;

    private final RandomGenerator random;

    public JdmCarRandomGenerator(RandomGenerator random) {
        this.random = Objects.requireNonNull(random, "random");
    }

    @Override
    public Car next() {
        int currentYear = Year.now().getValue();
        String model = JDM_MODELS.get(random.nextInt(JDM_MODELS.size()));
        int power = random.nextInt(MIN_POWER, MAX_POWER + 1);
        int year = random.nextInt(MIN_YEAR, currentYear + 1);

        return Car.builder().model(model).year(year).power(power).build();
    }
}
