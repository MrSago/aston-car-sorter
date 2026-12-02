package com.aston.carsorter.ui;

import com.aston.carsorter.application.SortDirection;
import com.aston.carsorter.application.port.LoadRequest;
import com.aston.carsorter.collection.CustomList;
import com.aston.carsorter.domain.field.NumericField;
import com.aston.carsorter.domain.field.SortField;
import com.aston.carsorter.sorting.SortAlgorithm;
import java.io.File;
import java.nio.file.Path;
import java.util.List;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;
import javafx.stage.FileChooser;

public final class EntityPaneController<T> {

    private static final String DIGITS = "\\d{0,5}";

    private final EntityViewModel<T> viewModel;
    private final EntityPresentation<T> presentation;
    private ObjectProperty<Integer> countValue;

    @FXML
    private TableView<T> table;

    @FXML
    private ToggleGroup inputKindGroup;

    @FXML
    private Spinner<Integer> countSpinner;

    @FXML
    private Button chooseFileButton;

    @FXML
    private Label fileLabel;

    @FXML
    private TextArea manualArea;

    @FXML
    private ComboBox<SortField<T>> sortFieldBox;

    @FXML
    private ComboBox<SortDirection> directionBox;

    @FXML
    private ComboBox<SortAlgorithm> algorithmBox;

    @FXML
    private CheckBox evenOnlyBox;

    @FXML
    private Label evenOnlyHint;

    @FXML
    private Button loadButton;

    @FXML
    private Button sortButton;

    @FXML
    private Button saveButton;

    @FXML
    private Label targetLabel;

    @FXML
    private ComboBox<SortField<T>> matchFieldBox;

    @FXML
    private Button countButton;

    @FXML
    private Button saveCountButton;

    @FXML
    private ProgressIndicator busyIndicator;

    @FXML
    private Label statusLabel;

    public EntityPaneController(EntityTab<T> tab) {
        this.viewModel = tab.viewModel();
        this.presentation = tab.presentation();
    }

    @FXML
    public void initialize() {
        bindTable();
        bindInput();
        bindSorting();
        bindCounting();
        bindActions();
    }

