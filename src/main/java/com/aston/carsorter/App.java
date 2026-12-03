package com.aston.carsorter;

import com.aston.carsorter.application.ItemService;
import com.aston.carsorter.application.SortOptions;
import com.aston.carsorter.application.port.ItemSink;
import com.aston.carsorter.collection.CustomList;
import com.aston.carsorter.counting.ParallelCounter;
import com.aston.carsorter.domain.car.Car;
import com.aston.carsorter.domain.car.CarNumericField;
import com.aston.carsorter.domain.car.CarSortField;
import com.aston.carsorter.domain.field.SortField;
import com.aston.carsorter.domain.garage.Garage;
import com.aston.carsorter.domain.garage.GarageNumericField;
import com.aston.carsorter.domain.garage.GarageSortField;
import com.aston.carsorter.domain.user.PasswordHasher;
import com.aston.carsorter.domain.user.User;
import com.aston.carsorter.domain.user.UserSortField;
import com.aston.carsorter.infrastructure.car.CarLineCodec;
import com.aston.carsorter.infrastructure.car.JdmCarRandomGenerator;
import com.aston.carsorter.infrastructure.garage.GarageLineCodec;
import com.aston.carsorter.infrastructure.garage.RandomGarageGenerator;
import com.aston.carsorter.infrastructure.io.DefaultItemSource;
import com.aston.carsorter.infrastructure.io.FileItemSink;
import com.aston.carsorter.infrastructure.user.RandomUserGenerator;
import com.aston.carsorter.infrastructure.user.UserInputParser;
import com.aston.carsorter.infrastructure.user.UserStorageCodec;
import com.aston.carsorter.security.Rot13PasswordHasher;
import com.aston.carsorter.ui.EntityTab;
import com.aston.carsorter.ui.EntityViewModel;
import com.aston.carsorter.ui.MainController;
import com.aston.carsorter.ui.Presentations;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.SplittableRandom;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    private static final Path DATA_DIRECTORY = Path.of(System.getProperty("user.home"), "aston-car-sorter");

    private final ParallelCounter counter =
            new ParallelCounter(Runtime.getRuntime().availableProcessors());
    private ExecutorService background;

    @Override
    public void start(Stage stage) throws IOException {
        background = Executors.newSingleThreadExecutor(
                Thread.ofPlatform().name("background").daemon().factory());
        Executor ui = Platform::runLater;
        List<EntityTab<?>> tabs = List.of(carTab(ui), userTab(ui), garageTab(ui));

        FXMLLoader loader = new FXMLLoader(App.class.getResource("ui/main-view.fxml"));
        loader.setControllerFactory(type -> new MainController(tabs));
        Scene scene = new Scene(loader.load(), 1100, 870);
        stage.setTitle("Aston Car Sorter");
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() {
        if (background != null) {
            background.shutdownNow();
        }
    }

    private EntityTab<Car> carTab(Executor ui) {
        CarLineCodec codec = new CarLineCodec();
        ItemService<Car> service = new ItemService<>(
                new DefaultItemSource<>(codec, codec, new JdmCarRandomGenerator(new SplittableRandom())),
                new FileItemSink<>(DATA_DIRECTORY.resolve("cars.txt"), codec),
                reports("cars-counts.txt"),
                counter,
                System.out::println);
        List<SortField<Car>> fields = new CustomList<>();
        Collections.addAll(fields, CarSortField.values());
        Collections.addAll(fields, CarNumericField.values());
        SortOptions<Car> options = new SortOptions<>(fields, CarSortField.ALL);
        return new EntityTab<>(Presentations.cars(), new EntityViewModel<>(service, options, background, ui));
    }

    private EntityTab<User> userTab(Executor ui) {
        PasswordHasher hasher = new Rot13PasswordHasher();
        UserStorageCodec codec = new UserStorageCodec();
        ItemService<User> service = new ItemService<>(
                new DefaultItemSource<>(
                        codec, new UserInputParser(hasher), new RandomUserGenerator(new SplittableRandom(), hasher)),
                new FileItemSink<>(DATA_DIRECTORY.resolve("users.txt"), codec),
                reports("users-counts.txt"),
                counter,
                System.out::println);
        SortOptions<User> options =
                new SortOptions<>(List.<SortField<User>>of(UserSortField.values()), UserSortField.ALL);
        return new EntityTab<>(Presentations.users(), new EntityViewModel<>(service, options, background, ui));
    }

    private EntityTab<Garage> garageTab(Executor ui) {
        GarageLineCodec codec = new GarageLineCodec();
        ItemService<Garage> service = new ItemService<>(
                new DefaultItemSource<>(codec, codec, new RandomGarageGenerator(new SplittableRandom())),
                new FileItemSink<>(DATA_DIRECTORY.resolve("garages.txt"), codec),
                reports("garages-counts.txt"),
                counter,
                System.out::println);
        List<SortField<Garage>> fields = new CustomList<>();
        Collections.addAll(fields, GarageSortField.values());
        Collections.addAll(fields, GarageNumericField.values());
        SortOptions<Garage> options = new SortOptions<>(fields, GarageSortField.ALL);
        return new EntityTab<>(Presentations.garages(), new EntityViewModel<>(service, options, background, ui));
    }

    private static ItemSink<String> reports(String fileName) {
        return new FileItemSink<>(DATA_DIRECTORY.resolve(fileName), line -> line);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