    @FXML
    @SuppressWarnings("unused")
    private void onChooseFile() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Файл для загрузки");
        chooser.getExtensionFilters()
                .addAll(
                        new FileChooser.ExtensionFilter("Текстовые файлы", "*.txt", "*.csv"),
                        new FileChooser.ExtensionFilter("Все файлы", "*.*"));
        Path current = viewModel.fileProperty().get();
        if (current != null && current.getParent() != null) {
            File directory = current.getParent().toFile();
            if (directory.isDirectory()) {
                chooser.setInitialDirectory(directory);
            }
        }
        File selected = chooser.showOpenDialog(table.getScene().getWindow());
        if (selected != null) {
            viewModel.fileProperty().set(selected.toPath());
        }
    }

    @FXML
    @SuppressWarnings("unused")
    private void onLoad() {
        viewModel.load();
    }

    @FXML
    @SuppressWarnings("unused")
    private void onSort() {
        viewModel.sort();
    }

    @FXML
    @SuppressWarnings("unused")
    private void onSave() {
        viewModel.save();
    }

    @FXML
    @SuppressWarnings("unused")
    private void onCount() {
        viewModel.countOccurrences();
    }

    @FXML
    @SuppressWarnings("unused")
    private void onSaveCount() {
        viewModel.saveCount();
    }

    private void bindTable() {
        for (Column<T> column : presentation.columns()) {
            TableColumn<T, String> tableColumn = new TableColumn<>(column.title());
            tableColumn.setCellValueFactory(
                    cell -> new ReadOnlyStringWrapper(column.value().apply(cell.getValue())));
            tableColumn.setSortable(false);
            table.getColumns().add(tableColumn);
        }
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label("Нет данных"));
        table.setItems(viewModel.items());
    }

    private void bindInput() {
        selectInputKind(viewModel.inputKindProperty().get());
        inputKindGroup.selectedToggleProperty().addListener((observable, previous, selected) -> {
            if (selected != null) {
                viewModel.inputKindProperty().set(InputKind.valueOf((String) selected.getUserData()));
            }
        });

        countSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(
                1, LoadRequest.MAX_ITEMS, viewModel.countProperty().get()));
        countSpinner
                .getEditor()
                .setTextFormatter(
                        new TextFormatter<>(change -> change.getControlNewText().matches(DIGITS) ? change : null));
        countValue = viewModel.countProperty().asObject();
        countSpinner.getValueFactory().valueProperty().bindBidirectional(countValue);

        fileLabel
                .textProperty()
                .bind(Bindings.createStringBinding(
                        () -> fileName(viewModel.fileProperty().get()), viewModel.fileProperty()));
        manualArea.setPromptText(presentation.inputHint());
        manualArea.textProperty().bindBidirectional(viewModel.manualTextProperty());

        chooseFileButton.disableProperty().bind(viewModel.inputKindProperty().isNotEqualTo(InputKind.FILE));
        manualArea.disableProperty().bind(viewModel.inputKindProperty().isNotEqualTo(InputKind.MANUAL));
    }

    private void bindSorting() {
        sortFieldBox.setItems(FXCollections.observableList(
                new CustomList<>(viewModel.options().fields())));
        sortFieldBox.setConverter(new LabelConverter<>(presentation.fieldLabels()));
        sortFieldBox.valueProperty().bindBidirectional(viewModel.sortFieldProperty());

        directionBox.setItems(FXCollections.observableList(new CustomList<>(List.of(SortDirection.values()))));
        directionBox.setConverter(new LabelConverter<>(Presentations.directionLabels()));
        directionBox.valueProperty().bindBidirectional(viewModel.directionProperty());

        algorithmBox.setItems(FXCollections.observableList(new CustomList<>(List.of(SortAlgorithm.values()))));
        algorithmBox.setConverter(new LabelConverter<>(Presentations.algorithmLabels()));
        algorithmBox.valueProperty().bindBidirectional(viewModel.algorithmProperty());

        evenOnlyBox.selectedProperty().bindBidirectional(viewModel.evenOnlyProperty());
        evenOnlyBox.disableProperty().bind(viewModel.evenOnlyAvailable().not());
        evenOnlyHint.setText(evenOnlyHintText());
        evenOnlyHint.visibleProperty().bind(viewModel.evenOnlyAvailable().not());
        evenOnlyHint.managedProperty().bind(evenOnlyHint.visibleProperty());
    }

    private void bindCounting() {
        matchFieldBox.setItems(FXCollections.observableList(
                new CustomList<>(viewModel.options().fields())));
        matchFieldBox.setConverter(new LabelConverter<>(presentation.fieldLabels()));
        matchFieldBox.valueProperty().bindBidirectional(viewModel.matchFieldProperty());

        viewModel.targetProperty().bind(table.getSelectionModel().selectedItemProperty());
        targetLabel
                .textProperty()
                .bind(Bindings.createStringBinding(
                        () -> targetText(table.getSelectionModel().getSelectedIndex()),
                        table.getSelectionModel().selectedIndexProperty()));
    }

    private String evenOnlyHintText() {
        List<String> numericFields = viewModel.options().fields().stream()
                .filter(field -> field instanceof NumericField<T>)
                .map(field -> presentation.fieldLabels().getOrDefault(field, String.valueOf(field)))
                .toList();
        return numericFields.isEmpty()
                ? "Чётная сортировка недоступна: числовых полей нет"
                : "Чётная сортировка доступна для полей: " + String.join(", ", numericFields);
    }

    private void bindActions() {
        loadButton.disableProperty().bind(viewModel.canLoad().not());
        sortButton.disableProperty().bind(viewModel.canSort().not());
        saveButton.disableProperty().bind(viewModel.canSave().not());
        countButton.disableProperty().bind(viewModel.canCount().not());
        saveCountButton.disableProperty().bind(viewModel.canSaveCount().not());
        busyIndicator.visibleProperty().bind(viewModel.busyProperty());
        statusLabel.textProperty().bind(viewModel.statusProperty());
    }

    private void selectInputKind(InputKind kind) {
        for (Toggle toggle : inputKindGroup.getToggles()) {
            if (kind.name().equals(toggle.getUserData())) {
                inputKindGroup.selectToggle(toggle);
            }
        }
    }

    private static String targetText(int index) {
        return index < 0 ? "Элемент N: выберите строку в таблице" : "Элемент N: строка " + (index + 1);
    }

    private static String fileName(Path path) {
        return path == null ? "Файл не выбран" : String.valueOf(path.getFileName());
    }
}
